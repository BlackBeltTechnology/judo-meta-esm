package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

public class DataTypeTest {
	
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
        
        runEpsilon(Arrays.asList("ValidMaxLength|MaxLength must be greater than 0: " + str.getName()), null);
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
        
        runEpsilon(Arrays.asList("MaxLengthIsNotTooLarge|MaxLength must be less than/equals to 4000: " + str.getName()), null);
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
        
        runEpsilon(Arrays.asList("ScaleIsLowerThanPrecision|Scale (" + n.getScale() + ") must be less than precision (" + n.getPrecision() + ")"
        		),null);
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
        
        runEpsilon(Arrays.asList("ValidScale|Scale (" + n.getScale() + ") must be at least 0"),null);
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
        
        runEpsilon(Arrays.asList("NamedElementIsUniqueInItsContainer|Named element " + enumMember1.getName() + " is not unique in its container",
        		"NamedElementIsUniqueInItsContainer|Named element " + enumMember2.getName() + " is not unique in its container"),null);
        
        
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
        
        runEpsilon(Arrays.asList("EnumerationMemberValueIsUnique|Enum member numbers are not unique, conflicting ordinal number: " + enumMember1.getOrdinal(),
        		"EnumerationMemberValueIsUnique|Enum member numbers are not unique, conflicting ordinal number: " + enumMember2.getOrdinal()),null);        
	}
	
	@Test
	public void testEnumerationContainsOneOrTwoMembers() throws Exception
	{
		//constructing an enumeration without members
		final EnumerationType enumeration = TypeBuilders.newEnumerationTypeBuilder()
				.withName("enumeration")
				.build();
		
		final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(enumeration))
                .build();
		
		esmResourceSupport.addContent(model);
        
        runEpsilon(Arrays.asList("EnumerationContainsAtLeastOneMember|Enum " + enumeration.getName() + " has no member"),
        		Arrays.asList("EnumerationContainsAtLeastTwoMembers|Enum " + enumeration.getName() + " has no or only a single member"));
        
	}
	
	/*@Test
	public void testEnumerationMemberHasEnumerationType() throws Exception
	{
		//creating enumeration member without model or enumeration
		final EnumerationMember enumMemberBad = TypeBuilders.newEnumerationMemberBuilder()
				.withName("enumMemberBad")
				.withOrdinal(6)
				.build();
		
		esmResourceSupport.addContent(enumMemberBad);
        
        runEpsilon(Arrays.asList("EnumerationMemberHasEnumerationType|Enumeration member " + enumMemberBad.getName() + " must have exactly 1 enumeration"),null);
      
	}*/
	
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
        
        runEpsilon(Arrays.asList("ValidRegex|Invalid regular expression of " + invalidStringType.getName()), null);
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
