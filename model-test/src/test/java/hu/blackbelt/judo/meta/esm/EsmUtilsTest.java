package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useEntityType;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useTransferObjectType;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.*;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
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
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EsmUtilsTest {

	private static final Logger logger = LoggerFactory.getLogger(EsmUtilsTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;
    private EsmUtils esmUtils;

	private void runEpsilon() throws Exception {
		try {
			log.info(esmModel.getDiagnosticsAsString());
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

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(base, child, parent1, parent2)).build();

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
    	
    	EntityType orderDetailBase = newEntityTypeBuilder().withName("orderDetailBase").build();
    	orderDetailBase.setMapping(newMappingBuilder().withTarget(orderDetailBase).build());
    	
    	EntityType orderDetail = newEntityTypeBuilder().withName("orderDetail")
    			.withGeneralizations(newGeneralizationBuilder().withTarget(orderDetailBase)).build();
    	orderDetail.setMapping(newMappingBuilder().withTarget(orderDetail).build());
    	
    	EntityType product = newEntityTypeBuilder().withName("product").build();
    	product.setMapping(newMappingBuilder().withTarget(product).build());
    	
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
    			.withBinding(products)
    			.withLower(1).withUpper(1).build();
    	orderItem.getRelations().add(productInfos);
    	
    	
    	Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
    			numeric, order, orderDetail, product, orderInfo, orderItem, orderItemBase, orderDetailBase, productInfo
    			)).build();
    	
    	esmModel.addContent(m);
    	
    	runEpsilon();
    	Set<String> actual = EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(orderItem);
    	Set<String> expected = new HashSet<>();
    	assertTrue(actual.isEmpty());
    	assertEquals(expected, actual);
    }
    
    @Test
    void testGetAllExposedTransferObjectTypesFromAccessPoint() throws Exception {
    	
    	EntityType e0 = newEntityTypeBuilder().withName("E0").build();
    	e0.setMapping(newMappingBuilder().withTarget(e0).build());
    	EntityType e1 = newEntityTypeBuilder().withName("E1").build();
    	e1.setMapping(newMappingBuilder().withTarget(e1).build());
    	EntityType e2 = newEntityTypeBuilder().withName("E2").withGeneralizations(newGeneralizationBuilder().withTarget(e1).build()).build();
    	e2.setMapping(newMappingBuilder().withTarget(e2).build());
    	EntityType e3 = newEntityTypeBuilder().withName("E3").build();
    	e3.setMapping(newMappingBuilder().withTarget(e3).build());
    	EntityType e4 = newEntityTypeBuilder().withName("E4").withGeneralizations(newGeneralizationBuilder().withTarget(e3).build()).build();
    	e4.setMapping(newMappingBuilder().withTarget(e4).build());
    	EntityType e5 = newEntityTypeBuilder().withName("E5").withGeneralizations(newGeneralizationBuilder().withTarget(e2).build(),newGeneralizationBuilder().withTarget(e4).build()).build();
    	e5.setMapping(newMappingBuilder().withTarget(e5).build());
    	EntityType e6 = newEntityTypeBuilder().withName("E6").build();
    	e6.setMapping(newMappingBuilder().withTarget(e6).build());
    	EntityType e7 = newEntityTypeBuilder().withName("E7").withGeneralizations(newGeneralizationBuilder().withTarget(e6).build()).build();
    	e7.setMapping(newMappingBuilder().withTarget(e7).build());
    	EntityType e8 = newEntityTypeBuilder().withName("E8").build();
    	e8.setMapping(newMappingBuilder().withTarget(e8).build());
    	EntityType e9 = newEntityTypeBuilder().withName("E9").withGeneralizations(newGeneralizationBuilder().withTarget(e8).build()).build();
    	e9.setMapping(newMappingBuilder().withTarget(e9).build());
    	
    	TransferObjectType ap = newTransferObjectTypeBuilder().withName("AP").withActorType(newActorTypeBuilder().build()).build();
    	ap.setMapping(newMappingBuilder().withTarget(e0).build());
    	TransferObjectType t1 = newTransferObjectTypeBuilder().withName("T1").build();
    	t1.setMapping(newMappingBuilder().withTarget(e1).build());
    	TransferObjectType t2 = newTransferObjectTypeBuilder().withName("T2").withGeneralizations(newGeneralizationBuilder().withTarget(t1).build()).build();
    	t2.setMapping(newMappingBuilder().withTarget(e2).build());
    	TransferObjectType t3 = newTransferObjectTypeBuilder().withName("T3").build();
    	t3.setMapping(newMappingBuilder().withTarget(e3).build());
    	TransferObjectType t4 = newTransferObjectTypeBuilder().withName("T4").withGeneralizations(newGeneralizationBuilder().withTarget(t3).build()).build();
    	t4.setMapping(newMappingBuilder().withTarget(e4).build());
    	TransferObjectType t5 = newTransferObjectTypeBuilder().withName("T5").withGeneralizations(newGeneralizationBuilder().withTarget(t2).build(),newGeneralizationBuilder().withTarget(t4).build()).build();
    	t5.setMapping(newMappingBuilder().withTarget(e5).build());
    	TransferObjectType t6 = newTransferObjectTypeBuilder().withName("T6").build();
    	t6.setMapping(newMappingBuilder().withTarget(e6).build());
    	TransferObjectType t7 = newTransferObjectTypeBuilder().withName("T7").withGeneralizations(newGeneralizationBuilder().withTarget(t6).build()).build();
    	t7.setMapping(newMappingBuilder().withTarget(e7).build());
    	TransferObjectType t8 = newTransferObjectTypeBuilder().withName("T8").build();
    	t8.setMapping(newMappingBuilder().withTarget(e8).build());
    	TransferObjectType t9 = newTransferObjectTypeBuilder().withName("T9").withGeneralizations(newGeneralizationBuilder().withTarget(t8).build()).build();
    	t9.setMapping(newMappingBuilder().withTarget(e9).build());
    	
    	OneWayRelationMember e0e5 = newOneWayRelationMemberBuilder().withName("e0e5").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e5).build();
    	e0e5.setBinding(e0e5);
    	e0.getRelations().add(e0e5);
    	
    	OneWayRelationMember e0e9 = newOneWayRelationMemberBuilder().withName("e0e9").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e9).build();
    	e0e9.setBinding(e0e9);
    	e0.getRelations().add(e0e9);
    	
    	OneWayRelationMember e3e6 = newOneWayRelationMemberBuilder().withName("e3e6").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e6).build();
    	e3e6.setBinding(e3e6);
    	e3.getRelations().add(e3e6);
    	
    	OneWayRelationMember e5e4 = newOneWayRelationMemberBuilder().withName("e5e4").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e4).build();
    	e5e4.setBinding(e5e4);
    	e5.getRelations().add(e5e4);
    	
    	OneWayRelationMember e6e5 = newOneWayRelationMemberBuilder().withName("e6e5").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e5).build();
    	e6e5.setBinding(e6e5);
    	e6.getRelations().add(e6e5);
    	
    	OneWayRelationMember e8e7 = newOneWayRelationMemberBuilder().withName("e0e9").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e7).build();
    	e8e7.setBinding(e8e7);
    	e8.getRelations().add(e8e7);
    	
    	OneWayRelationMember e1e9 = newOneWayRelationMemberBuilder().withName("e1e9").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(e9).build();
    	e1e9.setBinding(e1e9);
    	e1.getRelations().add(e1e9);
    	
    	OneWayRelationMember t0t5 = newOneWayRelationMemberBuilder().withName("t0t5").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t5).build();
    	t0t5.setBinding(e0e5);
    	ap.getRelations().add(t0t5);
    	
    	OneWayRelationMember t0t9 = newOneWayRelationMemberBuilder().withName("t0t9").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t9).build();
    	t0t9.setBinding(e0e9);
    	ap.getRelations().add(t0t9);
    	
    	OneWayRelationMember t3t6 = newOneWayRelationMemberBuilder().withName("t3t6").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t6).build();
    	t3t6.setBinding(e3e6);
    	t3.getRelations().add(t3t6);
    	
    	OneWayRelationMember t5t4 = newOneWayRelationMemberBuilder().withName("t5t4").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t4).build();
    	t5t4.setBinding(e5e4);
    	t5.getRelations().add(t5t4);
    	
    	OneWayRelationMember t6t5 = newOneWayRelationMemberBuilder().withName("t6t5").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t5).build();
    	t6t5.setBinding(e6e5);
    	t6.getRelations().add(t6t5);
    	
    	OneWayRelationMember t8t7 = newOneWayRelationMemberBuilder().withName("t8t7").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t7).build();
    	t8t7.setBinding(e8e7);
    	t8.getRelations().add(t8t7);
    	
    	OneWayRelationMember t1t9 = newOneWayRelationMemberBuilder().withName("t1t9").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
    			.withTarget(t9).build();
    	t1t9.setBinding(e1e9);
    	t1.getRelations().add(t1t9);
    	
    	Model m = newModelBuilder().withName("M").withElements(e0,e1,e2,e3,e4,e5,e6,e7,e8,e9,ap,t1,t2,t3,t4,t5,t6,t7,t8,t9).build();
    	
    	esmModel.addContent(m);
    	
    	runEpsilon();
    	
    	Set<TransferObjectType> availableTypes = esmUtils.getAllExposedTransferObjectTypesFromAccessPoint(ap);
    	assertEquals(5, availableTypes.size());
    	assertTrue(availableTypes.contains(t4));
    	assertTrue(availableTypes.contains(t5));
    	assertTrue(availableTypes.contains(t6));
    	assertTrue(availableTypes.contains(t7));
    	assertTrue(availableTypes.contains(t9));
    	
    	Set<RelationFeature> relations = esmUtils.getAllExposedRelationsFromAccessPoint(ap);
    	assertEquals(5, relations.size());
    }

	@Test
	void testGetAllExposedTransferObjectRelationFromAccessPointRelation() throws Exception {

		EntityType e0 = newEntityTypeBuilder().withName("E0").build();
		e0.setMapping(newMappingBuilder().withTarget(e0).build());
		EntityType e1 = newEntityTypeBuilder().withName("E1").build();
		e1.setMapping(newMappingBuilder().withTarget(e1).build());
		EntityType e2 = newEntityTypeBuilder().withName("E2").withGeneralizations(newGeneralizationBuilder().withTarget(e1).build()).build();
		e2.setMapping(newMappingBuilder().withTarget(e2).build());
		EntityType e3 = newEntityTypeBuilder().withName("E3").build();
		e3.setMapping(newMappingBuilder().withTarget(e3).build());
		EntityType e4 = newEntityTypeBuilder().withName("E4").withGeneralizations(newGeneralizationBuilder().withTarget(e3).build()).build();
		e4.setMapping(newMappingBuilder().withTarget(e4).build());
		EntityType e5 = newEntityTypeBuilder().withName("E5").withGeneralizations(newGeneralizationBuilder().withTarget(e2).build(),newGeneralizationBuilder().withTarget(e4).build()).build();
		e5.setMapping(newMappingBuilder().withTarget(e5).build());

		TransferObjectType ap = newTransferObjectTypeBuilder().withName("AP").withActorType(newActorTypeBuilder().build()).build();
		ap.setMapping(newMappingBuilder().withTarget(e0).build());
		TransferObjectType t1 = newTransferObjectTypeBuilder().withName("T1").build();
		t1.setMapping(newMappingBuilder().withTarget(e1).build());
		TransferObjectType t2 = newTransferObjectTypeBuilder().withName("T2").withGeneralizations(newGeneralizationBuilder().withTarget(t1).build()).build();
		t2.setMapping(newMappingBuilder().withTarget(e2).build());
		TransferObjectType t3 = newTransferObjectTypeBuilder().withName("T3").build();
		t3.setMapping(newMappingBuilder().withTarget(e3).build());
		TransferObjectType t4 = newTransferObjectTypeBuilder().withName("T4").withGeneralizations(newGeneralizationBuilder().withTarget(t3).build()).build();
		t4.setMapping(newMappingBuilder().withTarget(e4).build());
		TransferObjectType t5 = newTransferObjectTypeBuilder().withName("T5").withGeneralizations(newGeneralizationBuilder().withTarget(t2).build(),newGeneralizationBuilder().withTarget(t4).build()).build();
		t5.setMapping(newMappingBuilder().withTarget(e5).build());

		OneWayRelationMember e0e5 = newOneWayRelationMemberBuilder().withName("e0e5").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
				.withTarget(e5).build();
		e0e5.setBinding(e0e5);
		e0.getRelations().add(e0e5);
		OneWayRelationMember t0t5 = newOneWayRelationMemberBuilder().withName("t0t5").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
				.withTarget(t5).build();
		t0t5.setBinding(e0e5);
		ap.getRelations().add(t0t5);


		OneWayRelationMember e0e4 = newOneWayRelationMemberBuilder().withName("e0e4").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
				.withTarget(e4).build();
		e0e4.setBinding(e0e4);
		e0.getRelations().add(e0e4);
		OneWayRelationMember t0t4 = newOneWayRelationMemberBuilder().withName("t0t4").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
				.withTarget(t4).build();
		t0t4.setBinding(e0e4);
		ap.getRelations().add(t0t4);


		OneWayRelationMember e5e4 = newOneWayRelationMemberBuilder().withName("e5e4").withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
				.withTarget(e4).build();
		e5e4.setBinding(e5e4);
		e5.getRelations().add(e5e4);
		OneWayRelationMember t5t4 = newOneWayRelationMemberBuilder().withName("t5t4").withMemberType(MemberType.MAPPED).withRelationKind(RelationKind.ASSOCIATION).withLower(0).withUpper(1)
				.withTarget(t4).build();
		t5t4.setBinding(e5e4);
		t5.getRelations().add(t5t4);

		Model m = newModelBuilder().withName("M").withElements(ap, e0,e1,e2,e3,e4,e5,ap,t1,t2,t3,t4,t5).build();
		esmModel.addContent(m);

		runEpsilon();

		Map<RelationFeature, Set<TransferObjectType>> availableTransferObhects = EsmUtils.getAllTransferObjectTypesExposedByAccessPointRelations(ap);
		assertEquals(2, availableTransferObhects.size());

		Map<RelationFeature, Set<RelationFeature>> availableFeatures = EsmUtils.getAllRelationFeaturesExposedByAccessPointRelations(ap);
		assertEquals(2, availableFeatures.size());

		Set<RelationFeature> apFeatures = EsmUtils.getExposedRelationsFromAccessPointToTransferObjectType(ap, t2);
		assertEquals(1, apFeatures.size());

		apFeatures = EsmUtils.getExposedRelationsFromAccessPointToTransferObjectType(ap, t4);
		assertEquals(2, apFeatures.size());

		// TODO: make tests
	}


    @Test
    void testgetAllDescendantsOfTransferObjectType() throws Exception {
    	
    	EntityType e1 = newEntityTypeBuilder().withName("E1").build();
    	e1.setMapping(newMappingBuilder().withTarget(e1).build());
    	EntityType e2 = newEntityTypeBuilder().withName("E2").withGeneralizations(newGeneralizationBuilder().withTarget(e1).build()).build();
    	e2.setMapping(newMappingBuilder().withTarget(e2).build());
    	EntityType e5 = newEntityTypeBuilder().withName("E5").withGeneralizations(newGeneralizationBuilder().withTarget(e2).build()).build();
    	e5.setMapping(newMappingBuilder().withTarget(e5).build());
    	EntityType e6 = newEntityTypeBuilder().withName("E6").build();
    	e6.setMapping(newMappingBuilder().withTarget(e6).build());
    	EntityType e7 = newEntityTypeBuilder().withName("E7").withGeneralizations(newGeneralizationBuilder().withTarget(e6).build()).build();
    	e7.setMapping(newMappingBuilder().withTarget(e7).build());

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
    	
    	Model m = newModelBuilder().withName("M").withElements(e1,e2,e5,e6,e7,t1,t2,t5,t6,t7).build();
    	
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
        
    	Model model = createSimpleOrderModelForCollectorUtilMethodTesting();
    	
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
    
    @Test
	public void testGetAllExposedOperationsFromAccessPoint() throws Exception {
        
    	Model model = createSimpleOrderModelForCollectorUtilMethodTesting();
    	
		esmModel.addContent(model);
		
		Optional<TransferObjectType> application = EsmUtils.getAllContents(model,TransferObjectType.class).filter(t -> t.getName().equals("OrderApplication")).findAny();
		
		Set<Operation> ops = EsmUtils.getAllExposedOperationsFromAccessPoint(application.get());
		assertEquals(3, ops.size());
		Optional<Operation> archive = EsmUtils.getAllContents(model,Operation.class).filter(o -> o.getName().equals("archive")).findAny();
		assertTrue(ops.contains(archive.get()));
		Optional<Operation> returnDamaged = EsmUtils.getAllContents(model,Operation.class).filter(o -> o.getName().equals("returnDamagedItems")).findAny();
		assertTrue(ops.contains(returnDamaged.get()));
		Optional<Operation> donate = EsmUtils.getAllContents(model,Operation.class).filter(o -> o.getName().equals("donate")).findAny();
		assertTrue(ops.contains(donate.get()));
    }
    
    @Test
    public void testGetAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes() throws Exception {

    	Model model = createSimpleOrderModelForCollectorUtilMethodTesting();
    	
		esmModel.addContent(model);
		
		Optional<TransferObjectType> application = EsmUtils.getAllContents(model,TransferObjectType.class).filter(t -> t.getName().equals("OrderApplication")).findAny();
		
		Set<TransferObjectType> types = EsmUtils.getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes(application.get());
		assertEquals(4, types.size());
    }
    
    public static Model createSimpleOrderModelForCollectorUtilMethodTesting() {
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
        
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("OrderApplication")
                .withActorType(newActorTypeBuilder().withRealm("public").build())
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
        		.withOutput(
        				newParameterBuilder().withName("output").withTarget(donatedItem)
        				.withLower(0).withUpper(-1).build())
        		.withBinding("")
        		.build();
        
        useEntityType(returnedItem).withOperations(donateOperation).build();

        OneWayRelationMember applicationOrders = newOneWayRelationMemberBuilder()
        		.withName("orders")
        		.withTarget(order)
        		.withMemberType(MemberType.DERIVED)
        		.withRelationKind(RelationKind.ASSOCIATION)
        		.withGetterExpression("SimpleOrder::Order")
        		.withCreateable(true)
        		.withUpdateable(true)
        		.withDeleteable(true)
        		.withLower(0)
        		.withUpper(-1)
        		.build();
        useTransferObjectType(application).withRelations(applicationOrders).build();
        
        OneWayRelationMember applicationIntOrders = newOneWayRelationMemberBuilder()
        		.withName("internationalOrders")
        		.withTarget(internationalOrder)
        		.withMemberType(MemberType.DERIVED)
        		.withRelationKind(RelationKind.ASSOCIATION)
        		.withGetterExpression("SimpleOrder::InternationalOrder")
        		.withCreateable(true)
        		.withUpdateable(true)
        		.withDeleteable(true)
        		.withLower(0)
        		.withUpper(-1)
        		.build();
        useTransferObjectType(application).withRelations(applicationIntOrders).build();
        
		Model model = newModelBuilder()
				.withName("SimpleOrder")
				.withElements(order,internationalOrder,returnedItem,donatedItem,application)
				.withDemoAccessPoint(false)
				.build();
		
		return model;
    }
}
