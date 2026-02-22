package hu.blackbelt.judo.meta.esm.designer;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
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

import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.sirius.business.api.componentization.ViewpointRegistry;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.viewpoint.description.Viewpoint;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

/**
 * The activator class controls the plug-in life cycle
 */
public class Activator extends AbstractUIPlugin {

    // The plug-in ID
    public static final String PLUGIN_ID =
        "hu.blackbelt.judo.meta.esm.designer";

    // The shared instance
    private static Activator plugin;

    private static Set<Viewpoint> viewpoints;

    private JudoResourceAdapterSessionListener judoResourceAdapterSessionListener;

    private final Map<String, Image> imageCache = new HashMap<>();

    /**
     * The constructor
     */
    public Activator() {}

    /*
     * (non-Javadoc)
     *
     * @see org.eclipse.ui.plugin.AbstractUIPlugin#start(org.osgi.framework.
     * BundleContext)
     */
    public void start(BundleContext context) throws Exception {
        super.start(context);
        plugin = this;

        viewpoints = new HashSet<Viewpoint>();
        viewpoints.addAll(
            ViewpointRegistry.getInstance().registerFromPlugin(
                PLUGIN_ID + "/description/esm.odesign"
            )
        );

        JudoResourceAdapterSessionListener judoResourceAdapterSessionListener =
            new JudoResourceAdapterSessionListener();

        for (Session session : SessionManager.INSTANCE.getSessions()) {
            judoResourceAdapterSessionListener.notifyAddSession(session);
        }
        SessionManager.INSTANCE.addSessionsListener(
            judoResourceAdapterSessionListener
        );
    }

    /*
     * (non-Javadoc)
     *
     * @see
     * org.eclipse.ui.plugin.AbstractUIPlugin#stop(org.osgi.framework.BundleContext)
     */
    public void stop(BundleContext context) throws Exception {
        plugin = null;
        if (judoResourceAdapterSessionListener != null) {
            SessionManager.INSTANCE.removeSessionsListener(
                judoResourceAdapterSessionListener
            );
        }
        if (viewpoints != null) {
            for (final Viewpoint viewpoint : viewpoints) {
                ViewpointRegistry.getInstance().disposeFromPlugin(viewpoint);
            }
            viewpoints.clear();
            viewpoints = null;
        }
        disposeImages();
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

    /**
     * Returns an image for the given path, caching it for reuse.
     *
     * @param path the path to the image relative to the plugin
     * @return the image, or null if not found
     */
    public Image getImage(String path) {
        Image image = imageCache.get(path);
        if (image == null) {
            URL url = getBundle().getEntry(path);
            if (url != null) {
                ImageDescriptor descriptor = ImageDescriptor.createFromURL(url);
                image = descriptor.createImage(false);
                if (image != null) {
                    imageCache.put(path, image);
                }
            }
        }
        return image;
    }

    /**
     * Disposes all cached images.
     */
    private void disposeImages() {
        for (Image image : imageCache.values()) {
            if (image != null && !image.isDisposed()) {
                image.dispose();
            }
        }
        imageCache.clear();
    }
}
