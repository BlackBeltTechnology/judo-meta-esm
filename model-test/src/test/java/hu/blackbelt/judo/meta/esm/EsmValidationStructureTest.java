package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;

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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (structure rules).
 *
 * <p>This test class validates structure validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationStructureTest extends AbstractEsmValidationTest {

    /**
     * Helper method to decorate an entity type with an ID attribute.
     */
    private static void decorateWithIdAttribute(
        EntityType entityType,
        NumericType numericType
    ) {
        DataMember id = newDataMemberBuilder()
            .withName("id")
            .withDataType(numericType)
            .withIdentifier(true)
            .build();
        id.setBinding(id);
        useEntityType(entityType).withAttributes(id).build();
    }

    @ParameterizedTest(name = "testEntityTypeNamesAreUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testEntityTypeNamesAreUnique(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: EntityTypeNamesAreUnique [{}]", type);

        EntityType entity1 = newEntityTypeBuilder().withName("entity").build();
        entity1.setMapping(newMappingBuilder().withTarget(entity1).build());
        EntityType entity2 = newEntityTypeBuilder().withName("Entity").build();
        entity2.setMapping(newMappingBuilder().withTarget(entity2).build());

        Package p1 = newPackageBuilder()
            .withName("pkg1")
            .withElements(entity1)
            .build();
        Package p2 = newPackageBuilder()
            .withName("pkg2")
            .withElements(entity2)
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entity1, numeric);
        decorateWithIdAttribute(entity2, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(p1, p2, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            null,
            ImmutableList.of(
                "EntityTypeNamesAreUnique",
                "EntityTypeNamesAreUnique",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testEntityTypeHasMapping [{0}]")
    @EnumSource(ValidatorType.class)
    void testEntityTypeHasMapping(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: EntityTypeHasMapping [{}]", type);

        EntityType entityType = newEntityTypeBuilder()
            .withName("entityType")
            .build();

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entityType, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, numeric))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("EntityTypeHasMapping"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(
        name = "testEntityTypeMustBeAbstractIfAnOperationIsAbstract [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testEntityTypeMustBeAbstractIfAnOperationIsAbstract(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: EntityTypeMustBeAbstractIfAnOperationIsAbstract [{}]",
            type
        );

        EntityType entityType1 = newEntityTypeBuilder()
            .withName("entityType1")
            .withAbstract_(true)
            .build();
        entityType1.setMapping(
            newMappingBuilder().withTarget(entityType1).build()
        );
        EntityType entityType2 = newEntityTypeBuilder()
            .withName("entityType2")
            .build();
        entityType2.setMapping(
            newMappingBuilder().withTarget(entityType2).build()
        );
        EntityType entityType3 = newEntityTypeBuilder()
            .withName("entityType3")
            .build();
        entityType3.setMapping(
            newMappingBuilder().withTarget(entityType3).build()
        );

        entityType3
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(entityType2).build());
        entityType2
            .getGeneralizations()
            .add(newGeneralizationBuilder().withTarget(entityType1).build());

        Operation abstractOp = newOperationBuilder()
            .withName("operation")
            .withOperationType(OperationType.ABSTRACT)
            .withCustomImplementation(false)
            .withBinding("")
            .withBody("")
            .build();
        entityType1.getOperations().add(abstractOp);

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entityType1, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(
                ImmutableList.of(entityType1, entityType2, entityType3, numeric)
            )
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "EntityTypeMustBeAbstractIfAnOperationIsAbstract",
                "EntityTypeMustBeAbstractIfAnOperationIsAbstract"
            ),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testValidEntityTypePassesValidation [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidEntityTypePassesValidation(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing valid EntityType model [{}]", type);

        EntityType entityType = newEntityTypeBuilder()
            .withName("ValidEntity")
            .build();
        entityType.setMapping(
            newMappingBuilder().withTarget(entityType).build()
        );

        NumericType numeric = newNumericTypeBuilder()
            .withName("numeric")
            .withPrecision(2)
            .withScale(0)
            .build();
        decorateWithIdAttribute(entityType, numeric);

        Model m = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(entityType, numeric))
            .build();

        esmModel.addContent(m);
        // Should pass with no errors (only the AtLeastOneActorIsDefined warning from ModelValidations)
        runValidation(null, ImmutableList.of("AtLeastOneActorIsDefined"));
    }
}
