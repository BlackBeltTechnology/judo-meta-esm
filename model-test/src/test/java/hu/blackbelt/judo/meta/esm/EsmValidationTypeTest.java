package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newEnumerationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newTimestampTypeBuilder;

import java.util.Arrays;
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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders;

public class EsmValidationTypeTest {
    
    private static final Logger logger = LoggerFactory.getLogger(EsmValidationTypeTest.class);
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("ValidMaxLength|MaxLength must be greater than 0: " + str.getName()),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("MaxLengthIsNotTooLarge|MaxLength must be less than/equals to 4000: " + str.getName()),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("ValidRegex|Invalid regular expression of " + invalidStringType.getName()),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("ScaleIsLowerThanPrecision|Scale (" + n.getScale() + ") of type '" + n.getName() + "' must be less than precision (" + n.getPrecision() + ")"
                ),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("ValidScale|Scale (" + n.getScale() + ") of type '" + n.getName() + "' must be at least 0"),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("NamedElementIsUniqueInItsContainer|Named element " + enumMember1.getName() + " is not unique in its container",
                "NamedElementIsUniqueInItsContainer|Named element " + enumMember2.getName() + " is not unique in its container"),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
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
        
        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of("EnumerationMemberValueIsUnique|Enum member numbers of enum type '" + enumeration.getName() + "' are not unique, conflicting ordinal number: " + enumMember1.getOrdinal(),
                "EnumerationMemberValueIsUnique|Enum member numbers of enum type '" + enumeration.getName() + "' are not unique, conflicting ordinal number: " + enumMember2.getOrdinal()),ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));        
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
        
        esmModel.addContent(model);
        
        runEpsilon(Collections.emptyList(),
                ImmutableList.of("EnumerationContainsAtLeastTwoMembers|Enum enumeration shall have more than one members",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
    
    @Test
    public void testEnumerationMemberHasEnumerationType() throws Exception
    {
        //creating enumeration member without model or enumeration
        final EnumerationMember enumMemberBad = TypeBuilders.newEnumerationMemberBuilder()
                .withName("enumMemberBad")
                .withOrdinal(6)
                .build();
        
        esmModel.addContent(enumMemberBad);
        
        runEpsilon(ImmutableList.of("NamedElementHasContainer|Named element enumMemberBad has no container"),
                Collections.emptyList());
      
    }
    
    @Test
    public void testTimeStampBaseUnitIsValid() throws Exception
    {
        TimestampType weekTimestamp = newTimestampTypeBuilder().withName("weekTimestamp").withBaseUnit(DurationType.WEEK).build();
                
        Model model = newModelBuilder().withName("M").withElements(ImmutableList.of(weekTimestamp)).build();

        esmModel.addContent(model);
        
        runEpsilon(ImmutableList.of(
                "TimeStampBaseUnitIsValid|Base unit of timestamp type: weekTimestamp is invalid."),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
}
