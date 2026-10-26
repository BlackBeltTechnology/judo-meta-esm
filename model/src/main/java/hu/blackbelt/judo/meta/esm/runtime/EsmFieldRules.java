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

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;

/**
 * Declarative per-(EClass, feature) rule table: candidates, applicability, editability, clearability,
 * labels and value conversion. Lookup walks the element class and its supertypes breadth-first; the most
 * specific registration wins.
 * <p>
 * Feature names are either structural feature names of the class or virtual feature names (see
 * {@link VirtualFeature}). Rules are registered once, at class initialisation, by the area registrars
 * ({@link EsmCandidates#register()}); the table is immutable afterwards.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmFieldRules {

    /** Rule for one (EClass, feature). Every part is optional; absent parts fall back to defaults. */
    static final class FieldRule {

        final EClass eClass;
        final String feature;
        Function<EObject, List<?>> candidates;
        Predicate<EObject> applicable;
        String applicableText = "";
        Predicate<EObject> editable;
        Boolean unsettable;
        BiFunction<EObject, Object, String> label;
        BiFunction<EObject, Object, Object> featureValue;

        FieldRule(EClass eClass, String feature) {
            this.eClass = eClass;
            this.feature = feature;
        }

        /** Candidates for the element, as registered; null when the rule declares none. */
        Function<EObject, List<?>> candidates() {
            return candidates;
        }
    }

    /** Fluent registration of one rule. */
    static final class Registration {

        private final FieldRule rule;

        private Registration(FieldRule rule) {
            this.rule = rule;
        }

        @SuppressWarnings("unchecked")
        <T extends EObject> Registration candidates(java.lang.Class<T> type, Function<T, List<?>> candidates) {
            rule.candidates = self -> type.isInstance(self) ? candidates.apply((T) self) : List.of();
            return this;
        }

        @SuppressWarnings("unchecked")
        <T extends EObject> Registration applicable(java.lang.Class<T> type, Predicate<T> applicable, String text) {
            rule.applicable = self -> type.isInstance(self) && applicable.test((T) self);
            rule.applicableText = text == null ? "" : text;
            return this;
        }

        @SuppressWarnings("unchecked")
        <T extends EObject> Registration editable(java.lang.Class<T> type, Predicate<T> editable) {
            rule.editable = self -> type.isInstance(self) && editable.test((T) self);
            return this;
        }

        Registration unsettable() {
            rule.unsettable = Boolean.TRUE;
            return this;
        }

        Registration label(BiFunction<EObject, Object, String> label) {
            rule.label = label;
            return this;
        }

        Registration featureValue(BiFunction<EObject, Object, Object> featureValue) {
            rule.featureValue = featureValue;
            return this;
        }
    }

    private static final Map<EClass, Map<String, FieldRule>> RULES = new LinkedHashMap<>();
    private static volatile boolean initialized;

    private EsmFieldRules() {
    }

    /**
     * Registers (or extends) the rule for {@code feature} on {@code eClass}. Only called from the registrars
     * during initialisation.
     */
    static Registration register(EClass eClass, String feature) {
        FieldRule rule = RULES
            .computeIfAbsent(eClass, k -> new LinkedHashMap<>())
            .computeIfAbsent(feature, k -> new FieldRule(eClass, feature));
        return new Registration(rule);
    }

    private static void ensureInitialized() {
        if (!initialized) {
            synchronized (EsmFieldRules.class) {
                if (!initialized) {
                    EsmCandidates.register();
                    EsmFieldEditor.register();
                    EsmFieldMetadata.register();
                    initialized = true;
                }
            }
        }
    }

    /**
     * The rule for {@code feature} on {@code eClass}, merged over the class and its supertypes: each part
     * (candidates, applicability, editability, clearability, label, value conversion) comes from the most
     * specific class that defines it. Empty when no class in the hierarchy has a rule for the feature.
     */
    static Optional<FieldRule> lookup(EClass eClass, String feature) {
        if (eClass == null || feature == null) {
            return Optional.empty();
        }
        ensureInitialized();
        FieldRule merged = null;
        for (EClass candidate : hierarchy(eClass)) {
            Map<String, FieldRule> rules = RULES.get(candidate);
            FieldRule rule = rules == null ? null : rules.get(feature);
            if (rule == null) {
                continue;
            }
            if (merged == null) {
                merged = new FieldRule(rule.eClass, feature);
            }
            if (merged.candidates == null) {
                merged.candidates = rule.candidates;
            }
            if (merged.applicable == null && rule.applicable != null) {
                merged.applicable = rule.applicable;
                merged.applicableText = rule.applicableText;
            }
            if (merged.editable == null) {
                merged.editable = rule.editable;
            }
            if (merged.unsettable == null) {
                merged.unsettable = rule.unsettable;
            }
            if (merged.label == null) {
                merged.label = rule.label;
            }
            if (merged.featureValue == null) {
                merged.featureValue = rule.featureValue;
            }
        }
        return Optional.ofNullable(merged);
    }

    /** Every (class, feature) that has a rule, in registration order. */
    static Map<EClass, Set<String>> registeredFeatures() {
        ensureInitialized();
        Map<EClass, Set<String>> result = new LinkedHashMap<>();
        RULES.forEach((k, v) -> result.put(k, Collections.unmodifiableSet(v.keySet())));
        return Collections.unmodifiableMap(result);
    }

    /** The class followed by its supertypes, breadth-first, without duplicates. */
    static List<EClass> hierarchy(EClass eClass) {
        List<EClass> result = new java.util.ArrayList<>();
        Set<EClass> seen = new HashSet<>();
        Deque<EClass> queue = new ArrayDeque<>();
        queue.add(eClass);
        while (!queue.isEmpty()) {
            EClass current = queue.poll();
            if (seen.add(current)) {
                result.add(current);
                queue.addAll(current.getESuperTypes());
            }
        }
        return result;
    }
}
