package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newEnumerationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newTimestampTypeBuilder;

import java.io.File;
import java.util.Arrays;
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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders;

public class EsmValidationTypeTest {
	
	 private final String createdSourceModelName = "urn:esm.judo-meta-esm";
	 private ExecutionContext executionContext;
	 EsmModelResourceSupport esmResourceSupport;
	
	@BeforeEach
	void setUp() {

        esmResourceSupport = esmModelResourceSupportBuilder()
                .uri(URI.createURI(createdSourceModelName))
                .build();

        Log log = new Slf4jLog();

        EsmUtils esmUtils = new EsmUtils(esmResourceSupport.getResourceSet(), false);

        // Execution context
        executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(esmResourceSupport.getResourceSet())
                .metaModels(ImmutableList.of())
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESM")
                                .resource(esmResourceSupport.getResource())
                                .validateModel(false)
                                .build()))
                .injectContexts(ImmutableMap.of("esmUtils", esmUtils))
                .build();
    }
	
	@Test
	public void testValidMaxLength() throws Exception
	{
		//setting maxLength -1
		final StringType str = TypeBuilders.newStringTypeBuilder()
				.withName("string")
				.withMaxLength(-1)
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(str))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("ValidMaxLength|MaxLength must be greater than 0: " + str.getName()),Collections.emptyList());
	}
	
	@Test
	public void testMaxLengthIsNotTooLarge() throws Exception
	{
		//setting maxLength 4001
		final StringType str = TypeBuilders.newStringTypeBuilder()
				.withName("string")
				.withMaxLength(4001)
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(str))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("MaxLengthIsNotTooLarge|MaxLength must be less than/equals to 4000: " + str.getName()),Collections.emptyList());
	}
	
	@Test
	public void testValidRegex() throws Exception
	{
		final StringType invalidStringType = TypeBuilders.newStringTypeBuilder()
				.withName("invalidRegexpString")
				.withRegExp("[árvíztűrőtükörfúrógép")
				.withMaxLength(100)
				.build();
		
        final StringType stringType = TypeBuilders.newStringTypeBuilder()
        		.withName("regexpString")
        		.withMaxLength(100)
        		.withRegExp("árvíztűrőtükörfúrógép")
        		.build();
        
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(invalidStringType,stringType))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("ValidRegex|Invalid regular expression of " + invalidStringType.getName()),Collections.emptyList());
	}
	
	@Test
	public void testScaleIsLowerThanPrecision() throws Exception
	{
		//setting precision 2 and scale 3 (in this case : precision < scale)
		final NumericType n = TypeBuilders.newNumericTypeBuilder()
				.withName("number")
				.withPrecision(2)
				.withScale(3)
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(n))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("ScaleIsLowerThanPrecision|Scale (" + n.getScale() + ") must be less than precision (" + n.getPrecision() + ")"
        		),Collections.emptyList());
	}
	
	@Test
	public void testValidScale() throws Exception
	{
		//setting invalid negative Scale
		final NumericType n = TypeBuilders.newNumericTypeBuilder()
				.withName("number")
				.withScale(-1)
				.withPrecision(2)
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(n))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("ValidScale|Scale (" + n.getScale() + ") must be at least 0"),Collections.emptyList());
	}
	
	@Test
	public void testEnumerationMemberNameIsUnique() throws Exception
	{
		//constructing enumeration members with equal names
		final EnumerationMember enumMember1 = TypeBuilders.newEnumerationMemberBuilder()
				.withName("enumMember")
				.withOrdinal(5)
				.build();
		
		final EnumerationMember enumMember2 = TypeBuilders.newEnumerationMemberBuilder()
				.withName("enumMember")
				.withOrdinal(13)
				.build();
		
		final EnumerationType enumeration = TypeBuilders.newEnumerationTypeBuilder()
				.withName("enumeration")
				.withMembers(Arrays.asList(enumMember1, enumMember2))
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(enumeration))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("NamedElementIsUniqueInItsContainer|Named element " + enumMember1.getName() + " is not unique in its container",
        		"NamedElementIsUniqueInItsContainer|Named element " + enumMember2.getName() + " is not unique in its container"),Collections.emptyList());
	}
	
	@Test
	public void testEnumerationMemberValueIsUnique() throws Exception
	{
		//constructing enumeration members with equal ordinal values
		final EnumerationMember enumMember1 = TypeBuilders.newEnumerationMemberBuilder()
				.withName("enumMember1")
				.withOrdinal(5)
				.build();
		
		final EnumerationMember enumMember2 = TypeBuilders.newEnumerationMemberBuilder()
				.withName("enumMember2")
				.withOrdinal(5)
				.build();
		
		final EnumerationType enumeration = TypeBuilders.newEnumerationTypeBuilder()
				.withName("enumeration")
				.withMembers(Arrays.asList(enumMember1, enumMember2))
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(enumeration))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("EnumerationMemberValueIsUnique|Enum member numbers are not unique, conflicting ordinal number: " + enumMember1.getOrdinal(),
        		"EnumerationMemberValueIsUnique|Enum member numbers are not unique, conflicting ordinal number: " + enumMember2.getOrdinal()),Collections.emptyList());        
	}
	
	@Test
	public void testEnumerationContainsAtLeastTwoMembers() throws Exception
	{
		//creating enumeration with one member
		final EnumerationType enumeration = TypeBuilders.newEnumerationTypeBuilder()
				.withName("enumeration")
				.withMembers(
                        newEnumerationMemberBuilder().withName("m").build()
                )
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(enumeration))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(Collections.emptyList(),
        		ImmutableList.of("EnumerationContainsAtLeastTwoMembers|Enum enumeration has only a single member"));
	}
	
	@Test
	public void testEnumerationMemberHasEnumerationType() throws Exception
	{
		//creating enumeration member without model or enumeration
		final EnumerationMember enumMemberBad = TypeBuilders.newEnumerationMemberBuilder()
				.withName("enumMemberBad")
				.withOrdinal(6)
				.build();
		
		esmResourceSupport.addContent(enumMemberBad);
        
        runEpsilon(ImmutableList.of("NamedElementHasContainer|Named element enumMemberBad has no container"),Collections.emptyList());
      
	}
	
	@Test
	public void testTimeStampBaseUnitIsValid() throws Exception
	{
        TimestampType weekTimestamp = newTimestampTypeBuilder().withName("weekTimestamp").withBaseUnit(DurationType.WEEK).build();
        TimestampType monthTimestamp = newTimestampTypeBuilder().withName("monthTimestamp").withBaseUnit(DurationType.MONTH).build();
        TimestampType yearTimestamp = newTimestampTypeBuilder().withName("yearTimestamp").withBaseUnit(DurationType.YEAR).build();
                
        Model model = newModelBuilder().withName("M").withElements(ImmutableList.of(weekTimestamp,monthTimestamp,yearTimestamp)).build();

        esmResourceSupport.addContent(model);
        
        runEpsilon(ImmutableList.of(
        		"TimeStampBaseUnitIsValid|Base unit of timestamp type: weekTimestamp is invalid.",
        		"TimeStampBaseUnitIsValid|Base unit of timestamp type: monthTimestamp is invalid.",
        		"TimeStampBaseUnitIsValid|Base unit of timestamp type: yearTimestamp is invalid."),
        		Collections.emptyList());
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
}
