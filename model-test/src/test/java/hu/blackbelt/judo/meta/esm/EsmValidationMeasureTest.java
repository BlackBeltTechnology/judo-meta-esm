package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newDurationUnitBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newMeasureBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newMeasureDefinitionTermBuilder;
import static hu.blackbelt.judo.meta.esm.measure.util.builder.MeasureBuilders.newUnitBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;

import java.io.File;
import java.util.Collection;
import java.util.Collections;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;

public class EsmValidationMeasureTest {

	private final String createdSourceModelName = "urn:esm.judo-meta-esm";
	private ExecutionContext executionContext;
	EsmModelResourceSupport esmResourceSupport;

	@BeforeEach
	void setUp() {

		esmResourceSupport = esmModelResourceSupportBuilder().uri(URI.createURI(createdSourceModelName)).build();

		Log log = new Slf4jLog();

		EsmUtils esmUtils = new EsmUtils();

		// Execution context
		executionContext = executionContextBuilder().log(log).resourceSet(esmResourceSupport.getResourceSet())
				.metaModels(ImmutableList.of())
				.modelContexts(ImmutableList.of(wrappedEmfModelContextBuilder().log(log).name("ESM")
						.resource(esmResourceSupport.getResource()).validateModel(false).build()))
				.injectContexts(ImmutableMap.of("esmUtils", esmUtils)).build();
	}
	
    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        // run the model / metadata loading
        executionContext.load();

        // Transformation script
        executionContext.executeProgram(
                evlExecutionContextBuilder()
                        .source(new File("../model/src/main/epsilon/validations/esm.evl").toURI())
                        .expectedErrors(expectedErrors)
                        .expectedWarnings(expectedWarnings)
                        .build());

        executionContext.commit();
        executionContext.close();
    }
    
    //measure.evl
	@Test
	public void testNoCircularReferencesOfMeasureWithTerms() throws Exception {

		Unit unit = newUnitBuilder().withName("unit").build();
		MeasureDefinitionTerm term = newMeasureDefinitionTermBuilder().withUnit(unit).build();
		Measure measure = newMeasureBuilder().withName("m").withTerms(term).withUnits(unit).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("NoCircularReferencesOfMeasureWithTerms|Derived measure definition m is recursive"),
				Collections.emptyList());
	}
	
	@Test
	public void testBaseUnitShouldBeDefined() throws Exception {

		Unit unit = newUnitBuilder().withName("unit").withRateDividend(2).withRateDivisor(1000).build();
		Measure measure = newMeasureBuilder().withName("m").withUnits(unit).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(Collections.emptyList(),
				ImmutableList.of("BaseUnitShouldBeDefined|No base unit is defined for measure: m"));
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

		esmResourceSupport.addContent(model);

		runEpsilon(Collections.emptyList(),
				ImmutableList.of("MeasureNameIsUnique|There are two or more measures of the same name: m",
						"MeasureNameIsUnique|There are two or more measures of the same name: m"));
	}
	
	@Test
	public void testMeasureSymbolIsUnique() throws Exception {

		Unit unit1 = newUnitBuilder().withName("unit1").build();
		Measure measure1 = newMeasureBuilder().withName("m1").withUnits(unit1).withSymbol("m").build();
		Unit unit2 = newUnitBuilder().withName("unit2").build();
		Measure measure2 = newMeasureBuilder().withName("m2").withUnits(unit2).withSymbol("m").build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure1,measure2)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("MeasureSymbolIsUnique|Measure symbol is not unique: m (measure: m1)",
				"MeasureSymbolIsUnique|Measure symbol is not unique: m (measure: m2)"),
				Collections.emptyList());
	}
	
	//unit.evl
	
	@Test
	public void testUnitNameIsUnique() throws Exception {

		Unit unit1 = newUnitBuilder().withName("unit").build();
		Measure measure1 = newMeasureBuilder().withName("m1").withUnits(unit1).build();
		Unit unit2 = newUnitBuilder().withName("unit").build();
		Measure measure2 = newMeasureBuilder().withName("m2").withUnits(unit2).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure1,measure2)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(Collections.emptyList(),
				ImmutableList.of("UnitNameIsUnique|There are two or more units of the same name: unit",
						"UnitNameIsUnique|There are two or more units of the same name: unit"));
	}
	
	@Test
	public void testUnitSymbolIsUnique() throws Exception {

		Unit unit1 = newUnitBuilder().withName("unit1").withSymbol("u").build();
		Measure measure1 = newMeasureBuilder().withName("m1").withUnits(unit1).build();
		Unit unit2 = newUnitBuilder().withName("unit2").withSymbol("u").build();
		Measure measure2 = newMeasureBuilder().withName("m2").withUnits(unit2).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure1,measure2)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(Collections.emptyList(),
				ImmutableList.of("UnitSymbolIsUnique|There are two or more units that have the same symbol: u",
						"UnitSymbolIsUnique|There are two or more units that have the same symbol: u"));
	}
	
	@Test
	public void testUnitSymbolIsUniqueInMeasure() throws Exception {

		Unit unit1 = newUnitBuilder().withName("unit1").withSymbol("u").build();
		Unit unit2 = newUnitBuilder().withName("unit2").withSymbol("u").build();
		Measure measure = newMeasureBuilder().withName("m").withUnits(ImmutableList.of(unit1,unit2)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("UnitSymbolIsUniqueInMeasure|Unit symbol: u of unit: unit1 of measure: m is not unique",
				"UnitSymbolIsUniqueInMeasure|Unit symbol: u of unit: unit2 of measure: m is not unique"),
				Collections.emptyList());
	}
	
	//durationUnit.evl
	
	@Test
	public void testMicrosecondRateIsValid() throws Exception {

		DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MICROSECOND).build();
		DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(2000).withUnitType(DurationType.NANOSECOND).build();
		Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("MicrosecondRateIsValid|Rate of microsecond (micro) temporal measure unit is invalid"),
				Collections.emptyList());
	}
	
	@Test
	public void testMillisecondRateIsValid() throws Exception {

		DurationUnit milli = newDurationUnitBuilder().withName("milli").withRateDividend(1).withRateDivisor(2).withUnitType(DurationType.MILLISECOND).build();
		DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MICROSECOND).build();
		DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(1000).withUnitType(DurationType.NANOSECOND).build();
		Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano,milli)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("MillisecondRateIsValid|Rate of millisecond (milli) temporal measure unit is invalid"),
				Collections.emptyList());
	}
	
	@Test
	public void testSecondRateIsValid() throws Exception {

		DurationUnit second = newDurationUnitBuilder().withName("second").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.SECOND).build();
		DurationUnit milli = newDurationUnitBuilder().withName("milli").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.MILLISECOND).build();
		DurationUnit micro = newDurationUnitBuilder().withName("micro").withRateDividend(1).withRateDivisor(1000).withUnitType(DurationType.MICROSECOND).build();
		DurationUnit nano = newDurationUnitBuilder().withName("nano").withRateDividend(1).withRateDivisor(1000000).withUnitType(DurationType.NANOSECOND).build();
		Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(micro,nano,milli,second)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("SecondRateIsValid|Rate of second (second) temporal measure unit is invalid"),
				Collections.emptyList());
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

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("MinuteRateIsValid|Rate of minute (minute) temporal measure unit is invalid"),
				Collections.emptyList());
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

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("HourRateIsValid|Rate of hour (hour) temporal measure unit is invalid"),
				Collections.emptyList());
	}
	
	@Test
	public void testDayRateIsValid() throws Exception {

		DurationUnit day = newDurationUnitBuilder().withName("day").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.DAY).build();
		DurationUnit hour = newDurationUnitBuilder().withName("hour").withRateDividend(1).withRateDivisor(25).withUnitType(DurationType.HOUR).build();
		Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(hour,day)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("DayRateIsValid|Rate of day (day) temporal measure unit is invalid"),
				Collections.emptyList());
	}
	
	@Test
	public void testWeekRateIsValid() throws Exception {

		DurationUnit week = newDurationUnitBuilder().withName("week").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.WEEK).build();
		DurationUnit day = newDurationUnitBuilder().withName("day").withRateDividend(1).withRateDivisor(6).withUnitType(DurationType.DAY).build();
		DurationUnit hour = newDurationUnitBuilder().withName("hour").withRateDividend(1).withRateDivisor(144).withUnitType(DurationType.HOUR).build();
		Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(hour,day,week)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("WeekRateIsValid|Rate of week (week) temporal measure unit is invalid"),
				Collections.emptyList());
	}
	
	@Test
	public void testYearRateIsValid() throws Exception {

		DurationUnit year = newDurationUnitBuilder().withName("year").withRateDividend(1).withRateDivisor(1).withUnitType(DurationType.YEAR).build();
		DurationUnit month = newDurationUnitBuilder().withName("month").withRateDividend(1).withRateDivisor(10).withUnitType(DurationType.MONTH).build();
		Measure measure = newMeasureBuilder().withName("measure").withUnits(ImmutableList.of(year,month)).build();
		
		final Model model = newModelBuilder().withName("Model").withElements(ImmutableList.of(measure)).build();

		esmResourceSupport.addContent(model);

		runEpsilon(ImmutableList.of("YearRateIsValid|Rate of year (year) temporal measure unit is invalid"),
				Collections.emptyList());
	}
}
