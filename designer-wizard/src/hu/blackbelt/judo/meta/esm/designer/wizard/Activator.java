package hu.blackbelt.judo.meta.esm.designer.wizard;

/*-
 * #%L
 * Judo :: ESM :: Model :: Designer :: Wizard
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
    public static final String PLUGIN_ID = "hu.blackbelt.judo.meta.esm.designer.wizard"; //$NON-NLS-1$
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

}
