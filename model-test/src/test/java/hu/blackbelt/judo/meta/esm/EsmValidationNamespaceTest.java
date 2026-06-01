package hu.blackbelt.judo.meta.esm;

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
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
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
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.*;

import java.util.Collection;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;

@Slf4j
public class EsmValidationNamespaceTest {

    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private EsmModel esmModel;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).build();
    }

    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        try {
            log.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
            Assertions.assertTrue(esmModel.isValid());
            try (BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)) {
                EsmEpsilonValidator.validateEsm(bufferedLogger, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                                                expectedErrors, expectedWarnings);
            }
        } catch (EvlScriptExecutionException ex) {
            log.error("EVL failed", ex);
            log.error("\u001B[31m - expected errors: {}\u001B[0m", expectedErrors);
            log.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
            log.error("\u001B[31m - errors not found: {}\u001B[0m", ex.getErrorsNotFound());
            log.error("\u001B[33m - expected warnings: {}\u001B[0m", expectedWarnings);
            log.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
            log.error("\u001B[33m - warnings not found: {}\u001B[0m", ex.getWarningsNotFound());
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
        runEpsilon(ImmutableList.of("StandaloneModelLoadedOnly|Standalone models are supported only"), null);
    }

    // namedElement.evl

    @Test
    public void testElementNameNotEmpty() throws Exception {
        log.info("Testing constraint: ElementNameNotEmpty");
        StringType stringType = newStringTypeBuilder().withName("").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(
                "ElementNameNotEmpty|Named element name must contain at least one character. Zero length name found in M"), null);
    }

    @Test
    public void testNamedElementNameContainsValidCharacters() throws Exception {
        log.info("Testing constraint: NamedElementNameContainsValidCharacters");
        StringType stringType = newStringTypeBuilder().withName("string$string").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(
                ImmutableList.of("NamedElementNameContainsValidCharacters|Named element's name can only contain "
                        + "English letters (A-Z, a-z), digits (0-9) and underscore characters (_): string$string"), null);
    }

    @Test
    public void testNamedElementNameCannotContainSubsequentUnderscores() throws Exception {
        log.info("Testing constraint: NamedElementNameCannotContainSubsequentUnderscores");
        StringType stringType = newStringTypeBuilder().withName("str__ing").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList
                        .of("NamedElementNameCannotContainSubsequentUnderscores|Named element's name cannot contain "
                                + "two subsequent underscore characters: str__ing"), null);
    }

    @Test
    public void testNamedElementNameFirstCharacterMustBeALetter() throws Exception {
        log.info("Testing constraint: NamedElementNameFirstCharacterMustBeALetter");
        StringType stringType = newStringTypeBuilder().withName("0string").withMaxLength(255).build();

        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();

        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("NamedElementNameFirstCharacterMustBeALetter|Named element's name must start "
                + "with an English letter: 0string"), null);
    }

    @Test
    public void testNamedElementNameLastCharacterCannotBeUnderscore() throws Exception {
        log.info("Testing constraint: NamedElementNameLastCharacterCannotBeUnderscore");
        StringType stringType = newStringTypeBuilder().withName("string_").withMaxLength(255).build();
        Model m = ModelBuilder.create().withName("M").withElements(ImmutableList.of(stringType)).build();
        esmModel.addContent(m);
        runEpsilon(ImmutableList.of("NamedElementNameLastCharacterCannotBeUnderscore|Named element's name must end "
                + "with an English letter or a digit: string_"), null);
    }

    // namedElement.evl — root Model name (JNG-6395)

    private void runModelNameTest(String modelName, String expectedError) throws Exception {
        Model m = ModelBuilder.create().withName(modelName).build();
        esmModel.addContent(m);
        runEpsilon(ImmutableList.of(expectedError),
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testModelNameLastCharacterCannotBeUnderscore() throws Exception {
        log.info("Testing constraint: NamedElementNameLastCharacterCannotBeUnderscore on root Model");
        runModelNameTest("Action_group_test_",
                "NamedElementNameLastCharacterCannotBeUnderscore|Named element's name must end "
                        + "with an English letter or a digit: Action_group_test_");
    }

    @Test
    public void testModelNameContainsValidCharactersHyphen() throws Exception {
        log.info("Testing constraint: NamedElementNameContainsValidCharacters on root Model (hyphen)");
        runModelNameTest("Action-group-test",
                "NamedElementNameContainsValidCharacters|Named element's name can only contain "
                        + "English letters (A-Z, a-z), digits (0-9) and underscore characters (_): Action-group-test");
    }

    @Test
    public void testModelNameFirstCharacterMustBeALetterDigit() throws Exception {
        log.info("Testing constraint: NamedElementNameFirstCharacterMustBeALetter on root Model (leading digit)");
        runModelNameTest("123ActionGroupTest",
                "NamedElementNameFirstCharacterMustBeALetter|Named element's name must start "
                        + "with an English letter: 123ActionGroupTest");
    }

    @Test
    public void testModelNameFirstCharacterMustBeALetterUnderscore() throws Exception {
        log.info("Testing constraint: NamedElementNameFirstCharacterMustBeALetter on root Model (leading underscore)");
        runModelNameTest("_ActionGroupTest",
                "NamedElementNameFirstCharacterMustBeALetter|Named element's name must start "
                        + "with an English letter: _ActionGroupTest");
    }

    @Test
    public void testModelNameCannotContainSubsequentUnderscores() throws Exception {
        log.info("Testing constraint: NamedElementNameCannotContainSubsequentUnderscores on root Model");
        runModelNameTest("Action__group__test",
                "NamedElementNameCannotContainSubsequentUnderscores|Named element's name cannot contain "
                        + "two subsequent underscore characters: Action__group__test");
    }

    @Test
    public void testModelNameContainsValidCharactersDot() throws Exception {
        log.info("Testing constraint: NamedElementNameContainsValidCharacters on root Model (dot)");
        runModelNameTest("Action.group.test",
                "NamedElementNameContainsValidCharacters|Named element's name can only contain "
                        + "English letters (A-Z, a-z), digits (0-9) and underscore characters (_): Action.group.test");
    }

    @Test
    public void testModelNameValid() throws Exception {
        log.info("Testing valid root Model name produces no naming diagnostics");
        Model m = ModelBuilder.create().withName("ActionGroupTest").build();
        esmModel.addContent(m);
        runEpsilon(null,
                ImmutableList.of("AtLeastOneActorIsDefined|At least one Actor should be defined."));
    }

    @Test
    public void testNamedElementHasContainer() throws Exception {
        log.info("Testing constraint: NamedElementHasContainer");
        Package p = PackageBuilder.create().withName("p").build();

        esmModel.addContent(p);
        runEpsilon(ImmutableList.of("NamedElementHasContainer|Named element p has no container"),
                null);
    }

    @Test
    public void testNamedElementIsUniqueInItsContainer() throws Exception {
        log.info("Testing constraint: NamedElementIsUniqueInItsContainer");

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
