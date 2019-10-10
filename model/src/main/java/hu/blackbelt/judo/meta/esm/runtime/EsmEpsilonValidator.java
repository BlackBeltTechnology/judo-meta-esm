package hu.blackbelt.judo.meta.esm.runtime;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static java.util.Arrays.asList;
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

public class EsmEpsilonValidator {

	public static void validateEsm(Log log,
								   EsmModel esmModel,
								   URI scriptRoot) throws ScriptExecutionException, URISyntaxException {
		validateEsm(log, esmModel, scriptRoot, emptyList(), emptyList());
	}
	
	public static void validateEsm(Log log,
            					   EsmModel esmModel,
            					   URI scriptRoot,
            					   Collection<String> expectedErrors,
            					   Collection<String> expectedWarnings) throws ScriptExecutionException, URISyntaxException {
		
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
                .injectContexts(singletonMap("esmUtils", new EsmUtils(esmModel.getResourceSet(), false)))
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
			} catch (Exception e) {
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
