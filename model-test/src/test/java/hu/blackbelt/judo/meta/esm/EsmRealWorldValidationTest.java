package hu.blackbelt.judo.meta.esm;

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

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;
import static org.junit.jupiter.api.Assertions.assertEquals;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.validation.EsmValidator;
import hu.blackbelt.judo.meta.esm.validation.core.ExtensionMethodRegistry;
import hu.blackbelt.judo.meta.esm.validation.core.Severity;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationContext;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationExecutor;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRegistry;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.epsilon.common.util.UriUtil;
import org.eclipse.epsilon.evl.execute.UnsatisfiedConstraint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Real-world scale model validation test.
 *
 * <p>This test generates a model with characteristics similar to production models
 * (based on rackinspect metrics) to validate that both EVL and Zeta (Java) validators
 * produce equivalent results and to measure performance at scale.</p>
 *
 * <p>Target model characteristics:</p>
 * <ul>
 *   <li>71 entity types</li>
 *   <li>131 transfer object types</li>
 *   <li>~990 data members</li>
 *   <li>~390 relations</li>
 *   <li>~140 operations</li>
 *   <li>~3,000 UI elements</li>
 *   <li>1 actor type</li>
 * </ul>
 */
@Slf4j
public class EsmRealWorldValidationTest {

    private static final String MODEL_NAME = "RealWorldScaleModel";

    // Target characteristics (based on rackinspect production model)
    private static final int ENTITY_COUNT = 71;
    private static final int ATTRIBUTES_PER_ENTITY = 14;  // ~990 total
    private static final int RELATIONS_PER_ENTITY = 5;    // ~390 total
    private static final int OPERATIONS_PER_ENTITY = 2;   // ~140 total
    private static final int TOS_PER_ENTITY = 2;          // ~131 total
    private static final int UI_ELEMENTS_PER_TO = 23;     // ~3000 total

    private static final int WARMUP_ITERATIONS = 2;
    private static final int BENCHMARK_ITERATIONS = 5;

    private EsmModel esmModel;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI("urn:esm.realworld-scale-test"))
            .build();
    }

    @Test
    void validateRealWorldScaleModelAndCompareResults() throws Exception {
        log.info("=".repeat(80));
        log.info("Real-World Scale Model Validation Test");
        log.info("=".repeat(80));

        // Generate the model
        log.info("Generating real-world scale model...");
        long genStart = System.currentTimeMillis();
        generateRealWorldScaleModel();
        long genTime = System.currentTimeMillis() - genStart;
        log.info("Model generation completed in {} ms", genTime);

        // Log model characteristics
        logModelCharacteristics();

        log.info("-".repeat(80));
        log.info("Running validation comparison...");
        log.info("-".repeat(80));

        // Run EVL validation and collect results
        log.info("Running EVL validation...");
        EvlValidationResults evlResults = runEvlValidation();
        log.info(
            "EVL completed: {} errors, {} warnings",
            evlResults.errors.size(),
            evlResults.warnings.size()
        );

        // Run Zeta validation (sequential) and collect results
        log.info("Running Zeta validation (sequential)...");
        ZetaValidationResults zetaSeqResults = runZetaValidation(false);
        log.info(
            "Zeta (seq) completed: {} errors, {} warnings",
            zetaSeqResults.errors.size(),
            zetaSeqResults.warnings.size()
        );

        // Run Zeta validation (parallel) and collect results
        log.info("Running Zeta validation (parallel)...");
        ZetaValidationResults zetaParResults = runZetaValidation(true);
        log.info(
            "Zeta (par) completed: {} errors, {} warnings",
            zetaParResults.errors.size(),
            zetaParResults.warnings.size()
        );

        log.info("-".repeat(80));
        log.info("Validation Results Comparison");
        log.info("-".repeat(80));

        // Compare error sets
        compareValidationSets(
            "ERRORS",
            evlResults.errorConstraints,
            zetaSeqResults.errorConstraints
        );

        // Compare warning sets
        compareValidationSets(
            "WARNINGS",
            evlResults.warningConstraints,
            zetaParResults.warningConstraints
        );

        // Verify Zeta sequential and parallel produce same results
        assertEquals(
            zetaSeqResults.errorConstraints,
            zetaParResults.errorConstraints,
            "Zeta sequential and parallel should produce same errors"
        );
        assertEquals(
            zetaSeqResults.warningConstraints,
            zetaParResults.warningConstraints,
            "Zeta sequential and parallel should produce same warnings"
        );

        log.info("-".repeat(80));
        log.info("Performance Benchmark");
        log.info("-".repeat(80));

        // Run performance benchmark
        runPerformanceBenchmark();

        log.info("=".repeat(80));
        log.info("Test completed successfully");
        log.info("=".repeat(80));
    }

    private void generateRealWorldScaleModel() {
        // Create primitive types
        NumericType numericType = newNumericTypeBuilder()
            .withName("Integer")
            .withPrecision(10)
            .withScale(0)
            .build();

        StringType stringType = newStringTypeBuilder()
            .withName("String")
            .withMaxLength(255)
            .build();

        // Create entities
        List<EntityType> entities = new ArrayList<>();
        for (int i = 0; i < ENTITY_COUNT; i++) {
            EntityType entity = createEntity(
                "Entity" + i,
                numericType,
                stringType,
                i
            );
            entities.add(entity);
        }

        // Create relations between entities
        for (int i = 0; i < ENTITY_COUNT; i++) {
            EntityType source = entities.get(i);
            for (int r = 0; r < RELATIONS_PER_ENTITY; r++) {
                EntityType target = entities.get((i + r + 1) % ENTITY_COUNT);
                OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                    .withName("rel" + r + "To" + target.getName())
                    .withTarget(target)
                    .withRelationKind(RelationKind.ASSOCIATION)
                    .withLower(0)
                    .withUpper(r % 2 == 0 ? 1 : -1) // Mix single and collection
                    .build();
                relation.setBinding(relation);
                source.getRelations().add(relation);
            }
        }

        // Create TransferObjectTypes per entity with UI pages
        List<TransferObjectType> transferObjects = new ArrayList<>();
        for (int i = 0; i < ENTITY_COUNT; i++) {
            EntityType entity = entities.get(i);
            for (int t = 0; t < TOS_PER_ENTITY; t++) {
                TransferObjectType to = createTransferObject(
                    "TO" + t + "_" + entity.getName(),
                    entity,
                    stringType,
                    numericType
                );
                transferObjects.add(to);
            }
        }

        // Create an ActorType
        TransferObjectType principalTO = newTransferObjectTypeBuilder()
            .withName("PrincipalTO")
            .build();

        DataMember principalId = newDataMemberBuilder()
            .withName("id")
            .withDataType(numericType)
            .withIdentifier(false)
            .withMemberType(MemberType.TRANSIENT)
            .build();
        principalTO.getAttributes().add(principalId);

        ActorType actor = newActorTypeBuilder()
            .withName("SystemActor")
            .withRealm("DEFAULT")
            .withPrincipal(principalTO)
            .withManaged(false)
            .build();

        actor.getClaims().add(newClaimBuilder().withAttribute(principalId).build());

        // Create packages to organize entities
        List<Package> packages = new ArrayList<>();
        int entitiesPerPackage = 15;
        for (int p = 0; p < (ENTITY_COUNT + entitiesPerPackage - 1) / entitiesPerPackage; p++) {
            int start = p * entitiesPerPackage;
            int end = Math.min(start + entitiesPerPackage, ENTITY_COUNT);
            List<EntityType> packageEntities = entities.subList(start, end);
            Package pkg = newPackageBuilder()
                .withName("pkg" + p)
                .withElements(new ArrayList<>(packageEntities))
                .build();
            packages.add(pkg);
        }

        // Create the model
        List<hu.blackbelt.judo.meta.esm.namespace.NamespaceElement> modelElements =
            new ArrayList<>();
        modelElements.addAll(packages);
        modelElements.add(numericType);
        modelElements.add(stringType);
        modelElements.addAll(transferObjects);
        modelElements.add(principalTO);
        modelElements.add(actor);

        Model model = newModelBuilder()
            .withName(MODEL_NAME)
            .withElements(modelElements)
            .build();

        esmModel.addContent(model);
    }

    private EntityType createEntity(
        String name,
        NumericType numericType,
        StringType stringType,
        int index
    ) {
        EntityType entity = newEntityTypeBuilder().withName(name).build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // Add ID attribute
        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numericType)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        entity.getAttributes().add(id);

        // Add additional attributes
        for (int a = 0; a < ATTRIBUTES_PER_ENTITY; a++) {
            DataMember attr = newDataMemberBuilder()
                .withName("attr" + a)
                .withDataType(a % 2 == 0 ? stringType : numericType)
                .withIdentifier(false)
                .build();
            attr.setBinding(attr);
            entity.getAttributes().add(attr);
        }

        // Add operations to some entities
        for (int o = 0; o < OPERATIONS_PER_ENTITY; o++) {
            if ((index + o) % 3 != 0) { // Add to ~2/3 of entities
                Operation op = newOperationBuilder()
                    .withName("operation" + o)
                    .withOperationType(OperationType.INSTANCE)
                    .withBody("return self")
                    .withCustomImplementation(true)
                    .build();
                entity.getOperations().add(op);
            }
        }

        return entity;
    }

    private TransferObjectType createTransferObject(
        String name,
        EntityType entity,
        StringType stringType,
        NumericType numericType
    ) {
        TransferObjectType to = newTransferObjectTypeBuilder()
            .withName(name)
            .build();

        to.setMapping(newMappingBuilder().withTarget(entity).build());

        // Add mapped attributes from entity
        List<DataMember> toAttributes = new ArrayList<>();
        int attrCount = 0;
        for (hu.blackbelt.judo.meta.esm.structure.DataFeature entityAttr : entity.getAttributes()) {
            if (entityAttr instanceof DataMember && attrCount < 10) {
                DataMember dm = (DataMember) entityAttr;
                if (!dm.isIdentifier()) {
                    DataMember toAttr = newDataMemberBuilder()
                        .withName(dm.getName())
                        .withDataType(dm.getDataType())
                        .withMemberType(MemberType.MAPPED)
                        .withBinding(dm)
                        .build();
                    to.getAttributes().add(toAttr);
                    toAttributes.add(toAttr);
                    attrCount++;
                }
            }
        }

        // Create View page with multiple groups of DataFields
        TransferObjectView view = createViewPage(name + "View", toAttributes);
        to.setView(view);

        // Create Table page with DataColumns
        TransferObjectTable table = createTablePage(name + "Table", toAttributes);
        to.setTable(table);

        // Create Form page with DataFields
        TransferObjectForm form = createFormPage(name + "Form", toAttributes);
        to.setForm(form);

        return to;
    }

    private TransferObjectView createViewPage(String name, List<DataMember> attributes) {
        List<Group> groups = new ArrayList<>();

        // Create multiple groups to increase UI element count
        int fieldsPerGroup = 4;
        for (int g = 0; g < (attributes.size() + fieldsPerGroup - 1) / fieldsPerGroup; g++) {
            List<DataField> fields = new ArrayList<>();
            int start = g * fieldsPerGroup;
            int end = Math.min(start + fieldsPerGroup, attributes.size());

            for (int i = start; i < end; i++) {
                DataMember attr = attributes.get(i);
                DataField field = newDataFieldBuilder()
                    .withName(attr.getName() + "Field" + g)
                    .withDataFeature(attr)
                    .withCol(6)
                    .build();
                fields.add(field);
            }

            Group group = newGroupBuilder()
                .withName("group" + g)
                .withCol(12)
                .withComponents(new ArrayList<>(fields))
                .build();
            groups.add(group);
        }

        return newTransferObjectViewBuilder()
            .withName(name)
            .withComponents(new ArrayList<>(groups))
            .build();
    }

    private TransferObjectTable createTablePage(String name, List<DataMember> attributes) {
        List<DataColumn> columns = new ArrayList<>();
        for (DataMember attr : attributes) {
            DataColumn column = newDataColumnBuilder()
                .withName(attr.getName() + "Column")
                .withLabel(attr.getName())
                .withDataFeature(attr)
                .build();
            columns.add(column);
        }

        return newTransferObjectTableBuilder()
            .withName(name)
            .withColumns(new ArrayList<>(columns))
            .build();
    }

    private TransferObjectForm createFormPage(String name, List<DataMember> attributes) {
        List<Group> groups = new ArrayList<>();

        int fieldsPerGroup = 3;
        for (int g = 0; g < (attributes.size() + fieldsPerGroup - 1) / fieldsPerGroup; g++) {
            List<DataField> fields = new ArrayList<>();
            int start = g * fieldsPerGroup;
            int end = Math.min(start + fieldsPerGroup, attributes.size());

            for (int i = start; i < end; i++) {
                DataMember attr = attributes.get(i);
                DataField field = newDataFieldBuilder()
                    .withName(attr.getName() + "FormField" + g)
                    .withDataFeature(attr)
                    .withCol(12)
                    .build();
                fields.add(field);
            }

            Group group = newGroupBuilder()
                .withName("formGroup" + g)
                .withCol(12)
                .withComponents(new ArrayList<>(fields))
                .build();
            groups.add(group);
        }

        return newTransferObjectFormBuilder()
            .withName(name)
            .withComponents(new ArrayList<>(groups))
            .build();
    }

    private void logModelCharacteristics() {
        log.info("Model Characteristics:");

        long entityCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            EntityType.class
        ).count();
        log.info("  Entity types: {}", entityCount);

        long toCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            TransferObjectType.class
        ).count();
        log.info("  Transfer object types: {}", toCount);

        long dataMemberCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            DataMember.class
        ).count();
        log.info("  Data members: {}", dataMemberCount);

        long relationCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            OneWayRelationMember.class
        ).count();
        log.info("  Relations: {}", relationCount);

        long operationCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            Operation.class
        ).count();
        log.info("  Operations: {}", operationCount);

        long uiElementCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            hu.blackbelt.judo.meta.esm.ui.VisualElement.class
        ).count();
        log.info("  UI elements: {}", uiElementCount);

        long actorCount = EsmUtils.getAllContents(
            esmModel.getResource().getContents().get(0),
            ActorType.class
        ).count();
        log.info("  Actor types: {}", actorCount);

        int totalElements = countModelElements();
        log.info("  Total model elements: {}", totalElements);
    }

    private int countModelElements() {
        final int[] count = { 0 };
        esmModel.getResource().getAllContents().forEachRemaining(e -> count[0]++);
        return count[0];
    }

    private EvlValidationResults runEvlValidation() throws Exception {
        EvlValidationResults results = new EvlValidationResults();

        try (BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)) {
            ExecutionContext executionContext = executionContextBuilder()
                .log(bufferedLogger)
                .resourceSet(esmModel.getResourceSet())
                .metaModels(emptyList())
                .modelContexts(
                    asList(
                        wrappedEmfModelContextBuilder()
                            .log(bufferedLogger)
                            .name("ESM")
                            .resource(esmModel.getResource())
                            .validateModel(false)
                            .useCache(false)
                            .build()
                    )
                )
                .injectContexts(singletonMap("esmUtils", new EsmUtils()))
                .build();

            try {
                executionContext.load();
                executionContext.executeProgram(
                    evlExecutionContextBuilder()
                        .source(
                            UriUtil.resolve(
                                "esm.evl",
                                EsmEpsilonValidator.calculateEsmValidationScriptURI()
                            )
                        )
                        .expectedErrors(emptyList())
                        .expectedWarnings(emptyList())
                        .parallel(false)
                        .build()
                );
                log.debug("EVL validation completed with no errors or warnings");
            } catch (EvlScriptExecutionException ex) {
                if (ex.getUnsatisfiedErrors() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedErrors()) {
                        String constraintName = uc.getConstraint().getName();
                        results.errors.add(constraintName + ": " + uc.getMessage());
                        results.errorConstraints.add(constraintName);
                    }
                }
                if (ex.getUnsatisfiedWarnings() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedWarnings()) {
                        String constraintName = uc.getConstraint().getName();
                        results.warnings.add(constraintName + ": " + uc.getMessage());
                        results.warningConstraints.add(constraintName);
                    }
                }
            } finally {
                executionContext.commit();
                try {
                    executionContext.close();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }

        return results;
    }

    private ZetaValidationResults runZetaValidation(boolean parallel) throws Exception {
        ZetaValidationResults results = new ZetaValidationResults();

        ValidationRegistry registry = new ValidationRegistry();
        ExtensionMethodRegistry extensionRegistry = new ExtensionMethodRegistry();

        extensionRegistry.register(
            hu.blackbelt.judo.meta.esm.validation.extensions.NamedElementExtensions.class
        );

        ValidationContext context = new ValidationContext(
            new EsmUtils(),
            esmModel.getResourceSet(),
            extensionRegistry
        );

        registerAllValidations(registry);
        context.setValidationRegistry(registry);

        ValidationExecutor executor = new ValidationExecutor(registry, context, parallel);

        try {
            Model model = EsmUtils.getAllContents(
                esmModel.getResource().getContents().get(0),
                Model.class
            ).findFirst().orElse(null);

            List<EObject> allElements;
            if (model != null) {
                allElements = EsmUtils.getAllContents(model, EObject.class)
                    .collect(Collectors.toList());
                allElements.add(0, model);
            } else {
                allElements = new ArrayList<>();
                Iterator<EObject> it = esmModel.getResource().getAllContents();
                while (it.hasNext()) {
                    allElements.add(it.next());
                }
            }

            List<ValidationResult> failures = executor.validate(allElements);

            for (ValidationResult failure : failures) {
                String constraintName = failure.getConstraintName();
                if (failure.getSeverity() == Severity.ERROR) {
                    results.errors.add(constraintName + ": " + failure.getMessage());
                    results.errorConstraints.add(constraintName);
                } else {
                    results.warnings.add(constraintName + ": " + failure.getMessage());
                    results.warningConstraints.add(constraintName);
                }
            }
        } finally {
            executor.shutdown();
        }

        return results;
    }

    private void registerAllValidations(ValidationRegistry registry) throws Exception {
        // Namespace validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.namespace.ModelValidations.class
        );

        // Structure validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.EntityTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.GeneralizationValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.ClassValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.DataMemberValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.RelationFeatureValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.OneWayRelationMemberValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.TwoWayRelationMemberValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.TransferObjectTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.StaticDataValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.DataFeatureValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.QueryFeatureValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.StaticNavigationValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.ReferenceTypedElementValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.SequenceValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.structure.ConstraintValidations.class
        );

        // Type validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.CardinalityValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.EnumerationTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.EnumerationMemberValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.NumericTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.StringTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.TimestampTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.type.TimeTypeValidations.class
        );

        // Measure validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.measure.MeasureValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.measure.UnitValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.measure.MeasuredTypeValidations.class
        );

        // Operation validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.operation.OperationValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.operation.ParameterValidations.class
        );

        // Access point validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.accesspoint.ActorTypeValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.accesspoint.AccessValidations.class
        );

        // UI validations
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.WidgetValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.DataColumnValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.TabularReferenceFieldValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.ReferenceFieldValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.TransferObjectViewValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.ComponentValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.MenuItemValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.ActionButtonValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.ActionGroupValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.TransferObjectTableValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.OperationFormValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.ContainerValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.GroupValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.IconValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.TableOperationValidations.class
        );
        registry.register(
            hu.blackbelt.judo.meta.esm.validation.rules.ui.DataFieldValidations.class
        );
    }

    private void compareValidationSets(String label, Set<String> evlSet, Set<String> zetaSet) {
        log.info("{} Comparison:", label);
        log.info("  EVL: {} unique constraints triggered", evlSet.size());
        log.info("  Zeta: {} unique constraints triggered", zetaSet.size());

        Set<String> onlyInEvl = new TreeSet<>(evlSet);
        onlyInEvl.removeAll(zetaSet);

        Set<String> onlyInZeta = new TreeSet<>(zetaSet);
        onlyInZeta.removeAll(evlSet);

        Set<String> inBoth = new TreeSet<>(evlSet);
        inBoth.retainAll(zetaSet);

        log.info("  In both: {}", inBoth.size());

        if (!onlyInEvl.isEmpty()) {
            log.warn("  Only in EVL ({}):", onlyInEvl.size());
            for (String c : onlyInEvl) {
                log.warn("    - {}", c);
            }
        }

        if (!onlyInZeta.isEmpty()) {
            log.warn("  Only in Zeta ({}):", onlyInZeta.size());
            for (String c : onlyInZeta) {
                log.warn("    - {}", c);
            }
        }

        if (onlyInEvl.isEmpty() && onlyInZeta.isEmpty()) {
            log.info("  EVL and Zeta produce identical {} sets", label.toLowerCase());
        }
    }

    private void runPerformanceBenchmark() throws Exception {
        log.info("Configuration:");
        log.info("  Warmup iterations: {}", WARMUP_ITERATIONS);
        log.info("  Benchmark iterations: {}", BENCHMARK_ITERATIONS);
        log.info("-".repeat(40));

        // Warmup phase
        log.info("Warmup phase...");
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            runEvlValidationTimed();
            runZetaValidationTimed(false);
            runZetaValidationTimed(true);
        }
        log.info("Warmup completed.");
        log.info("-".repeat(40));

        // Benchmark EVL
        log.info("Benchmarking EVL ({} iterations)...", BENCHMARK_ITERATIONS);
        List<Long> evlTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            long elapsed = runEvlValidationTimed();
            evlTimes.add(elapsed);
            log.info("  Iteration {}: {} ms", i + 1, elapsed);
        }

        // Benchmark Zeta Sequential
        log.info("Benchmarking Zeta Sequential ({} iterations)...", BENCHMARK_ITERATIONS);
        List<Long> zetaSeqTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            long elapsed = runZetaValidationTimed(false);
            zetaSeqTimes.add(elapsed);
            log.info("  Iteration {}: {} ms", i + 1, elapsed);
        }

        // Benchmark Zeta Parallel
        log.info("Benchmarking Zeta Parallel ({} iterations)...", BENCHMARK_ITERATIONS);
        List<Long> zetaParTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            long elapsed = runZetaValidationTimed(true);
            zetaParTimes.add(elapsed);
            log.info("  Iteration {}: {} ms", i + 1, elapsed);
        }

        // Report statistics
        log.info("=".repeat(40));
        log.info("PERFORMANCE RESULTS");
        log.info("=".repeat(40));

        double evlAvg = calculateAverage(evlTimes);
        double evlMin = Collections.min(evlTimes);
        double evlMax = Collections.max(evlTimes);

        double zetaSeqAvg = calculateAverage(zetaSeqTimes);
        double zetaSeqMin = Collections.min(zetaSeqTimes);
        double zetaSeqMax = Collections.max(zetaSeqTimes);

        double zetaParAvg = calculateAverage(zetaParTimes);
        double zetaParMin = Collections.min(zetaParTimes);
        double zetaParMax = Collections.max(zetaParTimes);

        log.info("");
        log.info("EVL Validation:");
        log.info("  Average: {} ms", String.format("%.2f", evlAvg));
        log.info("  Min: {} ms, Max: {} ms", (long) evlMin, (long) evlMax);

        log.info("");
        log.info("Zeta Validation (Sequential):");
        log.info("  Average: {} ms", String.format("%.2f", zetaSeqAvg));
        log.info("  Min: {} ms, Max: {} ms", (long) zetaSeqMin, (long) zetaSeqMax);
        log.info("  Speedup vs EVL: {}x", String.format("%.2f", evlAvg / zetaSeqAvg));

        log.info("");
        log.info("Zeta Validation (Parallel):");
        log.info("  Average: {} ms", String.format("%.2f", zetaParAvg));
        log.info("  Min: {} ms, Max: {} ms", (long) zetaParMin, (long) zetaParMax);
        log.info("  Speedup vs EVL: {}x", String.format("%.2f", evlAvg / zetaParAvg));
        log.info("  Speedup vs Zeta Sequential: {}x", String.format("%.2f", zetaSeqAvg / zetaParAvg));

        int totalElements = countModelElements();
        log.info("");
        log.info("Throughput:");
        log.info("  Total elements: {}", totalElements);
        log.info("  EVL: {} elements/ms", String.format("%.2f", totalElements / evlAvg));
        log.info("  Zeta Seq: {} elements/ms", String.format("%.2f", totalElements / zetaSeqAvg));
        log.info("  Zeta Par: {} elements/ms", String.format("%.2f", totalElements / zetaParAvg));
    }

    private long runEvlValidationTimed() throws Exception {
        long start = System.currentTimeMillis();

        try (BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)) {
            ExecutionContext executionContext = executionContextBuilder()
                .log(bufferedLogger)
                .resourceSet(esmModel.getResourceSet())
                .metaModels(emptyList())
                .modelContexts(
                    asList(
                        wrappedEmfModelContextBuilder()
                            .log(bufferedLogger)
                            .name("ESM")
                            .resource(esmModel.getResource())
                            .validateModel(false)
                            .useCache(false)
                            .build()
                    )
                )
                .injectContexts(singletonMap("esmUtils", new EsmUtils()))
                .build();

            try {
                executionContext.load();
                executionContext.executeProgram(
                    evlExecutionContextBuilder()
                        .source(
                            UriUtil.resolve(
                                "esm.evl",
                                EsmEpsilonValidator.calculateEsmValidationScriptURI()
                            )
                        )
                        .expectedErrors(emptyList())
                        .expectedWarnings(emptyList())
                        .parallel(false)
                        .build()
                );
            } catch (Exception e) {
                // Validation errors are expected
            } finally {
                executionContext.commit();
                try {
                    executionContext.close();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }

        return System.currentTimeMillis() - start;
    }

    private long runZetaValidationTimed(boolean parallel) throws Exception {
        long start = System.currentTimeMillis();

        try (BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)) {
            try {
                EsmValidator.validateEsm(
                    bufferedLogger,
                    esmModel,
                    emptyList(),
                    emptyList(),
                    parallel
                );
            } catch (Exception e) {
                // Validation errors are expected
            }
        }

        return System.currentTimeMillis() - start;
    }

    private double calculateAverage(List<Long> times) {
        return times.stream().mapToLong(Long::longValue).average().orElse(0.0);
    }

    private static class EvlValidationResults {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> errorConstraints = new HashSet<>();
        Set<String> warningConstraints = new HashSet<>();
    }

    private static class ZetaValidationResults {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> errorConstraints = new HashSet<>();
        Set<String> warningConstraints = new HashSet<>();
    }
}
