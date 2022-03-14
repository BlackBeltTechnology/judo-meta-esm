package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.ILog;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.jface.resource.ResourceLocator;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendConsoleLaunchListener;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLaunchStateTracker;


/**
 * The main plugin class to be used in the desktop.
 */
public class EclipseRuntimePlugin extends AbstractUIPlugin {

	public static final String PLUGIN_ID = "hu.blackbelt.judo.meta.esm.designer.eclipse.runtime" ;

	//The shared instance.
	private static EclipseRuntimePlugin plugin;
	//Resource bundle.
	private ResourceBundle resourceBundle;

	private JudoProjectCheckListener checkListener = new JudoProjectCheckListener();
	private JudoApplicationBackendConsoleLaunchListener consoleLaunchListener = new JudoApplicationBackendConsoleLaunchListener();
	private JudoApplicationBackendLaunchStateTracker judoApplicationLaunchStateTracker = new JudoApplicationBackendLaunchStateTracker();

	
	/**
	 * The constructor.
	 */
	public EclipseRuntimePlugin() {
		super();
	}

	@Override
	public void start(BundleContext context) throws Exception {
		plugin = this;
		super.start(context);

		IWorkspace workspace = ResourcesPlugin.getWorkspace();
		workspace.addResourceChangeListener(checkListener);
		DebugPlugin.getDefault().getLaunchManager().addLaunchListener(consoleLaunchListener);
		DebugPlugin.getDefault().getLaunchManager().addLaunchListener(judoApplicationLaunchStateTracker);
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		// TODO Auto-generated method stub
		//		PlatformUI.getWorkbench().getActiveWorkbenchWindow().getSelectionService().removePostSelectionListener(selectionListener);
		//		ModelBrowerSelectionUtil.getModelExplorer().getSite().getSelectionProvider().removeSelectionChangedListener(selectionChangeListener);

		IWorkspace workspace = ResourcesPlugin.getWorkspace();
		workspace.addResourceChangeListener(checkListener);

		DebugPlugin.getDefault().getLaunchManager().removeLaunchListener(consoleLaunchListener);
		DebugPlugin.getDefault().getLaunchManager().removeLaunchListener(judoApplicationLaunchStateTracker);
		
		super.stop(context);
	}

	/**
	 * Returns the shared instance.
	 */
	public static EclipseRuntimePlugin getDefault() {
		return plugin;
	}

	/**
	 * Returns the workspace instance.
	 */
	public static IWorkspace getWorkspace() {
		return ResourcesPlugin.getWorkspace();
	}

	/**
	 * Returns the active shell for this plugin.
	 */
	public static Shell getShell() {
		return getDefault().getWorkbench().getActiveWorkbenchWindow().getShell();
	}

	/**
	 * Returns the string from the plugin's resource bundle,
	 * or 'key' if not found.
	 */
	public static String getResourceString(String key) {
		ResourceBundle bundle = EclipseRuntimePlugin.getDefault().getResourceBundle();
		try {
			return bundle.getString(key);
		} catch (MissingResourceException e) {
			return key;
		}
	}

	
	public static JudoApplicationBackendLaunchStateTracker getJudoApplicationBackendLaunchStateTracker() {
		return getDefault().judoApplicationLaunchStateTracker;
	}
	/**
	 * Returns the plugin's resource bundle,
	 */
	public ResourceBundle getResourceBundle() {
		try {
			resourceBundle= PropertyResourceBundle.getBundle("resources");
		} catch (MissingResourceException x) {
			resourceBundle = null;
		}
		return resourceBundle;
	}

	static public void log(String msg) {
		ILog log = EclipseRuntimePlugin.getDefault().getLog();
		Status status = new Status(IStatus.ERROR, PLUGIN_ID, IStatus.ERROR, msg + "\n", null);
		log.log(status);
	}

	static public void log(Exception ex) {
		ILog log = EclipseRuntimePlugin.getDefault().getLog();
		StringWriter stringWriter = new StringWriter();
		ex.printStackTrace(new PrintWriter(stringWriter));
		String msg = stringWriter.getBuffer().toString();

		Status status = new Status(IStatus.ERROR, PLUGIN_ID, IStatus.ERROR, msg, null);
		log.log(status);
	}

	public static final String JUDO_PLATFOM_CONSOLE_IMG = "judoPlatformConsole";
	public static final String JUDO_PLATFOM_START_IMG = "judoPlatformStart";
	public static final String JUDO_PLATFOM_STARTING_IMG = "judoPlatformStarting";
	public static final String JUDO_PLATFOM_STOP_IMG = "judoPlatformStop";

	/**
	 * Creates the {@link ImageRegistery} for this plugin. Images can be
	 * retrieved using the static accessor method
	 * {@link KarafUIPluginActivator#getImageDescriptor(String)}
	 *
	 * @see org.eclipse.ui.plugin.AbstractUIPlugin#createImageRegistry()
	 */
	@Override
	protected void initializeImageRegistry(final ImageRegistry imageRegistry) {
		registerImage(imageRegistry, JUDO_PLATFOM_CONSOLE_IMG, "icons/judo-icon16.png");
		registerImage(imageRegistry, JUDO_PLATFOM_START_IMG, "icons/icons8-play-16.png");
		registerImage(imageRegistry, JUDO_PLATFOM_STARTING_IMG, "icons/icons8-play-clock-16.png");
		registerImage(imageRegistry, JUDO_PLATFOM_STOP_IMG, "icons/icons8-stop-16.png");

	}

	/**
	 * Registers an {@link ImageDescriptor} with the {@link ImageRegistry}
	 *
	 * @param registry
	 *            the instance of {@link ImageRegistry}
	 * @param key
	 *            the key to register the image under
	 * @param imageUrl
	 *            the URL, relative to the {@link ICON_ROOT_URL}, of the image
	 *            to be registered
	 */
	private void registerImage(final ImageRegistry registry, final String key, final String imageUrl) {

		ResourceLocator.imageDescriptorFromBundle(getClass(), imageUrl).ifPresent(d -> {
			registry.put(key, d);
		});
	}

}


