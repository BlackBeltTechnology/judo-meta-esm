package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;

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
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.type.*;
import java.util.Arrays;
import java.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (type rules).
 *
 * <p>This test class validates type validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationTypeTest extends AbstractEsmValidationTest {

    // stringType.evl - StringType validations

    @ParameterizedTest(name = "testValidMaxLength [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidMaxLength(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: ValidMaxLength [{}]", type);

        StringType str = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(-1)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(str))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("ValidMaxLength"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testMaxLengthIsNotTooLarge [{0}]")
    @EnumSource(ValidatorType.class)
    void testMaxLengthIsNotTooLarge(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: MaxLengthIsNotTooLarge [{}]", type);

        StringType str = newStringTypeBuilder()
            .withName("string")
            .withMaxLength(4001)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(str))
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of(
                "MaxLengthIsNotTooLarge",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testValidRegex [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidRegex(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: ValidRegex [{}]", type);

        StringType invalidStringType = newStringTypeBuilder()
            .withName("invalidRegexpString")
            .withRegExp("[árvíztűrőtükörfúrógép")
            .withMaxLength(100)
            .build();

        StringType validStringType = newStringTypeBuilder()
            .withName("regexpString")
            .withMaxLength(100)
            .withRegExp("árvíztűrőtükörfúrógép")
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(invalidStringType, validStringType))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("ValidRegex"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // numericType.evl - NumericType validations

    @ParameterizedTest(name = "testScaleIsLowerThanPrecision [{0}]")
    @EnumSource(ValidatorType.class)
    void testScaleIsLowerThanPrecision(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: ScaleIsLowerThanPrecision [{}]", type);

        NumericType n = newNumericTypeBuilder()
            .withName("number")
            .withPrecision(2)
            .withScale(3)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(n))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("ScaleIsLowerThanPrecision"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testValidScale [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidScale(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: ValidScale [{}]", type);

        NumericType n = newNumericTypeBuilder()
            .withName("number")
            .withScale(-1)
            .withPrecision(2)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(n))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("ValidScale"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // enumerationType.evl and enumerationMember.evl - Enumeration validations

    @ParameterizedTest(name = "testEnumerationMemberNameIsUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testEnumerationMemberNameIsUnique(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementIsUniqueInItsContainer (EnumerationMember) [{}]",
            type
        );

        EnumerationMember enumMember1 = newEnumerationMemberBuilder()
            .withName("enumMember")
            .withOrdinal(5)
            .build();

        EnumerationMember enumMember2 = newEnumerationMemberBuilder()
            .withName("enumMember")
            .withOrdinal(13)
            .build();

        EnumerationType enumeration = newEnumerationTypeBuilder()
            .withName("enumeration")
            .withMembers(Arrays.asList(enumMember1, enumMember2))
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(enumeration))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "NamedElementIsUniqueInItsContainer",
                "NamedElementIsUniqueInItsContainer"
            ),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testEnumerationMemberValueIsUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testEnumerationMemberValueIsUnique(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: EnumerationMemberValueIsUnique [{}]",
            type
        );

        EnumerationMember enumMember1 = newEnumerationMemberBuilder()
            .withName("enumMember1")
            .withOrdinal(5)
            .build();

        EnumerationMember enumMember2 = newEnumerationMemberBuilder()
            .withName("enumMember2")
            .withOrdinal(5)
            .build();

        EnumerationType enumeration = newEnumerationTypeBuilder()
            .withName("enumeration")
            .withMembers(Arrays.asList(enumMember1, enumMember2))
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(enumeration))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "EnumerationMemberValueIsUnique",
                "EnumerationMemberValueIsUnique"
            ),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testEnumerationContainsAtLeastTwoMembers [{0}]")
    @EnumSource(ValidatorType.class)
    void testEnumerationContainsAtLeastTwoMembers(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing critique: EnumerationContainsAtLeastTwoMembers [{}]",
            type
        );

        EnumerationType enumeration = newEnumerationTypeBuilder()
            .withName("enumeration")
            .withMembers(newEnumerationMemberBuilder().withName("m").build())
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(enumeration))
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of(
                "EnumerationContainsAtLeastTwoMembers",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testEnumerationMemberHasEnumerationType [{0}]")
    @EnumSource(ValidatorType.class)
    void testEnumerationMemberHasEnumerationType(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NamedElementHasContainer (EnumerationMember) [{}]",
            type
        );

        EnumerationMember enumMemberBad = newEnumerationMemberBuilder()
            .withName("enumMemberBad")
            .withOrdinal(6)
            .build();

        esmModel.addContent(enumMemberBad);
        runValidation(
            ImmutableList.of("NamedElementHasContainer"),
            null // EVL test doesn't check warnings
        );
    }

    // timestampType.evl - TimestampType validations

    @ParameterizedTest(name = "testTimeStampBaseUnitIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testTimeStampBaseUnitIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: TimeStampBaseUnitIsValid [{}]", type);

        TimestampType weekTimestamp = newTimestampTypeBuilder()
            .withName("weekTimestamp")
            .withBaseUnit(DurationType.WEEK)
            .build();

        Model model = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(weekTimestamp))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("TimeStampBaseUnitIsValid"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // timeType.evl - TimeType validations

    @ParameterizedTest(name = "testTimeBaseUnitIsValid [{0}]")
    @EnumSource(ValidatorType.class)
    void testTimeBaseUnitIsValid(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: TimeBaseUnitIsValid [{}]", type);

        TimeType weekTime = newTimeTypeBuilder()
            .withName("weekTime")
            .withBaseUnit(DurationType.WEEK)
            .build();

        Model model = newModelBuilder()
            .withName("M")
            .withElements(ImmutableList.of(weekTime))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("TimeBaseUnitIsValid"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testValidTypeModelPassesValidation [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidTypeModelPassesValidation(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing that valid type model passes validation [{}]", type);

        StringType stringType = newStringTypeBuilder()
            .withName("ValidString")
            .withMaxLength(255)
            .build();

        NumericType numericType = newNumericTypeBuilder()
            .withName("ValidNumber")
            .withPrecision(10)
            .withScale(2)
            .build();

        EnumerationType enumType = newEnumerationTypeBuilder()
            .withName("ValidEnum")
            .withMembers(
                newEnumerationMemberBuilder()
                    .withName("FIRST")
                    .withOrdinal(1)
                    .build(),
                newEnumerationMemberBuilder()
                    .withName("SECOND")
                    .withOrdinal(2)
                    .build()
            )
            .build();

        Model model = newModelBuilder()
            .withName("ValidModel")
            .withElements(ImmutableList.of(stringType, numericType, enumType))
            .build();

        esmModel.addContent(model);

        // Expect only warning about missing actors
        runValidation(null, ImmutableList.of("AtLeastOneActorIsDefined"));
    }
}
