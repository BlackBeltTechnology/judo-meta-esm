package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Icon catalog behind {@code EsmUtils.getIconNames / searchIcons / isKnownIconName}: the Material Design Icons the
 * Designer's icon picker offers ({@code designer/icons/mdi/meta.json}), as a names-only copy
 * ({@code mdi-icons.tsv} in this package). Search uses the Designer browser's rule
 * ({@code MdiIconRegistry.searchIcons}): case-insensitive substring of "name aliases tags".
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmIcons {

    /**
     * Underscore names that are not MDI names but are valid in the generated UI (it maps {@code _} to {@code -}, and
     * {@code table_rows} / {@code check_box} explicitly) and are written by ESM's own creators.
     */
    static final Set<String> LEGACY_NAMES = Set.of("chevron_right", "format_size", "table_rows", "check_box");

    private record Icon(String name, String searchText) {
    }

    private static volatile List<Icon> icons;

    private EsmIcons() {
    }

    private static List<Icon> icons() {
        List<Icon> result = icons;
        if (result == null) {
            synchronized (EsmIcons.class) {
                result = icons;
                if (result == null) {
                    result = load();
                    icons = result;
                }
            }
        }
        return result;
    }

    private static List<Icon> load() {
        List<Icon> result = new ArrayList<>();
        try (InputStream in = EsmIcons.class.getResourceAsStream("mdi-icons.tsv")) {
            if (in == null) {
                return Collections.emptyList();
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] columns = line.split("\t", -1);
                StringBuilder searchText = new StringBuilder(columns[0].toLowerCase(Locale.ROOT));
                for (int i = 1; i < columns.length; i++) {
                    for (String value : columns[i].split("\\|")) {
                        if (!value.isEmpty()) {
                            searchText.append(' ').append(value.toLowerCase(Locale.ROOT));
                        }
                    }
                }
                result.add(new Icon(columns[0], searchText.toString()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read the icon catalog", e);
        }
        result.sort((a, b) -> a.name().compareTo(b.name()));
        return List.copyOf(result);
    }

    static List<String> names() {
        return icons().stream().map(Icon::name).toList();
    }

    static List<String> search(String query) {
        if (query == null || query.isEmpty()) {
            return names();
        }
        String lower = query.toLowerCase(Locale.ROOT);
        return icons().stream().filter(i -> i.searchText().contains(lower)).map(Icon::name).toList();
    }

    static boolean isKnown(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        return LEGACY_NAMES.contains(name) || Collections.binarySearch(names(), name) >= 0;
    }
}
