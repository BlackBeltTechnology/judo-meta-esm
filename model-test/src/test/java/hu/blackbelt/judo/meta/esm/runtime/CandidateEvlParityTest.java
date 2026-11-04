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

import hu.blackbelt.epsilon.runtime.execution.impl.LogLevel;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.junit.jupiter.api.Test;

/**
 * Task 1.13 (C7): assigning candidates returned by the candidate API does not introduce EVL errors.
 * <p>
 * Each round loads a fresh northwind model, assigns the round's candidate (index {@code round mod size}) to every
 * covered single-valued, non-containment reference on up to two elements per rule, validates once and compares
 * with the baseline. Enum, boolean and string fields whose Designer edit has follow-on changes are verified with
 * the setter (task group 2), not here.
 */
class CandidateEvlParityTest {

    static final int ROUNDS = 3;
    static final int ELEMENTS_PER_RULE = 2;

    /**
     * Connector fields: setting them has follow-on work and requirements on other fields (principal: claims are
     * cleared, realm becomes required). They are verified through their setter, not by a raw eSet.
     */
    static final Set<String> CONNECTORS = Set.of("ActorType.principal", "TransferObjectType.mappedEntity");

    static List<String> evlErrors(EsmModel model) {
        StringBuilderLogger log = new StringBuilderLogger(LogLevel.ERROR);
        try {
            EsmEpsilonValidator.validateEsm(
                log,
                model,
                EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                Collections.emptyList(),
                null
            );
            return List.of();
        } catch (EsmModel.EsmValidationException e) {
            Matcher m = Pattern.compile("unexpected errors: \\[(.*)\\]").matcher(log.getBuffer());
            if (!m.find()) {
                throw new IllegalStateException(log.getBuffer());
            }
            return m.group(1).isEmpty() ? List.of() : Arrays.asList(m.group(1).split(", (?=[A-Za-z]+\\|)"));
        } catch (Exception e) {
            throw new IllegalStateException("EVL could not run: " + log.getBuffer(), e);
        }
    }

    /** Assigns candidates on a fresh model; returns a description of every change made. */
    static List<String> assignCandidates(EsmModel model, int round) {
        List<String> changes = new ArrayList<>();
        Map<String, Integer> usedPerRule = new HashMap<>();
        List<EObject> elements = new ArrayList<>();
        model.getResource().getAllContents().forEachRemaining(elements::add);
        for (EObject element : elements) {
            for (String name : AuthoringInvarianceTest.fieldNames(element)) {
                EStructuralFeature feature = element.eClass().getEStructuralFeature(name);
                if (!(feature instanceof EReference reference) || reference.isContainment() || reference.isMany() || !reference.isChangeable()) {
                    continue;
                }
                Optional<EsmFieldRules.FieldRule> rule = EsmFieldRules.lookup(element.eClass(), name);
                if (rule.isEmpty() || rule.get().candidates() == null) {
                    continue;
                }
                String key = rule.get().eClass.getName() + "." + name;
                if (CONNECTORS.contains(key) || usedPerRule.getOrDefault(key, 0) >= ELEMENTS_PER_RULE) {
                    continue;
                }
                List<?> candidates = EsmUtils.getCandidates(element, name).orElse(List.of());
                if (candidates.isEmpty()) {
                    continue;
                }
                Object candidate = candidates.get(round % candidates.size());
                Object value = EsmUtils.getFeatureValue(element, name, candidate);
                element.eSet(feature, value);
                usedPerRule.merge(key, 1, Integer::sum);
                changes.add(key + " on " + describe(element) + " := " + EsmUtils.getCandidateLabel(element, name, candidate));
            }
        }
        return changes;
    }

    static String describe(EObject element) {
        try {
            if (element instanceof hu.blackbelt.judo.meta.esm.namespace.NamedElement named) {
                return named.getFQName();
            }
        } catch (RuntimeException e) {
            // fall through
        }
        return element.eClass().getName();
    }

    @Test
    void candidatesDoNotIntroduceEvlErrors() throws Exception {
        Set<String> baseline = new LinkedHashSet<>(evlErrors(NorthwindEsmModel.fullDemo()));
        List<String> failures = new ArrayList<>();
        int assignments = 0;
        for (int round = 0; round < ROUNDS; round++) {
            EsmModel model = NorthwindEsmModel.fullDemo();
            List<String> changes = assignCandidates(model, round);
            assignments += changes.size();
            List<String> introduced = evlErrors(model).stream().filter(e -> !baseline.contains(e)).toList();
            if (!introduced.isEmpty()) {
                failures.add("round " + round + ": " + introduced + "\n  after " + String.join("\n        ", changes));
            }
        }
        assertEquals(List.of(), failures);
        assertTrue(assignments > 20, assignments + " assignments");
    }
}
