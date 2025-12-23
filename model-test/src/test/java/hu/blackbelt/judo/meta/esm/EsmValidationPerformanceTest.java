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
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.epsilon.common.util.UriUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Performance benchmark test comparing EVL vs Java validation.
 *
 * <p>This test generates a large model with 100+ entities and measures
 * the validation time for both EVL and Java validators.</p>
 */
@Slf4j
public class EsmValidationPerformanceTest {

    private static final String MODEL_NAME = "PerformanceTestModel";
    private static final int ENTITY_COUNT = 150;
    private static final int ATTRIBUTES_PER_ENTITY = 5;
    private static final int RELATIONS_PER_ENTITY = 2;
    private static final int WARMUP_ITERATIONS = 1;
    private static final int BENCHMARK_ITERATIONS = 3;

    private EsmModel esmModel;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI("urn:esm.performance-test"))
            .build();
    }

    @Test
    void benchmarkEvlVsJavaValidation() throws Exception {
        log.info("=".repeat(80));
        log.info("ESM Validation Performance Benchmark");
        log.info("=".repeat(80));
        log.info("Configuration:");
        log.info("  - Entity count: {}", ENTITY_COUNT);
        log.info("  - Attributes per entity: {}", ATTRIBUTES_PER_ENTITY);
        log.info("  - Relations per entity: {}", RELATIONS_PER_ENTITY);
        log.info("  - Warmup iterations: {}", WARMUP_ITERATIONS);
        log.info("  - Benchmark iterations: {}", BENCHMARK_ITERATIONS);
        log.info("-".repeat(80));

        // Generate the large model
        log.info("Generating large model...");
        long modelGenStart = System.currentTimeMillis();
        generateLargeModel();
        long modelGenTime = System.currentTimeMillis() - modelGenStart;
        log.info("Model generation completed in {} ms", modelGenTime);

        int elementCount = countModelElements();
        log.info("Total model elements: {}", elementCount);
        log.info("-".repeat(80));

        // Warmup phase
        log.info("Warmup phase ({} iterations)...", WARMUP_ITERATIONS);
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            runEvlValidation();
            runJavaValidation(false);
            runJavaValidation(true);
        }
        log.info("Warmup completed.");
        log.info("-".repeat(80));

        // Benchmark EVL validation
        log.info(
            "Benchmarking EVL validation ({} iterations)...",
            BENCHMARK_ITERATIONS
        );
        List<Long> evlTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            runEvlValidation();
            long elapsed = System.currentTimeMillis() - start;
            evlTimes.add(elapsed);
            log.info("  EVL iteration {}: {} ms", i + 1, elapsed);
        }

        // Benchmark Java validation (sequential)
        log.info(
            "Benchmarking Java validation - Sequential ({} iterations)...",
            BENCHMARK_ITERATIONS
        );
        List<Long> javaSeqTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            runJavaValidation(false);
            long elapsed = System.currentTimeMillis() - start;
            javaSeqTimes.add(elapsed);
            log.info("  Java Sequential iteration {}: {} ms", i + 1, elapsed);
        }

        // Benchmark Java validation (parallel)
        log.info(
            "Benchmarking Java validation - Parallel ({} iterations)...",
            BENCHMARK_ITERATIONS
        );
        List<Long> javaParTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {
            long start = System.currentTimeMillis();
            runJavaValidation(true);
            long elapsed = System.currentTimeMillis() - start;
            javaParTimes.add(elapsed);
            log.info("  Java Parallel iteration {}: {} ms", i + 1, elapsed);
        }

        // Calculate statistics
        log.info("=".repeat(80));
        log.info("RESULTS");
        log.info("=".repeat(80));

        double evlAvg = calculateAverage(evlTimes);
        double evlMin = Collections.min(evlTimes);
        double evlMax = Collections.max(evlTimes);

        double javaSeqAvg = calculateAverage(javaSeqTimes);
        double javaSeqMin = Collections.min(javaSeqTimes);
        double javaSeqMax = Collections.max(javaSeqTimes);

        double javaParAvg = calculateAverage(javaParTimes);
        double javaParMin = Collections.min(javaParTimes);
        double javaParMax = Collections.max(javaParTimes);

        log.info("");
        log.info("EVL Validation:");
        log.info("  Average: {} ms", String.format("%.2f", evlAvg));
        log.info("  Min: {} ms, Max: {} ms", (long) evlMin, (long) evlMax);

        log.info("");
        log.info("Java Validation (Sequential):");
        log.info("  Average: {} ms", String.format("%.2f", javaSeqAvg));
        log.info(
            "  Min: {} ms, Max: {} ms",
            (long) javaSeqMin,
            (long) javaSeqMax
        );
        log.info(
            "  Speedup vs EVL: {}x",
            String.format("%.2f", evlAvg / javaSeqAvg)
        );

        log.info("");
        log.info("Java Validation (Parallel):");
        log.info("  Average: {} ms", String.format("%.2f", javaParAvg));
        log.info(
            "  Min: {} ms, Max: {} ms",
            (long) javaParMin,
            (long) javaParMax
        );
        log.info(
            "  Speedup vs EVL: {}x",
            String.format("%.2f", evlAvg / javaParAvg)
        );
        log.info(
            "  Speedup vs Java Sequential: {}x",
            String.format("%.2f", javaSeqAvg / javaParAvg)
        );

        log.info("");
        log.info("=".repeat(80));
        log.info("Model Statistics:");
        log.info("  Total elements validated: {}", elementCount);
        log.info(
            "  Elements per millisecond (EVL): {}",
            String.format("%.2f", elementCount / evlAvg)
        );
        log.info(
            "  Elements per millisecond (Java Seq): {}",
            String.format("%.2f", elementCount / javaSeqAvg)
        );
        log.info(
            "  Elements per millisecond (Java Par): {}",
            String.format("%.2f", elementCount / javaParAvg)
        );
        log.info("=".repeat(80));
    }

    private void generateLargeModel() {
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

        // Create relations between entities (each entity relates to next 2 entities)
        for (int i = 0; i < ENTITY_COUNT; i++) {
            EntityType source = entities.get(i);
            for (
                int r = 0;
                r < RELATIONS_PER_ENTITY && (i + r + 1) < ENTITY_COUNT;
                r++
            ) {
                EntityType target = entities.get((i + r + 1) % ENTITY_COUNT);
                OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                    .withName("relatedTo" + target.getName())
                    .withTarget(target)
                    .withRelationKind(RelationKind.ASSOCIATION)
                    .withLower(0)
                    .withUpper(1)
                    .build();
                relation.setBinding(relation);
                source.getRelations().add(relation);
            }
        }

        // Create 2 TransferObjectTypes per entity with View, Table, and Form pages
        List<TransferObjectType> transferObjects = new ArrayList<>();
        for (int i = 0; i < ENTITY_COUNT; i++) {
            EntityType entity = entities.get(i);
            // Create 2 TOs per entity (average)
            for (int t = 0; t < 2; t++) {
                TransferObjectType to = createTransferObject(
                    "TO" + t + entity.getName(),
                    entity,
                    stringType
                );
                transferObjects.add(to);
            }
        }

        // Create an ActorType to avoid the AtLeastOneActorIsDefined warning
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

        // Add a claim
        actor
            .getClaims()
            .add(newClaimBuilder().withAttribute(principalId).build());

        // Create packages to organize
        List<Package> packages = new ArrayList<>();
        int entitiesPerPackage = 20;
        for (int p = 0; p < ENTITY_COUNT / entitiesPerPackage; p++) {
            List<EntityType> packageEntities = entities.subList(
                p * entitiesPerPackage,
                Math.min((p + 1) * entitiesPerPackage, ENTITY_COUNT)
            );
            Package pkg = newPackageBuilder()
                .withName("pkg" + p)
                .withElements(new ArrayList<>(packageEntities))
                .build();
            packages.add(pkg);
        }

        // Add remaining entities to last package
        int remaining = ENTITY_COUNT % entitiesPerPackage;
        if (remaining > 0 && !packages.isEmpty()) {
            Package lastPkg = packages.get(packages.size() - 1);
            for (int i = ENTITY_COUNT - remaining; i < ENTITY_COUNT; i++) {
                lastPkg.getElements().add(entities.get(i));
            }
        }

        // Create the model
        List<
            hu.blackbelt.judo.meta.esm.namespace.NamespaceElement
        > modelElements = new ArrayList<>();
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

        // Add self-mapping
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

        // Add an operation to some entities
        if (index % 5 == 0) {
            Operation op = newOperationBuilder()
                .withName("doSomething")
                .withOperationType(OperationType.INSTANCE)
                .withBody("return self")
                .withCustomImplementation(true)
                .build();
            entity.getOperations().add(op);
        }

        return entity;
    }

    private TransferObjectType createTransferObject(
        String name,
        EntityType entity,
        StringType stringType
    ) {
        TransferObjectType to = newTransferObjectTypeBuilder()
            .withName(name)
            .build();

        // Set mapping to entity
        to.setMapping(newMappingBuilder().withTarget(entity).build());

        // Add mapped attributes from entity
        List<DataMember> toAttributes = new ArrayList<>();
        for (hu.blackbelt.judo.meta.esm.structure.DataFeature entityAttr : entity.getAttributes()) {
            if (entityAttr instanceof DataMember) {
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
                }
            }
        }

        // Create View page with DataFields in a Group
        TransferObjectView view = createViewPage(name + "View", toAttributes);
        to.setView(view);

        // Create Table page with DataColumns
        TransferObjectTable table = createTablePage(
            name + "Table",
            toAttributes
        );
        to.setTable(table);

        // Create Form page with DataFields
        TransferObjectForm form = createFormPage(name + "Form", toAttributes);
        to.setForm(form);

        return to;
    }

    private TransferObjectView createViewPage(
        String name,
        List<DataMember> attributes
    ) {
        // Create DataFields for each attribute
        List<DataField> fields = new ArrayList<>();
        for (DataMember attr : attributes) {
            DataField field = newDataFieldBuilder()
                .withName(attr.getName() + "Field")
                .withDataFeature(attr)
                .withCol(12)
                .build();
            fields.add(field);
        }

        // Create a Group containing the fields
        Group group = newGroupBuilder()
            .withName("mainGroup")
            .withCol(12)
            .withComponents(new ArrayList<>(fields))
            .build();

        return newTransferObjectViewBuilder()
            .withName(name)
            .withComponents(group)
            .build();
    }

    private TransferObjectTable createTablePage(
        String name,
        List<DataMember> attributes
    ) {
        // Create DataColumns for each attribute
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

    private TransferObjectForm createFormPage(
        String name,
        List<DataMember> attributes
    ) {
        // Create DataFields for each attribute
        List<DataField> fields = new ArrayList<>();
        for (DataMember attr : attributes) {
            DataField field = newDataFieldBuilder()
                .withName(attr.getName() + "FormField")
                .withDataFeature(attr)
                .withCol(12)
                .build();
            fields.add(field);
        }

        // Create a Group containing the fields
        Group group = newGroupBuilder()
            .withName("formGroup")
            .withCol(12)
            .withComponents(new ArrayList<>(fields))
            .build();

        return newTransferObjectFormBuilder()
            .withName(name)
            .withComponents(group)
            .build();
    }

    private int countModelElements() {
        final int[] count = { 0 };
        esmModel
            .getResource()
            .getAllContents()
            .forEachRemaining(e -> count[0]++);
        return count[0];
    }

    private void runEvlValidation() throws Exception {
        try (
            BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)
        ) {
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
                // Validation errors are expected - we're just measuring time
            } finally {
                executionContext.commit();
                try {
                    executionContext.close();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }
    }

    private void runJavaValidation(boolean parallel) throws Exception {
        try (
            BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)
        ) {
            try {
                EsmValidator.validateEsm(
                    bufferedLogger,
                    esmModel,
                    emptyList(),
                    emptyList(),
                    parallel
                );
            } catch (Exception e) {
                // Validation errors are expected - we're just measuring time
            }
        }
    }

    private double calculateAverage(List<Long> times) {
        return times.stream().mapToLong(Long::longValue).average().orElse(0.0);
    }
}
