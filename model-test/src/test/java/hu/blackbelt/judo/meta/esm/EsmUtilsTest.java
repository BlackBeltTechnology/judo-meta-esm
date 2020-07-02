package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EsmUtilsTest {

    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;
    private EsmUtils esmUtils;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
        esmUtils = new EsmUtils();
    }

    @Test
    void testGetInheritedOperationImplementationsByName() {

        final String operationName = "operation";

        Operation operation0 = newOperationBuilder().withName(operationName)
                .withOperationType(OperationType.ABSTRACT)
                .withBinding("")
                .withBody("")
                .withCustomImplementation(false)
                .build();
        EntityType baseMapping = newEntityTypeBuilder().withName("baseMapping")
        		.withOperations(operation0)
        		.build();
        baseMapping.setMapping(newMappingBuilder().withTarget(baseMapping).build());

        Operation operation1 = newOperationBuilder().withName(operationName)
                .withBody("//todo")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .build();
        EntityType parentMapping1 = newEntityTypeBuilder().withName("parentMapping1").withOperations(operation1).build();
        parentMapping1.setMapping(newMappingBuilder().withTarget(parentMapping1).build());

        Operation operation2 = newOperationBuilder().withName(operationName)
        		.withBody("//todo")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .build();
        EntityType parentMapping2 = newEntityTypeBuilder().withName("parentMapping2").withOperations(operation2).build();
        parentMapping2.setMapping(newMappingBuilder().withTarget(parentMapping2).build());

        parentMapping1.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());
        parentMapping2.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());

        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());

        mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping1).build());
        mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping2).build());

        TransferObjectType base = newTransferObjectTypeBuilder().withName("base").withOperations(
        			newOperationBuilder().withName(operationName)
        				.withOperationType(OperationType.MAPPED)
        				.withBinding(operationName)
        				.withBody("")
        				.withCustomImplementation(false)
        				.build())
                .withMapping(newMappingBuilder().withTarget(baseMapping).build())
                .build();

        TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withOperations(
        			newOperationBuilder().withName(operationName)
        				.withOperationType(OperationType.MAPPED)
        				.withBinding(operationName)
        				.withBody("")
        				.withCustomImplementation(false)
        				.build())
                .withMapping(newMappingBuilder().withTarget(parentMapping1).build())
                .build();

        TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withOperations(
        			newOperationBuilder().withName(operationName)
        				.withOperationType(OperationType.MAPPED)
        				.withBinding(operationName)
        				.withBody("")
        				.withCustomImplementation(false)
        				.build())
                .withMapping(newMappingBuilder().withTarget(parentMapping2).build())
                .build();
        parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
        parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());

        TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(
        			newOperationBuilder().withName(operationName)
        				.withOperationType(OperationType.MAPPED)
        				.withBinding(operationName)
        				.withBody("")
        				.withCustomImplementation(false)
        				.build())
                .withMapping(newMappingBuilder().withTarget(mapping).build())
                .build();

        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent1).build());
        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent2).build());
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(base, parent1, parent2, child, baseMapping, mapping, parentMapping1, parentMapping2)).build();

        esmModel.addContent(m);
        
        Assertions.assertTrue(esmModel.isValid());
        EList<Operation> inheritedNonAbstractOperationsByName = EsmUtils.getInheritedNonAbstractOperationsByName(child, operationName);
        assertEquals(2, inheritedNonAbstractOperationsByName.size());
    }
    
    @Test
    void testGetUnboundRequiredFeaturesOfMappingTarget() {
    	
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
    	
    	DataMember unitPrice = newDataMemberBuilder().withName("unitPrice").withDataType(numeric).withRequired(true).build();
    	orderDetailBase.getAttributes().add(unitPrice);
    	
    	DataMember quantity = newDataMemberBuilder().withName("quantity").withDataType(numeric).withRequired(true).build();
    	orderDetail.getAttributes().add(quantity);
    	
    	OneWayRelationMember details = newOneWayRelationMemberBuilder().withName("details").withTarget(orderDetail).withRelationKind(RelationKind.COMPOSITION).build();
    	order.getRelations().add(details);
    	
    	OneWayRelationMember products = newOneWayRelationMemberBuilder().withName("products").withTarget(product)
    			.withLower(1).withUpper(1).build();
    	orderDetail.getRelations().add(products);
    	
    	OneWayRelationMember items = newOneWayRelationMemberBuilder().withName("items").withTarget(orderDetail).withRelationKind(RelationKind.AGGREGATION)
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
    	
    	Assertions.assertTrue(esmModel.isValid());
    	Set<String> actual = EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(orderItem);
    	Set<String> expected = new HashSet<>();
    	assertTrue(actual.isEmpty());
    	assertEquals(expected, actual);
    }
}
