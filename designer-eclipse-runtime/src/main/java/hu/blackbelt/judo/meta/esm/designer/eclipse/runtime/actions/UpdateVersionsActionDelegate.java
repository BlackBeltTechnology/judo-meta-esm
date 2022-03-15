package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;


import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jface.action.IAction;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.versionupdater.JudoVersionUpdateLauncher;

public class UpdateVersionsActionDelegate extends AbstractModelActionDelegate {

	@Override
	void process(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {			
			if (modelResolver.isResolved()) {			
	    		try {
	    			JudoVersionUpdateLauncher.updateVersions(modelResolver.getProject(), new NullProgressMonitor());
	    		} catch (CoreException e) {
				}
			}
		}
	}

	@Override
	void updateActionState(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {
	        action.setText("Update JUDO versions in " + modelResolver.getEsmModelName());
	        action.setToolTipText("Update JUDO versions in " + modelResolver.getEsmModelName());							
		}
	}
}
