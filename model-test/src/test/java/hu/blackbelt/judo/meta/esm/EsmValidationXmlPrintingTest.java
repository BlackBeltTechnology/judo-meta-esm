package hu.blackbelt.judo.meta.esm;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;
import static org.junit.jupiter.api.Assertions.*;

public class EsmValidationXmlPrintingTest {

    private final Log log = new Slf4jLog();

    @Test
    @DisplayName("Test ValidationXmlPrintingSyntax")
    public void testValidationXmlPrintingSyntax() {

        EntityType e1 = StructureBuilders.newEntityTypeBuilder().build();
        e1.setMapping(StructureBuilders.newMappingBuilder().withTarget(e1).build());

        Model model = NamespaceBuilders.newModelBuilder().withName("Model").withElements(e1).build();

        EsmModel esmModel = EsmModel.buildEsmModel().name("ValidationXmlPrintingSyntax").build();
        esmModel.addContent(model);

        EsmModelResourceSupport resourceSupport = esmModelResourceSupportBuilder()
                .resourceSet(esmModel.getResourceSet())
                .uri(URI.createURI("target/model/" + esmModel.getName() + "-esm.model"))
                .build();

        EsmModelResourceSupport.EsmValidationException exception = assertThrows(EsmModelResourceSupport.EsmValidationException.class, resourceSupport::saveEsm);
        assertFalse(exception.getMessage().contains(resourceSupport.asString()));
    }

    @Test
    @DisplayName("Test ValidationXmlPrintingSemantic")
    public void testValidationXmlPrintingSemantic() {

        EntityType e1 = StructureBuilders.newEntityTypeBuilder()
                .withName("E")
                .build();
        e1.setMapping(StructureBuilders.newMappingBuilder().withTarget(e1).build());
        EntityType e2 = StructureBuilders.newEntityTypeBuilder()
                .withName("E")
                .build();
        e2.setMapping(StructureBuilders.newMappingBuilder().withTarget(e2).build());

        Model model = NamespaceBuilders.newModelBuilder().withName("Model").withElements(e1, e2).build();

        EsmModel esmModel = EsmModel.buildEsmModel().name("ValidationXmlPrintingSemantic").build();
        esmModel.addContent(model);

        EsmModelResourceSupport resourceSupport = esmModelResourceSupportBuilder()
                .resourceSet(esmModel.getResourceSet())
                .uri(URI.createURI("target/model/" + esmModel.getName() + "-esm.model"))
                .build();
        assertDoesNotThrow(() -> resourceSupport.saveEsm());

        EsmModel.EsmValidationException exception =
                assertThrows(EsmModel.EsmValidationException.class,
                             () -> validateEsm(log, esmModel, calculateEsmValidationScriptURI()));

        assertFalse(exception.getMessage().contains(resourceSupport.asString()));
    }

}
