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

import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.RelocationTarget;
import java.util.List;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Test;

/** Task 3.6: relocation targets (esm-api-structural-editing). */
class RelocationTargetsTest {

    private static List<EObject> owners(EObject element) {
        return EsmUtils.getRelocationTargets(element).stream().map(RelocationTarget::owner).toList();
    }

    @Test
    void namespaceElementCanMoveIntoTheModelAndEveryOtherPackage() {
        AuthoringFixture f = new AuthoringFixture(); // packages t, p; entities in p
        List<RelocationTarget> targets = EsmUtils.getRelocationTargets(f.rootEntity);
        assertEquals(List.of(f.model, f.t), owners(f.rootEntity), "current owner p excluded");
        assertTrue(targets.stream().allMatch(t -> t.containment() == NamespacePackage.Literals.NAMESPACE__ELEMENTS));
        // the targets are accepted by relocate
        RelocationTarget target = targets.get(1);
        EsmUtils.relocate(f.rootEntity, target.owner(), target.containment(), -1);
        assertEquals(f.t, f.rootEntity.eContainer());
    }

    @Test
    void packageCannotMoveIntoItselfOrItsDescendants() {
        AuthoringFixture f = new AuthoringFixture();
        Package a = EsmUtils.createPackage(f.model);
        Package b = EsmUtils.createPackage(a);
        Package c = EsmUtils.createPackage(b);
        List<EObject> owners = owners(a);
        assertFalse(owners.contains(a));
        assertFalse(owners.contains(b));
        assertFalse(owners.contains(c));
        assertFalse(owners.contains(f.model), "current owner");
        assertTrue(owners.contains(f.p));
    }

    @Test
    void nonNamespaceElementsAreNotRelocatable() {
        AuthoringFixture f = new AuthoringFixture();
        assertEquals(List.of(), EsmUtils.getRelocationTargets(f.root.getMapping()));
        assertEquals(List.of(), EsmUtils.getRelocationTargets(f.flag), "attributes");
        assertEquals(List.of(), EsmUtils.getRelocationTargets(f.titleField), "widgets are copied, not moved");
        assertEquals(List.of(), EsmUtils.getRelocationTargets(f.model));
        assertEquals(List.of(), EsmUtils.getRelocationTargets(null));
    }
}
