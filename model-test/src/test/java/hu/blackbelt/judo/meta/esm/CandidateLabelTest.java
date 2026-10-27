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

import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Task 1.11: candidate labels are unique within a list and invertible. */
class CandidateLabelTest {

    @Test
    void simpleNamesEnumsAndBooleans() {
        AuthoringFixture f = new AuthoringFixture();
        Group group = UiFactory.eINSTANCE.createGroup();

        assertEquals(List.of("flag", "rowFlag"), EsmUtils.getCandidateLabels(f.rowActionForm, "hiddenBy"));
        assertEquals("NONE", EsmUtils.getCandidateLabel(group, "stretch", Stretch.NONE));
        assertEquals(List.of("true", "false"), EsmUtils.getCandidateLabels(group, "collapsible"));
        assertEquals(Optional.of(f.rowFlag), EsmUtils.findCandidateByLabel(f.rowActionForm, "hiddenBy", "rowFlag"));
        assertEquals(Optional.of(Stretch.BOTH), EsmUtils.findCandidateByLabel(group, "stretch", "BOTH"));
        assertEquals(Optional.of(f.rootStatic), EsmUtils.findCandidateByLabel(f.tableActionForm, "operation", "rootStatic"));
    }

    @Test
    void collidingNamesAreQualified() {
        AuthoringFixture f = new AuthoringFixture();
        // a second transfer object type named "Row" in another package
        Package other = EsmTestFixture.pkg(f.model, "q");
        TransferObjectType otherRow = AuthoringFixture.transferObject(other, "Row");

        List<?> candidates = EsmUtils.getCandidates(f.rowOp, "inputType").orElseThrow();
        List<String> labels = EsmUtils.getCandidateLabels(f.rowOp, "inputType");
        assertEquals(List.of(f.root, f.row, otherRow), candidates);
        assertEquals(List.of("A::p::Root", "A::p::Row", "A::q::Row"), labels);
        assertEquals(Optional.of(otherRow), EsmUtils.findCandidateByLabel(f.rowOp, "inputType", "A::q::Row"));
        assertEquals(Optional.empty(), EsmUtils.findCandidateByLabel(f.rowOp, "inputType", "Row"), "ambiguous");
    }

    @Test
    void collidingMemberNamesAreQualified() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember shadow = AuthoringFixture.transientAttribute(f.row, "flag", f.booleanType);

        assertEquals(List.of("A::p::Root.flag", "rowFlag", "A::p::Row.flag"), EsmUtils.getCandidateLabels(f.rowActionForm, "hiddenBy"));
        assertEquals(Optional.of(shadow), EsmUtils.findCandidateByLabel(f.rowActionForm, "hiddenBy", "A::p::Row.flag"));
        assertEquals(Optional.of(f.rowFlag), EsmUtils.findCandidateByLabel(f.rowActionForm, "hiddenBy", "rowFlag"));
    }

    @Test
    void unknownFieldsAndLabels() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(List.of(), EsmUtils.getCandidateLabels(f.title, "name"));
        assertEquals(Optional.empty(), EsmUtils.findCandidateByLabel(f.title, "name", "x"));
        assertEquals(Optional.empty(), EsmUtils.findCandidateByLabel(f.rowActionForm, "hiddenBy", null));
        assertEquals("title", EsmUtils.getCandidateLabel(f.title, "binding", f.title));
    }
}
