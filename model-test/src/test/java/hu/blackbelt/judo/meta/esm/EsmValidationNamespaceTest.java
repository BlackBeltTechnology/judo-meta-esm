package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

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
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.type.StringType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (namespace rules).
 *
 * <p>This test class validates namespace validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * <p>Validation rules tested:
 * <ul>
 *   <li>{@code NamedElementValidations} - Element naming rules</li>
 *   <li>{@code ModelValidations} - Model-level rules</li>
 * </ul>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationNamespaceTest extends AbstractEsmValidationTest {

    // model.evl - Model validations

    /**
     * Test constraint: StandaloneModelLoadedOnly
     *
     * <p>Verifies that loading multiple models produces a validation error.
     */
    @ParameterizedTest(name = "testStandaloneModelLoadedOnly [{0}]")
    @EnumSource(ValidatorType.class)
    void testStandaloneModelLoadedOnly(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: StandaloneModelLoadedOnly [{}]", type);

        Model a = newModelBuilder().withName("A").build();
        Model b = newModelBuilder().withName("B").build();

        esmModel.addContent(a);
        esmModel.addContent(b);

        // Each Model instance triggers: 1x StandaloneModelLoadedOnly error + 1x AtLeastOneActorIsDefined warning
        runValidation(
            ImmutableList.of(
                "StandaloneModelLoadedOnly",
                "StandaloneModelLoadedOnly"
            ),
            ImmutableList.of(
                "AtLeastOneActorIsDefined",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    // namedElement.evl - NamedElement validations

    /**
     * Test constraint: ElementNameNotEmpty
     *
     * <p>Verifies that empty element names produce a validation error.
     */
    @ParameterizedTest(name = "testElementNameNotEmpty [{0}]")
    @EnumSource(ValidatorType.class)
    void testElementNameNotEmpty(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: ElementNameNotEmpty [{}]", type);

        StringType stringType = newStringTypeBuilder()
            .withName("")
            .withMaxLength(255)
            .build();
        Model m = ModelBuilder.create()
            .withName("M")
            .withElements(ImmutableList.of(stringType))
            .build();

        esmModel.addContent(m);
        runValidation(ImmutableList.of("ElementNameNotEmpty"), null);
    }

    /**
     * Test constraint: NamedElementNameContainsValidCharacters
     *
     * <p>Verifies that names with invalid characters (e.g., $) produce a validation error.
     */
    @ParameterizedTest(
        name = "testNamedElementNameContainsValidCharacters [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testNamedElementNameContainsValidCharacters(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementNameContainsValidCharacters [{}]",
            type
        );

        StringType stringType = newStringTypeBuilder()
            .withName("string$string")
            .withMaxLength(255)
            .build();
        Model m = ModelBuilder.create()
            .withName("M")
            .withElements(ImmutableList.of(stringType))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("NamedElementNameContainsValidCharacters"),
            null
        );
    }

    /**
     * Test constraint: NamedElementNameCannotContainSubsequentUnderscores
     *
     * <p>Verifies that names with double underscores produce a validation error.
     */
    @ParameterizedTest(
        name = "testNamedElementNameCannotContainSubsequentUnderscores [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testNamedElementNameCannotContainSubsequentUnderscores(
        ValidatorType type
    ) throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementNameCannotContainSubsequentUnderscores [{}]",
            type
        );

        StringType stringType = newStringTypeBuilder()
            .withName("str__ing")
            .withMaxLength(255)
            .build();
        Model m = ModelBuilder.create()
            .withName("M")
            .withElements(ImmutableList.of(stringType))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of(
                "NamedElementNameCannotContainSubsequentUnderscores"
            ),
            null
        );
    }

    /**
     * Test constraint: NamedElementNameFirstCharacterMustBeALetter
     *
     * <p>Verifies that names starting with a digit produce a validation error.
     */
    @ParameterizedTest(
        name = "testNamedElementNameFirstCharacterMustBeALetter [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testNamedElementNameFirstCharacterMustBeALetter(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementNameFirstCharacterMustBeALetter [{}]",
            type
        );

        StringType stringType = newStringTypeBuilder()
            .withName("0string")
            .withMaxLength(255)
            .build();
        Model m = ModelBuilder.create()
            .withName("M")
            .withElements(ImmutableList.of(stringType))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("NamedElementNameFirstCharacterMustBeALetter"),
            null
        );
    }

    /**
     * Test constraint: NamedElementNameLastCharacterCannotBeUnderscore
     *
     * <p>Verifies that names ending with an underscore produce a validation error.
     */
    @ParameterizedTest(
        name = "testNamedElementNameLastCharacterCannotBeUnderscore [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testNamedElementNameLastCharacterCannotBeUnderscore(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementNameLastCharacterCannotBeUnderscore [{}]",
            type
        );

        StringType stringType = newStringTypeBuilder()
            .withName("string_")
            .withMaxLength(255)
            .build();
        Model m = ModelBuilder.create()
            .withName("M")
            .withElements(ImmutableList.of(stringType))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("NamedElementNameLastCharacterCannotBeUnderscore"),
            null
        );
    }

    /**
     * Test constraint: NamedElementIsUniqueInItsContainer
     *
     * <p>Verifies that duplicate names in the same container produce a validation error.
     */
    @ParameterizedTest(name = "testNamedElementIsUniqueInItsContainer [{0}]")
    @EnumSource(ValidatorType.class)
    void testNamedElementIsUniqueInItsContainer(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementIsUniqueInItsContainer [{}]",
            type
        );

        StringType stringType1 = newStringTypeBuilder()
            .withName("MyString")
            .withMaxLength(255)
            .build();
        StringType stringType2 = newStringTypeBuilder()
            .withName("MyString")
            .withMaxLength(128)
            .build();

        Model m = ModelBuilder.create()
            .withName("M")
            .withElements(ImmutableList.of(stringType1, stringType2))
            .build();

        esmModel.addContent(m);
        runValidation(
            ImmutableList.of("NamedElementIsUniqueInItsContainer"),
            null
        );
    }

    /**
     * Test that a valid model with proper names passes validation.
     *
     * <p>This is a positive test to ensure the framework doesn't produce false positives.
     * Note: Expects "AtLeastOneActorIsDefined" warning since no actors are defined.
     */
    @ParameterizedTest(name = "testValidModelPassesValidation [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidModelPassesValidation(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing that valid model passes validation [{}]", type);

        StringType stringType = newStringTypeBuilder()
            .withName("ValidString")
            .withMaxLength(255)
            .build();
        Model m = ModelBuilder.create()
            .withName("ValidModel")
            .withElements(ImmutableList.of(stringType))
            .build();

        esmModel.addContent(m);

        // Expect warning about missing actors
        runValidation(null, ImmutableList.of("AtLeastOneActorIsDefined"));
    }
}
