package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model :: Designer eclipse runtime plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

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
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLaunchStateTracker;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLaunchStateTracker;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.modelcompiler.JudoModelCompilerModelChangeListener;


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
    private JudoApplicationBackendLaunchStateTracker judoApplicationLaunchStateTracker = new JudoApplicationBackendLaunchStateTracker();
    // private JudoModelCompilerModelChangeListener judoModelCompilerModelChangeListener = new JudoModelCompilerModelChangeListener();
    private JudoBuildApplicationLaunchStateTracker judoBuildApplicationLaunchStateTracker = new JudoBuildApplicationLaunchStateTracker();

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
        // workspace.addResourceChangeListener(judoModelCompilerModelChangeListener);
        DebugPlugin.getDefault().getLaunchManager().addLaunchListener(judoApplicationLaunchStateTracker);
        DebugPlugin.getDefault().getLaunchManager().addLaunchListener(judoBuildApplicationLaunchStateTracker);
    }

    @Override
    public void stop(BundleContext context) throws Exception {
        IWorkspace workspace = ResourcesPlugin.getWorkspace();
        workspace.removeResourceChangeListener(checkListener);
        // workspace.removeResourceChangeListener(judoModelCompilerModelChangeListener);
        DebugPlugin.getDefault().getLaunchManager().removeLaunchListener(judoApplicationLaunchStateTracker);
        DebugPlugin.getDefault().getLaunchManager().removeLaunchListener(judoBuildApplicationLaunchStateTracker);
        super.stop(context);
    }

    /**
     * Returns the shared instance.
     * @return The plugin itself
     */
    public static EclipseRuntimePlugin getDefault() {
        return plugin;
    }

    /**
     * Returns the workspace instance.
     * @return Current workspace
     */
    public static IWorkspace getWorkspace() {
        return ResourcesPlugin.getWorkspace();
    }

    /**
     * Returns the active shell for this plugin.
     * @return Shell window
     */
    public static Shell getShell() {
        return PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();
    }

    /**
     * Returns the string from the plugin's resource bundle,
     * or 'key' if not found.
     * @return Resource bundle's string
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

    public static JudoBuildApplicationLaunchStateTracker getBuildApplicationLaunchStateTracker() {
        return getDefault().judoBuildApplicationLaunchStateTracker;
    }

    /**
     * Returns the plugin's resource bundle,
     * @return The plugin bundle's resources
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
     * Creates the {@link ImageRegistry} for this plugin.
     *
     * @see org.eclipse.ui.plugin.AbstractUIPlugin#createImageRegistry()
     */
    @Override
    protected void initializeImageRegistry(final ImageRegistry imageRegistry) {
        registerImage(imageRegistry, JUDO_PLATFOM_CONSOLE_IMG, "icons/judo-icon16.png");
        registerImage(imageRegistry, JUDO_PLATFOM_START_IMG, "icons/icons8-play-16.png");
        registerImage(imageRegistry, JUDO_PLATFOM_STARTING_IMG, "icons/icons8-trading-16.png");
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
     *            the URL of the image
     *            to be registered
     */
    private void registerImage(final ImageRegistry registry, final String key, final String imageUrl) {

        ResourceLocator.imageDescriptorFromBundle(getClass(), imageUrl).ifPresent(d -> {
            registry.put(key, d);
        });
    }

}


