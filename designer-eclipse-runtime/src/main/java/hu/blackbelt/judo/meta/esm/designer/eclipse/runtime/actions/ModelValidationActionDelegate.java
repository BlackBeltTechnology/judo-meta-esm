package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;

import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmValidatorUtil;

public class ModelValidationActionDelegate extends AbstractModelActionDelegate {
	@Override
	void process(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {			
    		try {
				PlatformUI.getWorkbench().getProgressService().run(true, true, new IRunnableWithProgress() {
					@Override
					public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
						EsmValidatorUtil.validateAndMark(modelResolver);
					}});
				PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().showView("org.eclipse.ui.views.ProblemView");

    		} catch (InvocationTargetException | InterruptedException | PartInitException e) {
			}
		}
	}

	@Override
	void updateActionState(IAction action, EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {
	        action.setText("Validate " + modelResolver.getEsmModelName() + " Model");
	        action.setToolTipText("Validate " + modelResolver.getEsmModelName() + " Model");							
		}
	}
}
