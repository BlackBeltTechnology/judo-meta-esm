package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.browser.IWebBrowser;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EclipseRuntimePlugin;

public class OpenLinkActionDelegate extends AbstractModelActionDelegate {

	@Override
	void process(EsmModelResolver modelResolver) {
		IWebBrowser browser;
		try {
			browser = PlatformUI.getWorkbench().getBrowserSupport().getExternalBrowser();
			browser.openURL(new URL("http://localhost:8181/api-spec/" + modelResolver.getEsmModelName()));
		} catch (PartInitException | MalformedURLException e) {
			EclipseRuntimePlugin.log("Models url cannot be open");
			EclipseRuntimePlugin.log(e);
		}
	}

}
