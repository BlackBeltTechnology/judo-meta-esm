package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;


import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jface.action.IAction;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.generate.JudoApplicationGeneratorLauncher;

public class GenerateApplicationActionDelegate extends AbstractModelActionDelegate {

	
	@Override
	void process(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {			
			if (modelResolver.isResolved()) {			
	    		try {
	    			JudoApplicationGeneratorLauncher.generateApplication(modelResolver.getProject(), new NullProgressMonitor());
	    		} catch (CoreException e) {
				}
			}
		}
	}

	@Override
	void updateActionState(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {
	        action.setText("Generate " + modelResolver.getEsmModelName() + " Application");
	        action.setToolTipText("Generate " + modelResolver.getEsmModelName() + " Application");										
		}
	}
}
