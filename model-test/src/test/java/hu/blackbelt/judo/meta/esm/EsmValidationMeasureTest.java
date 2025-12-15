package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;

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
import hu.blackbelt.judo.meta.esm.measure.*;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import java.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests for ESM validation (measure rules).
 *
 * <p>This test class validates measure validation rules using both EVL and Java validators
 * via parameterized tests. Each test runs twice - once with EVL and once with Java validation.</p>
 *
 * @see AbstractEsmValidationTest
 * @see ValidatorType
 */
@Slf4j
public class EsmValidationMeasureTest extends AbstractEsmValidationTest {

    // measure.evl - Measure validations

    @ParameterizedTest(
        name = "testNoCircularReferencesOfMeasureWithTerms [{0}]"
    )
    @EnumSource(ValidatorType.class)
    void testNoCircularReferencesOfMeasureWithTerms(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing constraint: NoCircularReferencesOfMeasureWithTerms [{}]",
            type
        );

        Unit unit = newUnitBuilder().withName("unit").build();
        MeasureDefinitionTerm term = newMeasureDefinitionTermBuilder()
            .withUnit(unit)
            .build();
        Measure measure = newMeasureBuilder()
            .withName("m")
            .withTerms(term)
            .withUnits(unit)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(measure))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("NoCircularReferencesOfMeasureWithTerms"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    @ParameterizedTest(name = "testBaseUnitShouldBeDefined [{0}]")
    @EnumSource(ValidatorType.class)
    void testBaseUnitShouldBeDefined(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: BaseUnitShouldBeDefined [{}]", type);

        Unit unit = newUnitBuilder()
            .withName("unit")
            .withRateDividend(2)
            .withRateDivisor(1000)
            .build();
        Measure measure = newMeasureBuilder()
            .withName("m")
            .withUnits(unit)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(measure))
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of(
                "BaseUnitShouldBeDefined",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testMeasureNameIsUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testMeasureNameIsUnique(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: MeasureNameIsUnique [{}]", type);

        Unit unit1 = newUnitBuilder().withName("unit1").build();
        Measure measure1 = newMeasureBuilder()
            .withName("m")
            .withUnits(unit1)
            .build();
        Unit unit2 = newUnitBuilder().withName("unit2").build();
        Measure measure2 = newMeasureBuilder()
            .withName("m")
            .withUnits(unit2)
            .build();

        Package p1 = newPackageBuilder()
            .withName("p1")
            .withElements(measure1)
            .build();
        Package p2 = newPackageBuilder()
            .withName("p2")
            .withElements(measure2)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(p1, p2))
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of(
                "MeasureNameIsUnique",
                "MeasureNameIsUnique",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testMeasureSymbolIsUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testMeasureSymbolIsUnique(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: MeasureSymbolIsUnique [{}]", type);

        Unit unit1 = newUnitBuilder().withName("unit1").build();
        Measure measure1 = newMeasureBuilder()
            .withName("m1")
            .withUnits(unit1)
            .withSymbol("m")
            .build();
        Unit unit2 = newUnitBuilder().withName("unit2").build();
        Measure measure2 = newMeasureBuilder()
            .withName("m2")
            .withUnits(unit2)
            .withSymbol("m")
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(measure1, measure2))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of("MeasureSymbolIsUnique", "MeasureSymbolIsUnique"),
            ImmutableList.of("AtLeastOneActorIsDefined")
        );
    }

    // unit.evl - Unit validations

    @ParameterizedTest(name = "testUnitNameIsUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testUnitNameIsUnique(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: UnitNameIsUnique [{}]", type);

        Unit unit1 = newUnitBuilder().withName("unit").build();
        Measure measure1 = newMeasureBuilder()
            .withName("m1")
            .withUnits(unit1)
            .build();
        Unit unit2 = newUnitBuilder().withName("unit").build();
        Measure measure2 = newMeasureBuilder()
            .withName("m2")
            .withUnits(unit2)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(measure1, measure2))
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of(
                "UnitNameIsUnique",
                "UnitNameIsUnique",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testUnitSymbolIsUnique [{0}]")
    @EnumSource(ValidatorType.class)
    void testUnitSymbolIsUnique(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing critique: UnitSymbolIsUnique [{}]", type);

        Unit unit1 = newUnitBuilder().withName("unit1").withSymbol("u").build();
        Measure measure1 = newMeasureBuilder()
            .withName("m1")
            .withUnits(unit1)
            .build();
        Unit unit2 = newUnitBuilder().withName("unit2").withSymbol("u").build();
        Measure measure2 = newMeasureBuilder()
            .withName("m2")
            .withUnits(unit2)
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(measure1, measure2))
            .build();

        esmModel.addContent(model);
        runValidation(
            Collections.emptyList(),
            ImmutableList.of(
                "UnitSymbolIsUnique",
                "UnitSymbolIsUnique",
                "AtLeastOneActorIsDefined"
            )
        );
    }

    @ParameterizedTest(name = "testUnitSymbolIsUniqueInMeasure [{0}]")
    @EnumSource(ValidatorType.class)
    void testUnitSymbolIsUniqueInMeasure(ValidatorType type) throws Exception {
        this.validatorType = type;
        initModel();

        log.info("Testing constraint: UnitSymbolIsUniqueInMeasure [{}]", type);

        Unit unit1 = newUnitBuilder().withName("unit1").withSymbol("u").build();
        Unit unit2 = newUnitBuilder().withName("unit2").withSymbol("u").build();
        Measure measure = newMeasureBuilder()
            .withName("m")
            .withUnits(ImmutableList.of(unit1, unit2))
            .build();

        Model model = newModelBuilder()
            .withName("Model")
            .withElements(ImmutableList.of(measure))
            .build();

        esmModel.addContent(model);
        runValidation(
            ImmutableList.of(
                "UnitSymbolIsUniqueInMeasure",
                "UnitSymbolIsUniqueInMeasure"
            ),
            null // EVL test doesn't check warnings
        );
    }

    @ParameterizedTest(name = "testValidMeasureModelPassesValidation [{0}]")
    @EnumSource(ValidatorType.class)
    void testValidMeasureModelPassesValidation(ValidatorType type)
        throws Exception {
        this.validatorType = type;
        initModel();

        log.info(
            "Testing that valid measure model passes validation [{}]",
            type
        );

        Unit unit1 = newUnitBuilder().withName("meter").withSymbol("m").build();
        Unit unit2 = newUnitBuilder()
            .withName("kilometer")
            .withSymbol("km")
            .withRateDividend(1000)
            .withRateDivisor(1)
            .build();
        Measure measure = newMeasureBuilder()
            .withName("distance")
            .withSymbol("d")
            .withUnits(ImmutableList.of(unit1, unit2))
            .build();

        Model model = newModelBuilder()
            .withName("ValidModel")
            .withElements(ImmutableList.of(measure))
            .build();

        esmModel.addContent(model);

        // Expect only warning about missing actors
        runValidation(null, ImmutableList.of("AtLeastOneActorIsDefined"));
    }
}
