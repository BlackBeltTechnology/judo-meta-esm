package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import org.eclipse.epsilon.common.util.UriUtil;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;

public class EsmEpsilonValidator {

    public static void validateEsm(Log log,
                                   EsmModel esmModel,
                                   URI scriptRoot) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {
        validateEsm(log, esmModel, scriptRoot, null, null);
    }

    public static void validateEsm(Log log,
                                   EsmModel esmModel,
                                   URI scriptRoot,
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings
    ) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {
        validateEsm(log, esmModel, scriptRoot, expectedErrors, expectedWarnings, false);
    }

    public static void validateEsm(Log log,
                                   EsmModel esmModel,
                                   URI scriptRoot,
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings,
                                   Boolean parallel
    ) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {

        ExecutionContext executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(esmModel.getResourceSet())
                .metaModels(emptyList())
                .modelContexts(asList(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESM")
                                .resource(esmModel.getResource())
                                .validateModel(false)
                                .build()))
                .injectContexts(singletonMap("esmUtils", new EsmUtils()))
                .build();

        try {
            // run the model / metadata loading
            executionContext.load();

            // Transformation script
            executionContext.executeProgram(
                    evlExecutionContextBuilder()
                            .source(UriUtil.resolve("esm.evl", scriptRoot))
                            .expectedErrors(expectedErrors)
                            .expectedWarnings(expectedWarnings)
                            .parallel(parallel)
                            .build());
        } catch (EvlScriptExecutionException ex) {
            log.error("EVL validation failed: " + ex.getMessage() +
                    "\n  - unexpected errors: " + ex.getUnexpectedErrors() +
                    "\n  - unexpected warnings: " + ex.getUnexpectedWarnings() +
                    "\n  - missing errors: " + ex.getErrorsNotFound() +
                    "\n  - missing warnings: " + ex.getWarningsNotFound());
            throw new EsmModel.EsmValidationException(esmModel);
        } finally {
            executionContext.commit();
            try {
                executionContext.close();
            } catch (Exception e) {
                log.error("Unable to close EVL execution context", e);
            }
        }

    }

    public static URI calculateEsmValidationScriptURI() throws URISyntaxException {
        URI esmRoot = EsmModel.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (esmRoot.toString().endsWith(".jar")) {
            esmRoot = new URI("jar:" + esmRoot.toString() + "!/validations/");
        } else if (esmRoot.toString().startsWith("jar:bundle:")) {
            // bundle://37.0:0/validations/
            // jar:bundle://37.0:0/!/validations/esm.evl
            esmRoot = new URI(esmRoot.toString().substring(4, esmRoot.toString().indexOf("!")) + "validations/");
        } else {
            esmRoot = new URI(esmRoot.toString() + "/validations/");
        }
        return esmRoot;

    }
}
