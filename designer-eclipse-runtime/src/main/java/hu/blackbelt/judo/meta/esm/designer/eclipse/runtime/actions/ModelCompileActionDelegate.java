package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;


import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jface.action.IAction;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.modelcompiler.JudoModelCompilerLauncher;

public class ModelCompileActionDelegate extends AbstractModelActionDelegate {
	@Override
	void process(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {			
    		try {
    			JudoModelCompilerLauncher.compileModel(modelResolver.getProject(), new NullProgressMonitor());

    		} catch (CoreException e) {
			}
		}
	}

	@Override
	void updateActionState(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {
	        action.setText("Compile " + modelResolver.getEsmModelName() + " Model");
	        action.setToolTipText("Compile " + modelResolver.getEsmModelName() + " Model");							
		}
	}
}
