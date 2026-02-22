package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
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

@Slf4j
public class EsmUtilsTest {

    private static final Logger logger = LoggerFactory.getLogger(
        EsmUtilsTest.class
    );
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;
    private EsmUtils esmUtils;

    private void runEpsilon(
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) throws Exception {
        try {
            logger.debug(
                "ESM diagnostics: {}",
                esmModel.getDiagnosticsAsString()
            );
            Assertions.assertTrue(esmModel.isValid());
            try (BufferedSlf4jLogger log = new BufferedSlf4jLogger(logger)) {
                EsmEpsilonValidator.validateEsm(
                    log,
                    esmModel,
                    EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    expectedErrors,
                    expectedWarnings
                );
            }
        } catch (EvlScriptExecutionException ex) {
            logger.error("EVL failed", ex);
            logger.error(
                "\u001B[31m - unexpected errors: {}\u001B[0m",
                ex.getUnexpectedErrors()
            );
            logger.error(
                "\u001B[33m - unexpected warnings: {}\u001B[0m",
                ex.getUnexpectedWarnings()
            );
        }
    }

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI(createdSourceModelName))
            .build();
        esmUtils = new EsmUtils();
    }

    @Test
    void testGetInheritedOperationImplementationsByName() throws Exception {
        final String operationName = "operation";
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        Operation operation0 = newOperationBuilder()
            .withName(operationName)
            .withOperationType(OperationType.ABSTRACT)
            .withBinding("")
            .withBody("")
            .withCustomImplementation(false)
            .build();
        EntityType base = newEntityTypeBuilder()
            .withName("baseMapping")
            .withOperations(operation0)
            .withAbstract_(true)
            .build();
        base.setMapping(newMappingBuilder().withTarget(base).build());
        decorateWithIdAttribute(base, numeric);

        Operation operation1 = newOperationBuilder()
            .withName(operationName)
            .withBody("//todo")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withCustomImplementation(false)
            .build();
        EntityType parent1 = newEntityTypeBuilder()
            .withName("parentMapping1")
            .withOperations(operation1)
            .build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());

        Operation operation2 = newOperationBuilder()
            .withName(operationName)
            .withBody("//todo")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withCustomImplementation(false)
            .build();
        EntityType parent2 = newEntityTypeBuilder()
            .withName("parentMapping2")
            .withOperations(operation2)
            .build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());

        parent1
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(base).build());
        parent2
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(base).build());

        Operation operation3 = newOperationBuilder()
            .withName(operationName)
            .withBody("//todo")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withCustomImplementation(false)
            .build();

        EntityType child = newEntityTypeBuilder()
            .withName("mapping")
            .withOperations(operation3)
            .build();
        child.setMapping(newMappingBuilder().withTarget(child).build());

        child
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(parent1).build());
        child
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(parent2).build());

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(base, child, parent1, parent2, numeric)
            )
            .build();

        esmModel.addContent(m);

        runEpsilon(Collections.emptyList(), null);
        EList<Operation> inheritedNonAbstractOperationsByName =
            EsmUtils.getInheritedNonAbstractOperationsByName(
                child,
                operationName
            );
        assertEquals(2, inheritedNonAbstractOperationsByName.size());
    }

    @Test
    void testGetUnboundRequiredFeaturesOfMappingTarget() throws Exception {
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        EntityType order = newEntityTypeBuilder().withName("order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());
        decorateWithIdAttribute(order, numeric);

        EntityType orderDetailBase = newEntityTypeBuilder()
            .withName("orderDetailBase")
            .build();
        orderDetailBase.setMapping(
            newMappingBuilder().withTarget(orderDetailBase).build()
        );
        decorateWithIdAttribute(orderDetailBase, numeric);

        EntityType orderDetail = newEntityTypeBuilder()
            .withName("orderDetail")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(orderDetailBase)
            )
            .build();
        orderDetail.setMapping(
            newMappingBuilder().withTarget(orderDetail).build()
        );

        EntityType product = newEntityTypeBuilder().withName("product").build();
        product.setMapping(newMappingBuilder().withTarget(product).build());
        decorateWithIdAttribute(product, numeric);

        TransferObjectType orderInfo = newTransferObjectTypeBuilder()
            .withName("orderInfo")
            .withMapping(newMappingBuilder().withTarget(order).build())
            .build();
        TransferObjectType orderItemBase = newTransferObjectTypeBuilder()
            .withName("orderItemBase")
            .withMapping(
                newMappingBuilder().withTarget(orderDetailBase).build()
            )
            .build();
        TransferObjectType orderItem = newTransferObjectTypeBuilder()
            .withName("orderItem")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(orderItemBase).build()
            )
            .withMapping(newMappingBuilder().withTarget(orderDetail).build())
            .build();

        TransferObjectType productInfo = newTransferObjectTypeBuilder()
            .withName("productInfo")
            .withMapping(newMappingBuilder().withTarget(product).build())
            .build();

        DataMember unitPrice = newDataMemberBuilder()
            .withName("unitPrice")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .build();
        unitPrice.setBinding(unitPrice);
        orderDetailBase.getAttributes().add(unitPrice);

        DataMember quantity = newDataMemberBuilder()
            .withName("quantity")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .build();
        quantity.setBinding(quantity);
        orderDetail.getAttributes().add(quantity);

        DataMember quantityWithDefault = newDataMemberBuilder()
            .withName("quantityWithDefault")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withDefaultExpression("5")
            .build();
        quantityWithDefault.setBinding(quantityWithDefault);
        orderDetail.getAttributes().add(quantityWithDefault);

        OneWayRelationMember details = newOneWayRelationMemberBuilder()
            .withName("details")
            .withTarget(orderDetail)
            .withRelationKind(RelationKind.COMPOSITION)
            .build();
        details.setBinding(details);
        order.getRelations().add(details);
        OneWayRelationMember moreDetails = newOneWayRelationMemberBuilder()
            .withName("moreDetails")
            .withTarget(orderDetail)
            .withLower(1)
            .withUpper(1)
            .withRelationKind(RelationKind.COMPOSITION)
            .build();
        moreDetails.setBinding(moreDetails);
        order.getRelations().add(moreDetails);

        OneWayRelationMember products = newOneWayRelationMemberBuilder()
            .withName("products")
            .withTarget(product)
            .withLower(1)
            .withUpper(1)
            .build();
        products.setBinding(products);
        orderDetail.getRelations().add(products);

        OneWayRelationMember items = newOneWayRelationMemberBuilder()
            .withName("items")
            .withTarget(orderItem)
            .withMemberType(MemberType.MAPPED)
            .withBinding(details)
            .withRelationKind(RelationKind.AGGREGATION)
            .withCreateable(true)
            .build();
        orderInfo.getRelations().add(items);

        OneWayRelationMember moreItems = newOneWayRelationMemberBuilder()
            .withName("moreItems")
            .withTarget(orderItem)
            .withLower(1)
            .withUpper(1)
            .withMemberType(MemberType.MAPPED)
            .withBinding(moreDetails)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withCreateable(true)
            .build();
        orderInfo.getRelations().add(moreItems);

        DataMember boundUnitPrice = newDataMemberBuilder()
            .withName("boundUnitPrice")
            .withMemberType(MemberType.MAPPED)
            .withBinding(unitPrice)
            .withDataType(numeric)
            .withRequired(true)
            .build();
        orderItem.getAttributes().add(boundUnitPrice);

        DataMember boundQuantity = newDataMemberBuilder()
            .withName("boundQuantity")
            .withMemberType(MemberType.MAPPED)
            .withBinding(quantity)
            .withDataType(numeric)
            .withRequired(true)
            .build();
        orderItem.getAttributes().add(boundQuantity);

        OneWayRelationMember productInfos = newOneWayRelationMemberBuilder()
            .withName("products")
            .withTarget(productInfo)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .withBinding(products)
            .withLower(1)
            .withUpper(1)
            .build();
        orderItem.getRelations().add(productInfos);

        ActorType actor = newActorTypeBuilder()
            .withName("User")
            .withAccesses(
                newAccessBuilder()
                    .withName("orders")
                    .withTarget(orderInfo)
                    .withCreateable(true)
                    .build()
            )
            .build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(
                    numeric,
                    order,
                    orderDetail,
                    product,
                    orderInfo,
                    orderItem,
                    orderItemBase,
                    orderDetailBase,
                    productInfo,
                    actor
                )
            )
            .build();

        esmModel.addContent(m);

        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(
                EsmUtils.getNamespaceElementFQName(r.getTarget())
            );
        });

        runEpsilon(
            ImmutableList.of(
                "AllRequiredFeaturesHaveBindingIfCreatable|orderInfo is used by create operation and excludes required features: moreDetails"
            ),
            null
        );

        Set<String> actual = EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(
            orderItem
        );
        Set<String> expected = new HashSet<>();
        assertTrue(actual.isEmpty());
        assertEquals(expected, actual);

        actual = EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(orderInfo);
        expected = new HashSet<>();
        expected.add("moreDetails");
        assertEquals(1, actual.size());
        assertEquals(expected, actual);
    }

    @Test
    void testGetAllExposedTransferObjectTypesFromAccessPoint()
        throws Exception {
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        EntityType e0 = newEntityTypeBuilder().withName("E0").build();
        e0.setMapping(newMappingBuilder().withTarget(e0).build());
        decorateWithIdAttribute(e0, numeric);
        EntityType e1 = newEntityTypeBuilder().withName("E1").build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        decorateWithIdAttribute(e1, numeric);
        EntityType e2 = newEntityTypeBuilder()
            .withName("E2")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e1).build()
            )
            .build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());
        decorateWithIdAttribute(e2, numeric);
        EntityType e3 = newEntityTypeBuilder().withName("E3").build();
        e3.setMapping(newMappingBuilder().withTarget(e3).build());
        decorateWithIdAttribute(e3, numeric);
        EntityType e4 = newEntityTypeBuilder()
            .withName("E4")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e3).build()
            )
            .build();
        e4.setMapping(newMappingBuilder().withTarget(e4).build());
        decorateWithIdAttribute(e4, numeric);
        EntityType e5 = newEntityTypeBuilder()
            .withName("E5")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e2).build(),
                newGeneralizationBuilder().withTarget(e4).build()
            )
            .build();
        e5.setMapping(newMappingBuilder().withTarget(e5).build());
        decorateWithIdAttribute(e5, numeric);
        EntityType e6 = newEntityTypeBuilder().withName("E6").build();
        e6.setMapping(newMappingBuilder().withTarget(e6).build());
        decorateWithIdAttribute(e6, numeric);
        EntityType e7 = newEntityTypeBuilder()
            .withName("E7")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e6).build()
            )
            .build();
        e7.setMapping(newMappingBuilder().withTarget(e7).build());
        decorateWithIdAttribute(e7, numeric);
        EntityType e8 = newEntityTypeBuilder().withName("E8").build();
        e8.setMapping(newMappingBuilder().withTarget(e8).build());
        decorateWithIdAttribute(e8, numeric);
        EntityType e9 = newEntityTypeBuilder()
            .withName("E9")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e8).build()
            )
            .build();
        e9.setMapping(newMappingBuilder().withTarget(e9).build());
        decorateWithIdAttribute(e9, numeric);

        TransferObjectType ap = newTransferObjectTypeBuilder()
            .withName("AP")
            .build();
        ap.setMapping(newMappingBuilder().withTarget(e0).build());

        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        e0.getAttributes().add(id);

        DataMember boundId = newDataMemberBuilder()
            .withName("id")
            .withMemberType(MemberType.MAPPED)
            .withBinding(id)
            .withDataType(numeric)
            .withRequired(true)
            .build();
        ap.getAttributes().add(boundId);

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withPrincipal(ap)
            .withClaims(
                newClaimBuilder()
                    .withAttribute(boundId)
                    .withClaimType(ClaimType.EMAIL)
                    .build()
            )
            .withManaged(false)
            .build();
        useTransferObjectType(ap).withActorType(actor).build();

        TransferObjectType t1 = newTransferObjectTypeBuilder()
            .withName("T1")
            .build();
        t1.setMapping(newMappingBuilder().withTarget(e1).build());
        TransferObjectType t2 = newTransferObjectTypeBuilder()
            .withName("T2")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t1).build()
            )
            .build();
        t2.setMapping(newMappingBuilder().withTarget(e2).build());
        TransferObjectType t3 = newTransferObjectTypeBuilder()
            .withName("T3")
            .build();
        t3.setMapping(newMappingBuilder().withTarget(e3).build());
        TransferObjectType t4 = newTransferObjectTypeBuilder()
            .withName("T4")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t3).build()
            )
            .build();
        t4.setMapping(newMappingBuilder().withTarget(e4).build());
        TransferObjectType t5 = newTransferObjectTypeBuilder()
            .withName("T5")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t2).build(),
                newGeneralizationBuilder().withTarget(t4).build()
            )
            .build();
        t5.setMapping(newMappingBuilder().withTarget(e5).build());
        TransferObjectType t6 = newTransferObjectTypeBuilder()
            .withName("T6")
            .build();
        t6.setMapping(newMappingBuilder().withTarget(e6).build());
        TransferObjectType t7 = newTransferObjectTypeBuilder()
            .withName("T7")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t6).build()
            )
            .build();
        t7.setMapping(newMappingBuilder().withTarget(e7).build());
        TransferObjectType t8 = newTransferObjectTypeBuilder()
            .withName("T8")
            .build();
        t8.setMapping(newMappingBuilder().withTarget(e8).build());
        TransferObjectType t9 = newTransferObjectTypeBuilder()
            .withName("T9")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t8).build()
            )
            .build();
        t9.setMapping(newMappingBuilder().withTarget(e9).build());

        OneWayRelationMember e0e5 = newOneWayRelationMemberBuilder()
            .withName("e0e5")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e5)
            .build();
        e0e5.setBinding(e0e5);
        e0.getRelations().add(e0e5);

        OneWayRelationMember e0e9 = newOneWayRelationMemberBuilder()
            .withName("e0e9")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e9)
            .build();
        e0e9.setBinding(e0e9);
        e0.getRelations().add(e0e9);

        OneWayRelationMember e3e6 = newOneWayRelationMemberBuilder()
            .withName("e3e6")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e6)
            .build();
        e3e6.setBinding(e3e6);
        e3.getRelations().add(e3e6);

        OneWayRelationMember e5e4 = newOneWayRelationMemberBuilder()
            .withName("e5e4")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e4)
            .build();
        e5e4.setBinding(e5e4);
        e5.getRelations().add(e5e4);

        OneWayRelationMember e6e5 = newOneWayRelationMemberBuilder()
            .withName("e6e5")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e5)
            .build();
        e6e5.setBinding(e6e5);
        e6.getRelations().add(e6e5);

        OneWayRelationMember e8e7 = newOneWayRelationMemberBuilder()
            .withName("e0e9")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e7)
            .build();
        e8e7.setBinding(e8e7);
        e8.getRelations().add(e8e7);

        OneWayRelationMember e1e9 = newOneWayRelationMemberBuilder()
            .withName("e1e9")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e9)
            .build();
        e1e9.setBinding(e1e9);
        e1.getRelations().add(e1e9);

        OneWayRelationMember t0t5 = newOneWayRelationMemberBuilder()
            .withName("t0t5")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t5)
            .build();
        t0t5.setBinding(e0e5);
        ap.getRelations().add(t0t5);

        OneWayRelationMember t0t9 = newOneWayRelationMemberBuilder()
            .withName("t0t9")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t9)
            .build();
        t0t9.setBinding(e0e9);
        ap.getRelations().add(t0t9);

        OneWayRelationMember t3t6 = newOneWayRelationMemberBuilder()
            .withName("t3t6")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t6)
            .build();
        t3t6.setBinding(e3e6);
        t3.getRelations().add(t3t6);

        OneWayRelationMember t5t4 = newOneWayRelationMemberBuilder()
            .withName("t5t4")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t4)
            .build();
        t5t4.setBinding(e5e4);
        t5.getRelations().add(t5t4);

        OneWayRelationMember t6t5 = newOneWayRelationMemberBuilder()
            .withName("t6t5")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t5)
            .build();
        t6t5.setBinding(e6e5);
        t6.getRelations().add(t6t5);

        OneWayRelationMember t8t7 = newOneWayRelationMemberBuilder()
            .withName("t8t7")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t7)
            .build();
        t8t7.setBinding(e8e7);
        t8.getRelations().add(t8t7);

        OneWayRelationMember t1t9 = newOneWayRelationMemberBuilder()
            .withName("t1t9")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t9)
            .build();
        t1t9.setBinding(e1e9);
        t1.getRelations().add(t1t9);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                numeric,
                e0,
                e1,
                e2,
                e3,
                e4,
                e5,
                e6,
                e7,
                e8,
                e9,
                ap,
                actor,
                t1,
                t2,
                t3,
                t4,
                t5,
                t6,
                t7,
                t8,
                t9
            )
            .build();

        esmModel.addContent(m);

        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(
                EsmUtils.getNamespaceElementFQName(r.getTarget())
            );
        });

        runEpsilon(
            Collections.emptyList(),
            ImmutableList.of(
                "PrincipalHasNoRelationsAndOperations|Principal of actor actor should not have relations and operations."
            )
        );

        Set<TransferObjectType> availableTypes =
            esmUtils.getAllExposedTransferObjectTypesFromAccessPoint(ap);
        assertEquals(5, availableTypes.size());
        assertTrue(availableTypes.contains(t4));
        assertTrue(availableTypes.contains(t5));
        assertTrue(availableTypes.contains(t6));
        assertTrue(availableTypes.contains(t7));
        assertTrue(availableTypes.contains(t9));

        Set<RelationFeature> relations =
            esmUtils.getAllExposedRelationsFromAccessPoint(ap);
        assertEquals(5, relations.size());
    }

    @Test
    void testGetAllExposedTransferObjectRelationFromAccessPointRelation()
        throws Exception {
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        EntityType base1 = newEntityTypeBuilder().withName("base1").build();
        base1.setMapping(newMappingBuilder().withTarget(base1).build());
        decorateWithIdAttribute(base1, numeric);
        EntityType base2 = newEntityTypeBuilder().withName("base2").build();
        base2.setMapping(newMappingBuilder().withTarget(base2).build());
        decorateWithIdAttribute(base2, numeric);
        EntityType base3 = newEntityTypeBuilder().withName("base3").build();
        base3.setMapping(newMappingBuilder().withTarget(base3).build());
        decorateWithIdAttribute(base3, numeric);

        EntityType e0 = newEntityTypeBuilder().withName("E0").build();
        e0.setMapping(newMappingBuilder().withTarget(e0).build());
        EntityType e1 = newEntityTypeBuilder().withName("E1").build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        decorateWithIdAttribute(e1, numeric);
        EntityType e2 = newEntityTypeBuilder().withName("E2").build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());
        decorateWithIdAttribute(e2, numeric);
        EntityType e3 = newEntityTypeBuilder().withName("E3").build();
        e3.setMapping(newMappingBuilder().withTarget(e3).build());
        decorateWithIdAttribute(e3, numeric);
        EntityType e4 = newEntityTypeBuilder()
            .withName("E4")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(base2).build()
            )
            .build();
        e4.setMapping(newMappingBuilder().withTarget(e4).build());
        EntityType e5 = newEntityTypeBuilder()
            .withName("E5")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(base1).build(),
                newGeneralizationBuilder().withTarget(base3).build()
            )
            .build();
        e5.setMapping(newMappingBuilder().withTarget(e5).build());

        TransferObjectType baseT1 = newTransferObjectTypeBuilder()
            .withName("baseT1")
            .build();
        baseT1.setMapping(newMappingBuilder().withTarget(base1).build());
        TransferObjectType baseT2 = newTransferObjectTypeBuilder()
            .withName("baseT2")
            .build();
        baseT2.setMapping(newMappingBuilder().withTarget(base2).build());
        TransferObjectType baseT3 = newTransferObjectTypeBuilder()
            .withName("baseT3")
            .build();
        baseT3.setMapping(newMappingBuilder().withTarget(base3).build());

        TransferObjectType ap = newTransferObjectTypeBuilder()
            .withName("AP")
            .build();
        ap.setMapping(newMappingBuilder().withTarget(e0).build());

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withPrincipal(ap)
            .withRealm("sandbox")
            .withManaged(false)
            .build();
        useTransferObjectType(ap).withActorType(actor).build();

        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withMemberType(MemberType.STORED)
            .withRequired(true)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        e0.getAttributes().add(id);

        DataMember idMapped = newDataMemberBuilder()
            .withName("id")
            .withDataType(numeric)
            .withRequired(true)
            .withMemberType(MemberType.MAPPED)
            .withBinding(id)
            .build();
        ap.getAttributes().add(idMapped);

        actor
            .getClaims()
            .add(
                newClaimBuilder()
                    .withAttribute(idMapped)
                    .withClaimType(ClaimType.EMAIL)
                    .build()
            );

        TransferObjectType t1 = newTransferObjectTypeBuilder()
            .withName("T1")
            .build();
        t1.setMapping(newMappingBuilder().withTarget(e1).build());
        TransferObjectType t2 = newTransferObjectTypeBuilder()
            .withName("T2")
            .build();
        t2.setMapping(newMappingBuilder().withTarget(e2).build());
        TransferObjectType t3 = newTransferObjectTypeBuilder()
            .withName("T3")
            .build();
        t3.setMapping(newMappingBuilder().withTarget(e3).build());
        TransferObjectType t4 = newTransferObjectTypeBuilder()
            .withName("T4")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(baseT2).build()
            )
            .build();
        t4.setMapping(newMappingBuilder().withTarget(e4).build());
        TransferObjectType t5 = newTransferObjectTypeBuilder()
            .withName("T5")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(baseT1).build(),
                newGeneralizationBuilder().withTarget(baseT3).build()
            )
            .build();
        t5.setMapping(newMappingBuilder().withTarget(e5).build());

        OneWayRelationMember e0e5 = newOneWayRelationMemberBuilder()
            .withName("e0e5")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e5)
            .build();
        e0e5.setBinding(e0e5);
        e0.getRelations().add(e0e5);
        OneWayRelationMember t0t5 = newOneWayRelationMemberBuilder()
            .withName("t0t5")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t5)
            .build();
        t0t5.setBinding(e0e5);
        ap.getRelations().add(t0t5);

        OneWayRelationMember e5e4 = newOneWayRelationMemberBuilder()
            .withName("e5e4")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e4)
            .build();
        e5e4.setBinding(e5e4);
        e5.getRelations().add(e5e4);
        OneWayRelationMember t5t4 = newOneWayRelationMemberBuilder()
            .withName("t5t4")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t4)
            .build();
        t5t4.setBinding(e5e4);
        t5.getRelations().add(t5t4);

        OneWayRelationMember e4e3 = newOneWayRelationMemberBuilder()
            .withName("e4e3")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(e3)
            .build();
        e4e3.setBinding(e4e3);
        e4.getRelations().add(e4e3);
        OneWayRelationMember t4t3 = newOneWayRelationMemberBuilder()
            .withName("t4t3")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t3)
            .build();
        t4t3.setBinding(e4e3);
        t4.getRelations().add(t4t3);

        OneWayRelationMember e0e2 = newOneWayRelationMemberBuilder()
            .withName("e0e2")
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(1)
            .withUpper(1)
            .withTarget(e2)
            .build();
        e0e2.setBinding(e0e2);
        e0.getRelations().add(e0e2);
        OneWayRelationMember t0t2 = newOneWayRelationMemberBuilder()
            .withName("t0t2")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(1)
            .withUpper(1)
            .withTarget(t2)
            .build();
        t0t2.setBinding(e0e2);
        ap.getRelations().add(t0t2);

        TwoWayRelationMember e2e1 = newTwoWayRelationMemberBuilder()
            .withName("e2e1")
            .withLower(1)
            .withUpper(1)
            .withTarget(e1)
            .build();
        TwoWayRelationMember e1e2 = newTwoWayRelationMemberBuilder()
            .withName("e1e2")
            .withLower(0)
            .withUpper(1)
            .withTarget(e2)
            .build();
        e2.getRelations().add(e2e1);
        e1.getRelations().add(e1e2);
        e2e1.setPartner(e1e2);
        e1e2.setPartner(e2e1);

        OneWayRelationMember t2t1 = newOneWayRelationMemberBuilder()
            .withName("t2t1")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(1)
            .withUpper(1)
            .withTarget(t1)
            .build();
        t2t1.setBinding(e2e1);
        t2.getRelations().add(t2t1);
        OneWayRelationMember t1t2 = newOneWayRelationMemberBuilder()
            .withName("t1t2")
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withLower(0)
            .withUpper(1)
            .withTarget(t2)
            .build();
        t1t2.setBinding(e1e2);
        t1.getRelations().add(t1t2);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ap,
                e0,
                e1,
                e2,
                e3,
                e4,
                e5,
                ap,
                t1,
                t2,
                t3,
                t4,
                t5,
                base1,
                base2,
                base3,
                baseT1,
                baseT2,
                baseT3,
                actor,
                numeric
            )
            .build();
        esmModel.addContent(m);

        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(
                EsmUtils.getNamespaceElementFQName(r.getTarget())
            );
        });

        runEpsilon(
            Collections.emptyList(),
            ImmutableList.of(
                "PrincipalHasNoRelationsAndOperations|Principal of actor actor should not have relations and operations."
            )
        );

        Map<RelationFeature, Set<TransferObjectType>> availableTransferObjects =
            EsmUtils.getAllTransferObjectTypesExposedByAccessPointRelations(ap);
        assertEquals(2, availableTransferObjects.size());

        assertTrue(availableTransferObjects.containsKey(t0t5));
        Set<TransferObjectType> value1 = availableTransferObjects.get(t0t5);
        assertEquals(5, value1.size());
        assertTrue(value1.contains(t5));
        assertTrue(value1.contains(t4));
        assertTrue(value1.contains(t3));
        assertTrue(value1.contains(baseT1));
        assertTrue(value1.contains(baseT3));
        assertFalse(value1.contains(baseT2));

        assertTrue(availableTransferObjects.containsKey(t0t2));
        Set<TransferObjectType> value2 = availableTransferObjects.get(t0t2);
        assertEquals(2, value2.size());
        assertTrue(value2.contains(t2));
        assertTrue(value2.contains(t1));

        Map<RelationFeature, Set<RelationFeature>> availableFeatures =
            EsmUtils.getAllRelationFeaturesExposedByAccessPointRelations(ap);
        assertEquals(2, availableFeatures.size());

        assertTrue(availableFeatures.containsKey(t0t5));
        Set<RelationFeature> value3 = availableFeatures.get(t0t5);

        assertEquals(2, value3.size());
        assertTrue(value3.contains(t5t4));
        assertTrue(value3.contains(t4t3));

        assertTrue(availableFeatures.containsKey(t0t2));
        Set<RelationFeature> value4 = availableFeatures.get(t0t2);

        assertEquals(2, value4.size());
        assertTrue(value4.contains(t2t1));
        assertTrue(value4.contains(t1t2));

        OneWayRelationMember e1e3 = newOneWayRelationMemberBuilder()
            .withName("e1e3")
            .withTarget(e3)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .build();
        e1e3.setBinding(e1e3);
        e1.getRelations().add(e1e3);
        OneWayRelationMember t1t3 = newOneWayRelationMemberBuilder()
            .withName("t1t3")
            .withTarget(t3)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .build();
        t1t3.setBinding(e1e3);
        t1.getRelations().add(t1t3);

        Set<RelationFeature> apFeatures =
            EsmUtils.getExposedRelationsFromAccessPointToTransferObjectType(
                ap,
                t2
            );
        assertEquals(1, apFeatures.size());

        apFeatures =
            EsmUtils.getExposedRelationsFromAccessPointToTransferObjectType(
                ap,
                t3
            );
        assertEquals(2, apFeatures.size());

        apFeatures =
            EsmUtils.getExposedRelationsFromAccessPointToTransferObjectType(
                ap,
                baseT3
            );
        assertEquals(1, apFeatures.size());
    }

    @Test
    void testgetAllDescendantsOfTransferObjectType() throws Exception {
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        EntityType e1 = newEntityTypeBuilder().withName("E1").build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        decorateWithIdAttribute(e1, numeric);
        EntityType e2 = newEntityTypeBuilder()
            .withName("E2")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e1).build()
            )
            .build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());
        decorateWithIdAttribute(e2, numeric);
        EntityType e5 = newEntityTypeBuilder()
            .withName("E5")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e2).build()
            )
            .build();
        e5.setMapping(newMappingBuilder().withTarget(e5).build());
        decorateWithIdAttribute(e5, numeric);
        EntityType e6 = newEntityTypeBuilder().withName("E6").build();
        e6.setMapping(newMappingBuilder().withTarget(e6).build());
        decorateWithIdAttribute(e6, numeric);
        EntityType e7 = newEntityTypeBuilder()
            .withName("E7")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e6).build()
            )
            .build();
        e7.setMapping(newMappingBuilder().withTarget(e7).build());
        decorateWithIdAttribute(e7, numeric);

        TransferObjectType t1 = newTransferObjectTypeBuilder()
            .withName("T1")
            .build();
        t1.setMapping(newMappingBuilder().withTarget(e1).build());
        TransferObjectType t2 = newTransferObjectTypeBuilder()
            .withName("T2")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t1).build()
            )
            .build();
        t2.setMapping(newMappingBuilder().withTarget(e2).build());
        TransferObjectType t5 = newTransferObjectTypeBuilder()
            .withName("T5")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t2).build()
            )
            .build();
        t5.setMapping(newMappingBuilder().withTarget(e5).build());
        TransferObjectType t6 = newTransferObjectTypeBuilder()
            .withName("T6")
            .build();
        t6.setMapping(newMappingBuilder().withTarget(e6).build());
        TransferObjectType t7 = newTransferObjectTypeBuilder()
            .withName("T7")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t6).build()
            )
            .build();
        t7.setMapping(newMappingBuilder().withTarget(e7).build());

        Model m = newModelBuilder()
            .withName("M")
            .withElements(e1, e2, e5, e6, e7, t1, t2, t5, t6, t7, numeric)
            .build();

        esmModel.addContent(m);

        runEpsilon(Collections.emptyList(), null);

        Set<TransferObjectType> descentantsE1 =
            esmUtils.getAllDescendantsOfTransferObjectType(e1);
        assertEquals(2, descentantsE1.size());
        assertTrue(descentantsE1.contains(e2));
        assertTrue(descentantsE1.contains(e5));

        Set<TransferObjectType> descentantsT1 =
            esmUtils.getAllDescendantsOfTransferObjectType(t1);
        assertEquals(2, descentantsT1.size());
        assertTrue(descentantsT1.contains(t2));
        assertTrue(descentantsT1.contains(t5));

        Set<TransferObjectType> descentantsE2 =
            esmUtils.getAllDescendantsOfTransferObjectType(e2);
        assertEquals(1, descentantsE2.size());
        assertTrue(descentantsE2.contains(e5));

        Set<TransferObjectType> descentantsT2 =
            esmUtils.getAllDescendantsOfTransferObjectType(t2);
        assertEquals(1, descentantsT2.size());
        assertTrue(descentantsT2.contains(t5));

        Set<TransferObjectType> descentantsE5 =
            esmUtils.getAllDescendantsOfTransferObjectType(e5);
        assertTrue(descentantsE5.isEmpty());

        Set<TransferObjectType> descentantsT5 =
            esmUtils.getAllDescendantsOfTransferObjectType(t5);
        assertTrue(descentantsT5.isEmpty());

        Set<TransferObjectType> descentantsE6 =
            esmUtils.getAllDescendantsOfTransferObjectType(e6);
        assertEquals(1, descentantsE6.size());
        assertTrue(descentantsE6.contains(e7));

        Set<TransferObjectType> descentantsT6 =
            esmUtils.getAllDescendantsOfTransferObjectType(t6);
        assertEquals(1, descentantsT6.size());
        assertTrue(descentantsT6.contains(t7));
    }

    @Test
    public void testGetAllOperations() throws Exception {
        Model model = createSimpleOrderModelUtilsTesting();

        esmModel.addContent(model);

        Optional<TransferObjectType> intOrder = EsmUtils.getAllContents(
            model,
            TransferObjectType.class
        )
            .filter(t -> t.getName().equals("InternationalOrder"))
            .findAny();
        assertEquals(0, intOrder.get().getOperations().size());

        EList<Operation> ops = EsmUtils.getAllOperations(intOrder.get());
        assertEquals(0, intOrder.get().getOperations().size());
        assertEquals(2, ops.size());

        Optional<Operation> archive = EsmUtils.getAllContents(
            model,
            Operation.class
        )
            .filter(o -> o.getName().equals("archive"))
            .findAny();
        assertTrue(ops.contains(archive.get()));

        Optional<Operation> returnDamaged = EsmUtils.getAllContents(
            model,
            Operation.class
        )
            .filter(o -> o.getName().equals("returnDamagedItems"))
            .findAny();
        assertTrue(ops.contains(returnDamaged.get()));
    }

    @Test
    public void testGetAllExposedOperationsFromAccessPoint() throws Exception {
        Model model = createSimpleOrderModelUtilsTesting();

        esmModel.addContent(model);

        Optional<TransferObjectType> application = EsmUtils.getAllContents(
            model,
            TransferObjectType.class
        )
            .filter(t -> t.getName().equals("OrderApplication"))
            .findAny();

        Set<Operation> ops = EsmUtils.getAllExposedOperationsFromAccessPoint(
            application.get()
        );
        assertEquals(3, ops.size());
        Optional<Operation> archive = EsmUtils.getAllContents(
            model,
            Operation.class
        )
            .filter(o -> o.getName().equals("archive"))
            .findAny();
        assertTrue(ops.contains(archive.get()));
        Optional<Operation> returnDamaged = EsmUtils.getAllContents(
            model,
            Operation.class
        )
            .filter(o -> o.getName().equals("returnDamagedItems"))
            .findAny();
        assertTrue(ops.contains(returnDamaged.get()));
        Optional<Operation> donate = EsmUtils.getAllContents(
            model,
            Operation.class
        )
            .filter(o -> o.getName().equals("donate"))
            .findAny();
        assertTrue(ops.contains(donate.get()));
    }

    @Test
    public void testGetAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes()
        throws Exception {
        Model model = createSimpleOrderModelUtilsTesting();

        esmModel.addContent(model);

        Optional<TransferObjectType> application = EsmUtils.getAllContents(
            model,
            TransferObjectType.class
        )
            .filter(t -> t.getName().equals("OrderApplication"))
            .findAny();

        Set<TransferObjectType> types =
            EsmUtils.getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes(
                application.get()
            );
        assertEquals(4, types.size());
    }

    public static Model createSimpleOrderModelUtilsTesting() {
        EntityType order = newEntityTypeBuilder().withName("Order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());

        EntityType internationalOrder = newEntityTypeBuilder()
            .withName("InternationalOrder")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(order).build()
            )
            .build();
        internationalOrder.setMapping(
            newMappingBuilder().withTarget(internationalOrder).build()
        );

        EntityType returnedItem = newEntityTypeBuilder()
            .withName("ReturnedItem")
            .build();
        returnedItem.setMapping(
            newMappingBuilder().withTarget(returnedItem).build()
        );

        EntityType donatedItem = newEntityTypeBuilder()
            .withName("DonatedItem")
            .build();
        donatedItem.setMapping(
            newMappingBuilder().withTarget(donatedItem).build()
        );

        ActorType actor = newActorTypeBuilder()
            .withRealm("public")
            .withKind(ActorKind.HUMAN)
            .build();

        Access access = newAccessBuilder()
            .withName("order")
            .withCreateable(true)
            .withUpdateable(true)
            .withTarget(internationalOrder)
            .withUpper(-1)
            .build();
        ActorType systemActor = newActorTypeBuilder()
            .withRealm("system")
            .withKind(ActorKind.SYSTEM)
            .withAccesses(access)
            .build();

        TransferObjectType application = newTransferObjectTypeBuilder()
            .withName("OrderApplication")
            .withActorType(actor)
            .build();

        Operation archiveOperation = newOperationBuilder()
            .withName("archive")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .build();

        useEntityType(order).withOperations(archiveOperation).build();

        Operation returnDamagedItemsOperation = newOperationBuilder()
            .withName("returnDamagedItems")
            .withOperationType(OperationType.INSTANCE)
            .withOutput(
                newParameterBuilder()
                    .withName("output")
                    .withTarget(returnedItem)
                    .withLower(1)
                    .withUpper(1)
                    .build()
            )
            .withBinding("")
            .build();

        useEntityType(order)
            .withOperations(returnDamagedItemsOperation)
            .build();

        Operation donateOperation = newOperationBuilder()
            .withName("donate")
            .withOperationType(OperationType.INSTANCE)
            .withInput(
                newParameterBuilder()
                    .withName("input")
                    .withTarget(order)
                    .withLower(0)
                    .withUpper(-1)
                    .build()
            )
            .withOutput(
                newParameterBuilder()
                    .withName("output")
                    .withTarget(donatedItem)
                    .withLower(0)
                    .withUpper(-1)
                    .build()
            )
            .withBinding("")
            .build();

        useEntityType(returnedItem).withOperations(donateOperation).build();

        OneWayRelationMember applicationIntOrders =
            newOneWayRelationMemberBuilder()
                .withName("internationalOrders")
                .withTarget(internationalOrder)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("SimpleOrder::InternationalOrder")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withLower(0)
                .withUpper(-1)
                .build();
        useTransferObjectType(application)
            .withRelations(applicationIntOrders)
            .build();

        OneWayRelationMember applicationOrders =
            newOneWayRelationMemberBuilder()
                .withName("orders")
                .withTarget(order)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("SimpleOrder::Order")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withLower(0)
                .withUpper(-1)
                .build();
        useTransferObjectType(application)
            .withRelations(applicationOrders)
            .build();

        Model model = newModelBuilder()
            .withName("SimpleOrder")
            .withElements(
                order,
                internationalOrder,
                returnedItem,
                donatedItem,
                application,
                actor,
                systemActor
            )
            .build();

        return model;
    }

    @Test
    public void testIsInputOrOutputTypeAndIsExposedByHumanOrSystemActorKind()
        throws Exception {
        Model model = createSimpleOrderModelUtilsTesting();

        esmModel.addContent(model);

        TransferObjectType order = EsmUtils.getAllContents(
            model,
            TransferObjectType.class
        )
            .filter(t -> t.getName().equals("Order"))
            .findAny()
            .get();
        assertTrue(esmUtils.isExposedByHumanActorKind(order));
        assertTrue(esmUtils.isUiInputType(order));
        assertFalse(esmUtils.isUiOutputType(order));

        TransferObjectType donatedItem = EsmUtils.getAllContents(
            model,
            TransferObjectType.class
        )
            .filter(t -> t.getName().equals("DonatedItem"))
            .findAny()
            .get();
        assertTrue(esmUtils.isExposedByHumanActorKind(donatedItem));
        assertTrue(esmUtils.isUiOutputType(donatedItem));
        assertFalse(esmUtils.isUiInputType(donatedItem));

        TransferObjectType intOrder = EsmUtils.getAllContents(
            model,
            TransferObjectType.class
        )
            .filter(t -> t.getName().equals("InternationalOrder"))
            .findAny()
            .get();
        assertTrue(esmUtils.isExposedBySystemActorKind(intOrder));
    }

    @Test
    public void testIsGetTemplateSupported() throws Exception {
        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();

        TransferObjectType t0 = newTransferObjectTypeBuilder()
            .withName("t0")
            .build();
        EntityType e0 = newEntityTypeBuilder().withName("e0").build();
        useEntityType(e0)
            .withMapping(newMappingBuilder().withTarget(e0).build())
            .build();
        useTransferObjectType(t0)
            .withMapping(newMappingBuilder().withTarget(e0).build())
            .build();

        TransferObjectType t1 = newTransferObjectTypeBuilder()
            .withName("t1")
            .build();
        EntityType e1 = newEntityTypeBuilder().withName("e1").build();
        useEntityType(e1)
            .withMapping(newMappingBuilder().withTarget(e1).build())
            .build();
        useTransferObjectType(t1)
            .withMapping(newMappingBuilder().withTarget(e1).build())
            .build();

        TransferObjectType t2 = newTransferObjectTypeBuilder()
            .withName("t2")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(t1).build()
            )
            .build();
        EntityType e2 = newEntityTypeBuilder()
            .withName("e2")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(e1).build()
            )
            .build();
        useEntityType(e2)
            .withMapping(newMappingBuilder().withTarget(e2).build())
            .build();
        useTransferObjectType(t2)
            .withMapping(newMappingBuilder().withTarget(e2).build())
            .build();

        OneWayRelationMember r0 = newOneWayRelationMemberBuilder()
            .withName("r0")
            .withLower(0)
            .withUpper(1)
            .withTarget(e1)
            .withMemberType(MemberType.STORED)
            .withCreateable(true)
            .build();
        useEntityType(e0).withRelations(r0).build();

        OneWayRelationMember r1 = newOneWayRelationMemberBuilder()
            .withName("r1")
            .withLower(0)
            .withUpper(-1)
            .withTarget(t1)
            .withMemberType(MemberType.MAPPED)
            .withBinding(r0)
            .withDefaultExpression("test::e1")
            .withCreateable(true)
            .build();
        useTransferObjectType(t0).withRelations(r1).build();

        Model model = newModelBuilder()
            .withName("test")
            .withElements(numeric, t0, t1, t2, e0, e1, e2)
            .build();

        esmModel.addContent(model);

        assertFalse(EsmUtils.isGetTemplateSupported(t0));
        assertFalse(EsmUtils.isGetTemplateSupported(e0));
        assertTrue(EsmUtils.isGetTemplateSupported(t1));
        assertTrue(EsmUtils.isGetTemplateSupported(e1));
        assertFalse(EsmUtils.isGetTemplateSupported(e2));
        assertFalse(EsmUtils.isGetTemplateSupported(t2));
    }

    @Test
    public void testGetAllWidgetsOfContainer() throws Exception {
        StringType str = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(8)
            .build();

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";

        final EntityType e1 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_1)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        useEntityType(e1).withMappedEntity(e1).build();
        final EntityType e2 = newEntityTypeBuilder()
            .withName(ENTITY_TYPE_NAME_2)
            .withCreateable(false)
            .withUpdateable(false)
            .withDeleteable(false)
            .build();
        useEntityType(e2).withMappedEntity(e2).build();

        Operation op1 = newOperationBuilder()
            .withName("operation1")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op2 = newOperationBuilder()
            .withName("operation2")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op3 = newOperationBuilder()
            .withName("operation3")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        Operation op4 = newOperationBuilder()
            .withName("operation4")
            .withBinding("")
            .withOperationType(OperationType.INSTANCE)
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        useEntityType(e1).withOperations(op1, op2, op3, op4).build();

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
            .withName("relation1")
            .withLower(0)
            .withUpper(-1)
            .withTarget(e2)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withCreateable(true)
            .build();
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
            .withName("relation2")
            .withLower(0)
            .withUpper(-1)
            .withTarget(e2)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.COMPOSITION)
            .build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
            .withName("relation3")
            .withLower(0)
            .withUpper(-1)
            .withTarget(e2)
            .withMemberType(MemberType.DERIVED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .withDeleteable(true)
            .withGetterExpression(MODEL_NAME + "::" + ENTITY_TYPE_NAME_2)
            .build();
        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder()
            .withName("relation4")
            .withLower(0)
            .withUpper(1)
            .withTarget(e2)
            .withMemberType(MemberType.DERIVED)
            .withRelationKind(RelationKind.AGGREGATION)
            .withCreateable(true)
            .withUpdateable(true)
            .withGetterExpression(MODEL_NAME + "::" + ENTITY_TYPE_NAME_2)
            .build();
        useEntityType(e1)
            .withRelations(relation1, relation2, relation3, relation4)
            .build();

        DataMember attribute1 = newDataMemberBuilder()
            .withName("attribute1")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .build();
        DataMember attribute2 = newDataMemberBuilder()
            .withName("attribute2")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .build();
        DataMember attribute3 = newDataMemberBuilder()
            .withName("attribute3")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .build();
        DataMember attribute4 = newDataMemberBuilder()
            .withName("attribute4")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .build();
        useEntityType(e1)
            .withAttributes(attribute1, attribute2, attribute3, attribute4)
            .build();

        DataMember attribute = newDataMemberBuilder()
            .withName("attribute")
            .withMemberType(MemberType.STORED)
            .withDataType(str)
            .build();
        useEntityType(e2).withAttributes(attribute).build();

        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder()
            .withName(relation1.getName())
            .withLabel(relation1.getName().toUpperCase())
            .withRelationFeature(relation1)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute.getName())
                    .withVisible(true)
                    .withDataFeature(attribute)
                    .build()
            )
            .build();
        TabularReferenceField tabular2 = newTabularReferenceFieldBuilder()
            .withName(relation2.getName())
            .withLabel(relation2.getName().toUpperCase())
            .withRelationFeature(relation2)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute.getName())
                    .withVisible(true)
                    .withDataFeature(attribute)
                    .build()
            )
            .build();
        TabularReferenceField tabular3 = newTabularReferenceFieldBuilder()
            .withName(relation3.getName())
            .withLabel(relation3.getName().toUpperCase())
            .withRelationFeature(relation3)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute.getName())
                    .withVisible(true)
                    .withDataFeature(attribute)
                    .build()
            )
            .build();
        TabularReferenceField tabular4 = newTabularReferenceFieldBuilder()
            .withName(relation4.getName())
            .withLabel(relation4.getName().toUpperCase())
            .withRelationFeature(relation4)
            .withCol(12)
            .withColumns(
                newDataColumnBuilder()
                    .withName(attribute.getName())
                    .withVisible(true)
                    .withDataFeature(attribute)
                    .build()
            )
            .build();

        DataField dataField1 = newDataFieldBuilder()
            .withName(attribute1.getName() + "Field")
            .withDataFeature(attribute1)
            .build();
        DataField dataField2 = newDataFieldBuilder()
            .withName(attribute2.getName() + "Field")
            .withDataFeature(attribute2)
            .build();
        DataField dataField3 = newDataFieldBuilder()
            .withName(attribute3.getName() + "Field")
            .withDataFeature(attribute3)
            .build();
        DataField dataField4 = newDataFieldBuilder()
            .withName(attribute4.getName() + "Field")
            .withDataFeature(attribute4)
            .build();

        OperationForm opForm1 = newOperationFormBuilder()
            .withName(op1.getName())
            .withOperation(op1.getName())
            .build();
        OperationForm opForm2 = newOperationFormBuilder()
            .withName(op2.getName())
            .withOperation(op2.getName())
            .build();
        OperationForm opForm3 = newOperationFormBuilder()
            .withName(op3.getName())
            .withOperation(op3.getName())
            .build();
        OperationForm opForm4 = newOperationFormBuilder()
            .withName(op4.getName())
            .withOperation(op4.getName())
            .build();

        TransferObjectForm form = newTransferObjectFormBuilder()
            .withName(e1.getName() + "Form")
            .withFrame(false)
            .withComponents(
                dataField1,
                newGroupBuilder()
                    .withName("g1")
                    .withComponents(
                        newGroupBuilder()
                            .withName("g2")
                            .withComponents(dataField2, tabular1)
                            .build(),
                        opForm1,
                        tabular2
                    )
                    .build(),
                opForm2
            )
            .build();
        useEntityType(e1).withForm(form).build();

        TransferObjectView view = newTransferObjectViewBuilder()
            .withName(e1.getName() + "View")
            .withFrame(false)
            .withComponents(
                opForm4,
                newGroupBuilder()
                    .withName("g1")
                    .withComponents(tabular3, dataField3, opForm3)
                    .build(),
                newGroupBuilder()
                    .withName("g2")
                    .withComponents(
                        newGroupBuilder()
                            .withName("g3")
                            .withComponents(dataField4)
                            .build(),
                        tabular4
                    )
                    .build()
            )
            .build();
        useEntityType(e1).withView(view).build();

        final Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(e1, e2, str)
            .build();

        esmModel.addContent(model);

        Set<DataField> expectedDataFieldsForm = ImmutableSet.of(
            dataField1,
            dataField2
        );
        Set<ReferenceField> expectedReferenceFieldsForm = ImmutableSet.of(
            tabular1,
            tabular2
        );
        Set<OperationForm> expectedOperationFormsForm = ImmutableSet.of(
            opForm1,
            opForm2
        );

        Set<DataField> expectedDataFieldsView = ImmutableSet.of(
            dataField3,
            dataField4
        );
        Set<ReferenceField> expectedReferenceFieldsView = ImmutableSet.of(
            tabular3,
            tabular4
        );
        Set<OperationForm> expectedOperationFormsView = ImmutableSet.of(
            opForm3,
            opForm4
        );

        Set<DataField> dataFields1 = EsmUtils.getAllDataFieldsOfContainer(form);
        Set<DataField> dataFields2 = EsmUtils.getAllDataFieldsOfContainer(view);
        Set<ReferenceField> referenceFields1 =
            EsmUtils.getAllReferenceFieldsOfContainer(form);
        Set<ReferenceField> referenceFields2 =
            EsmUtils.getAllReferenceFieldsOfContainer(view);
        Set<OperationForm> operationForms1 =
            EsmUtils.getAllOperationFormsOfContainer(form);
        Set<OperationForm> operationForms2 =
            EsmUtils.getAllOperationFormsOfContainer(view);

        assertTrue(dataFields1.containsAll(expectedDataFieldsForm));
        assertTrue(dataFields2.containsAll(expectedDataFieldsView));
        assertTrue(referenceFields1.containsAll(expectedReferenceFieldsForm));
        assertTrue(referenceFields2.containsAll(expectedReferenceFieldsView));
        assertTrue(operationForms1.containsAll(expectedOperationFormsForm));
        assertTrue(operationForms2.containsAll(expectedOperationFormsView));
    }

    @Test
    public void testIsAggregatedByInputType() throws Exception {
        TransferObjectType type1 = newTransferObjectTypeBuilder()
            .withName("type1")
            .build();
        TransferObjectType type1child = newTransferObjectTypeBuilder()
            .withName("type1child")
            .withGeneralizations(
                newGeneralizationBuilder().withTarget(type1).build()
            )
            .build();
        TransferObjectType type2 = newTransferObjectTypeBuilder()
            .withName("type2")
            .build();

        EntityType entity1 = newEntityTypeBuilder().withName("entity1").build();
        entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
        TransferObjectType mapping1 = newTransferObjectTypeBuilder()
            .withName("mapping1")
            .withMappedEntity(entity1)
            .build();

        EntityType entity2 = newEntityTypeBuilder().withName("entity2").build();
        entity2.setMapping(newMappingBuilder().withTarget(entity2).build());
        TransferObjectType mapping2 = newTransferObjectTypeBuilder()
            .withName("mapping2")
            .withMappedEntity(entity2)
            .build();

        EntityType entity3 = newEntityTypeBuilder().withName("entity3").build();
        entity3.setMapping(newMappingBuilder().withTarget(entity3).build());
        TransferObjectType mapping3 = newTransferObjectTypeBuilder()
            .withName("mapping3")
            .withMappedEntity(entity3)
            .build();

        EntityType entity4 = newEntityTypeBuilder().withName("entity4").build();
        entity4.setMapping(newMappingBuilder().withTarget(entity4).build());
        TransferObjectType mapping4 = newTransferObjectTypeBuilder()
            .withName("mapping4")
            .withMappedEntity(entity4)
            .build();

        EntityType entity5 = newEntityTypeBuilder().withName("entity5").build();
        entity5.setMapping(newMappingBuilder().withTarget(entity5).build());
        TransferObjectType mapping5 = newTransferObjectTypeBuilder()
            .withName("mapping5")
            .withMappedEntity(entity5)
            .build();

        EntityType entity6 = newEntityTypeBuilder().withName("entity6").build();
        entity6.setMapping(newMappingBuilder().withTarget(entity6).build());

        TransferObjectType mapping6 = newTransferObjectTypeBuilder()
            .withName("mapping6")
            .withMappedEntity(entity6)
            .build();

        Operation op1 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withName("input")
                    .withTarget(type1child)
                    .build()
            )
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        entity1.getOperations().add(op1);

        Operation op2 = newOperationBuilder()
            .withName("operation2")
            .withOperationType(OperationType.INSTANCE)
            .withBinding("")
            .withInput(
                newParameterBuilder()
                    .withName("input")
                    .withTarget(type2)
                    .build()
            )
            .withCustomImplementation(false)
            .withBody("//todo")
            .build();
        entity2.getOperations().add(op2);

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
            .withName("relation1")
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping1)
            .withMemberType(MemberType.TRANSIENT)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        type1.getRelations().add(relation1);
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
            .withName("relation2")
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping6)
            .withMemberType(MemberType.TRANSIENT)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        type2.getRelations().add(relation2);

        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
            .withName("relation3")
            .withLower(0)
            .withUpper(-1)
            .withTarget(entity2)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .build();
        entity1.getRelations().add(relation3);
        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder()
            .withName("relation4")
            .withLower(0)
            .withUpper(-1)
            .withTarget(entity3)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.COMPOSITION)
            .build();
        entity2.getRelations().add(relation4);
        OneWayRelationMember relation5 = newOneWayRelationMemberBuilder()
            .withName("relation5")
            .withLower(0)
            .withUpper(-1)
            .withTarget(entity4)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .build();
        entity3.getRelations().add(relation5);
        OneWayRelationMember relation6 = newOneWayRelationMemberBuilder()
            .withName("relation6")
            .withLower(0)
            .withUpper(-1)
            .withTarget(entity5)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .build();
        entity4.getRelations().add(relation6);
        OneWayRelationMember relation7 = newOneWayRelationMemberBuilder()
            .withName("relation7")
            .withLower(0)
            .withUpper(-1)
            .withTarget(entity3)
            .withMemberType(MemberType.STORED)
            .withRelationKind(RelationKind.ASSOCIATION)
            .build();
        entity5.getRelations().add(relation7);

        OneWayRelationMember relation8 = newOneWayRelationMemberBuilder()
            .withName("relation3")
            .withBinding(relation3)
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping2)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        mapping1.getRelations().add(relation8);
        OneWayRelationMember relation9 = newOneWayRelationMemberBuilder()
            .withName("relation4")
            .withBinding(relation4)
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping3)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        mapping2.getRelations().add(relation9);
        OneWayRelationMember relation10 = newOneWayRelationMemberBuilder()
            .withName("relation5")
            .withBinding(relation5)
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping4)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        mapping3.getRelations().add(relation10);
        OneWayRelationMember relation11 = newOneWayRelationMemberBuilder()
            .withName("relation6")
            .withBinding(relation6)
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping5)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        mapping4.getRelations().add(relation11);
        OneWayRelationMember relation12 = newOneWayRelationMemberBuilder()
            .withName("relation7")
            .withBinding(relation7)
            .withLower(0)
            .withUpper(-1)
            .withTarget(mapping3)
            .withMemberType(MemberType.MAPPED)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        mapping5.getRelations().add(relation12);

        ActorType actor = newActorTypeBuilder()
            .withName("actor")
            .withKind(ActorKind.HUMAN)
            .withAccesses(
                newAccessBuilder()
                    .withName("entity1s")
                    .withTarget(entity1)
                    .build()
            )
            .withManaged(false)
            .build();

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(
                    entity1,
                    entity2,
                    entity3,
                    entity4,
                    entity5,
                    entity6,
                    mapping1,
                    mapping2,
                    mapping3,
                    mapping4,
                    mapping5,
                    mapping6,
                    type1,
                    type2,
                    actor,
                    type1child
                )
            )
            .build();

        esmModel.addContent(m);

        assertTrue(esmUtils.isAggregatedByInputType(type1child));
        assertTrue(esmUtils.isAggregatedByInputType(type2));
        assertTrue(esmUtils.isAggregatedByInputType(mapping1));
        assertTrue(esmUtils.isAggregatedByInputType(mapping2));
        assertTrue(esmUtils.isAggregatedByInputType(mapping3));
        assertTrue(esmUtils.isAggregatedByInputType(mapping4));
        assertTrue(esmUtils.isAggregatedByInputType(mapping5));
        assertTrue(esmUtils.isAggregatedByInputType(mapping6));

        assertTrue(esmUtils.isExposedByHumanActorKind(entity1));
        assertFalse(esmUtils.isExposedByHumanActorKind(type1));
        assertTrue(esmUtils.isExposedByHumanActorKind(relation1));

        assertTrue(esmUtils.isGetRangeSupported(relation1));
    }

    private static void decorateWithIdAttribute(
        EntityType entityType,
        NumericType type
    ) {
        DataMember id = newDataMemberBuilder()
            .withName(entityType.getName() + "ID")
            .withDataType(type)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        useEntityType(entityType).withAttributes(id).build();
    }

    @Test
    public void testGetCopyContainersTreeChildren() throws Exception {
        // Create a model with packages, TransferObjectTypes with views/forms, and nested containers
        hu.blackbelt.judo.meta.esm.namespace.Package pkg1 =
            hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder()
                .withName("pkg1")
                .build();

        hu.blackbelt.judo.meta.esm.namespace.Package pkg2 =
            hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder()
                .withName("pkg2")
                .build();

        // Create nested containers (groups) for the view
        Group innerGroup = newGroupBuilder()
            .withName("innerGroup")
            .withLabel("Inner Group")
            .build();

        Group outerGroup = newGroupBuilder()
            .withName("outerGroup")
            .withLabel("Outer Group")
            .withComponents(innerGroup)
            .build();

        // Create TransferObjectView with components
        TransferObjectView view = newTransferObjectViewBuilder()
            .withName("testView")
            .withComponents(outerGroup)
            .build();

        // Create nested containers for the form
        Group formInnerGroup = newGroupBuilder()
            .withName("formInnerGroup")
            .withLabel("Form Inner Group")
            .build();

        Group formOuterGroup = newGroupBuilder()
            .withName("formOuterGroup")
            .withLabel("Form Outer Group")
            .withComponents(formInnerGroup)
            .build();

        // Create TransferObjectForm with components
        TransferObjectForm form = newTransferObjectFormBuilder()
            .withName("testForm")
            .withComponents(formOuterGroup)
            .build();

        // Create TransferObjectType with view and form
        TransferObjectType tot1 = newTransferObjectTypeBuilder()
            .withName("TOT1")
            .withView(view)
            .withForm(form)
            .build();

        // Create TransferObjectType without view/form (to test null handling)
        TransferObjectType tot2 = newTransferObjectTypeBuilder()
            .withName("TOT2")
            .build();

        // Add tot1 to pkg1, tot2 to pkg2
        pkg1.getElements().add(tot1);
        pkg2.getElements().add(tot2);

        Model model = newModelBuilder()
            .withName("TestModel")
            .withElements(pkg1, pkg2)
            .build();

        esmModel.addContent(model);

        // Test 1: Model (Namespace) should return its elements (packages)
        List<org.eclipse.emf.ecore.EObject> modelChildren =
            EsmUtils.getCopyContainersTreeChildren(model);
        assertEquals(
            2,
            modelChildren.size(),
            "Model should have 2 child packages"
        );
        assertTrue(
            modelChildren.contains(pkg1),
            "Model children should contain pkg1"
        );
        assertTrue(
            modelChildren.contains(pkg2),
            "Model children should contain pkg2"
        );

        // Test 2: Package (Namespace) should return its elements
        List<org.eclipse.emf.ecore.EObject> pkg1Children =
            EsmUtils.getCopyContainersTreeChildren(pkg1);
        assertEquals(1, pkg1Children.size(), "pkg1 should have 1 child (tot1)");
        assertTrue(
            pkg1Children.contains(tot1),
            "pkg1 children should contain tot1"
        );

        // Test 3: TransferObjectType with view and form should return both
        List<org.eclipse.emf.ecore.EObject> tot1Children =
            EsmUtils.getCopyContainersTreeChildren(tot1);
        assertEquals(
            2,
            tot1Children.size(),
            "tot1 should have 2 children (view and form)"
        );
        assertTrue(
            tot1Children.contains(view),
            "tot1 children should contain view"
        );
        assertTrue(
            tot1Children.contains(form),
            "tot1 children should contain form"
        );

        // Test 4: TransferObjectType without view/form should return empty list
        List<org.eclipse.emf.ecore.EObject> tot2Children =
            EsmUtils.getCopyContainersTreeChildren(tot2);
        assertEquals(
            0,
            tot2Children.size(),
            "tot2 should have no children (null view and form)"
        );

        // Test 5: TransferObjectView (Container) should return its components
        List<org.eclipse.emf.ecore.EObject> viewChildren =
            EsmUtils.getCopyContainersTreeChildren(view);
        assertEquals(
            1,
            viewChildren.size(),
            "view should have 1 child (outerGroup)"
        );
        assertTrue(
            viewChildren.contains(outerGroup),
            "view children should contain outerGroup"
        );

        // Test 6: TransferObjectForm (Container) should return its components
        List<org.eclipse.emf.ecore.EObject> formChildren =
            EsmUtils.getCopyContainersTreeChildren(form);
        assertEquals(
            1,
            formChildren.size(),
            "form should have 1 child (formOuterGroup)"
        );
        assertTrue(
            formChildren.contains(formOuterGroup),
            "form children should contain formOuterGroup"
        );

        // Test 7: Group (Container) should return its components
        List<org.eclipse.emf.ecore.EObject> outerGroupChildren =
            EsmUtils.getCopyContainersTreeChildren(outerGroup);
        assertEquals(
            1,
            outerGroupChildren.size(),
            "outerGroup should have 1 child (innerGroup)"
        );
        assertTrue(
            outerGroupChildren.contains(innerGroup),
            "outerGroup children should contain innerGroup"
        );

        // Test 8: innerGroup (Container with no components) should return empty list
        List<org.eclipse.emf.ecore.EObject> innerGroupChildren =
            EsmUtils.getCopyContainersTreeChildren(innerGroup);
        assertEquals(
            0,
            innerGroupChildren.size(),
            "innerGroup should have no children"
        );

        // Test 9: SwitchView (TabBar) should return its tabs
        Group tab1 = newGroupBuilder()
            .withName("tab1")
            .withLabel("Tab 1")
            .build();
        Group tab2 = newGroupBuilder()
            .withName("tab2")
            .withLabel("Tab 2")
            .build();
        TabBar tabBar = newTabBarBuilder()
            .withName("tabBar")
            .withTabs(tab1, tab2)
            .build();

        List<org.eclipse.emf.ecore.EObject> tabBarChildren =
            EsmUtils.getCopyContainersTreeChildren(tabBar);
        assertEquals(2, tabBarChildren.size(), "tabBar should have 2 tabs");
        assertTrue(
            tabBarChildren.contains(tab1),
            "tabBar children should contain tab1"
        );
        assertTrue(
            tabBarChildren.contains(tab2),
            "tabBar children should contain tab2"
        );
    }

    @Test
    void testOperationFormGetDisplayLabelInsideActionGroup() throws Exception {
        // This test verifies that getDisplayLabel() works correctly for OperationForm
        // when it's contained inside an ActionGroup

        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(124)
            .build();

        DataMember attrName = newDataMemberBuilder()
            .withName("attrName")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();

        Operation operation1 = newOperationBuilder()
            .withName("operation1")
            .withOperationType(OperationType.INSTANCE)
            .withBody("// no body")
            .withBinding("")
            .build();

        EntityType entity = newEntityTypeBuilder()
            .withName("Entity")
            .withAttributes(attrName)
            .withOperations(operation1)
            .build();
        useEntityType(entity)
            .withMapping(newMappingBuilder().withTarget(entity).build())
            .build();

        OperationForm opForm1 = newOperationFormBuilder()
            .withName(operation1.getName())
            .withOperation(operation1.getName())
            .withLabel("Op1")
            .build();

        ActionGroup actionGroup1 = newActionGroupBuilder()
            .withName("actionGroup1")
            .withLabel("Actions 1")
            .withActions(opForm1)
            .build();

        entity.setView(
            newTransferObjectViewBuilder()
                .withName("EntityView")
                .withComponents(
                    newDataFieldBuilder()
                        .withName("attrName")
                        .withDataFeature(attrName)
                        .build(),
                    actionGroup1
                )
                .build()
        );

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(Arrays.asList(entity, str))
            .build();

        esmModel.addContent(model);

        // Verify the model is valid
        assertTrue(esmModel.isValid(), "Model should be valid");

        // Test getRoot() traversal through ActionGroup
        VisualElement root = opForm1.getRoot();
        assertNotNull(root, "getRoot() should not return null");
        assertEquals(
            entity.getView(),
            root,
            "getRoot() should return the TransferObjectView"
        );

        // Test getOperationReference()
        var opRef = opForm1.getOperationReference();
        assertNotNull(
            opRef,
            "getOperationReference() should not return null for OperationForm inside ActionGroup"
        );
        assertEquals(
            operation1.getName(),
            opRef.getMember().getName(),
            "getOperationReference() should return the correct operation"
        );

        // Test getDisplayLabel() - this is the main issue being debugged
        String displayLabel = opForm1.getDisplayLabel();
        logger.info("OperationForm.getDisplayLabel() = '{}'", displayLabel);
        logger.info("operation1.getName() = '{}'", operation1.getName());
        logger.info(
            "operation1.getDisplayLabel() = '{}'",
            operation1.getDisplayLabel()
        );
        assertNotNull(displayLabel, "getDisplayLabel() should not return null");
        assertTrue(
            displayLabel.contains(operation1.getName()) ||
                displayLabel.contains(operation1.getDisplayLabel()),
            "getDisplayLabel() should include the operation name. Actual label: " +
                displayLabel
        );

        // Also test getVisualElementDisplayLabel from EsmUtils
        String visualDisplayLabel = EsmUtils.getVisualElementDisplayLabel(
            opForm1
        );
        logger.info(
            "EsmUtils.getVisualElementDisplayLabel() = '{}'",
            visualDisplayLabel
        );
        assertEquals(
            displayLabel,
            visualDisplayLabel,
            "getVisualElementDisplayLabel should return the same as getDisplayLabel"
        );
    }

    // ========== Add Page Tests ==========

    @Test
    public void testAddViewCreatesWhenNull() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .build();

        assertNull(trObj.getView());

        TransferObjectView view = EsmUtils.addView(trObj);

        assertNotNull(view);
        assertSame(view, trObj.getView());
        assertEquals("MyType_View_Edit", view.getName());
        assertEquals("MyType View / Edit", view.getLabel());
        assertEquals(Layout.VERTICAL, view.getLayout());
    }

    @Test
    public void testAddViewReturnsExistingWhenNotNull() {
        TransferObjectView existingView = newTransferObjectViewBuilder()
            .withName("existingView")
            .withLabel("Existing View")
            .build();
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .withView(existingView)
            .build();

        TransferObjectView result = EsmUtils.addView(trObj);

        assertSame(existingView, result);
        assertEquals("existingView", result.getName());
    }

    @Test
    public void testAddViewWithNullTypeName() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .build();

        TransferObjectView view = EsmUtils.addView(trObj);

        assertNotNull(view);
        assertEquals("View_Edit", view.getName());
        assertEquals("View / Edit", view.getLabel());
    }

    @Test
    public void testAddFormCreatesWhenNull() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .build();

        assertNull(trObj.getForm());

        TransferObjectForm form = EsmUtils.addForm(trObj);

        assertNotNull(form);
        assertSame(form, trObj.getForm());
        assertEquals("MyType_Form", form.getName());
        assertEquals("MyType Form", form.getLabel());
        assertEquals(Layout.VERTICAL, form.getLayout());
    }

    @Test
    public void testAddFormReturnsExistingWhenNotNull() {
        TransferObjectForm existingForm = newTransferObjectFormBuilder()
            .withName("existingForm")
            .build();
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .withForm(existingForm)
            .build();

        TransferObjectForm result = EsmUtils.addForm(trObj);

        assertSame(existingForm, result);
        assertEquals("existingForm", result.getName());
    }

    @Test
    public void testAddFormWithNullTypeName() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .build();

        TransferObjectForm form = EsmUtils.addForm(trObj);

        assertNotNull(form);
        assertEquals("Form", form.getName());
        assertEquals("Form", form.getLabel());
    }

    @Test
    public void testAddTableCreatesWhenNull() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .build();

        assertNull(trObj.getTable());

        TransferObjectTable table = EsmUtils.addTable(trObj);

        assertNotNull(table);
        assertSame(table, trObj.getTable());
        assertEquals("MyType_Table", table.getName());
        assertEquals("MyType Table", table.getLabel());
    }

    @Test
    public void testAddTableReturnsExistingWhenNotNull() {
        TransferObjectTable existingTable = newTransferObjectTableBuilder()
            .withName("existingTable")
            .build();
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .withTable(existingTable)
            .build();

        TransferObjectTable result = EsmUtils.addTable(trObj);

        assertSame(existingTable, result);
        assertEquals("existingTable", result.getName());
    }

    @Test
    public void testAddTableWithNullTypeName() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .build();

        TransferObjectTable table = EsmUtils.addTable(trObj);

        assertNotNull(table);
        assertEquals("Table", table.getName());
        assertEquals("Table", table.getLabel());
    }

    @Test
    public void testAddAllPagesCreatesAllWhenMissing() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .build();

        EsmUtils.addAllPages(trObj);

        assertNotNull(trObj.getView());
        assertNotNull(trObj.getForm());
        assertNotNull(trObj.getTable());
    }

    @Test
    public void testAddAllPagesPreservesExisting() {
        TransferObjectView existingView = newTransferObjectViewBuilder()
            .withName("existingView")
            .build();
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .withView(existingView)
            .build();

        EsmUtils.addAllPages(trObj);

        assertSame(existingView, trObj.getView());
        assertNotNull(trObj.getForm());
        assertNotNull(trObj.getTable());
    }

    // ========== Empty Page Detection Tests ==========

    @Test
    public void testIsEmptyPageViewWithNoComponents() {
        TransferObjectView view = newTransferObjectViewBuilder()
            .withName("emptyView")
            .build();

        assertTrue(EsmUtils.isEmptyPage(view));
    }

    @Test
    public void testIsEmptyPageViewWithComponents() {
        DataField field = newDataFieldBuilder()
            .withName("field1")
            .build();
        TransferObjectView view = newTransferObjectViewBuilder()
            .withName("nonEmptyView")
            .withComponents(field)
            .build();

        assertFalse(EsmUtils.isEmptyPage(view));
    }

    @Test
    public void testIsEmptyPageFormWithNoComponents() {
        TransferObjectForm form = newTransferObjectFormBuilder()
            .withName("emptyForm")
            .build();

        assertTrue(EsmUtils.isEmptyPage(form));
    }

    @Test
    public void testIsEmptyPageFormWithComponents() {
        DataField field = newDataFieldBuilder()
            .withName("field1")
            .build();
        TransferObjectForm form = newTransferObjectFormBuilder()
            .withName("nonEmptyForm")
            .withComponents(field)
            .build();

        assertFalse(EsmUtils.isEmptyPage(form));
    }

    @Test
    public void testIsEmptyPageTableWithNoColumns() {
        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("emptyTable")
            .build();

        assertTrue(EsmUtils.isEmptyPage(table));
    }

    @Test
    public void testIsEmptyPageTableWithColumns() {
        DataColumn column = newDataColumnBuilder()
            .withName("col1")
            .build();
        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("nonEmptyTable")
            .withColumns(column)
            .build();

        assertFalse(EsmUtils.isEmptyPage(table));
    }

    // ========== Remove Empty Pages Tests ==========

    @Test
    public void testRemoveEmptyPagesFromTransferObjectType() {
        TransferObjectView emptyView = newTransferObjectViewBuilder()
            .withName("emptyView")
            .build();
        DataField field = newDataFieldBuilder()
            .withName("field1")
            .build();
        TransferObjectForm nonEmptyForm = newTransferObjectFormBuilder()
            .withName("nonEmptyForm")
            .withComponents(field)
            .build();
        TransferObjectTable emptyTable = newTransferObjectTableBuilder()
            .withName("emptyTable")
            .build();

        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .withView(emptyView)
            .withForm(nonEmptyForm)
            .withTable(emptyTable)
            .build();

        EsmUtils.removeEmptyPages(trObj);

        assertNull(trObj.getView());
        assertNotNull(trObj.getForm());
        assertNull(trObj.getTable());
    }

    @Test
    public void testRemoveEmptyPagesNullPagesUnchanged() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .build();

        EsmUtils.removeEmptyPages(trObj);

        assertNull(trObj.getView());
        assertNull(trObj.getForm());
        assertNull(trObj.getTable());
    }

    @Test
    public void testRemoveEmptyPagesFromPackage() {
        TransferObjectView emptyView = newTransferObjectViewBuilder()
            .withName("emptyView")
            .build();
        DataColumn column = newDataColumnBuilder()
            .withName("col1")
            .build();
        TransferObjectTable nonEmptyTable = newTransferObjectTableBuilder()
            .withName("nonEmptyTable")
            .withColumns(column)
            .build();

        TransferObjectType trObjA = newTransferObjectTypeBuilder()
            .withName("TypeA")
            .withView(emptyView)
            .build();
        TransferObjectType trObjB = newTransferObjectTypeBuilder()
            .withName("TypeB")
            .withTable(nonEmptyTable)
            .build();

        Model model = newModelBuilder()
            .withName("testModel")
            .withElements(trObjA, trObjB)
            .build();

        esmModel.addContent(model);

        EsmUtils.removeEmptyPages(model);

        assertNull(trObjA.getView());
        assertNotNull(trObjB.getTable());
    }

    @Test
    public void testRemoveEmptyPagesFromModelRecursive() {
        TransferObjectView emptyView1 = newTransferObjectViewBuilder()
            .withName("emptyView1")
            .build();
        TransferObjectForm emptyForm2 = newTransferObjectFormBuilder()
            .withName("emptyForm2")
            .build();

        TransferObjectType trObj1 = newTransferObjectTypeBuilder()
            .withName("Type1")
            .withView(emptyView1)
            .build();
        TransferObjectType trObj2 = newTransferObjectTypeBuilder()
            .withName("Type2")
            .withForm(emptyForm2)
            .build();

        hu.blackbelt.judo.meta.esm.namespace.Package subPkg =
            hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder()
                .withName("subPkg")
                .withElements(trObj2)
                .build();

        Model model = newModelBuilder()
            .withName("testModel")
            .withElements(trObj1, subPkg)
            .build();

        esmModel.addContent(model);

        EsmUtils.removeEmptyPages(model);

        assertNull(trObj1.getView());
        assertNull(trObj2.getForm());
    }

    @Test
    public void testFixTransferUiStillWorksAfterRefactoring() {
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("MyType")
            .build();

        EsmUtils.fixTransferUi(trObj);

        assertNotNull(trObj.getView());
        assertNotNull(trObj.getForm());
        assertNotNull(trObj.getTable());
        assertEquals("MyType_View_Edit", trObj.getView().getName());
        assertEquals("MyType View / Edit", trObj.getView().getLabel());
        assertEquals("MyType_Form", trObj.getForm().getName());
        assertEquals("MyType Form", trObj.getForm().getLabel());
        assertEquals("MyType_Table", trObj.getTable().getName());
        assertEquals("MyType Table", trObj.getTable().getLabel());
    }

    @Test
    public void testFixTransferUiSyncsExistingNames() {
        TransferObjectView existingView = newTransferObjectViewBuilder()
            .withName("oldName_View_Edit")
            .withLabel("oldName View / Edit")
            .build();
        TransferObjectType trObj = newTransferObjectTypeBuilder()
            .withName("NewName")
            .withView(existingView)
            .build();

        EsmUtils.fixTransferUi(trObj);

        assertEquals("NewName_View_Edit", trObj.getView().getName());
        assertEquals("NewName View / Edit", trObj.getView().getLabel());
        assertNotNull(trObj.getForm());
        assertNotNull(trObj.getTable());
    }

    @Test
    public void testAddRelationColumnCreatesAndWires() {
        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(255)
            .build();

        TransferObjectType target = newTransferObjectTypeBuilder()
            .withName("Target")
            .build();

        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
            .withName("items")
            .withTarget(target)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        relation.setBinding(relation);

        TransferObjectType owner = newTransferObjectTypeBuilder()
            .withName("Owner")
            .withRelations(relation)
            .build();

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        owner.setTable(table);

        RelationColumn result = EsmUtils.addRelationColumn(table, relation);

        assertNotNull(result);
        assertTrue(table.getColumns().contains(result));
        assertSame(relation, result.getRelationFeature().getMember());
        assertEquals("Items", result.getLabel());
    }

    @Test
    public void testAddRelationColumnMultipleCalls() {
        TransferObjectType target1 = newTransferObjectTypeBuilder()
            .withName("Target1")
            .build();
        TransferObjectType target2 = newTransferObjectTypeBuilder()
            .withName("Target2")
            .build();

        OneWayRelationMember rel1 = newOneWayRelationMemberBuilder()
            .withName("items")
            .withTarget(target1)
            .withRelationKind(RelationKind.AGGREGATION)
            .build();
        rel1.setBinding(rel1);

        OneWayRelationMember rel2 = newOneWayRelationMemberBuilder()
            .withName("details")
            .withTarget(target2)
            .withRelationKind(RelationKind.COMPOSITION)
            .build();
        rel2.setBinding(rel2);

        TransferObjectType owner = newTransferObjectTypeBuilder()
            .withName("Owner")
            .withRelations(rel1, rel2)
            .build();

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        owner.setTable(table);

        RelationColumn col1 = EsmUtils.addRelationColumn(table, rel1);
        RelationColumn col2 = EsmUtils.addRelationColumn(table, rel2);

        assertEquals(2, table.getColumns().size());
        assertTrue(table.getColumns().contains(col1));
        assertTrue(table.getColumns().contains(col2));
    }

    @Test
    public void testGetAvailableRelationColumnMembersFiltersCorrectly() {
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

        List<RelationFeature> result = EsmUtils.getAvailableRelationColumnMembers(relationColumn);

        assertEquals(2, result.size());
        assertTrue(result.contains(aggCollection));
        assertTrue(result.contains(compCollection));
        assertFalse(result.contains(assocCollection));
        assertFalse(result.contains(aggSingle));
    }

    @Test
    public void testGetAvailableRelationColumnDataFeaturesReturnsTargetMembers() {
        StringType str = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(255)
            .build();

        DataMember attr1 = newDataMemberBuilder()
            .withName("name")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();
        DataMember attr2 = newDataMemberBuilder()
            .withName("description")
            .withDataType(str)
            .withMemberType(MemberType.STORED)
            .build();

        TransferObjectType target = newTransferObjectTypeBuilder()
            .withName("Target")
            .withAttributes(attr1, attr2)
            .build();

        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
            .withName("items")
            .withTarget(target)
            .withRelationKind(RelationKind.AGGREGATION)
            .withUpper(-1)
            .build();
        relation.setBinding(relation);

        TransferObjectType owner = newTransferObjectTypeBuilder()
            .withName("Owner")
            .withRelations(relation)
            .build();

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        owner.setTable(table);

        RelationColumn relationColumn = UiFactory.eINSTANCE.createRelationColumn();
        relationColumn.setRelationFeature(relation);
        table.getColumns().add(relationColumn);

        List<DataMember> result = EsmUtils.getAvailableRelationColumnDataFeatures(relationColumn);

        assertEquals(2, result.size());
        assertTrue(result.contains(attr1));
        assertTrue(result.contains(attr2));
    }

    @Test
    public void testGetAvailableRelationColumnDataFeaturesNullRelationFeature() {
        TransferObjectType owner = newTransferObjectTypeBuilder()
            .withName("Owner")
            .build();

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        owner.setTable(table);

        RelationColumn relationColumn = UiFactory.eINSTANCE.createRelationColumn();
        table.getColumns().add(relationColumn);

        List<DataMember> result = EsmUtils.getAvailableRelationColumnDataFeatures(relationColumn);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetAvailableRelationColumnDataFeaturesNullTarget() {
        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
            .withName("items")
            .withRelationKind(RelationKind.AGGREGATION)
            .withUpper(-1)
            .build();
        relation.setBinding(relation);

        TransferObjectType owner = newTransferObjectTypeBuilder()
            .withName("Owner")
            .withRelations(relation)
            .build();

        TransferObjectTable table = newTransferObjectTableBuilder()
            .withName("table")
            .build();
        owner.setTable(table);

        RelationColumn relationColumn = UiFactory.eINSTANCE.createRelationColumn();
        relationColumn.setRelationFeature(relation);
        table.getColumns().add(relationColumn);

        List<DataMember> result = EsmUtils.getAvailableRelationColumnDataFeatures(relationColumn);

        assertTrue(result.isEmpty());
    }
}
