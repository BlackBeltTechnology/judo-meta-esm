package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EsmValidatorUtil;

public class ModelValidationActionDelegate extends AbstractModelActionDelegate {
	@Override
	void process(EsmModelResolver modelResolver) {
		if (modelResolver.isResolved()) {			
    		try {
				PlatformUI.getWorkbench().getProgressService().run(true, true, new IRunnableWithProgress() {
					@Override
					public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
						EsmValidatorUtil.validateAndMark(modelResolver);
					}});
				PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().showView("org.eclipse.ui.views.ProblemView");

    		} catch (InvocationTargetException | InterruptedException | PartInitException e) {
				e.printStackTrace();
			}
		}
	}

}
