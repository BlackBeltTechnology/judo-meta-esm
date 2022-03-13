package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.ecore.EValidator;
import org.eclipse.emf.ecore.util.Diagnostician;
// import org.eclipse.emf.edit.ui.action.ValidateAction.EclipseResourcesUtil;

public class EsmValidatorUtil {

	// Hacked - additional packages not used by EMF for validation
	// resolver. We wrapping registry and trying ESM root package (namespace)
	public static boolean validateAndMark(EsmModelResolver modelResolver) {
		@SuppressWarnings("serial")
		Diagnostic diag = new Diagnostician( 
				new org.eclipse.emf.ecore.impl.EValidatorRegistryImpl(EValidator.Registry.INSTANCE) {
					public Object get(Object key) {
						Object ret = super.get(key);
						if (ret == null) {
							ret = super.get(modelResolver.getEsmModel().eClass().eContainer());
							// ret = super.get(NamespacePackage.Literals.MODEL.eContainer());
						}
						return ret;
					};
				}).validate(modelResolver.getEsmModel());

		EsmMarkerHelper markerHelper = new EsmMarkerHelper();

		try {
			markerHelper.updateMarkers(diag);															
		} catch (CoreException e) {
			e.printStackTrace();
		}
		
		return !markerHelper.hasError(modelResolver.getModelFile());
	}
}
