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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Change place-owner-operations-as-table-actions, esm-api-icon-catalog. */
class IconCatalogTest {

    @Test
    void knownIconsSortedAndCounted() {
        List<String> names = EsmUtils.getIconNames();
        assertTrue(names.containsAll(List.of("plus", "chevron-right", "file-image-plus-outline")));
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(null);
        assertEquals(sorted, names);
        assertEquals(IconCatalogDriftTest.designerIconNames().size(), names.size(), "same count as the Designer's meta.json");
    }

    @Test
    void searchByNameAliasOrTagLikeTheDesigner() {
        assertTrue(EsmUtils.searchIcons("warehouse").contains("warehouse"));
        assertTrue(EsmUtils.searchIcons("WAREHOUSE").contains("warehouse"), "case-insensitive");
        assertTrue(EsmUtils.searchIcons("Developer / Languages").contains("ab-testing"), "by tag");
        assertEquals(EsmUtils.getIconNames(), EsmUtils.searchIcons(""));
        assertEquals(EsmUtils.getIconNames(), EsmUtils.searchIcons(null));
        assertEquals(List.of(), EsmUtils.searchIcons("no-such-icon-anywhere-xyz"));
    }

    @Test
    void knownNamesIncludeLegacyDefaults() {
        for (String name : List.of("plus", "chevron-right", "chevron_right", "format_size", "table_rows", "check_box")) {
            assertTrue(EsmUtils.isKnownIconName(name), name);
        }
        for (String name : List.of("mdi:office-building-marker-outline", "add-picture", "", " ")) {
            assertFalse(EsmUtils.isKnownIconName(name), name);
        }
        assertFalse(EsmUtils.isKnownIconName(null));
    }

    /** 2.4: iconName stays free text. */
    @Test
    void iconNameStaysFreeText() {
        AuthoringFixture f = new AuthoringFixture();
        assertTrue(EsmUtils.setValue(f.titleField, "iconName", "add-picture").applied());
        assertEquals("add-picture", f.titleField.getIconName());
        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.titleField, "iconName"));
    }
}
