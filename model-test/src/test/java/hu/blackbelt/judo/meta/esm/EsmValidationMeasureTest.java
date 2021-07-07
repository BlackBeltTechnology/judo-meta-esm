package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newDurationUnitBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newMeasureBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newMeasureDefinitionTermBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newUnitBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;

import java.util.Collection;
import java.util.Collections;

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
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

public class EsmValidationMeasureTest {

    private static final Logger logger = LoggerFactory.getLogger(EsmValidationMeasureTest.class);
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
    
    //measure.evl
    @Test
    public void testNoCircularReferencesOfMeasureWithTerms() throws Exception {

        Unit unit = newUnitBuilder().withName("unit").build();
        MeasureDefinitionTerm term = newMeasureDefinitionTermBuilder().withUnit(unit).build();
        Measure measure = newMeasureBuilder().withName("m").withTerms(term).withUnits(unit).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("NoCircularReferencesOfMeasureWithTerms|Derived measure definition m is recursive"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testBaseUnitShouldBeDefined() throws Exception {

        Unit unit = newUnitBuilder().withName("unit").withRateDividend(2).withRateDivisor(1000).build();
        Measure measure = newMeasureBuilder().withName("m").withUnits(unit).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(Collections.emptyList(),
                ImmutableList.of("BaseUnitShouldBeDefined|No base unit is defined for measure: m",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testMeasureNameIsUnique() throws Exception {

        Unit unit1 = newUnitBuilder().withName("unit1").build();
        Measure measure1 = newMeasureBuilder().withName("m").withUnits(unit1).build();
        Unit unit2 = newUnitBuilder().withName("unit2").build();
        Measure measure2 = newMeasureBuilder().withName("m").withUnits(unit2).build();
        
        Package p1 = newPackageBuilder().withName("p1").withElements(measure1).build();
        Package p2 = newPackageBuilder().withName("p2").withElements(measure2).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(p1,p2)).build();

        esmModel.addContent(model);

        runEpsilon(Collections.emptyList(),
                ImmutableList.of("MeasureNameIsUnique|There are two or more measures of the same name: m",
                        "MeasureNameIsUnique|There are two or more measures of the same name: m",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testMeasureSymbolIsUnique() throws Exception {

        Unit unit1 = newUnitBuilder().withName("unit1").build();
        Measure measure1 = newMeasureBuilder().withName("m1").withUnits(unit1).withSymbol("m").build();
        Unit unit2 = newUnitBuilder().withName("unit2").build();
        Measure measure2 = newMeasureBuilder().withName("m2").withUnits(unit2).withSymbol("m").build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure1,measure2)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("MeasureSymbolIsUnique|Measure symbol is not unique: m (measure: m1)",
                "MeasureSymbolIsUnique|Measure symbol is not unique: m (measure: m2)"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    //unit.evl
    
    @Test
    public void testUnitNameIsUnique() throws Exception {

        Unit unit1 = newUnitBuilder().withName("unit").build();
        Measure measure1 = newMeasureBuilder().withName("m1").withUnits(unit1).build();
        Unit unit2 = newUnitBuilder().withName("unit").build();
        Measure measure2 = newMeasureBuilder().withName("m2").withUnits(unit2).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure1,measure2)).build();

        esmModel.addContent(model);

        runEpsilon(Collections.emptyList(),
                ImmutableList.of("UnitNameIsUnique|There are two or more units of the same name: unit",
                        "UnitNameIsUnique|There are two or more units of the same name: unit",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testUnitSymbolIsUnique() throws Exception {

        Unit unit1 = newUnitBuilder().withName("unit1").withSymbol("u").build();
        Measure measure1 = newMeasureBuilder().withName("m1").withUnits(unit1).build();
        Unit unit2 = newUnitBuilder().withName("unit2").withSymbol("u").build();
        Measure measure2 = newMeasureBuilder().withName("m2").withUnits(unit2).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure1,measure2)).build();

        esmModel.addContent(model);

        runEpsilon(Collections.emptyList(),
                ImmutableList.of("UnitSymbolIsUnique|There are two or more units that have the same symbol: u",
                        "UnitSymbolIsUnique|There are two or more units that have the same symbol: u",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testUnitSymbolIsUniqueInMeasure() throws Exception {

        Unit unit1 = newUnitBuilder().withName("unit1").withSymbol("u").build();
        Unit unit2 = newUnitBuilder().withName("unit2").withSymbol("u").build();
        Measure measure = newMeasureBuilder().withName("m").withUnits(ImmutableList.of(unit1,unit2)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("UnitSymbolIsUniqueInMeasure|Unit symbol: u of unit: unit1 of measure: m is not unique",
                "UnitSymbolIsUniqueInMeasure|Unit symbol: u of unit: unit2 of measure: m is not unique"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    //durationUnit.evl
    
    @Test
    public void testMicrosecondRateIsValid() throws Exception {

        DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MICROSECOND).build();
        DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(2000).withUnitType(DurationType.NANOSECOND).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("MicrosecondRateIsValid|Rate of microsecond (micro) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testMillisecondRateIsValid() throws Exception {

        DurationUnit milli = newDurationUnitBuilder().withName("milli").withRateDividend(1).withRateDivisor(2).withUnitType(DurationType.MILLISECOND).build();
        DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MICROSECOND).build();
        DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(1000).withUnitType(DurationType.NANOSECOND).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano,milli)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("MillisecondRateIsValid|Rate of millisecond (milli) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testSecondRateIsValid() throws Exception {

        DurationUnit second = newDurationUnitBuilder().withName("second").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.SECOND).build();
        DurationUnit milli = newDurationUnitBuilder().withName("milli").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MILLISECOND).build();
        DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1000).withUnitType(DurationType.MICROSECOND).build();
        DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(1000000).withUnitType(DurationType.NANOSECOND).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano,milli,second)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("SecondRateIsValid|Rate of second (second) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testMinuteRateIsValid() throws Exception {

        DurationUnit minute = newDurationUnitBuilder().withName("minute").withRateDividend(1).withRateDivisor(2).withUnitType(DurationType.MINUTE).build();
        DurationUnit second = newDurationUnitBuilder().withName("second").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.SECOND).build();
        DurationUnit milli = newDurationUnitBuilder().withName("milli").withRateDividend(1).withRateDivisor(1000).withUnitType(DurationType.MILLISECOND).build();
        DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1000000).withUnitType(DurationType.MICROSECOND).build();
        DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(1000000000).withUnitType(DurationType.NANOSECOND).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano,milli,second,minute)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("MinuteRateIsValid|Rate of minute (minute) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testHourRateIsValid() throws Exception {

        DurationUnit hour = newDurationUnitBuilder().withName("hour").withRateDividend(1).withRateDivisor(2).withUnitType(DurationType.HOUR).build();
        DurationUnit minute = newDurationUnitBuilder().withName("minute").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MINUTE).build();
        DurationUnit second = newDurationUnitBuilder().withName("second").withRateDividend(1).withRateDivisor(60).withUnitType(DurationType.SECOND).build();
        DurationUnit milli = newDurationUnitBuilder().withName("milli").withRateDividend(1).withRateDivisor(60000).withUnitType(DurationType.MILLISECOND).build();
        DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(60000000).withUnitType(DurationType.MICROSECOND).build();
        DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(0.001).withRateDivisor(60000000).withUnitType(DurationType.NANOSECOND).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,milli,second,minute,hour)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("HourRateIsValid|Rate of hour (hour) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testDayRateIsValid() throws Exception {

        DurationUnit day = newDurationUnitBuilder().withName("day").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.DAY).build();
        DurationUnit hour = newDurationUnitBuilder().withName("hour").withRateDividend(1).withRateDivisor(25).withUnitType(DurationType.HOUR).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(hour,day)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("DayRateIsValid|Rate of day (day) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testWeekRateIsValid() throws Exception {

        DurationUnit week = newDurationUnitBuilder().withName("week").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.WEEK).build();
        DurationUnit day = newDurationUnitBuilder().withName("day").withRateDividend(1).withRateDivisor(6).withUnitType(DurationType.DAY).build();
        DurationUnit hour = newDurationUnitBuilder().withName("hour").withRateDividend(1).withRateDivisor(144).withUnitType(DurationType.HOUR).build();
        Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(hour,day,week)).build();
        
        final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

        esmModel.addContent(model);

        runEpsilon(ImmutableList.of("WeekRateIsValid|Rate of week (week) temporal measure unit is invalid"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
}
