package hu.blackbelt.model.northwind.esm;

import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URISyntaxException;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class NorthwindEsmModelTest {

    @Test
    public void testModelIsValid() throws Exception {

        EsmModel esmModel = loadEsmModel(esmLoadArgumentsBuilder()
                .name("northwind")
                .uri(org.eclipse.emf.common.util.URI.createURI(getNorthwindEsmModelUri().toString())));
        validateEsm(new Slf4jLog(log), esmModel, calculateEsmValidationScriptURI());

    }

    public static URI getNorthwindEsmModelUri() throws URISyntaxException {
        URI northwindModel = NorthwindEsmModel.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (northwindModel.toString().endsWith(".jar")) {
            northwindModel = new URI("jar:" + northwindModel.toString() + "!/northwind-esm.model");
        } else if (northwindModel.toString().startsWith("jar:bundle:")) {
            // bundle://37.0:0/validations/
            // jar:bundle://37.0:0/!/validations/esm.evl
            northwindModel = new URI(northwindModel.toString().substring(4, northwindModel.toString().indexOf("!")) + "northwind-esm.model");
        } else {
            northwindModel = new URI(northwindModel.toString() + "/northwind-esm.model");
        }
        return northwindModel;
    }
}
