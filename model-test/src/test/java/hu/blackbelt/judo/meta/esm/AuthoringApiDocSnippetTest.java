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

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.CreatableType;
import hu.blackbelt.judo.meta.esm.runtime.CreationRoute;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import java.util.List;
import java.util.Optional;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Test;

/** Task 1.15: the snippets of docs/authoring-api.md compile and run as written. */
class AuthoringApiDocSnippetTest {

    @Test
    void candidateSnippets() {
        AuthoringFixture f = new AuthoringFixture();
        VisualElement widget = f.rowActionForm;
        EntityType entity = f.rootEntity;
        OperationForm form = f.tableActionForm;
        Operation operation = f.rootStatic;

        // --- docs/authoring-api.md: Candidates ---
        Optional<List<?>> hiddenBy = EsmUtils.getCandidates(widget, UiPackage.Literals.COMPONENT__HIDDEN_BY);
        Optional<List<?>> superTypes = EsmUtils.getCandidates(entity, "superTypes");
        List<String> labels = EsmUtils.getCandidateLabels(widget, "hiddenBy");
        Optional<Object> picked = EsmUtils.findCandidateByLabel(widget, "hiddenBy", "rowFlag");
        Object value = EsmUtils.getFeatureValue(form, "operation", operation);
        // ---

        assertEquals(Optional.of(List.of(f.flag, f.rowFlag)), hiddenBy);
        assertEquals(Optional.of(List.of(f.rowEntity)), superTypes);
        assertEquals(List.of("flag", "rowFlag"), labels);
        assertEquals(Optional.of(f.rowFlag), picked);
        assertEquals("rootStatic", value);
    }

    @Test
    void editingAndMetadataSnippets() {
        AuthoringFixture f = new AuthoringFixture();
        hu.blackbelt.judo.meta.esm.structure.DataMember attribute = (hu.blackbelt.judo.meta.esm.structure.DataMember) f.rootEntity.getAttributes().get(1);
        hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember relation = f.rows;
        EntityType entity = f.rootEntity;
        EntityType base = EsmTestFixture.entity(f.p, "Base");
        OperationForm form = f.tableActionForm;
        hu.blackbelt.judo.meta.esm.operation.Parameter parameter = EsmUtils.setInput(f.rootStatic, f.row);
        parameter.setTarget(null);

        // --- docs/authoring-api.md: Editing ---
        hu.blackbelt.judo.meta.esm.runtime.EditResult r = EsmUtils.setValue(attribute, "memberType", hu.blackbelt.judo.meta.esm.structure.MemberType.DERIVED);
        EsmUtils.setValue(relation, "cardinality", "0..*");
        EsmUtils.addValue(entity, "superTypes", base);
        // ---
        // --- docs/authoring-api.md: Field metadata ---
        boolean shown = EsmUtils.isFeatureApplicable(attribute, "getterExpression");
        boolean enabled = EsmUtils.isFeatureEditable(form, "confirmationMessage");
        String when = EsmUtils.getApplicabilityCondition(hu.blackbelt.judo.meta.esm.structure.StructurePackage.Literals.DATA_MEMBER, "getterExpression");
        List<String> missing = EsmUtils.getMissingRequiredFeatures(parameter);
        // ---

        assertTrue(r.applied());
        assertFalse(attribute.isRequired());
        assertEquals(List.of(base), EsmUtils.getValue(entity, "superTypes").orElseThrow());
        assertTrue(shown);
        assertEquals(form.getConfirmationType() != hu.blackbelt.judo.meta.esm.ui.ConfirmationType.NONE, enabled);
        assertEquals("memberType=DERIVED", when);
        assertTrue(missing.contains("target"));
    }

    @Test
    void creationSnippets() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = EsmUtils.addGroup(f.root.getView());

        // --- docs/authoring-api.md: Creation ---
        List<CreatableType> types = EsmUtils.getCreatableTypes(group);
        Optional<EObject> divider = EsmUtils.create(group, UiPackage.Literals.DIVIDER, null);
        Optional<CreationRoute> route = EsmUtils.getCreationRoute(UiPackage.Literals.DATA_FIELD);
        // ---

        assertEquals(9, types.size());
        assertTrue(divider.isPresent());
        assertEquals(CreationRoute.Kind.PLACEMENT, route.orElseThrow().kind());
    }
}
