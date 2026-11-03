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

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.*;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.*;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The total, binding-aware relation column members used by the authoring API (EsmUtils original unchanged). */
class EsmAuthoringQueriesTest {

    @Test
    public void relationColumnMembersExcludeOtherColumnsBindings() {
        TransferObjectType target = newTransferObjectTypeBuilder()
            .withName("Target")
            .build();

        // AGGREGATION collection (upper=-1) — should be included
        OneWayRelationMember aggCollection = newOneWayRelationMemberBuilder()
            .withName("aggCollection")
            .withTarget(target)
            .withRelationKind(RelationKind.AGGREGATION)
            .withUpper(-1)
            .build();
        aggCollection.setBinding(aggCollection);

        // COMPOSITION collection (upper=-1) — should be included
        OneWayRelationMember compCollection = newOneWayRelationMemberBuilder()
            .withName("compCollection")
            .withTarget(target)
            .withRelationKind(RelationKind.COMPOSITION)
            .withUpper(-1)
            .build();
        compCollection.setBinding(compCollection);

        // ASSOCIATION collection (upper=-1) — should be excluded
        OneWayRelationMember assocCollection = newOneWayRelationMemberBuilder()
            .withName("assocCollection")
            .withTarget(target)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withUpper(-1)
            .build();
        assocCollection.setBinding(assocCollection);

        // AGGREGATION single-valued (upper=1) — should be excluded
        OneWayRelationMember aggSingle = newOneWayRelationMemberBuilder()
            .withName("aggSingle")
            .withTarget(target)
            .withRelationKind(RelationKind.AGGREGATION)
            .withUpper(1)
            .build();
        aggSingle.setBinding(aggSingle);

        TransferObjectType owner = newTransferObjectTypeBuilder()
            .withName("Owner")
            .withRelations(aggCollection, compCollection, assocCollection, aggSingle)
            .build();

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        owner.setTable(table);

        RelationColumn relationColumn = UiFactory.eINSTANCE.createRelationColumn();
        table.getColumns().add(relationColumn);

        List<RelationFeature> result = EsmAuthoringQueries.getAvailableRelationColumnMembers(relationColumn);

        assertEquals(2, result.size());
        assertTrue(result.contains(aggCollection));
        assertTrue(result.contains(compCollection));
        assertFalse(result.contains(assocCollection));
        assertFalse(result.contains(aggSingle));

        // a relation shown by another relation column is no longer offered; the column's own binding stays
        RelationColumn other = UiFactory.eINSTANCE.createRelationColumn();
        other.setRelationFeature(aggCollection);
        table.getColumns().add(other);
        assertEquals(List.of(compCollection), EsmAuthoringQueries.getAvailableRelationColumnMembers(relationColumn));

        relationColumn.setRelationFeature(compCollection);
        assertEquals(List.of(compCollection), EsmAuthoringQueries.getAvailableRelationColumnMembers(relationColumn));
        assertEquals(List.of(aggCollection), EsmAuthoringQueries.getAvailableRelationColumnMembers(other));
    }

    @Test
    public void relationColumnMembersAreTotal() {
        assertTrue(EsmAuthoringQueries.getAvailableRelationColumnMembers(null).isEmpty());
        assertTrue(EsmAuthoringQueries.getAvailableRelationColumnMembers(UiFactory.eINSTANCE.createRelationColumn()).isEmpty());
        RelationColumn inUnboundTable = UiFactory.eINSTANCE.createRelationColumn();
        UiFactory.eINSTANCE.createTabularReferenceField().getColumns().add(inUnboundTable);
        assertTrue(EsmAuthoringQueries.getAvailableRelationColumnMembers(inUnboundTable).isEmpty());
    }
}
