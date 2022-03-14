package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.console.IConsoleConstants;
import org.eclipse.ui.console.IConsoleView;

public class StartActionDelegate implements IWorkbenchWindowActionDelegate {

	public void dispose() {
		// empty default implementation
	}

	public void init(IWorkbenchWindow window) {
        // empty default implementation
	}

	public void run(IAction action) {

    	Display.getDefault().asyncExec(new Runnable() {
    	    @Override
    	    public void run() {
				try {
					PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().showView(IConsoleConstants.ID_CONSOLE_VIEW);
				} catch (PartInitException e) {
				}
    	    }
    	});

		try {
			PlatformUI.getWorkbench().getProgressService().run(true, true, new IRunnableWithProgress() {
				@Override
				public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
					/*
					try {
						PlatformLauncherPlugin.getDefault().getPlatformRuntimeBootstrap().start();
					} catch (Exception ex) {
						String msg = PlatformLauncherPlugin.getResourceString("msg.start.failed");
						PlatformLauncherPlugin.log(msg + "/n");
						PlatformLauncherPlugin.log(ex);
					} */
				}});
		} catch (InvocationTargetException | InterruptedException e) {
			e.printStackTrace();
		}
	}

	public void selectionChanged(IAction action, ISelection selection) {
		// empty default implementation
	}

}

