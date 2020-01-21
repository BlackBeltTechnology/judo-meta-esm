package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationModifier;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;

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
                .withModifier(OperationModifier.ABSTRACT)
                .build();
        EntityType baseMapping = newEntityTypeBuilder().withName("baseMapping").withOperations(operation0).build();
        baseMapping.setMapping(newMappingBuilder().withTarget(baseMapping).build());

        Operation operation1 = newOperationBuilder().withName(operationName)
                .withBody("implementation")
                .build();
        EntityType parentMapping1 = newEntityTypeBuilder().withName("parentMapping1").withOperations(operation1).build();
        parentMapping1.setMapping(newMappingBuilder().withTarget(parentMapping1).build());

        Operation operation2 = newOperationBuilder().withName(operationName)
                .withBody("implementation")
                .build();
        EntityType parentMapping2 = newEntityTypeBuilder().withName("parentMapping2").withOperations(operation2).build();
        parentMapping2.setMapping(newMappingBuilder().withTarget(parentMapping2).build());

        parentMapping1.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());
        parentMapping2.getGeneralizations().add(newGeneralizationBuilder().withTarget(baseMapping).build());

        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());

        mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping1).build());
        mapping.getGeneralizations().add(newGeneralizationBuilder().withTarget(parentMapping2).build());

        TransferObjectType base = newTransferObjectTypeBuilder().withName("base").withOperations(newOperationBuilder().withName(operationName).withBound(true).withBinding(operationName))
                .withMapping(newMappingBuilder().withTarget(baseMapping).build()).build();

        TransferObjectType parent1 = newTransferObjectTypeBuilder().withName("parent1").withOperations(newOperationBuilder().withName(operationName).withBound(true).withBinding(operationName))
                .withMapping(newMappingBuilder().withTarget(parentMapping1).build())
                .build();

        TransferObjectType parent2 = newTransferObjectTypeBuilder().withName("parent2").withOperations(newOperationBuilder().withName(operationName).withBound(true).withBinding(operationName))
                .withMapping(newMappingBuilder().withTarget(parentMapping2).build())
                .build();
        parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
        parent2.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());

        TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(newOperationBuilder().withName(operationName).withBound(true).withBinding(operationName))
                .withMapping(newMappingBuilder().withTarget(mapping).build())
                .build();

        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent1).build());
        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent2).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(base, parent1, parent2, child, mapping, parentMapping1, parentMapping2)).build();

        //List<String> inheritedOperationImplementationsByName = esmUtils.getInheritedOperationImplementationsByName(child, operationName);
        //assertEquals(2, inheritedOperationImplementationsByName.size());
    }
}
