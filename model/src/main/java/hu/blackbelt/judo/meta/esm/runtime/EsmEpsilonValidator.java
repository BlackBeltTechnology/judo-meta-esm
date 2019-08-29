package hu.blackbelt.judo.meta.esm.runtime;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collection;

import org.eclipse.epsilon.common.util.UriUtil;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import static java.util.Collections.singletonMap;

public class EsmEpsilonValidator {
	
	public static void validateEsm(Log log,
            EsmModel esmModel,
            URI scriptRoot) throws ScriptExecutionException, URISyntaxException
{
validateEsm(log, esmModel, scriptRoot, emptyList(), emptyList());
}

public static void validateEsm(Log log,
            EsmModel esmModel,
            URI scriptRoot,
            Collection<String> expectedErrors,
            Collection<String> expectedWarnings) throws ScriptExecutionException, URISyntaxException
{
	ExecutionContext executionContext = executionContextBuilder()
            .log(log)
            .resourceSet(esmModel.getResourceSet())
            .metaModels(emptyList())
            .modelContexts(Arrays.asList(
                    wrappedEmfModelContextBuilder()
                            .log(log)
                            .name("ESM")
                            .validateModel(false)
                            .resource(esmModel.getResource())
                            .build()))
            .injectContexts(singletonMap("esmUtils", new EsmUtils(esmModel.getResourceSet())))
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
                            .build());

        } finally {
            executionContext.commit();
            try {
                executionContext.close();
            } catch (Exception e) {}
        }

}

}
