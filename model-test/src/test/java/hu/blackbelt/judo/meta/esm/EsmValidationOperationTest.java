package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;

import java.util.Collection;
import java.util.Collections;

import hu.blackbelt.judo.meta.esm.structure.*;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class EsmValidationOperationTest {

    private static final Logger logger = LoggerFactory.getLogger(EsmValidationOperationTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;
    private Log log = new Slf4jLog();

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try {
            logger.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
            Assertions.assertTrue(esmModel.isValid());
            EsmEpsilonValidator.validateEsm(log, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    expectedErrors, expectedWarnings);
        } catch (EvlScriptExecutionException ex) {
            logger.error("EVL failed", ex);
            logger.error("\u001B[31m - expected errors: {}\u001B[0m", expectedErrors);
            logger.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            logger.error("\u001B[31m - errors not found: {}\u001B[0m", ex.getErrorsNotFound());
            logger.error("\u001B[33m - expected warnings: {}\u001B[0m", expectedWarnings);
            logger.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
            logger.error("\u001B[33m - warnings not found: {}\u001B[0m", ex.getWarningsNotFound());
            throw ex;
        }
    }

    @Test
    void testAbstractOperationBelongsToAbstractEntityType() throws Exception {
        log.info("Testing constraint: AbstractOperationBelongsToAbstractEntityType");
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(7).withScale(0).build();
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        decorateWithIdAttribute(entityType, numeric);
        
        Operation operation = newOperationBuilder().withName("operation")
                .withOperationType(OperationType.ABSTRACT).withCustomImplementation(false).withBinding("")
                .build();
        entityType.getOperations().add(operation);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("AbstractOperationBelongsToAbstractEntityType|Container of abstract operation: entityType.operation must be an abstract entity type"),
                null);
    }
    
    @Test
    void testAbstractOperationIsValid() throws Exception {
        log.info("Testing constraint: AbstractOperationIsValid,AbstractOperationCannotHaveImplementation,OperationInEntityTypeIsNotBound");
        
        EntityType grandParent = newEntityTypeBuilder().withName("grandParent").withAbstract_(true).build();
        grandParent.setMapping(newMappingBuilder().withTarget(grandParent).build());
        
        Operation nonAbstract1 = newOperationBuilder().withName("operation1")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false)
                .withBody("//todo")
                .withBinding("")
                .build();
        grandParent.getOperations().add(nonAbstract1);
        
        EntityType parent1 = newEntityTypeBuilder().withName("parent1").withAbstract_(true).build();
        parent1.setMapping(newMappingBuilder().withTarget(parent1).build());
        parent1.getGeneralizations().add(newGeneralizationBuilder().withTarget(grandParent).build());
        
        EntityType parent2 = newEntityTypeBuilder().withName("parent2").withAbstract_(true).build();
        parent2.setMapping(newMappingBuilder().withTarget(parent2).build());
        
        Operation nonAbstract2 = newOperationBuilder().withName("operation2")
                .withOperationType(OperationType.INSTANCE).withCustomImplementation(false)
                .withBody("//todo")
                .withBinding("").build();
        parent2.getOperations().add(nonAbstract2);

        EntityType child = newEntityTypeBuilder().withName("child").withAbstract_(true).build();
        child.setMapping(newMappingBuilder().withTarget(child).build());
        child.getGeneralizations().addAll(ImmutableList.of(
                newGeneralizationBuilder().withTarget(parent1).build(),
                newGeneralizationBuilder().withTarget(parent2).build()));
        
        Operation abstract1 = newOperationBuilder().withName("operation1")
                .withOperationType(OperationType.ABSTRACT).withCustomImplementation(false)
                .withBody("//todo")
                .withBinding("").build();
        child.getOperations().add(abstract1);
        Operation abstract2 = newOperationBuilder().withName("operation2")
                .withOperationType(OperationType.ABSTRACT).withCustomImplementation(false)
                .withBody("//todo")
                .withBinding("").build();
        child.getOperations().add(abstract2);
        Operation abstract3 = newOperationBuilder().withName("operation3")
                .withOperationType(OperationType.ABSTRACT).withCustomImplementation(true)
                .withBinding("").build();
        child.getOperations().add(abstract3);
        Operation abstract4 = newOperationBuilder().withName("operation4")
                .withOperationType(OperationType.ABSTRACT).withCustomImplementation(false)
                .withBinding("")
                .withBody("//todo").build();
        child.getOperations().add(abstract4);
        Operation abstract5 = newOperationBuilder().withName("operation5")
                .withOperationType(OperationType.ABSTRACT).withCustomImplementation(false)
                .withBinding("op")
                .withBody("").build();
        child.getOperations().add(abstract5);


        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                    grandParent,parent1,parent2,child)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("AbstractOperationIsValid|Operation: child.operation2 cannot be abstract, if it has non abstract bases.",
                "AbstractOperationIsValid|Operation: child.operation1 cannot be abstract, if it has non abstract bases."),
                ImmutableList.of("AbstractOperationCannotHaveImplementation|Abstract operation: child.operation4 should not have implementation.",
                        "BindingIsNotDefinedIfAbstract|Abstract operation: child.operation5 should not have binding.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: grandParent should have a non abstract sub type.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: parent1 should have a non abstract sub type.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: child should have a non abstract sub type.",
                        "AbstractTypeHasNonAbstractSubType|Abstract type: parent2 should have a non abstract sub type.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    void testOperationInEntityTypeIsValid() throws Exception {
        log.info("Testing constraint: NonAbstractOperationHasImplementation,OperationInEntityTypeIsNotBound");
        
        EntityType entity = newEntityTypeBuilder().withName("entity").withAbstract_(true).build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        
        Operation operation1 = newOperationBuilder().withName("operation1")
                .withOperationType(OperationType.INSTANCE).withCustomImplementation(false).withBinding("").withBody("").build();
        entity.getOperations().add(operation1);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                    entity)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("InstanceOperationHasImplementation|Instance operation: entity.operation1 must have implementation"),
                ImmutableList.of("AbstractTypeHasNonAbstractSubType|Abstract type: entity should have a non abstract sub type.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    void testOperationInTransferObjectTypeIsValid() throws Exception {
        log.info("Testing constraint: UnmappedTransferObjectTypeHasStaticOperations,MappedTransferObjectTypeHasStaticOrBoundOperations");
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(7).withScale(0).build();
        
        TransferObjectType unmapped = newTransferObjectTypeBuilder().withName("unmapped").build();
        
        Operation operation1 = newOperationBuilder().withName("operation1")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(true)
                .withBinding("")
                .withBody("")
                .build();
        unmapped.getOperations().add(operation1);
        Operation operation2 = newOperationBuilder().withName("operation2")
                .withOperationType(OperationType.ABSTRACT)
                .withCustomImplementation(true)
                .withBinding("")
                .withBody("")
                .build();
        unmapped.getOperations().add(operation2);
        
        EntityType entity = newEntityTypeBuilder().withName("entity").build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        decorateWithIdAttribute(entity, numeric);
        TransferObjectType mapped = newTransferObjectTypeBuilder().withName("mapped").withMapping(newMappingBuilder().withTarget(entity).build()).build();
        
        Operation operation3 = newOperationBuilder().withName("operation3")
                .withOperationType(OperationType.MAPPED).withCustomImplementation(true).withBinding("").build();
        mapped.getOperations().add(operation3);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(
                    unmapped, mapped, entity, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("UnmappedTransferObjectTypeHasStaticOperations|Operation: unmapped.operation1 must be static in unmapped transfer object type",
                "UnmappedTransferObjectTypeHasStaticOperations|Operation: unmapped.operation2 must be static in unmapped transfer object type",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.operation3 must be the name of a non static operation in the mapping of the referencing transfer object type",
                "InstanceOperationBelongsToEntityType|Container of instance operation: unmapped.operation1 must be an entity type",
                "AbstractOperationBelongsToEntityType|Container of abstract operation: unmapped.operation2 must be an abstract entity type"),
                ImmutableList.of(
                        "MappedOperationShouldNotHaveImplementation|Mapped operation: mapped.operation3 should not have implementation.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."
                        ));
    }
    
    @Test
    void testBindingIsValid() throws Exception {
        log.info("Testing constraint: StaticBindingIsValid, NonStaticBindingIsValid");
        
        TransferObjectType type1 = newTransferObjectTypeBuilder()
                .withName("type1")
                .build();
        
        TransferObjectType type2 = newTransferObjectTypeBuilder()
                .withName("type2")
                .build();
        
        EntityType other = newEntityTypeBuilder().withName("other").withAbstract_(true).build();
        other.setMapping(newMappingBuilder().withTarget(other).build());
        EntityType otherImpl = newEntityTypeBuilder().withName("otherImpl")
                .withGeneralizations(newGeneralizationBuilder().withTarget(other).build())
                .withOperations(newOperationBuilder().withName("operation1")
                        .withOperationType(OperationType.INSTANCE)
                        .withCustomImplementation(false)
                        .withBinding("")
                        .withBody("//todo")
                        .build())
                .build();
        otherImpl.setMapping(newMappingBuilder().withTarget(otherImpl).build());

        TransferObjectType unmapped = newTransferObjectTypeBuilder().withName("unmapped").build();
        
        EntityType entity = newEntityTypeBuilder().withName("entity").withAbstract_(true).build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        
        TransferObjectType mapped = newTransferObjectTypeBuilder().withName("mapped").withMapping(newMappingBuilder().withTarget(entity).build()).build();

        EntityType entityImpl = newEntityTypeBuilder().withName("entityImpl")
                .withGeneralizations(newGeneralizationBuilder().withTarget(entity).build())
                .build();
        entityImpl.setMapping(newMappingBuilder().withTarget(entityImpl).build());
        TransferObjectType mappedImpl = newTransferObjectTypeBuilder().withName("mappedImpl").withMapping(newMappingBuilder().withTarget(entityImpl).build())
                .withGeneralizations(newGeneralizationBuilder().withTarget(mapped).build())
                .build();

        Operation op1 = newOperationBuilder().withName("operation1")
                .withOperationType(OperationType.ABSTRACT)
                .withCustomImplementation(false)
                .withBinding("")
                .withBody("")
                .build();
        other.getOperations().add(op1);
        
        Operation bound1 = newOperationBuilder().withName("bound1")
                .withOperationType(OperationType.MAPPED)
                .withCustomImplementation(false)
                .withBody("")
                .withBinding(op1.getFQName()).build();
        mapped.getOperations().add(bound1);
        
        Operation op2 = newOperationBuilder()
                .withName("operation2")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(type1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        other.getOperations().add(op2);
        
        Operation bound2 = newOperationBuilder()
                .withName("bound2")
                .withOperationType(OperationType.MAPPED)
                .withBinding("operation2")
                .withCustomImplementation(false)
                .withBody("")
                .withInput(newParameterBuilder().withName("input").withLower(2).withUpper(3).withTarget(type1).build())
                .build();
        mapped.getOperations().add(bound2);
        
        Operation op2a = newOperationBuilder()
                .withName("operation2a")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(type1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        entity.getOperations().add(op2a);
        
        Operation bound2a = newOperationBuilder()
                .withName("bound2a")
                .withOperationType(OperationType.MAPPED)
                .withBinding("operation2a")
                .withCustomImplementation(false)
                .withBody("")
                .withInput(newParameterBuilder().withName("input").withLower(2).withUpper(3).withTarget(type1).build())
                .build();
        mapped.getOperations().add(bound2a);
        
        Operation op2b = newOperationBuilder()
                .withName("operation2b")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withOutput(newParameterBuilder().withName("output").withTarget(type1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        entity.getOperations().add(op2b);
        
        Operation bound2b = newOperationBuilder()
                .withName("bound2b")
                .withOperationType(OperationType.MAPPED)
                .withBinding("operation2b")
                .withCustomImplementation(false)
                .withBody("")
                .withOutput(newParameterBuilder().withName("output").withTarget(type2).build())
                .build();
        mapped.getOperations().add(bound2b);
        
        Operation op2c = newOperationBuilder()
                .withName("operation2c")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withFaults(newParameterBuilder().withName("fault").withTarget(type1).withLower(1).withUpper(1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        entity.getOperations().add(op2c);
        
        Operation bound2c = newOperationBuilder()
                .withName("bound2c")
                .withOperationType(OperationType.MAPPED)
                .withBinding("operation2c")
                .withCustomImplementation(false)
                .withBody("")
                .withFaults(ImmutableList.of(newParameterBuilder().withName("fault").withTarget(type1).withLower(1).withUpper(1).build(),
                            newParameterBuilder().withName("fault2").withTarget(type2).withLower(1).withUpper(1).build()))
                .build();
        mapped.getOperations().add(bound2c);
        
        Operation op2d = newOperationBuilder()
                .withName("operation2d")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        entity.getOperations().add(op2d);
        
        Operation bound2d = newOperationBuilder()
                .withName("bound2d")
                .withOperationType(OperationType.MAPPED)
                .withBinding("operation2d")
                .withCustomImplementation(false)
                .withBody("")
                .build();
        mapped.getOperations().add(bound2d);

        Operation op3a = newOperationBuilder()
                .withName("operation3a")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(type1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        unmapped.getOperations().add(op3a);
        
        Operation bound3a = newOperationBuilder()
                .withName("bound3a")
                .withOperationType(OperationType.MAPPED)
                .withBinding(op3a.getFQName())
                .withCustomImplementation(false)
                .withBody("")
                .withInput(newParameterBuilder().withName("input").withLower(2).withUpper(3).withTarget(type1).build())
                .build();
        mapped.getOperations().add(bound3a);
        
        Operation op3b = newOperationBuilder()
                .withName("operation3b")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withOutput(newParameterBuilder().withName("output").withTarget(type1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        unmapped.getOperations().add(op3b);
        
        Operation bound3b = newOperationBuilder()
                .withName("bound3b")
                .withOperationType(OperationType.MAPPED)
                .withBinding(op3b.getFQName())
                .withCustomImplementation(false)
                .withBody("")
                .withOutput(newParameterBuilder().withName("output").withTarget(type2).build())
                .build();
        mapped.getOperations().add(bound3b);
        
        Operation op3c = newOperationBuilder()
                .withName("operation3c")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withFaults(newParameterBuilder().withName("fault").withTarget(type1).withLower(1).withUpper(1).build())
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        unmapped.getOperations().add(op3c);
        
        Operation bound3c = newOperationBuilder()
                .withName("bound3c")
                .withOperationType(OperationType.MAPPED)
                .withBinding(op3c.getFQName())
                .withCustomImplementation(false)
                .withBody("")
                .withFaults(ImmutableList.of(newParameterBuilder().withName("fault").withTarget(type1).withLower(1).withUpper(1).build(),
                            newParameterBuilder().withName("fault2").withTarget(type2).withLower(1).withUpper(1).build()))
                .build();
        mapped.getOperations().add(bound3c);
        
        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(mapped,entity,unmapped,other,type1,type2,entityImpl, otherImpl, mappedImpl)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "BindingParametersOfMappedOperationAreValid|Binding of mapped operation: mapped.bound2b must match the parameters of its binding",
                "BindingParametersOfMappedOperationAreValid|Binding of mapped operation: mapped.bound2a must match the parameters of its binding",
                "BindingParametersOfMappedOperationAreValid|Binding of mapped operation: mapped.bound2c must match the parameters of its binding",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.bound2 must be the name of a non static operation in the mapping of the referencing transfer object type",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.bound3b must be the name of a non static operation in the mapping of the referencing transfer object type",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.bound3a must be the name of a non static operation in the mapping of the referencing transfer object type",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.bound2d must be the name of a non static operation in the mapping of the referencing transfer object type",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.bound3c must be the name of a non static operation in the mapping of the referencing transfer object type",
                "BindingOfMappedOperationIsValid|Binding of mapped operation: mapped.bound1 must be the name of a non static operation in the mapping of the referencing transfer object type"),
                null);
    }
    
    @Test
    void testOverridingWithValidParameters() throws Exception {
        log.info("Testing constraint: OverridingWithValidInputTarget");

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(7).withScale(0).build();
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        decorateWithIdAttribute(mapping, numeric);
        
        EntityType target = newEntityTypeBuilder()
                .withName("target")
                .build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        decorateWithIdAttribute(target, numeric);
        
        EntityType wrongTarget = newEntityTypeBuilder()
                .withName("wrongTarget")
                .build();
        wrongTarget.setMapping(newMappingBuilder().withTarget(wrongTarget).build());
        decorateWithIdAttribute(wrongTarget, numeric);

        Operation operation1 = newOperationBuilder().withName("operation1").withOperationType(OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(target).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden1 = newOperationBuilder().withName("operation1").withOperationType(OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(wrongTarget).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation2 = newOperationBuilder().withName("operation2").withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(target).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden2 = newOperationBuilder().withName("operation2").withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(wrongTarget).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation3 = newOperationBuilder().withName("operation3").withOperationType(OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(target).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden3 = newOperationBuilder().withName("operation3").withOperationType(OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(target).withUpper(2).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation4 = newOperationBuilder().withName("operation4").withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(target).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden4 = newOperationBuilder().withName("operation4").withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(target).withLower(3).withUpper(4).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation5 = newOperationBuilder().withName("operation5").withOperationType(OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(target).build())
                .withBinding("")
                .build();

        Operation overriden5 = newOperationBuilder().withName("operation5").withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation6 = newOperationBuilder().withName("operation6").withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(target).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden6 = newOperationBuilder().withName("operation6").withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation7 = newOperationBuilder().withName("operation7").withOperationType(OperationType.INSTANCE)
                .withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).withLower(1).withUpper(1).build(),
                        newParameterBuilder().withName("fault2").withTarget(target).build()))
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden7 = newOperationBuilder().withName("operation7").withOperationType(OperationType.INSTANCE)
                .withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).withLower(1).withUpper(1).build(),
                        newParameterBuilder().withName("fault2").withTarget(wrongTarget).withLower(1).withUpper(1).build()))
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation operation8 = newOperationBuilder().withName("operation8").withOperationType(OperationType.INSTANCE)
                .withFaults(ImmutableList.of(newParameterBuilder().withName("fault1")
                            .withUpper(5).withTarget(target).build()))
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overriden8 = newOperationBuilder().withName("operation8").withOperationType(OperationType.INSTANCE)
                .withFaults(ImmutableList.of(newParameterBuilder().withName("fault1").withTarget(target).withLower(1).withUpper(1).build()))
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();
        
        Operation staticOp = newOperationBuilder().withName("static").withOperationType(OperationType.STATIC)
                .withInput(newParameterBuilder().withName("input").withTarget(target).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        Operation overridenStatic = newOperationBuilder().withName("static").withOperationType(OperationType.STATIC)
                .withInput(newParameterBuilder().withName("input").withTarget(wrongTarget).build())
                .withBinding("")
                .withBody("//todo")
                .withCustomImplementation(false)
                .build();

        EntityType parent = newEntityTypeBuilder().withName("parent")
                .withOperations(ImmutableList.of(operation1, operation2, operation3, operation4, operation5, operation6, operation7, operation8, staticOp))
                .build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());
        decorateWithIdAttribute(parent, numeric);

        EntityType child = newEntityTypeBuilder().withName("child")
                .withOperations(ImmutableList.of(overriden1, overriden1, overriden2, overriden3, overriden4, overriden5, overriden6, overriden7, overriden8, overridenStatic))
                .build();
        child.setMapping(newMappingBuilder().withTarget(child).build());
        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent,child,mapping, target, wrongTarget, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "OverridingOperationWithValidParameters|Operation: child.operation7 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation8 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation1 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation2 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation5 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation6 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation3 cannot override operations.",
                "OverridingOperationWithValidParameters|Operation: child.operation4 cannot override operations.",
                "FaultCardinalityIsValid|Cardinality of fault parameter: parent.operation7.fault2 must be 1..1",
                "FaultCardinalityIsValid|Cardinality of fault parameter: parent.operation8.fault1 must be 1..1"),
                null);
    }
    
    @Test
    void testInheritedNamesAndOperationNameAreUnique() throws Exception {
        log.info("Testing constraint: InheritedNamesAndOwnStaticOperationNameAreUnique");

        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(7).withScale(0).build();
        
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        decorateWithIdAttribute(mapping, numeric);
        Operation binding = newOperationBuilder().withName("binding").withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        mapping.getOperations().add(binding);
        
        Operation staticBinding = newOperationBuilder().withName("staticBinding").withOperationType(OperationType.STATIC)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        mapping.getOperations().add(staticBinding);

        Operation operation = newOperationBuilder().withName("operation").withOperationType(OperationType.MAPPED)
                .withBinding("binding")
                .withCustomImplementation(false)
                .withBody("")
                .build();
        
        DataMember attribute = newDataMemberBuilder().withName("static").withDataType(str).withMemberType(MemberType.TRANSIENT).build();
        
        Operation staticOp1 = newOperationBuilder().withName("static").withOperationType(OperationType.STATIC)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        Operation staticOp2 = newOperationBuilder().withName("operation").withOperationType(OperationType.STATIC)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();

        TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(operation)
                .withAttributes(attribute)
                .withMapping(newMappingBuilder().withTarget(mapping).build())
                .build();

        TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(ImmutableList.of(staticOp1,staticOp2))
                .withMapping(newMappingBuilder().withTarget(mapping).build())
                .build();

        child.getGeneralizations().add(newGeneralizationBuilder().withTarget(parent).build());

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent, child, mapping, str, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "InheritedNamesAndOwnStaticOperationNameAreUnique|Static operation: child.static has the same name as inherited content(s)",
                "InheritedNamesAndOwnStaticOperationNameAreUnique|Static operation: child.operation has the same name as inherited content(s)"),
                null);
    }
    
    @Test
    void testInitializerOperationIsValid() throws Exception {
        log.info("Testing constraint: InitializerOperationIsValid");
        
        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(7).withScale(0).build();
        
        TransferObjectType type = newTransferObjectTypeBuilder()
                .withName("type")
                .build();
        
        EntityType mapping = newEntityTypeBuilder().withName("mapping").build();
        mapping.setMapping(newMappingBuilder().withTarget(mapping).build());
        decorateWithIdAttribute(mapping, numeric);
        
        Operation initOne = newOperationBuilder().withName("initOne").withOperationType(OperationType.INSTANCE)
                .withInitializer(true)
                .withCustomImplementation(false)
                .withBinding("")
                .build();
        mapping.getOperations().add(initOne);
        
        Operation initOneStatic = newOperationBuilder().withName("initOneStatic").withOperationType(OperationType.STATIC)
                .withInitializer(true)
                .withInput(newParameterBuilder().withName("input").withTarget(type).build())
                .withBinding("")
                .withCustomImplementation(false)
                .build();
        mapping.getOperations().add(initOneStatic);
        
        TransferObjectType transferObject = newTransferObjectTypeBuilder().withName("transfer").withMapping(newMappingBuilder().withTarget(mapping)).build();
        
        Operation initTwo = newOperationBuilder().withName("initTwo").withOperationType(OperationType.MAPPED)
                .withBinding("initOne")
                .withInitializer(true)
                .withCustomImplementation(false)
                .build();
        transferObject.getOperations().add(initTwo);
        
        Operation initTwoStatic = newOperationBuilder().withName("initTwoStatic").withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInput(newParameterBuilder().withName("input").withTarget(type).build())
                .withInitializer(true)
                .withCustomImplementation(false)
                .build();
        transferObject.getOperations().add(initTwoStatic);

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(mapping, type, transferObject, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "InitializerOperationIsValid|Initializer operation: mapping.initOne must be static without input.",
                "InitializerOperationIsValid|Initializer operation: mapping.initOneStatic must be static without input.",
                "InitializerOperationIsValid|Initializer operation: transfer.initTwoStatic must be static without input.",
                "InitializerOperationIsValid|Initializer operation: transfer.initTwo must be static without input.",
                "InstanceOperationHasImplementation|Instance operation: mapping.initOne must have implementation",
                "StaticOperationHasImplementation|Static operation: transfer.initTwoStatic must have implementation",
                "StaticOperationHasImplementation|Static operation: mapping.initOneStatic must have implementation"),
                null);
    }
    
    @Test
    void testOperationNameIsValid() throws Exception {
        log.info("Testing constraints: OperationNameIsNotSetter, OperationNameIsNotGetter");
        
        StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();
        
        EntityType parent = newEntityTypeBuilder().withName("parent").build();
        parent.setMapping(newMappingBuilder().withTarget(parent).build());
        
        DataMember attribute1 = newDataMemberBuilder().withName("Attribute1").withDataType(str).withIdentifier(true).build();
        attribute1.setBinding(attribute1);
        parent.getAttributes().add(attribute1);
        
        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1").withTarget(parent).build();
        relation1.setBinding(relation1);
        parent.getRelations().add(relation1);
        
        EntityType entityType = newEntityTypeBuilder().withName("entityType").withGeneralizations(newGeneralizationBuilder().withTarget(parent)).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());
        
        DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str).build();
        attribute2.setBinding(attribute2);
        entityType.getAttributes().add(attribute2);
        
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("Relation2").withTarget(entityType).build();
        relation2.setBinding(relation2);
        entityType.getRelations().add(relation2);
        
        Operation operation1 = newOperationBuilder().withName("getRelation1")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation2 = newOperationBuilder().withName("getRelation2")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation3 = newOperationBuilder().withName("setRelation1")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation4 = newOperationBuilder().withName("setRelation2")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation5 = newOperationBuilder().withName("getattribute1")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation6 = newOperationBuilder().withName("getAttribute2")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation7 = newOperationBuilder().withName("setAttribute1")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        Operation operation8 = newOperationBuilder().withName("SETATTRIBUTE2")
                .withOperationType(OperationType.INSTANCE)
                .withCustomImplementation(false).withBinding("")
                .withBody("// to do")
                .build();
        
        entityType.getOperations().addAll(ImmutableList.of(operation1,operation2,operation3,operation4,operation5,operation6,operation7,operation8));

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent, str)).build();

        esmModel.addContent(m);
        
        EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
            r.setRangeType(RangeType.DERIVED);
            r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
        });
        
        runEpsilon(ImmutableList.of("OperationNameIsNotGetter|Name of operation entityType.getRelation2 cannot be an attribute or relation getter.",
                "OperationNameIsNotGetter|Name of operation entityType.getRelation1 cannot be an attribute or relation getter.",
                "OperationNameIsNotSetter|Name of operation entityType.SETATTRIBUTE2 cannot be an attribute or relation setter.",
                "OperationNameIsNotGetter|Name of operation entityType.getAttribute2 cannot be an attribute or relation getter.",
                "OperationNameIsNotSetter|Name of operation entityType.setAttribute1 cannot be an attribute or relation setter.",
                "OperationNameIsNotSetter|Name of operation entityType.setRelation2 cannot be an attribute or relation setter.",
                "OperationNameIsNotGetter|Name of operation entityType.getattribute1 cannot be an attribute or relation getter.",
                "OperationNameIsNotSetter|Name of operation entityType.setRelation1 cannot be an attribute or relation setter."),
                null);
    }
    
    @Test
    void testStaticOperationIsNotOverridenByNonStaticOperation() throws Exception {
        log.info("Testing constraint: StaticOperationIsNotOverridenByNonStaticOperation");

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(7).withScale(0).build();
        
        Operation binding = newOperationBuilder().withName("binding").withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();
        EntityType e1 = newEntityTypeBuilder().withName("e1").build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());
        decorateWithIdAttribute(e1, numeric);
        e1.getOperations().add(binding);
        EntityType e2 = newEntityTypeBuilder().withName("e2").withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .withOperations(binding).build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());
        decorateWithIdAttribute(e2, numeric);
        
        Operation staticOperation = newOperationBuilder().withName("static").withOperationType(OperationType.STATIC)
                .withBinding("")
                .withCustomImplementation(false)
                .withBody("//todo")
                .build();

        Operation operation = newOperationBuilder().withName("static").withOperationType(OperationType.MAPPED)
                .withBinding("binding")
                .withCustomImplementation(false)
                .withBody("")
                .build();

        TransferObjectType parent = newTransferObjectTypeBuilder().withName("parent").withOperations(staticOperation)
                .withMapping(newMappingBuilder().withTarget(e1).build())
                .build();

        TransferObjectType child = newTransferObjectTypeBuilder().withName("child").withOperations(operation)
                .withMapping(newMappingBuilder().withTarget(e2).build())
                .withGeneralizations(newGeneralizationBuilder().withTarget(parent).build())
                .build();

        Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(parent, child, e1, e2, numeric)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "StaticOperationIsNotOverridenByNonStaticOperation|Non-static operation: child.static cannot override static operation."),
                null);
    }

    @Test
    void testQueryParameterTypeShouldBeFlat() throws Exception {
        log.info("Testing constraint: QueryParameterTypeShouldBeFlat");

        NumericType doubleType = newNumericTypeBuilder().withName("Double").withPrecision(15).withScale(4).build();

        DataMember numberOfEntity = newDataMemberBuilder()
                .withName("number")
                .withDataType(doubleType)
                .withMemberType(MemberType.STORED)
                .build();
        useDataMember(numberOfEntity)
                .withBinding(numberOfEntity)
                .build();
        EntityType entity = newEntityTypeBuilder().withName("Entity")
                .withAttributes(numberOfEntity)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        TransferObjectType parameter = newTransferObjectTypeBuilder()
                .withName("Parameter")
                .withAttributes(newDataMemberBuilder()
                        .withName("n")
                        .withDataType(doubleType)
                        .withMemberType(MemberType.DERIVED)
                        .withGetterExpression("M::Entity!avg(e | e.number)")
                        .build())
                .build();

        useTransferObjectType(parameter)
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName("invalid")
                        .withTarget(parameter)
                        .withLower(0).withUpper(-1)
                        .withMemberType(MemberType.TRANSIENT)
                        .withRelationKind(RelationKind.AGGREGATION)
                        .build())
                .build();

        DataMember queryAttribute = newDataMemberBuilder()
                .withName("numberOfEntitiesAboveAverage")
                .withIsQuery(true)
                .withDataType(doubleType)
                .withMemberType(MemberType.DERIVED)
                .withInput(parameter)
                .withGetterExpression("M::Entity!filter(e | e.number > input.n)!count()")
                .build();

        TransferObjectType system = newTransferObjectTypeBuilder()
                .withName("System")
                .withAttributes(queryAttribute)
                .withQueries(queryAttribute)
                .build();

        Model m = newModelBuilder()
                .withName("M")
                .withElements(ImmutableList.of(doubleType, entity, parameter, system))
                .build();

        esmModel.addContent(m);
        runEpsilon(Collections.emptyList(),
                ImmutableList.of("QueryParameterTypeShouldBeFlat|Transfer object type: Parameter should have no relations.",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
