package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.util.builder.StringTypeBuilder;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Collections;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

public class EsmValidationNamespaceTest {

    private static final Logger logger = LoggerFactory.getLogger(EsmValidationNamespaceTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    // private ExecutionContext executionContext;
    // EsmModelResourceSupport esmModelSupport;
    private EsmModel esmModel;
    private Log log = new Slf4jLog();
    // private EsmUtils esmUtils;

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

    // model.evl

    @Test
    void testStandaloneModelLoadedOnly() throws Exception {
        log.info("Testing constraint: StandaloneModelLoadedOnly");

        Model a = newModelBuilder().withName("A").build();
        Model b = newModelBuilder().withName("B").build();

        esmModel.addContent(a);
        esmModel.addContent(b);
        runEpsilon(ImmutableList.of("StandaloneModelLoadedOnly|Standalone models are supported only"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    // namedElement.evl

    @Test
    public void testElementNameNotEmpty() throws Exception {
        logger.info("Testing constraint: ElementNameNotEmpty");
        StringType stringType = newStringTypeBuilder().withName("").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "ElementNameNotEmpty|Named element name must contain at least one character. Zero length name found in M"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testNamedElementNameContainsValidCharacters() throws Exception {
        logger.info("Testing constraint: NamedElementNameContainsValidCharacters");
        StringType stringType = newStringTypeBuilder().withName("string$string").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("NamedElementNameContainsValidCharacters|Named element's name can only contain "
                        + "English letters (A-Z, a-z), digits (0-9) and underscore characters (_): string$string"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testNamedElementNameCannotContainSubsequentUnderscores() throws Exception {
        logger.info("Testing constraint: NamedElementNameCannotContainSubsequentUnderscores");
        StringType stringType = newStringTypeBuilder().withName("str__ing").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList
                        .of("NamedElementNameCannotContainSubsequentUnderscores|Named element's name cannot contain "
                                + "two subsequent underscore characters: str__ing"),
                        ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testNamedElementNameFirstCharacterMustBeALetter() throws Exception {
        logger.info("Testing constraint: NamedElementNameFirstCharacterMustBeALetter");
        StringType stringType = newStringTypeBuilder().withName("0string").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("NamedElementNameFirstCharacterMustBeALetter|Named element's name must start "
                + "with an English letter: 0string"), ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testNamedElementNameLastCharacterCannotBeUnderscore() throws Exception {
        logger.info("Testing constraint: NamedElementNameLastCharacterCannotBeUnderscore");
        StringType stringType = newStringTypeBuilder().withName("string_").withMaxLength(255).build();
        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();
        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("NamedElementNameLastCharacterCannotBeUnderscore|Named element's name must end "
                + "with an English letter or a digit: string_"),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testNamedElementHasContainer() throws Exception {
        logger.info("Testing constraint: NamedElementHasContainer");
        Package p = PackageBuilder.create().withName("p").build();

        esmModel.addContent(p);
        runEpsilon(ImmutableList.of("NamedElementHasContainer|Named element p has no container"),
                Collections.emptyList());
    }

    @Test
    public void testNamedElementIsUniqueInItsContainer() throws Exception {
        logger.info("Testing constraint: NamedElementIsUniqueInItsContainer");

        StringType s = StringTypeBuilder.create().withName("S").withMaxLength(255).build();
        DataMember x1 = newDataMemberBuilder().withDataType(s).withName("x1").withIdentifier(true).build();
        DataMember x2 = newDataMemberBuilder().withDataType(s).withName("x1").build();
        EntityType e1 = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(x1)
                .withAttributes(x2)
                .build();
        useEntityType(e1).withMapping(newMappingBuilder().withTarget(e1).build()).build();
        useDataMember(x1).withBinding(x1).build();
        useDataMember(x2).withBinding(x2).build();

        DataMember x3 = newDataMemberBuilder().withDataType(s).withName("x1").withIdentifier(true).build();
        useDataMember(x3).withBinding(x3).build();
        EntityType e2 = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(x3)
                .build();
        useEntityType(e2).withMapping(newMappingBuilder().withTarget(e2).build()).build();

        Model m = newModelBuilder().withName("M")
                .withElements(ImmutableList.of(newPackageBuilder().withName("p").withElements(e2).build(),
                        PackageBuilder.create().withName("P").build(),
                        s,
                        StringTypeBuilder.create().withName("s").withMaxLength(255).build(),
                        PackageBuilder.create().withName("ps").build(),
                        StringTypeBuilder.create().withName("PS").withMaxLength(255).build(),
                        e1)
                )
                .build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("NamedElementIsUniqueInItsContainer|Named element P is not unique in its container",
                        "NamedElementIsUniqueInItsContainer|Named element p is not unique in its container",
                        "NamedElementIsUniqueInItsContainer|Named element S is not unique in its container",
                        "NamedElementIsUniqueInItsContainer|Named element s is not unique in its container",
                        "NamedElementIsUniqueInItsContainer|Named element ps is not unique in its container",
                        "NamedElementIsUniqueInItsContainer|Named element PS is not unique in its container",
                        "NamedElementIsUniqueInItsContainer|Named element x1 is not unique in its container"),
                ImmutableList.of("EntityTypeNamesAreUnique|There are two or more entity types of the same name: E1",
                        "AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }
}
