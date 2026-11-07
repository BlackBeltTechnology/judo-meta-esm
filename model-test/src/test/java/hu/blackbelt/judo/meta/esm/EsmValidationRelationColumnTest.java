package hu.blackbelt.judo.meta.esm;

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
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * EVL/Java parity for RelationColumn rules inside a TabularReferenceField (E1.e2s -> E2.relatedE3 -> E3.label).
 * RelationFeatureInTableReferenceIsValid resolves the root type via {@code getRoot().eContainer()}: the field's own
 * container is the view, which the first Java port cast to TransferObjectType (ClassCastException) once
 * RelationColumnValidations got registered in EsmValidator. See change: split-etl-artifacts.
 */
public class EsmValidationRelationColumnTest extends AbstractEsmValidationTest {

    private StringType string;
    private DataMember label;
    private EntityType e3;
    private OneWayRelationMember e3Relation;
    private EntityType e2;

    private void init(ValidatorType type) {
        this.validatorType = type;
        initModel();
        string = newStringTypeBuilder().withName("string").withMaxLength(256).build();

        label = newDataMemberBuilder().withName("label").withMemberType(MemberType.STORED).withDataType(string).build();
        label.setBinding(label);
        e3 = newEntityTypeBuilder().withName("E3").withAttributes(label)
                .withCreateable(false).withUpdateable(false).withDeleteable(false).build();
        e3.setMappedEntity(e3);

        e3Relation = aggregation("relatedE3", e3);
        // E2 is the exposed table target: needs an attribute (ExposedTableTargetHasAttributes) and a table with
        // columns (ExposedTargetDefinedTableHasColumns)
        DataMember email = newDataMemberBuilder().withName("email").withMemberType(MemberType.STORED).withDataType(string).build();
        email.setBinding(email);
        e2 = newEntityTypeBuilder().withName("E2").withAttributes(email).withRelations(e3Relation)
                .withTable(newTransferObjectTableBuilder().withName("e2Table").withLabel("e2Table")
                        .withColumns(newDataColumnBuilder().withName("email").withLabel("Email").withDataFeature(email).build()))
                .withCreateable(false).withUpdateable(false).withDeleteable(false).build();
        e2.setMappedEntity(e2);
    }

    private static OneWayRelationMember aggregation(String name, EntityType target) {
        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName(name).withTarget(target)
                .withLower(0).withUpper(-1).withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.AGGREGATION).build();
        relation.setBinding(relation);
        return relation;
    }

    /** E1 with a TabularReferenceField over E1.e2s whose relation column shows {@code columnRelation}. */
    private void buildModel(OneWayRelationMember e2s, OneWayRelationMember extraE1Relation,
                            OneWayRelationMember columnRelation) {
        EntityType e1 = newEntityTypeBuilder().withName("E1")
                .withCreateable(false).withUpdateable(false).withDeleteable(false).build();
        e1.setMappedEntity(e1);
        useEntityType(e1).withRelations(extraE1Relation == null ? ImmutableList.of(e2s) : ImmutableList.of(e2s, extraE1Relation))
                .withView(newTransferObjectViewBuilder().withName("viewForE1").withComponents(
                        newTabularReferenceFieldBuilder().withName("table").withLabel("Table").withRelationFeature(e2s)
                                .withColumns(newRelationColumnBuilder().withName("related").withLabel("Related")
                                        .withRelationFeature(columnRelation)
                                        .withDataFeatureOfRelationFeature(label)
                                        .build())
                                .build())
                        .build())
                .build();
        ActorType actor = newActorTypeBuilder().withName("Actor").withRealm("sandbox").build();
        useActorType(actor).withAccesses(newAccessBuilder().withName("e1").withTarget(e1).withLower(0).withUpper(-1).build()).build();
        esmModel.addContent(newModelBuilder().withName("Model").withElements(actor, e1, e2, e3, string).build());
    }

    @ParameterizedTest(name = "relationOfReferencedTypeIsValidInTabularReferenceField [{0}]")
    @EnumSource(ValidatorType.class)
    void relationOfReferencedTypeIsValidInTabularReferenceField(ValidatorType type) throws Exception {
        init(type);
        buildModel(aggregation("e2s", e2), null, e3Relation);

        runValidation(ImmutableList.of(), null);
    }

    @ParameterizedTest(name = "relationOfRootTypeIsInvalidInTabularReferenceField [{0}]")
    @EnumSource(ValidatorType.class)
    void relationOfRootTypeIsInvalidInTabularReferenceField(ValidatorType type) throws Exception {
        init(type);
        // E1.e3s is a relation of the root type, not of the referenced type E2
        OneWayRelationMember e3s = aggregation("e3s", e3);
        buildModel(aggregation("e2s", e2), e3s, e3s);

        runValidation(ImmutableList.of("RelationFeatureInTableReferenceIsValid"), null);
    }
}
