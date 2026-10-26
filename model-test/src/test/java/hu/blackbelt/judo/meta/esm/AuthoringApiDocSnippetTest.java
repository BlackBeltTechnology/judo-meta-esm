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
