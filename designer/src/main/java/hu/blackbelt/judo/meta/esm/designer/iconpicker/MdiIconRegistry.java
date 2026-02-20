package hu.blackbelt.judo.meta.esm.designer.iconpicker;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.designer.Activator;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Display;
import org.osgi.framework.Bundle;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Singleton registry for Material Design Icons (MDI).
 * Loads icon metadata from meta.json and provides SWT Image objects by name and size.
 */
public class MdiIconRegistry {

    private static MdiIconRegistry instance;

    private List<IconEntry> allIcons;
    private Map<String, IconEntry> iconsByName;
    private ImageRegistry imageRegistry;
    private boolean loaded = false;

    public static synchronized MdiIconRegistry getInstance() {
        if (instance == null) {
            instance = new MdiIconRegistry();
        }
        return instance;
    }

    private MdiIconRegistry() {
    }

    private synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        allIcons = new ArrayList<>();
        iconsByName = new HashMap<>();
        imageRegistry = new ImageRegistry(Display.getDefault());

        try {
            Bundle bundle = Activator.getDefault().getBundle();
            URL metaUrl = bundle.getEntry("icons/mdi/meta.json");
            if (metaUrl == null) {
                System.err.println("MdiIconRegistry: icons/mdi/meta.json not found in bundle");
                return;
            }

            try (InputStream is = metaUrl.openStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String json = reader.lines().collect(Collectors.joining("\n"));
                parseMetaJson(json);
            }

            allIcons.sort(Comparator.comparing(e -> e.name));
            System.out.println("MdiIconRegistry: loaded " + allIcons.size() + " icons");
        } catch (Exception e) {
            System.err.println("MdiIconRegistry: failed to load meta.json: " + e.getMessage());
        }
    }

    /**
     * Get an SWT Image for the given icon name and size.
     * @param name icon name (e.g., "account")
     * @param size pixel size (16, 24, or 32)
     * @return Image or null if not found
     */
    public Image getIcon(String name, int size) {
        ensureLoaded();
        if (!iconsByName.containsKey(name)) return null;

        String key = size + "/" + name;
        Image img = imageRegistry.get(key);
        if (img != null) return img;

        try {
            Bundle bundle = Activator.getDefault().getBundle();
            URL url = bundle.getEntry("icons/mdi/" + size + "/" + name + ".png");
            if (url == null) return null;
            try (InputStream is = url.openStream()) {
                img = new Image(Display.getDefault(), is);
                imageRegistry.put(key, img);
                return img;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * @return sorted list of all icon names
     */
    public List<String> getIconNames() {
        ensureLoaded();
        return allIcons.stream().map(e -> e.name).collect(Collectors.toList());
    }

    /**
     * Search icons by name, aliases, and tags (case-insensitive substring match).
     * @param query search string
     * @return matching icon entries
     */
    public List<IconEntry> searchIcons(String query) {
        ensureLoaded();
        if (query == null || query.isEmpty()) {
            return Collections.unmodifiableList(allIcons);
        }
        String lower = query.toLowerCase();
        return allIcons.stream()
                .filter(e -> e.matches(lower))
                .collect(Collectors.toList());
    }

    private void parseMetaJson(String json) {
        // meta.json is an array of objects: [{"id":"...", "name":"...", "aliases":["..."], "tags":["..."]}, ...]
        // Simple parser for this specific structure
        int pos = 0;
        while (pos < json.length()) {
            int objStart = json.indexOf('{', pos);
            if (objStart < 0) break;

            int objEnd = findMatchingBrace(json, objStart);
            if (objEnd < 0) break;

            String obj = json.substring(objStart, objEnd + 1);
            String name = extractJsonStringValue(obj, "name");
            if (name != null && !name.isEmpty()) {
                List<String> aliases = extractJsonStringArray(obj, "aliases");
                List<String> tags = extractJsonStringArray(obj, "tags");
                IconEntry entry = new IconEntry(name, aliases, tags);
                allIcons.add(entry);
                iconsByName.put(name, entry);
            }

            pos = objEnd + 1;
        }
    }

    private int findMatchingBrace(String json, int start) {
        int depth = 0;
        boolean inString = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                if (c == '\\') { i++; continue; }
                if (c == '"') inString = false;
            } else {
                if (c == '"') inString = true;
                else if (c == '{') depth++;
                else if (c == '}') { depth--; if (depth == 0) return i; }
            }
        }
        return -1;
    }

    private String extractJsonStringValue(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int colonIdx = json.indexOf(':', idx + pattern.length());
        if (colonIdx < 0) return null;
        // Find the opening quote of the value
        int valStart = json.indexOf('"', colonIdx + 1);
        if (valStart < 0) return null;
        int valEnd = json.indexOf('"', valStart + 1);
        if (valEnd < 0) return null;
        return json.substring(valStart + 1, valEnd);
    }

    private List<String> extractJsonStringArray(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return Collections.emptyList();
        int bracketStart = json.indexOf('[', idx + pattern.length());
        if (bracketStart < 0) return Collections.emptyList();
        int bracketEnd = json.indexOf(']', bracketStart);
        if (bracketEnd < 0) return Collections.emptyList();

        String arrayContent = json.substring(bracketStart + 1, bracketEnd);
        List<String> result = new ArrayList<>();
        int pos = 0;
        while (pos < arrayContent.length()) {
            int qStart = arrayContent.indexOf('"', pos);
            if (qStart < 0) break;
            int qEnd = arrayContent.indexOf('"', qStart + 1);
            if (qEnd < 0) break;
            result.add(arrayContent.substring(qStart + 1, qEnd));
            pos = qEnd + 1;
        }
        return result;
    }

    /**
     * Represents a single MDI icon with its metadata.
     */
    public static class IconEntry {
        public final String name;
        public final List<String> aliases;
        public final List<String> tags;
        private final String searchText;

        public IconEntry(String name, List<String> aliases, List<String> tags) {
            this.name = name;
            this.aliases = aliases;
            this.tags = tags;
            // Pre-compute lowercase search text
            StringBuilder sb = new StringBuilder(name.toLowerCase());
            for (String alias : aliases) sb.append(' ').append(alias.toLowerCase());
            for (String tag : tags) sb.append(' ').append(tag.toLowerCase());
            this.searchText = sb.toString();
        }

        public boolean matches(String lowerQuery) {
            return searchText.contains(lowerQuery);
        }
    }
}
