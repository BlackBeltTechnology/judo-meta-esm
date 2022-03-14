package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;


import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.ActionDelegate;
import org.eclipse.ui.internal.WorkbenchWindow;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EclipseRuntimePlugin;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLauncher;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.MavenUtil;

public class StartStopApplicatoionBackendActionDelegate extends ActionDelegate implements IWorkbenchWindowActionDelegate, IBackendStateChangeListener {

	IWorkbenchWindow window;
	BackendState backendState = BackendState.STOPPED;
	boolean enabledInEclipse = false;
	IAction action;
	EsmModelResolver modelResolver = null;
	JudoApplicationBackendLauncher launcher = new JudoApplicationBackendLauncher();
	
	public void dispose() {
		EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().removeBackendStateChangeListener(this);
	}

	public void init(IWorkbenchWindow window) {
		this.window = window;
		EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().addBackendStateChangeListener(this);
	}
	
	@Override
	public void init(final IAction action) {
		this.action = action;
		if (this.action != null) {
//			this.action.setEnabled(backendState);
			this.action.addPropertyChangeListener(new IPropertyChangeListener() {
				
				@Override
				public void propertyChange(PropertyChangeEvent event) {
					// EclipseRuntimePlugin.getDefault().getLog().error("---- EVENT: " + event.getProperty() + " - " + event.getNewValue());
					if (event.getProperty().equals("enabled")) {
						enabledInEclipse = (boolean) event.getNewValue();
					}
				}
			});			
		}
	}

	
	@Override
	public void selectionChanged(IAction action, ISelection selection) {
		EclipseRuntimePlugin.getDefault().getLog().error("---- SELECTION: " + selection.toString());
		try {
			EsmModelResolver modelResolver = null;
			if (selection != null && selection instanceof IStructuredSelection) {
				Object element = ((IStructuredSelection) selection).getFirstElement();
				modelResolver = new EsmModelResolver(element);				
			}
			this.modelResolver = modelResolver;
		} catch (Exception ex) {
		}
		updateActionState();
	}

	public void run(IAction action) {
		try {

			if (backendState == BackendState.STARTING || backendState == BackendState.RUNNING || backendState == BackendState.ERROR) {
				launcher.stopApplicationBackendServer();
			} else {
				if (modelResolver != null && modelResolver.isResolved()) {
					if (backendState == BackendState.STOPPED) {
						if (modelResolver.isResolved()) {
							launcher.startApplicationBackendServer(modelResolver.getProject(), modelResolver.getEsmModelName(), false, false, new NullProgressMonitor());
							//MavenUtil.launch(JudoApplicationBackendLauncher.getApplicationBackendDirectory(modelResolver.getProject()), "clean install");
						}
					}
					// TODO:
				} else {
					PlatformUI.getWorkbench().getDisplay().asyncExec(new Runnable() {
					    public void run() {
					        Shell activeShell = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();

							// create a dialog with ok and cancel buttons and a question icon
							MessageBox dialog =
							    new MessageBox(activeShell, SWT.OK | SWT.ICON_ERROR);
						
							dialog.setText("Error");
							dialog.setMessage("No active model selected");

							// open dialog and await user selection
							dialog.open();			
					    }
					});
					return;
				}				
			}
			updateActionState();

		} catch (Exception ex) {
			ex.printStackTrace();
		
//			String msg = EclipseRuntimePlugin.getResourceString("msg.undeploy.failed");
//			EclipseRuntimePlugin.log(msg + "/n");
//			EclipseRuntimePlugin.log(ex);
			PlatformUI.getWorkbench().getDisplay().asyncExec(new Runnable() {
			    public void run() {
			        Shell activeShell = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();

					// create a dialog with ok and cancel buttons and a question icon
					MessageBox dialog =
					    new MessageBox(activeShell, SWT.OK | SWT.ICON_ERROR);
				
					dialog.setText("Error");
					dialog.setMessage("Could not execute: " + ex.getMessage());

					// open dialog and await user selection
					dialog.open();			
			    }
			});
			return;

		
		}

		/*
		try {
			PlatformUI.getWorkbench().getProgressService().run(true, true, new IRunnableWithProgress() {
				@Override
				public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
					try {
						PlatformLauncherPlugin.getDefault().getPlatformRuntimeBootstrap().stop();
					} catch (Exception ex) {
						String msg = PlatformLauncherPlugin.getResourceString("msg.stop.failed");
						PlatformLauncherPlugin.log(msg + "/n");
						PlatformLauncherPlugin.log(ex);
					}
				}});

		} catch (InvocationTargetException | InterruptedException e) {
			e.printStackTrace();
		} */
	}

	
	@Override
	public void status(BackendState state) {
		backendState = state;
		updateActionState();
	}
	
	private void updateActionState() {
		if (backendState == BackendState.STOPPED) {
			if (modelResolver != null && modelResolver.isResolved()) {
				action.setEnabled(true);
	            action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_START_IMG));
	            action.setText("Start " + modelResolver.getEsmModelName() + " Backend");
	            action.setToolTipText("Start " + modelResolver.getEsmModelName() + " Backend");							

			} else {
				action.setEnabled(false);
	            action.setText("No model selected");			
	            action.setToolTipText("No model selected");							
			}
		} else if (backendState == BackendState.RUNNING) {
			action.setEnabled(true);
            action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_STOP_IMG));
            action.setText("Stop " + EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().getProjectName() + " Backend");			
		} else if (backendState == BackendState.STARTING) {
			action.setEnabled(true);
            action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_STARTING_IMG));
            action.setText("Stop " + EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().getProjectName() + " Backend");			
		}
		
//		((WorkbenchWindow) window).updateActionBars(); 
		
		/*
		if (backendState) {
			action.setImageDescriptor(null);
            action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_CONSOLE_IMG));
            action.setHoverImageDescriptor( desc );
		}
		if (event.getProperty().equals("enabled") && (Boolean) event.getNewValue() != backendState) {
			action.setEnabled(backendState);
		}
		*/
	}
	
}

