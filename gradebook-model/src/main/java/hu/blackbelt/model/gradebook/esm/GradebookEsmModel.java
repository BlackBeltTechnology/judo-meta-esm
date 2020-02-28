package hu.blackbelt.model.gradebook.esm;

import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;

@Slf4j
public class GradebookEsmModel {

    public static EsmModel fullDemo() throws URISyntaxException, ScriptExecutionException, IOException, EsmModel.EsmValidationException {
        EsmModel esmModel = loadEsmModel(esmLoadArgumentsBuilder()
                .name("Gradebook")
                .uri(org.eclipse.emf.common.util.URI.createURI(getNorthwindEsmModelUri().toString())));
        validateEsm(new Slf4jLog(log), esmModel, calculateEsmValidationScriptURI());
        return esmModel;
    }

    public static URI getNorthwindEsmModelUri() throws URISyntaxException {
        URI gradebookModel = GradebookEsmModel.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (gradebookModel.toString().endsWith(".jar")) {
            gradebookModel = new URI("jar:" + gradebookModel.toString() + "!/Gradebook.model");
        } else if (gradebookModel.toString().startsWith("jar:bundle:")) {
            // bundle://37.0:0/validations/
            // jar:bundle://37.0:0/!/validations/esm.evl
            gradebookModel = new URI(gradebookModel.toString().substring(4, gradebookModel.toString().indexOf("!")) + "Gradebook.model");
        } else {
            gradebookModel = new URI(gradebookModel.toString() + "/Gradebook.model");
        }
        return gradebookModel;
    }

}
