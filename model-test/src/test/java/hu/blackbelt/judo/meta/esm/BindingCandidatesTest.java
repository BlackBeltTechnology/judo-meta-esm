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

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Task 1.8: re-binding candidates of feature-bound widgets. */
class BindingCandidatesTest {

    private static DataColumn column(AuthoringFixture f, DataMember member) {
        return f.rowsField
            .getColumns()
            .stream()
            .filter(c -> c instanceof DataColumn dc && dc.getDataFeature() == member)
            .map(DataColumn.class::cast)
            .findFirst()
            .orElseThrow();
    }

    @Test
    void dataFieldOffersUnplacedNonQueryAttributesAndItsOwn() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(List.of(f.flag, f.title, f.count, f.due), EsmUtils.getDataFeatureCandidates(f.titleField));

        EsmUtils.addDataField(f.root.getView(), f.flag);
        f.count.setIsQuery(true);
        assertEquals(List.of(f.title, f.due), EsmUtils.getDataFeatureCandidates(f.titleField));
        assertEquals(Optional.of(List.of(f.title, f.due)), EsmUtils.getCandidates(f.titleField, "dataFeature"));
    }

    @Test
    void inheritedAttributesAreOfferedAsTheirInheritedReference() {
        AuthoringFixture f = new AuthoringFixture();
        TransferObjectType sub = EsmTestFixture.mappedTo(f.p, "Sub", f.rootEntity);
        EsmUtils.addSuperType(sub, f.root);
        EsmUtils.fixTransferUi(sub);
        DataField subField = EsmUtils.addDataField(sub.getView(), f.title);

        assertEquals(f.title.getInherited(), subField.getDataFeature());
        assertEquals(
            List.of(f.flag.getInherited(), f.title.getInherited(), f.count.getInherited(), f.due.getInherited()),
            EsmUtils.getDataFeatureCandidates(subField)
        );
    }

    @Test
    void columnsAndFiltersAreScopedToTheirTabular() {
        AuthoringFixture f = new AuthoringFixture();
        DataColumn nameColumn = column(f, f.rowName);

        assertEquals(List.of(f.rowName), EsmUtils.getDataFeatureCandidates(nameColumn));

        f.rowsField.getColumns().remove(column(f, f.rowDue));
        assertEquals(List.of(f.rowName, f.rowDue), EsmUtils.getDataFeatureCandidates(nameColumn));

        DataFilter nameFilter = (DataFilter) f.rowsField
            .getFilters()
            .stream()
            .filter(x -> ((DataFilter) x).getDataFeature() == f.rowName)
            .findFirst()
            .orElseThrow();
        assertEquals(List.of(f.rowName), EsmUtils.getDataFeatureCandidates(nameFilter));
    }

    @Test
    void referenceFieldOffersUnplacedRelationsAndItsOwn() {
        AuthoringFixture f = new AuthoringFixture();
        OneWayRelationMember other = EsmUtils.createOneWayRelation(f.root, f.row);
        other.setName("others");

        assertEquals(List.of(f.rows, other), EsmUtils.getRelationFeatureCandidates(f.rowsField));
        assertEquals(Optional.of(List.of(f.rows, other)), EsmUtils.getCandidates(f.rowsField, "relationFeature"));
    }

    @Test
    void relationColumnKeepsItsCurrentBindingEvenWhenNotAnAggregation() {
        AuthoringFixture f = new AuthoringFixture();
        OneWayRelationMember single = EsmUtils.createOneWayRelation(f.row, f.root);
        single.setName("single");
        single.setUpper(1);
        RelationColumn column = UiFactory.eINSTANCE.createRelationColumn();
        column.setRelationFeature(single);
        f.rowsField.getColumns().add(column);

        assertEquals(List.of(single), EsmUtils.getRelationFeatureCandidates(column));
        assertEquals(
            Optional.of(List.of(f.flag, f.title, f.count, f.due)),
            EsmUtils.getCandidates(column, "dataFeatureOfRelationFeature")
        );
    }

    @Test
    void incompleteWidgetsHaveNoCandidates() {
        AuthoringFixture f = new AuthoringFixture();
        DataField detached = UiFactory.eINSTANCE.createDataField();
        Column orphanColumn = UiFactory.eINSTANCE.createDataColumn();
        f.rowsField.setRelationFeature(null);

        assertTrue(EsmUtils.getDataFeatureCandidates(detached).isEmpty());
        assertTrue(EsmUtils.getDataFeatureCandidates((DataColumn) orphanColumn).isEmpty());
        assertTrue(EsmUtils.getDataFeatureCandidates(column(f, f.rowName)).isEmpty());
        assertEquals(Optional.of(List.of()), EsmUtils.getCandidates(detached, "dataFeature"));
    }
}
