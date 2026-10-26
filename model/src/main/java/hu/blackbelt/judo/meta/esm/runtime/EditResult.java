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

import java.util.List;
import java.util.Optional;
import org.eclipse.emf.ecore.EObject;

/**
 * Outcome of an authoring write ({@code EsmUtils.setValue}, {@code addValue}, {@code removeValue}).
 * <p>
 * A write either applies (possibly with follow-on changes on other features or elements, all listed in
 * {@link #changes()}) or is rejected with a human-readable reason and leaves the model unchanged.
 *
 * @param applied   true when the model was changed
 * @param changes   every feature value that changed, in the order it changed; empty when not applied
 * @param rejection the reason the write was refused, empty when applied or when there was nothing to do
 */
public record EditResult(boolean applied, List<Change> changes, Optional<String> rejection) {

    /**
     * A single feature value change performed by a write.
     *
     * @param element  the element whose feature changed
     * @param feature  the structural feature name
     * @param oldValue value before the change (for many-valued features: the removed value, or null)
     * @param newValue value after the change (for many-valued features: the added value, or null)
     */
    public record Change(EObject element, String feature, Object oldValue, Object newValue) {
    }

    public EditResult {
        changes = changes == null ? List.of() : List.copyOf(changes);
        rejection = rejection == null ? Optional.empty() : rejection;
    }

    /** A successful write with the given changes. */
    public static EditResult applied(List<Change> changes) {
        return new EditResult(!changes.isEmpty(), changes, Optional.empty());
    }

    /** A refused write; the model is unchanged. */
    public static EditResult rejected(String reason) {
        return new EditResult(false, List.of(), Optional.of(reason));
    }

    /** A write that changed nothing because the value was already in place. */
    public static EditResult unchanged() {
        return new EditResult(false, List.of(), Optional.empty());
    }

    /** True when the write was refused. */
    public boolean isRejected() {
        return rejection.isPresent();
    }
}
