package hu.blackbelt.judo.meta.esm.designer.templatemodel.emptytemplatemodel;

import java.io.IOException;

import org.eclipse.core.runtime.Platform;
import org.eclipse.core.runtime.Plugin;
import org.eclipse.core.runtime.Status;
import org.eclipse.emf.common.util.URI;

import hu.blackbelt.judo.meta.esm.designer.templatemodel.provider.EsmTemplateModelProvider;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.LoadArguments;

public class EmptyEsmTemplateModelProvider extends Plugin implements EsmTemplateModelProvider {

	@Override
	public Model getProvidedModel() {
		try {
			EsmModelResourceSupport esmModelResourceSupport = EsmModelResourceSupport.loadEsm(LoadArguments
					.esmLoadArgumentsBuilder()
					.validateModel(false)
					.uri(URI.createURI("EmptyModel.model"))
					.inputStream(getBundle().getEntry("model/EmptyModel.model").openStream()));
			
			return esmModelResourceSupport.getStreamOfEsmNamespaceModel().findFirst().orElse(
						NamespaceBuilders.newModelBuilder().withName("Could not determinate model from EmptyModel").build());
		} catch (IOException e) {
			Platform.getLog(getBundle()).log(new Status(Status.ERROR, getBundle().getSymbolicName(), "Could not load empty model", e));
		} catch (hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.EsmValidationException e) {
			Platform.getLog(getBundle()).log(new Status(Status.ERROR, getBundle().getSymbolicName(), "Validation error on empty model", e));
		}
		return null;
	} 

}
