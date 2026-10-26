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
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.junit.jupiter.api.Test;

/** Task 1.13: query functions are read-only and total on a realistic model. */
class AuthoringInvarianceTest {

    static String serialize(EsmModel model) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        model.getResource().save(out, Collections.emptyMap());
        return out.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    /** Every feature name with a rule for the element's class or a supertype, plus its structural features. */
    static Set<String> fieldNames(EObject element) {
        Set<String> names = new LinkedHashSet<>();
        element.eClass().getEAllStructuralFeatures().forEach(f -> names.add(f.getName()));
        for (EClass type : EsmFieldRules.hierarchy(element.eClass())) {
            names.addAll(EsmFieldRules.registeredFeatures().getOrDefault(type, Set.of()));
        }
        return names;
    }

    /** Calls every authoring query function on {@code element}; returns how many calls were made. */
    static int callAllQueries(EObject element) {
        int calls = 0;
        for (String name : fieldNames(element)) {
            EsmUtils.getCandidates(element, name);
            EsmUtils.getCandidateLabels(element, name);
            // task 2.8: metadata functions are read-only and total as well
            EsmUtils.getValue(element, name);
            EsmUtils.isFeatureApplicable(element, name);
            EsmUtils.isFeatureEditable(element, name);
            EsmUtils.isUnsettable(element, name);
            EsmUtils.getApplicabilityCondition(element.eClass(), name);
            calls += 7;
        }
        EsmUtils.getVirtualFeatures(element.eClass()).forEach(v -> {
            EsmUtils.getValue(element, v.name());
            EsmUtils.isFeatureEditable(element, v.name());
        });
        EsmUtils.getMissingRequiredFeatures(element);
        EsmUtils.getConnectorFeatures(element.eClass());
        EsmUtils.hasDerivedName(element.eClass());
        EsmUtils.isNameFallback(element.eClass());
        calls += 4;
        for (EStructuralFeature feature : element.eClass().getEAllStructuralFeatures()) {
            EsmUtils.getCandidates(element, feature);
            calls++;
        }
        EsmUtils.getCreatableTypes(element);
        EsmUtils.getCreationRoute(element.eClass());
        calls += 2;
        if (element instanceof VisualElement visualElement) {
            EsmAuthoringQueries.getBooleanDataMembers(visualElement);
            EsmAuthoringQueries.getOwnerTransferObject(visualElement);
            calls += 2;
        }
        if (element instanceof OperationForm form) {
            EsmUtils.getOperationCandidates(form);
            EsmAuthoringQueries.getAvailableConditionAttributes(form);
            calls += 2;
        }
        if (element instanceof DataField field) {
            EsmUtils.getDataFeatureCandidates(field);
            calls++;
        }
        if (element instanceof DataColumn column) {
            EsmUtils.getDataFeatureCandidates(column);
            calls++;
        }
        if (element instanceof DataFilter filter) {
            EsmUtils.getDataFeatureCandidates(filter);
            calls++;
        }
        if (element instanceof ReferenceField field) {
            EsmUtils.getRelationFeatureCandidates(field);
            calls++;
        }
        if (element instanceof RelationColumn column) {
            EsmUtils.getRelationFeatureCandidates(column);
            calls++;
        }
        if (element instanceof hu.blackbelt.judo.meta.esm.structure.Class type) {
            EsmUtils.getSuperTypeCandidates(type);
            calls++;
        }
        return calls;
    }

    @Test
    void queryFunctionsLeaveTheNorthwindModelUnchanged() throws Exception {
        EsmModel northwind = NorthwindEsmModel.fullDemo();
        String before = serialize(northwind);

        List<EObject> elements = new ArrayList<>();
        northwind.getResource().getAllContents().forEachRemaining(elements::add);
        int calls = 0;
        for (EObject element : elements) {
            calls += callAllQueries(element);
        }

        assertEquals(before, serialize(northwind));
        assertTrue(elements.size() > 500, "northwind has " + elements.size() + " elements");
        assertTrue(calls > 5000, calls + " calls");
    }
}
