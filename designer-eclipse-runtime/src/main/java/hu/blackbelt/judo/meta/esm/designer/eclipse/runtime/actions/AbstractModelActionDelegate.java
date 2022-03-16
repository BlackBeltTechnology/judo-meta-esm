package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;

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
import org.eclipse.ui.internal.PluginAction;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EclipseRuntimePlugin;

@SuppressWarnings("restriction")
public abstract class AbstractModelActionDelegate extends ActionDelegate implements IWorkbenchWindowActionDelegate {
	
	EsmModelResolver modelResolver = null;

	@Override
	public void selectionChanged(IAction action, ISelection selection) {
		EsmModelResolver modelResolver = null;
		try {
			if (selection != null && selection instanceof IStructuredSelection) {
				Object element = ((IStructuredSelection) selection).getFirstElement();
				modelResolver = new EsmModelResolver(element);				
			}
			this.modelResolver = modelResolver;
		} catch (Exception ex) {
		}
		
		if (modelResolver == null || !modelResolver.isResolved()) {
			action.setText("No model selected");
			action.setToolTipText("No model selected");
			action.setEnabled(false);
			if (modelResolver != null) {
				updateActionState(action, modelResolver);
			}
		} else {
			action.setEnabled(true);			
			updateActionState(action, modelResolver);
		}
	}

	abstract void process(IAction action, EsmModelResolver modelResolver);
	abstract void updateActionState(IAction action, EsmModelResolver modelResolver);
	
	public void dispose() {		
		super.dispose();
	}
	
	@Override
	public void init(IWorkbenchWindow window) {
	}

	public void run(IAction action) {
		
		try {
			ISelection selection = null;
			if (action instanceof PluginAction) {
				PluginAction pluginAction = (PluginAction) action;
				selection = pluginAction.getSelection();
			}
			
			EsmModelResolver modelResolver = null;			
			if (selection != null && selection instanceof IStructuredSelection) {
				Object element = ((IStructuredSelection) selection).getFirstElement();
				modelResolver = new EsmModelResolver(element);				
			}
			
			if (modelResolver != null && modelResolver.isResolved()) {
				process(action, modelResolver);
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
		} catch (Exception ex) {
			String msg = EclipseRuntimePlugin.getResourceString("msg.undeploy.failed");
			EclipseRuntimePlugin.log(msg + "/n");
			EclipseRuntimePlugin.log(ex);
		}
	}

}

