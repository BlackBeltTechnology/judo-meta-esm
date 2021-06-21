package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newClaimBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.useActorType;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTwoWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useEntityType;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useTransferObjectType;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.*;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.util.builder.OneWayRelationMemberBuilder;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.Type;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EsmUtilsTest {

    private static final Logger logger = LoggerFactory.getLogger(EsmUtilsTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;
    private EsmUtils esmUtils;

    private void runEpsilon() throws Exception {
        try {
            logger.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
            Assertions.assertTrue(esmModel.isValid());
            EsmEpsilonValidator.validateEsm(new Slf4jLog(), esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    Collections.emptyList(), Collections.emptyList());
        } catch (EvlScriptExecutionException ex) {
            logger.error("EVL failed", ex);
            logger.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            logger.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
        }
    }
    
    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
        esmUtils = new EsmUtils();
    }

    @Test
    void testGetInheritedOperationImplementationsByName() throws Exception {

        final String operationName = "operation";
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        Operation operation0 = newOperationBuilder().withName(operationName)
                .withOperationType(OperationType.ABSTRACT)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(false)
                .build();
        EntityType base = newEntityTypeBuilder().withName("baseMapping")
                .withOperations(operation0)
                .withAbstract_(true)
                .build();
        base.setMapping(newMappingBuilder().withTarget(base).build());
        decorateWithIdAttribute(base, numeric);

        Operation operation1 = newOperationBuilder().withName(operationName)
                .withBody("//todo")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .build();
        EntityType parent1 = newEntityTypeBuilder().withName("parentMapping1").withOperations(operation1).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());

        Operation operation2 = newOperationBuilder().withName(operationName)
                .withBody("//todo")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .build();
        EntityType parent2 = newEntityTypeBuilder().withName("parentMapping2").withOperations(operation2).build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());

        parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
        parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());

        Operation operation3 = newOperationBuilder().withName(operationName)
                .withBody("//todo")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .build();
        
        EntityType child = newEntityTypeBuilder().withName("mapping").withOperations(operation3).build();
        child.setMapping(newMappingBuilder().withTarget(child).build());

        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent1).build());
        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent2).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(base, child, parent1, parent2, numeric)).build();

        esmModel.addContent(m);
        
        runEpsilon();
        EList<Operation> inheritedNonAbstractOperationsByName = EsmUtils.getInheritedNonAbstractOperationsByName(child, operationName);
        assertEquals(2, inheritedNonAbstractOperationsByName.size());
    }
    
    @Test
    void testGetUnboundRequiredFeaturesOfMappingTarget() throws Exception {
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        
        EntityType order = newEntityTypeBuilder().withName("order").build();
        order.setMapping(newMappingBuilder().withTarget(order).build());
        decorateWithIdAttribute(order, numeric);
        
        EntityType orderDetailBase = newEntityTypeBuilder().withName("orderDetailBase").build();
        orderDetailBase.setMapping(newMappingBuilder().withTarget(orderDetailBase).build());
        decorateWithIdAttribute(orderDetailBase, numeric);
        
        EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail")
                .withGeneralizations(newGeneralizationBuilder().withTarget(orderDetailBase)).build();
        orderDetail.setMapping(newMappingBuilder().withTarget(orderDetail).build());
        
        EntityType product = newEntityTypeBuilder().withName("product").build();
        product.setMapping(newMappingBuilder().withTarget(product).build());
        decorateWithIdAttribute(product, numeric);
        
        TransferObjectType orderInfo = newTransferObjectTypeBuilder().withName("orderInfo").withMapping(newMappingBuilder().withTarget(order).build()).build();
        TransferObjectType orderItemBase = newTransferObjectTypeBuilder().withName("orderItemBase").withMapping(newMappingBuilder().withTarget(orderDetailBase).build()).build();
        TransferObjectType orderItem = newTransferObjectTypeBuilder().withName("orderItem")
                .withGeneralizations(newGeneralizationBuilder().withTarget(orderItemBase).build())
                .withMapping(newMappingBuilder().withTarget(orderDetail).build()).build();
        
        TransferObjectType productInfo = newTransferObjectTypeBuilder().withName("productInfo").withMapping(newMappingBuilder().withTarget(product).build()).build();
        
        DataMember unitPrice = newDataMemberBuilder().withName("unitPrice").withDataType(numeric).withMemberType(MemberType.STORED).withRequired(true).build();
        unitPrice.setBinding(unitPrice);
        orderDetailBase.getAttributes().add(unitPrice);
        
        DataMember quantity = newDataMemberBuilder().withName("quantity").withDataType(numeric).withMemberType(MemberType.STORED).withRequired(true).build();
        quantity.setBinding(quantity);
        orderDetail.getAttributes().add(quantity);

        DataMember quantityWithDefault = newDataMemberBuilder().withName("quantityWithDefault").withDataType(numeric)
                .withMemberType(MemberType.STORED).withRequired(true)
                .withDefaultExpression("5")
                .build();
        quantityWithDefault.setBinding(quantityWithDefault);
        orderDetail.getAttributes().add(quantityWithDefault);
        
        OneWayRelationMember details = newOneWayRelationMemberBuilder().withName("details").withTarget(orderDetail).withRelationKind(RelationKind.COMPOSITION).build();
        details.setBinding(details);
        order.getRelations().add(details);
        
        OneWayRelationMember products = newOneWayRelationMemberBuilder().withName("products").withTarget(product)
                .withLower(1).withUpper(1).build();
        products.setBinding(products);
        orderDetail.getRelations().add(products);
        
        OneWayRelationMember items = newOneWayRelationMemberBuilder().withName("items").withTarget(orderItem)
                .withMemberType(MemberType.MAPPED)
                .withBinding(details)
                .withRelationKind(RelationKind.AGGREGATION)
                .withCreateable(true)
                .build();
        orderInfo.getRelations().add(items);
        
        DataMember boundUnitPrice = newDataMemberBuilder().withName("boundUnitPrice")
                .withMemberType(MemberType.MAPPED)
                .withBinding(unitPrice)
                .withDataType(numeric).withRequired(true).build();
        orderItem.getAttributes().add(boundUnitPrice);
        
        DataMember boundQuantity = newDataMemberBuilder().withName("boundQuantity")
                .withMemberType(MemberType.MAPPED)
                .withBinding(quantity)
                .withDataType(numeric).withRequired(true).build();
        orderItem.getAttributes().add(boundQuantity);
        
        OneWayRelationMember productInfos = newOneWayRelationMemberBuilder().withName("products").withTarget(productInfo)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withBinding(products)
                .withLower(1).withUpper(1).build();
        orderItem.getRelations().add(productInfos);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                numeric, order, orderDetail, product, orderInfo, orderItem, orderItemBase, orderDetailBase, productInfo
                )).build();
        
        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon();
        Set<String> actual = EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(orderItem);
        Set<String> expected = new HashSet<>();
        assertTrue(actual.isEmpty());
        assertEquals(expected, actual);
    }

    @Test
    void testgetAllDescendantsOfTransferObjectType() throws Exception {
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        
        EntityType e1 = newEntityTypeBuilder().withName("E1").build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        decorateWithIdAttribute(e1, numeric);
        EntityType e2 = newEntityTypeBuilder().withName("E2").withGeneralizations(newGeneralizationBuilder().withTarget(e1).build()).build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());
        decorateWithIdAttribute(e2, numeric);
        EntityType e5 = newEntityTypeBuilder().withName("E5").withGeneralizations(newGeneralizationBuilder().withTarget(e2).build()).build();
        e5.setMapping(newMappingBuilder().withTarget(e5).build());
        decorateWithIdAttribute(e5, numeric);
        EntityType e6 = newEntityTypeBuilder().withName("E6").build();
        e6.setMapping(newMappingBuilder().withTarget(e6).build());
        decorateWithIdAttribute(e6, numeric);
        EntityType e7 = newEntityTypeBuilder().withName("E7").withGeneralizations(newGeneralizationBuilder().withTarget(e6).build()).build();
        e7.setMapping(newMappingBuilder().withTarget(e7).build());
        decorateWithIdAttribute(e7, numeric);

        TransferObjectType t1 = newTransferObjectTypeBuilder().withName("T1").build();
        t1.setMapping(newMappingBuilder().withTarget(e1).build());
        TransferObjectType t2 = newTransferObjectTypeBuilder().withName("T2").withGeneralizations(newGeneralizationBuilder().withTarget(t1).build()).build();
        t2.setMapping(newMappingBuilder().withTarget(e2).build());
        TransferObjectType t5 = newTransferObjectTypeBuilder().withName("T5").withGeneralizations(newGeneralizationBuilder().withTarget(t2).build()).build();
        t5.setMapping(newMappingBuilder().withTarget(e5).build());
        TransferObjectType t6 = newTransferObjectTypeBuilder().withName("T6").build();
        t6.setMapping(newMappingBuilder().withTarget(e6).build());
        TransferObjectType t7 = newTransferObjectTypeBuilder().withName("T7").withGeneralizations(newGeneralizationBuilder().withTarget(t6).build()).build();
        t7.setMapping(newMappingBuilder().withTarget(e7).build());
        
        Model m = newModelBuilder().withName("M").withElements(e1,e2,e5,e6,e7,t1,t2,t5,t6,t7,numeric).build();
        
        esmModel.addContent(m);
        
        runEpsilon();
        
        Set<TransferObjectType> descentantsE1 = esmUtils.getAllDescendantsOfTransferObjectType(e1);
        assertEquals(2, descentantsE1.size());
        assertTrue(descentantsE1.contains(e2));
        assertTrue(descentantsE1.contains(e5));
        
        Set<TransferObjectType> descentantsT1 = esmUtils.getAllDescendantsOfTransferObjectType(t1);
        assertEquals(2, descentantsT1.size());
        assertTrue(descentantsT1.contains(t2));
        assertTrue(descentantsT1.contains(t5));
        
        Set<TransferObjectType> descentantsE2 = esmUtils.getAllDescendantsOfTransferObjectType(e2);
        assertEquals(1, descentantsE2.size());
        assertTrue(descentantsE2.contains(e5));
        
        Set<TransferObjectType> descentantsT2 = esmUtils.getAllDescendantsOfTransferObjectType(t2);
        assertEquals(1, descentantsT2.size());
        assertTrue(descentantsT2.contains(t5));
        
        Set<TransferObjectType> descentantsE5 = esmUtils.getAllDescendantsOfTransferObjectType(e5);
        assertTrue(descentantsE5.isEmpty());
        
        Set<TransferObjectType> descentantsT5 = esmUtils.getAllDescendantsOfTransferObjectType(t5);
        assertTrue(descentantsT5.isEmpty());
        
        Set<TransferObjectType> descentantsE6 = esmUtils.getAllDescendantsOfTransferObjectType(e6);
        assertEquals(1, descentantsE6.size());
        assertTrue(descentantsE6.contains(e7));
        
        Set<TransferObjectType> descentantsT6 = esmUtils.getAllDescendantsOfTransferObjectType(t6);
        assertEquals(1, descentantsT6.size());
        assertTrue(descentantsT6.contains(t7));
    }
    
    @Test
    public void testGetAllOperations() throws Exception {
        
        Model model = createSimpleOrderModelUtilsTesting();
        
        esmModel.addContent(model);
        
        Optional<TransferObjectType> intOrder = EsmUtils.getAllContents(model,TransferObjectType.class).filter(t -> t.getName().equals("InternationalOrder")).findAny();
        assertEquals(0, intOrder.get().getOperations().size());
        
        EList<Operation> ops = EsmUtils.getAllOperations(intOrder.get());
        assertEquals(0, intOrder.get().getOperations().size());
        assertEquals(2, ops.size());
        
        Optional<Operation> archive = EsmUtils.getAllContents(model,Operation.class).filter(o -> o.getName().equals("archive")).findAny();
        assertTrue(ops.contains(archive.get()));
        
        Optional<Operation> returnDamaged = EsmUtils.getAllContents(model,Operation.class).filter(o -> o.getName().equals("returnDamagedItems")).findAny();
        assertTrue(ops.contains(returnDamaged.get()));
    }
    
    public static Model createSimpleOrderModelUtilsTesting() {
        EntityType order = newEntityTypeBuilder()
                .withName("Order")
                .build();
        order.setMapping(newMappingBuilder().withTarget(order).build());

        EntityType internationalOrder = newEntityTypeBuilder().withName("InternationalOrder")
                .withGeneralizations(newGeneralizationBuilder().withTarget(order).build())
                .build();
        internationalOrder.setMapping(newMappingBuilder().withTarget(internationalOrder).build());
        
        EntityType returnedItem = newEntityTypeBuilder().withName("ReturnedItem")
                .build();
        returnedItem.setMapping(newMappingBuilder().withTarget(returnedItem).build());
        
        EntityType donatedItem = newEntityTypeBuilder().withName("DonatedItem")
                .build();
        donatedItem.setMapping(newMappingBuilder().withTarget(donatedItem).build());
        
        ActorType actor = newActorTypeBuilder().withRealm("public").withKind(ActorKind.HUMAN).build();
        
        Access access = newAccessBuilder().withName("order").withCreateable(true).withUpdateable(true).withTarget(internationalOrder).withUpper(-1).build();
        ActorType systemActor = newActorTypeBuilder().withRealm("system").withKind(ActorKind.SYSTEM).withAccesses(access).build();
        
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("OrderApplication")
                .withActorType(actor)
                .build();
        
        Operation archiveOperation = newOperationBuilder().withName("archive")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .build();
        
        useEntityType(order).withOperations(archiveOperation).build();
        
        Operation returnDamagedItemsOperation = newOperationBuilder().withName("returnDamagedItems")
                .withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(returnedItem).withLower(1).withUpper(1).build())
                .withBinding("")
                .build();
        
        useEntityType(order).withOperations(returnDamagedItemsOperation).build();
        
        Operation donateOperation = newOperationBuilder().withName("donate")
                .withOperationType(OperationType.INSTANCE)
                .withInput(
                        newParameterBuilder().withName("input").withTarget(order)
                        .withLower(0).withUpper(-1).build())
                .withOutput(
                        newParameterBuilder().withName("output").withTarget(donatedItem)
                        .withLower(0).withUpper(-1).build())
                .withBinding("")
                .build();
        
        useEntityType(returnedItem).withOperations(donateOperation).build();
        
        OneWayRelationMember applicationIntOrders = newOneWayRelationMemberBuilder()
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
        useTransferObjectType(application).withRelations(applicationIntOrders).build();
        
        OneWayRelationMember applicationOrders = newOneWayRelationMemberBuilder()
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
        useTransferObjectType(application).withRelations(applicationOrders).build();
        
        Model model = newModelBuilder()
                .withName("SimpleOrder")
                .withElements(order,internationalOrder,returnedItem,donatedItem,application,actor,systemActor)
                .build();
        
        return model;
    }
    
    @Test
    public void testIsInputOrOutputTypeAndIsExposedByHumanOrSystemActorKind() throws Exception {
        
        Model model = createSimpleOrderModelUtilsTesting();
        
        esmModel.addContent(model);
        
        TransferObjectType order = EsmUtils.getAllContents(model,TransferObjectType.class).filter(t -> t.getName().equals("Order")).findAny().get();
        assertTrue(esmUtils.isExposedByHumanActorKind(order));
        assertTrue(esmUtils.isUiInputType(order));
        assertFalse(esmUtils.isUiOutputType(order));
        
        TransferObjectType donatedItem = EsmUtils.getAllContents(model,TransferObjectType.class).filter(t -> t.getName().equals("DonatedItem")).findAny().get();
        assertTrue(esmUtils.isExposedByHumanActorKind(donatedItem));
        assertTrue(esmUtils.isUiOutputType(donatedItem));
        assertFalse(esmUtils.isUiInputType(donatedItem));
        
        TransferObjectType intOrder = EsmUtils.getAllContents(model,TransferObjectType.class).filter(t -> t.getName().equals("InternationalOrder")).findAny().get();
        assertTrue(esmUtils.isExposedBySystemActorKind(intOrder));
    }

    @Test
    public void testIsGetTemplateSupported() throws Exception {

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();

        TransferObjectType t0 = newTransferObjectTypeBuilder().withName("t0").build();
        EntityType e0 = newEntityTypeBuilder().withName("e0").build();
        useEntityType(e0).withMapping(newMappingBuilder().withTarget(e0).build()).build();
        useTransferObjectType(t0).withMapping(newMappingBuilder().withTarget(e0).build()).build();

        TransferObjectType t1 = newTransferObjectTypeBuilder().withName("t1").build();
        EntityType e1 = newEntityTypeBuilder().withName("e1").build();
        useEntityType(e1).withMapping(newMappingBuilder().withTarget(e1).build()).build();
        useTransferObjectType(t1).withMapping(newMappingBuilder().withTarget(e1).build()).build();

        TransferObjectType t2 = newTransferObjectTypeBuilder().withName("t2").withGeneralizations(newGeneralizationBuilder().withTarget(t1).build()).build();
        EntityType e2 = newEntityTypeBuilder().withName("e2").withGeneralizations(newGeneralizationBuilder().withTarget(e1).build()).build();
        useEntityType(e2).withMapping(newMappingBuilder().withTarget(e2).build()).build();
        useTransferObjectType(t2).withMapping(newMappingBuilder().withTarget(e2).build()).build();

        OneWayRelationMember r0 = newOneWayRelationMemberBuilder().withName("r0").withLower(0).withUpper(1)
                .withTarget(e1).withMemberType(MemberType.STORED)
                .withCreateable(true).build();
        useEntityType(e0).withRelations(r0).build();

        OneWayRelationMember r1 = newOneWayRelationMemberBuilder().withName("r1").withLower(0).withUpper(-1)
                .withTarget(t1)
                .withMemberType(MemberType.MAPPED)
                .withBinding(r0)
                .withDefaultExpression("test::e1")
                .withCreateable(true)
                .build();
        useTransferObjectType(t0).withRelations(r1).build();

        Model model = newModelBuilder()
                .withName("test")
                .withElements(numeric,t0,t1,t2,e0,e1,e2)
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
        
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        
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
        
        Operation op1 = newOperationBuilder().withName("operation1").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op2 = newOperationBuilder().withName("operation2").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op3 = newOperationBuilder().withName("operation3").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
        Operation op4 = newOperationBuilder().withName("operation4").withBinding("").withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo").build();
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
        useEntityType(e1).withRelations(relation1, relation2, relation3, relation4).build();
        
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
        useEntityType(e1).withAttributes(attribute1, attribute2, attribute3, attribute4).build();
        
        DataMember attribute = newDataMemberBuilder()
                .withName("attribute")
                .withMemberType(MemberType.STORED)
                .withDataType(str)
                .build();
        useEntityType(e2).withAttributes(attribute).build();
        
        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder().withName(relation1.getName())
                .withLabel(relation1.getName().toUpperCase()).withRelationFeature(relation1).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute.getName())
                    .withVisible(true).withDataFeature(attribute).build())
                .withTargetDefinedTabular(false).build();
        TabularReferenceField tabular2 = newTabularReferenceFieldBuilder().withName(relation2.getName())
                .withLabel(relation2.getName().toUpperCase()).withRelationFeature(relation2).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute.getName())
                    .withVisible(true).withDataFeature(attribute).build())
                .withTargetDefinedTabular(false).build();
        TabularReferenceField tabular3 = newTabularReferenceFieldBuilder().withName(relation3.getName())
                .withLabel(relation3.getName().toUpperCase()).withRelationFeature(relation3).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute.getName())
                    .withVisible(true).withDataFeature(attribute).build())
                .withTargetDefinedTabular(false).build();
        TabularReferenceField tabular4 = newTabularReferenceFieldBuilder().withName(relation4.getName())
                .withLabel(relation4.getName().toUpperCase()).withRelationFeature(relation4).withCol(12)
                .withColumns(newDataColumnBuilder().withName(attribute.getName())
                    .withVisible(true).withDataFeature(attribute).build())
                .withTargetDefinedTabular(false).build();
        
        DataField dataField1 = newDataFieldBuilder().withName(attribute1.getName()+ "Field").withDataFeature(attribute1).build();
        DataField dataField2 = newDataFieldBuilder().withName(attribute2.getName()+ "Field").withDataFeature(attribute2).build();
        DataField dataField3 = newDataFieldBuilder().withName(attribute3.getName()+ "Field").withDataFeature(attribute3).build();
        DataField dataField4 = newDataFieldBuilder().withName(attribute4.getName()+ "Field").withDataFeature(attribute4).build();
        
        OperationForm opForm1 = newOperationFormBuilder().withName(op1.getName()).withOperation(op1.getName()).build();
        OperationForm opForm2 = newOperationFormBuilder().withName(op2.getName()).withOperation(op2.getName()).build();
        OperationForm opForm3 = newOperationFormBuilder().withName(op3.getName()).withOperation(op3.getName()).build();
        OperationForm opForm4 = newOperationFormBuilder().withName(op4.getName()).withOperation(op4.getName()).build();
        
        TransferObjectForm form = newTransferObjectFormBuilder()
                .withName(e1.getName() + "Form")
                .withFrame(false)
                .withComponents(dataField1,
                        newGroupBuilder().withName("g1").withComponents(
                                newGroupBuilder().withName("g2").withComponents(
                                        dataField2,
                                        tabular1
                                        ).build(),
                                opForm1,
                                tabular2
                                ).build(),
                        opForm2)
                .build();
        useEntityType(e1).withForm(form).build();
        
        TransferObjectView view = newTransferObjectViewBuilder()
                .withName(e1.getName() + "View")
                .withFrame(false)
                .withComponents(opForm4,
                        newGroupBuilder().withName("g1").withComponents(tabular3,
                                dataField3,
                                opForm3
                                ).build(),
                        newGroupBuilder().withName("g2").withComponents(
                                newGroupBuilder().withName("g3").withComponents(
                                        dataField4
                                        ).build(),
                                tabular4
                                ).build())
                .build();
        useEntityType(e1).withView(view).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(e1, e2, str).build();
        
        esmModel.addContent(model);
        
        Set<DataField> expectedDataFieldsForm = ImmutableSet.of(dataField1, dataField2);
        Set<ReferenceField> expectedReferenceFieldsForm = ImmutableSet.of(tabular1, tabular2);
        Set<OperationForm> expectedOperationFormsForm = ImmutableSet.of(opForm1, opForm2);
        
        Set<DataField> expectedDataFieldsView = ImmutableSet.of(dataField3, dataField4);
        Set<ReferenceField> expectedReferenceFieldsView = ImmutableSet.of(tabular3, tabular4);
        Set<OperationForm> expectedOperationFormsView = ImmutableSet.of(opForm3, opForm4);
        
        Set<DataField> dataFields1 = EsmUtils.getAllDataFieldsOfContainer(form);
        Set<DataField> dataFields2 = EsmUtils.getAllDataFieldsOfContainer(view);
        Set<ReferenceField> referenceFields1 = EsmUtils.getAllReferenceFieldsOfContainer(form);
        Set<ReferenceField> referenceFields2 = EsmUtils.getAllReferenceFieldsOfContainer(view);
        Set<OperationForm> operationForms1 = EsmUtils.getAllOperationFormsOfContainer(form);
        Set<OperationForm> operationForms2 = EsmUtils.getAllOperationFormsOfContainer(view);
        
        assertTrue(dataFields1.containsAll(expectedDataFieldsForm));
        assertTrue(dataFields2.containsAll(expectedDataFieldsView));
        assertTrue(referenceFields1.containsAll(expectedReferenceFieldsForm));
        assertTrue(referenceFields2.containsAll(expectedReferenceFieldsView));
        assertTrue(operationForms1.containsAll(expectedOperationFormsForm));
        assertTrue(operationForms2.containsAll(expectedOperationFormsView));
    }

    @Test
    public void testIsAggregatedByInputType() throws Exception {

        TransferObjectType type1 = newTransferObjectTypeBuilder().withName("type1").build();
        TransferObjectType type1child = newTransferObjectTypeBuilder().withName("type1child").withGeneralizations(newGeneralizationBuilder().withTarget(type1).build()).build();
        TransferObjectType type2 = newTransferObjectTypeBuilder().withName("type2").build();

        EntityType entity1 = newEntityTypeBuilder().withName("entity1").build();
        entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
        TransferObjectType mapping1 = newTransferObjectTypeBuilder().withName("mapping1")
                .withMappedEntity(entity1).build();

        EntityType entity2 = newEntityTypeBuilder().withName("entity2").build();
        entity2.setMapping(newMappingBuilder().withTarget(entity2).build());
        TransferObjectType mapping2 = newTransferObjectTypeBuilder().withName("mapping2")
                .withMappedEntity(entity2).build();

        EntityType entity3 = newEntityTypeBuilder().withName("entity3").build();
        entity3.setMapping(newMappingBuilder().withTarget(entity3).build());
        TransferObjectType mapping3 = newTransferObjectTypeBuilder().withName("mapping3")
                .withMappedEntity(entity3).build();

        EntityType entity4 = newEntityTypeBuilder().withName("entity4").build();
        entity4.setMapping(newMappingBuilder().withTarget(entity4).build());
        TransferObjectType mapping4 = newTransferObjectTypeBuilder().withName("mapping4")
                .withMappedEntity(entity4).build();

        EntityType entity5 = newEntityTypeBuilder().withName("entity5").build();
        entity5.setMapping(newMappingBuilder().withTarget(entity5).build());
        TransferObjectType mapping5 = newTransferObjectTypeBuilder().withName("mapping5")
                .withMappedEntity(entity5).build();

        EntityType entity6 = newEntityTypeBuilder().withName("entity6").build();
        entity6.setMapping(newMappingBuilder().withTarget(entity6).build());

        TransferObjectType mapping6 = newTransferObjectTypeBuilder().withName("mapping6")
                .withMappedEntity(entity6).build();

        Operation op1 = newOperationBuilder()
                .withName("operation2")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(type1child).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        entity1.getOperations().add(op1);

        Operation op2 = newOperationBuilder()
                .withName("operation2")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(type2).build())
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


        ActorType actor = newActorTypeBuilder().withName("actor").withKind(ActorKind.HUMAN)
                .withAccesses(newAccessBuilder().withName("entity1s").withTarget(entity1).build())
                .withManaged(false)
                .build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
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
                )).build();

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
    
    private static void decorateWithIdAttribute(EntityType entityType, NumericType type) {
        DataMember id = newDataMemberBuilder()
                .withName(entityType.getName() + "ID")
                .withDataType(type)
                .withIdentifier(true)
                .build();
        id.setBinding(id);
        useEntityType(entityType).withAttributes(id).build();
    }
}
