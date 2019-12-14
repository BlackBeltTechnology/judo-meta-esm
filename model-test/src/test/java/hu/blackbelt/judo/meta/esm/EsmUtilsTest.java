package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newBoundOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.BoundOperation;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class EsmUtilsTest {
	private static final Logger logger = LoggerFactory.getLogger(EsmValidationNamespaceTest.class);
	private final String createdSourceModelName = "urn:esm.judo-meta-esm";
	private EsmModel esmModel;
	private Log log = new Slf4jLog();
	private EsmUtils esmUtils;

	@BeforeEach
	void setUp() {
		esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
		esmUtils = new EsmUtils(esmModel.getResourceSet());
	}
	
	@Test
	void testGetInheritedOperationImplementationsByName() throws Exception {

		EntityType baseMapping = newEntityTypeBuilder().withName("baseMapping").build();
		baseMapping.setMapping(newMappingBuilder().withTarget(baseMapping).build());
		
		EntityType parentMapping1 = newEntityTypeBuilder().withName("parentMapping1").build();
		parentMapping1.setMapping(newMappingBuilder().withTarget(parentMapping1).build());
		EntityType parentMapping2 = newEntityTypeBuilder().withName("parentMapping2").build();
		parentMapping2.setMapping(newMappingBuilder().withTarget(parentMapping2).build());
		
		parentMapping1.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());
		parentMapping2.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());
		
		EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
		mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
		
		mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping1).build());
		mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping2).build());
		
		BoundOperation operation0 = newBoundOperationBuilder().withName("operation")
				.build();
		
		BoundOperation operation1 = newBoundOperationBuilder().withName("operation")
				.withBody("implementation")
				.build();

		BoundOperation operation2 = newBoundOperationBuilder().withName("operation")
				.withBody("implementation")
				.build();
		
		BoundOperation overriden = newBoundOperationBuilder().withName("operation")
				.build();

		TransferObjectType base = newTransferObjectTypeBuilder().withName("base").withOperations(operation0)
				.withMapping(newMappingBuilder().withTarget(baseMapping).build()).build();
		
		TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withOperations(operation1)
				.withMapping(newMappingBuilder().withTarget(parentMapping1).build())
				.build();
		
		TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withOperations(operation2)
				.withMapping(newMappingBuilder().withTarget(parentMapping2).build())
				.build();
		parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
		parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
		
		TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(overriden)
				.withMapping(newMappingBuilder().withTarget(mapping).build())
				.build();
		
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent1).build());
		child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent2).build());

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(base,parent1,parent2,child,mapping,parentMapping1,parentMapping2)).build();

		List<String> inheritedOperationImplementationsByName = esmUtils.getInheritedOperationImplementationsByName(child, "operation");
		assertEquals(2, inheritedOperationImplementationsByName.size());
	}
}
