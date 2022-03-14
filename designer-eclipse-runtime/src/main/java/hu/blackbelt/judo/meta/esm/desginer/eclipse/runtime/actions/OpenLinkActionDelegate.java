package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.jface.action.IAction;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.browser.IWebBrowser;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener.BackendState;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EclipseRuntimePlugin;

public class OpenLinkActionDelegate extends AbstractModelActionDelegate implements IBackendStateChangeListener {

	BackendState backendState = BackendState.STOPPED;
	boolean enabledInEclipse = false;
	IAction action;

	public void dispose() {
		EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().removeBackendStateChangeListener(this);
	}

	public void init(IWorkbenchWindow window) {
		EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker().addBackendStateChangeListener(this);
	}

	@Override
	public void init(final IAction action) {
		this.action = action;
		if (action != null) {
//			action.setEnabled(backendState);
			action.addPropertyChangeListener(new IPropertyChangeListener() {
				
				@Override
				public void propertyChange(PropertyChangeEvent event) {
					// EclipseRuntimePlugin.getDefault().getLog().error("---- EVENT: " + event.getProperty() + " - " + event.getNewValue());
					// EclipseRuntimePlugin.getDefault().getLog().error("---- EVENT: " + event.getProperty() + " - " + event.getNewValue());
					if (event.getProperty().equals("enabled") && (Boolean) event.getNewValue() != (backendState == BackendState.RUNNING)) {
						action.setEnabled(backendState == BackendState.RUNNING);
					}
				}
			});			
		}
	}

	
	@Override
	public void status(BackendState state) {
		backendState = state;
		updateActionState();
	}
	
	private void updateActionState() {
		action.setEnabled(backendState == BackendState.RUNNING);
	}
	
	@Override
	void process(EsmModelResolver modelResolver) {
		IWebBrowser browser;
		try {
			browser = PlatformUI.getWorkbench().getBrowserSupport().getExternalBrowser();
			browser.openURL(new URL("http://localhost:8181/apps/"));
		} catch (PartInitException | MalformedURLException e) {
			EclipseRuntimePlugin.log("Models url cannot be open");
			EclipseRuntimePlugin.log(e);
		}
	}

}
