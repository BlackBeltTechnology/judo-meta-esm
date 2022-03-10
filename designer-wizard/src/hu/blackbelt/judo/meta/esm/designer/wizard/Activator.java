package hu.blackbelt.judo.meta.esm.designer.wizard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import org.eclipse.core.runtime.preferences.DefaultScope;
import org.eclipse.e4.core.services.log.Logger;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

/**
 * The activator class controls the plug-in life cycle
 */
@SuppressWarnings("restriction")
public class Activator extends AbstractUIPlugin {

	// The plug-in ID
	public static final String PLUGIN_ID = "hu.blackbelt.judo.eclipse.epp.package.designer.wizard"; //$NON-NLS-1$
	public static final String PROPERTY_NAME = "defaultModelTemplate";
	public static final String NEW_TEMPLATE = "New Empty Esm Model";

	// The shared instance
	private static Activator plugin;
	//private static PomXmlTatamiVersionUpdate pomXmlTatamiVersionUpdate;
	
	public static Logger log;
	
	/**
	 * The constructor
	 */
	public Activator() { }
	
	public static Activator getPlugin() {
		return plugin;
	}

	@Override
	public void start(BundleContext context) throws Exception {
		super.start(context);
		plugin = this;
		log = PlatformUI.getWorkbench().getService(Logger.class);
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		plugin = null;
		super.stop(context);
	}

	/**
	 * Returns the shared instance
	 *
	 * @return the shared instance
	 */
	public static Activator getDefault() {
		return plugin;
	}
	
	
	public static String getDefaultTemplateName() {
		return DefaultScope.INSTANCE.getNode(PLUGIN_ID).get(PROPERTY_NAME, NEW_TEMPLATE);
	}
	
	public static String getTatamiVersion() throws IOException {
		String line = "";
		try {
			InputStream templateStream = Activator.class.getResourceAsStream("/pom-template/tatamiversion.template");
			InputStreamReader ir = new InputStreamReader(templateStream);
			BufferedReader br = new BufferedReader(ir);
			line = br.readLine(); 
		    br.close();
		} catch (IOException e) {
		}
	    return line;	
	}

}
