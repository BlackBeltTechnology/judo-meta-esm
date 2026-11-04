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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Task 1.6: candidate dispatcher defaults, free-form and unknown features. */
class CandidateDispatcherTest {

    @Test
    void freeFormFieldsAreEmpty() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.title, NamespacePackage.Literals.NAMED_ELEMENT__NAME));
        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.title, "getterExpression"));
        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.titleField, "label"));
    }

    @Test
    void unknownFeatureIsEmptyAndDoesNotThrow() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.title, UiPackage.Literals.COMPONENT__HIDDEN_BY));
        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.title, "noSuchFeature"));
        assertEquals(Optional.empty(), EsmUtils.getCandidates(null, "name"));
        assertEquals(Optional.empty(), EsmUtils.getCandidates(f.title, (String) null));
    }

    @Test
    void enumAttributesDefaultToLiteralsInDeclarationOrder() {
        Group group = UiFactory.eINSTANCE.createGroup();

        assertEquals(
            Optional.of(List.of(Stretch.NONE, Stretch.HORIZONTAL, Stretch.VERTICAL, Stretch.BOTH)),
            EsmUtils.getCandidates(group, UiPackage.Literals.COMPONENT__STRETCH)
        );
    }

    @Test
    void booleanAttributesDefaultToTrueFalse() {
        Group group = UiFactory.eINSTANCE.createGroup();
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(Optional.of(List.of(true, false)), EsmUtils.getCandidates(group, "collapsible"));
        assertEquals(
            Optional.of(List.of(true, false)),
            EsmUtils.getCandidates(f.title, StructurePackage.Literals.DATA_MEMBER__IDENTIFIER)
        );
    }

    @Test
    void featureValueIsIdentityByDefault() {
        AuthoringFixture f = new AuthoringFixture();

        assertSame(f.flag, EsmUtils.getFeatureValue(f.titleField, "hiddenBy", f.flag));
        assertSame(f.flag, EsmUtils.getFeatureValue(f.titleField, UiPackage.Literals.COMPONENT__HIDDEN_BY, f.flag));
    }

    @Test
    void candidateListsAreStableAcrossCalls() {
        Group group = UiFactory.eINSTANCE.createGroup();
        assertTrue(EsmUtils.getCandidates(group, "layout").isPresent());
        assertEquals(EsmUtils.getCandidates(group, "layout"), EsmUtils.getCandidates(group, "layout"));
    }
}
