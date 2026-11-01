package hu.blackbelt.judo.meta.esm;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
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

import static org.junit.jupiter.api.Assertions.assertEquals;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The icon catalog of the authoring API stays in step with the Designer's icon picker. Reads
 * {@code designer/icons/mdi/meta.json} (read-only); after an MDI update of the Designer, regenerate
 * {@code mdi-icons.tsv} from it.
 */
class IconCatalogDriftTest {

    static final Path META = Path.of("../designer/icons/mdi/meta.json");

    /** Icon names of the Designer's meta.json ({"name":"..."} entries of the top-level array). */
    static Set<String> designerIconNames() {
        try {
            return names(Files.readString(META, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + META.toAbsolutePath(), e);
        }
    }

    static Set<String> names(String metaJson) {
        Set<String> result = new TreeSet<>();
        Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]*)\"").matcher(metaJson);
        while (m.find()) {
            result.add(m.group(1));
        }
        return result;
    }

    /** Names in one list but not the other, labelled by side; empty when in step. */
    static Set<String> drift(Set<String> designer, Set<String> api) {
        Set<String> result = new TreeSet<>();
        designer.stream().filter(n -> !api.contains(n)).forEach(n -> result.add("missing in API: " + n));
        api.stream().filter(n -> !designer.contains(n)).forEach(n -> result.add("not in Designer: " + n));
        return result;
    }

    @Test
    void apiIconsEqualTheDesignerIcons() {
        assertEquals(Set.of(), drift(designerIconNames(), new TreeSet<>(EsmUtils.getIconNames())));
    }

    /** The check fails, naming the icon, when one side lacks an icon. */
    @Test
    void driftIsReported() {
        Set<String> designer = designerIconNames();
        Set<String> api = new TreeSet<>(EsmUtils.getIconNames());
        api.remove("warehouse");
        assertEquals(Set.of("missing in API: warehouse"), drift(designer, api));
        api.add("warehouse");
        api.add("invented-icon");
        assertEquals(Set.of("not in Designer: invented-icon"), drift(designer, api));
    }
}
