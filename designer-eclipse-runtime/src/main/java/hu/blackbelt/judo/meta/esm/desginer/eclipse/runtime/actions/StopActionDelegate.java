package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.ActionDelegate;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EclipseRuntimePlugin;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener;

public class StopActionDelegate extends ActionDelegate implements IWorkbenchWindowActionDelegate, IBackendStateChangeListener {

	BackendState backendState = BackendState.STOPPED;
	IAction action;
	
	public void dispose() {
		EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().removeBackendStateChangeListener(this);
	}

	public void init(IWorkbenchWindow window) {
		EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().addBackendStateChangeListener(this);
	}
	
	@Override
	public void init(IAction action) {
		this.action = action;
		/*
		if (this.action != null) {
			this.action.setEnabled(isApplicationBackendRunning == BackendState.RUNNING);
			this.action.addPropertyChangeListener(new IPropertyChangeListener() {
				
				@Override
				public void propertyChange(PropertyChangeEvent event) {
					EclipseRuntimePlugin.getDefault().getLog().error("---- EVENT: " + event.getProperty() + " - " + event.getNewValue());
					if (event.getProperty().equals("enabled") && (Boolean) event.getNewValue() != isApplicationBackendRunning) {
						StopActionDelegate.this.action.setEnabled(isApplicationBackendRunning);						
					}
				}
			});			
		} */
	}


	public void run(IAction action) {
		try {
			PlatformUI.getWorkbench().getProgressService().run(true, true, new IRunnableWithProgress() {
				@Override
				public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
					/*
					try {
						PlatformLauncherPlugin.getDefault().getPlatformRuntimeBootstrap().stop();
					} catch (Exception ex) {
						String msg = PlatformLauncherPlugin.getResourceString("msg.stop.failed");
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
	
	
	@Override
	public void status(BackendState state) {
		backendState = state;
		// this.action.setEnabled(isApplicationBackendRunning);
	}
	
	
	private void updateActionState(boolean enabledForProject) {
		
	}

}

