package hu.blackbelt.judo.meta.esm.runtime;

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

import hu.blackbelt.judo.meta.esm.EsmPackage;
import java.util.Set;
import java.util.TreeSet;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.junit.jupiter.api.Test;

/** Task 3.5: every concrete element type that can be contained is creatable somewhere or has a creation route. */
class CreationCoverageTest {

    /** Types that are never created by authoring: the model root. */
    static final Set<String> ROOTS = Set.of("Model");

    @Test
    void everyContainedTypeIsCreatableOrRouted() {
        Set<EClass> creatable = new java.util.HashSet<>();
        EsmCreationTestAccess.table().forEach(c -> creatable.add(c.type()));
        Set<String> uncovered = new TreeSet<>();
        for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
            for (EClassifier classifier : sub.getEClassifiers()) {
                if (!(classifier instanceof EClass type) || type.isAbstract() || type.isInterface() || ROOTS.contains(type.getName())) {
                    continue;
                }
                if (!isContainable(type)) {
                    continue;
                }
                if (!creatable.contains(type) && EsmUtils.getCreationRoute(type).isEmpty()) {
                    uncovered.add(sub.getName() + "::" + type.getName());
                }
            }
        }
        assertEquals(Set.of(), uncovered);
    }

    @Test
    void everyTableRowCreatesItsTypeUnderItsParent() {
        hu.blackbelt.judo.meta.esm.AuthoringFixture f = new hu.blackbelt.judo.meta.esm.AuthoringFixture();
        java.util.Map<EClass, org.eclipse.emf.ecore.EObject> parents = new java.util.LinkedHashMap<>();
        parents.put(hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.Literals.MODEL, f.model);
        parents.put(hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.Literals.NAMESPACE, f.p);
        parents.put(hu.blackbelt.judo.meta.esm.type.TypePackage.Literals.ENUMERATION_TYPE, EsmUtils.createEnumerationType(f.p));
        parents.put(hu.blackbelt.judo.meta.esm.measure.MeasurePackage.Literals.MEASURE, EsmUtils.createMeasure(f.p));
        parents.put(hu.blackbelt.judo.meta.esm.structure.StructurePackage.Literals.TRANSFER_OBJECT_TYPE, f.root);
        parents.put(hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage.Literals.ACTOR_TYPE, EsmUtils.createActor(f.p));
        parents.put(hu.blackbelt.judo.meta.esm.ui.UiPackage.Literals.CONTAINER, EsmUtils.addGroup(f.root.getView()));
        parents.put(hu.blackbelt.judo.meta.esm.ui.UiPackage.Literals.SWITCH_VIEW, EsmUtils.addTabBar(f.root.getView()));
        parents.put(hu.blackbelt.judo.meta.esm.ui.UiPackage.Literals.ACTION_GROUP, EsmUtils.addActionGroup(f.root.getView()));
        Set<String> failures = new TreeSet<>();
        for (EsmCreation.Creatable row : EsmCreationTestAccess.table()) {
            org.eclipse.emf.ecore.EObject parent = parents.get(row.parent());
            String key = row.parent().getName() + "." + row.containment().getName() + " -> " + row.type().getName();
            if (parent == null) {
                failures.add("no test parent for " + key);
                continue;
            }
            java.util.Optional<org.eclipse.emf.ecore.EObject> created = EsmUtils.create(parent, row.type(), row.containment());
            if (created.isEmpty() || !row.type().isInstance(created.get()) || created.get().eContainer() != parent) {
                failures.add(key + " -> " + created);
            } else if (created.get() instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement named &&
                (named.getName() == null || named.getName().isBlank())) {
                failures.add(key + ": unnamed");
            }
        }
        assertEquals(Set.of(), failures);
    }

    private static boolean isContainable(EClass type) {
        for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
            for (EClassifier classifier : sub.getEClassifiers()) {
                if (classifier instanceof EClass owner) {
                    for (EReference ref : owner.getEReferences()) {
                        if (ref.isContainment() && ref.getEReferenceType().isSuperTypeOf(type)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
