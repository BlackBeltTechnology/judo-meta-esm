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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.CreatableType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.CreationRoute;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PlacementRole;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import java.util.List;
import java.util.Optional;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.Test;

/** Task 1.12: creation entry point and routes (0018). */
class CreationRoutingTest {

    private static final List<EClass> FEATURE_BOUND = List.of(
        UiPackage.Literals.DATA_FIELD,
        UiPackage.Literals.DATA_COLUMN,
        UiPackage.Literals.DATA_FILTER,
        UiPackage.Literals.RELATION_COLUMN,
        UiPackage.Literals.TABULAR_REFERENCE_FIELD,
        UiPackage.Literals.OPERATION_FORM
    );

    @Test
    void featureBoundWidgetsCannotBeCreatedUnbound() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = EsmUtils.addGroup(f.root.getView());
        EObject before = EcoreUtil.copy(f.model);

        for (EClass type : FEATURE_BOUND) {
            assertEquals(Optional.empty(), EsmUtils.create(group, type, UiPackage.Literals.CONTAINER__COMPONENTS), type.getName());
            assertEquals(Optional.empty(), EsmUtils.create(f.rowsField, type, null), type.getName());
            CreationRoute route = EsmUtils.getCreationRoute(type).orElseThrow();
            assertEquals(CreationRoute.Kind.PLACEMENT, route.kind(), type.getName());
        }
        assertEquals(Optional.of(PlacementRole.FIELD), EsmUtils.getCreationRoute(UiPackage.Literals.DATA_FIELD).orElseThrow().role());
        assertTrue(EcoreUtil.equals(before, f.model), "model unchanged");
        assertTrue(
            EsmUtils.getCreatableTypes(group).stream().map(CreatableType::type).noneMatch(FEATURE_BOUND::contains)
        );
    }

    @Test
    void creatableTypesOfAGroup() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = EsmUtils.addGroup(f.root.getView());
        List<EClass> types = EsmUtils.getCreatableTypes(group).stream().map(CreatableType::type).toList();

        assertEquals(
            List.of(
                UiPackage.Literals.GROUP,
                UiPackage.Literals.TAB_BAR,
                UiPackage.Literals.STEPPER,
                UiPackage.Literals.TEXT_FIELD,
                UiPackage.Literals.DIVIDER,
                UiPackage.Literals.ICON,
                UiPackage.Literals.PLACEHOLDER,
                UiPackage.Literals.ACTION_GROUP,
                UiPackage.Literals.ACTION_BUTTON
            ),
            types
        );
        EObject created = EsmUtils.create(group, UiPackage.Literals.DIVIDER, null).orElseThrow();
        assertSame(group, created.eContainer());
    }

    @Test
    void createAppliesTheTypedCreatorsDefaults() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember attribute = (DataMember) EsmUtils
            .create(f.root, StructurePackage.Literals.DATA_MEMBER, StructurePackage.Literals.CLASS__ATTRIBUTES)
            .orElseThrow();
        assertEquals(MemberType.TRANSIENT, attribute.getMemberType());
        assertTrue(attribute.getDataType() != null, "default primitive applied");

        DataMember entityAttribute = (DataMember) EsmUtils.create(f.rootEntity, StructurePackage.Literals.DATA_MEMBER, null).orElseThrow();
        assertSame(entityAttribute, entityAttribute.getBinding(), "entity self-binding");

        EnumerationType colors = (EnumerationType) EsmUtils.create(f.p, TypePackage.Literals.ENUMERATION_TYPE, null).orElseThrow();
        EnumerationMember first = (EnumerationMember) EsmUtils.create(colors, TypePackage.Literals.ENUMERATION_MEMBER, null).orElseThrow();
        EnumerationMember second = (EnumerationMember) EsmUtils.create(colors, TypePackage.Literals.ENUMERATION_MEMBER, null).orElseThrow();
        assertFalse(first.getName().equals(second.getName()));
        assertEquals(first.getOrdinal() + 1, second.getOrdinal());
    }

    @Test
    void routesForNonCreatableTypes() {
        assertEquals(CreationRoute.Kind.CONNECTOR, EsmUtils.getCreationRoute(StructurePackage.Literals.MAPPING).orElseThrow().kind());
        assertEquals(Optional.of("mappedEntity"), EsmUtils.getCreationRoute(StructurePackage.Literals.MAPPING).orElseThrow().feature());
        assertEquals(CreationRoute.Kind.CONNECTOR, EsmUtils.getCreationRoute(StructurePackage.Literals.GENERALIZATION).orElseThrow().kind());
        assertEquals(CreationRoute.Kind.PAGE_FILL, EsmUtils.getCreationRoute(UiPackage.Literals.TRANSFER_OBJECT_VIEW).orElseThrow().kind());
        assertEquals(CreationRoute.Kind.INHERITANCE, EsmUtils.getCreationRoute(StructurePackage.Literals.INHERITED_DATA_FEATURE_REFERENCE).orElseThrow().kind());
        assertEquals(Optional.empty(), EsmUtils.getCreationRoute(UiPackage.Literals.GROUP), "directly creatable");
        assertEquals(Optional.empty(), EsmUtils.getCreationRoute(null));
    }

    @Test
    void invalidRequestsLeaveTheModelUnchanged() {
        AuthoringFixture f = new AuthoringFixture();
        EObject before = EcoreUtil.copy(f.model);

        assertEquals(Optional.empty(), EsmUtils.create(null, UiPackage.Literals.GROUP, null));
        assertEquals(Optional.empty(), EsmUtils.create(f.root, UiPackage.Literals.GROUP, null));
        assertEquals(Optional.empty(), EsmUtils.create(f.root, StructurePackage.Literals.DATA_MEMBER, StructurePackage.Literals.CLASS__RELATIONS));
        assertTrue(EcoreUtil.equals(before, f.model));
    }
}
