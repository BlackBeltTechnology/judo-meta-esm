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

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.sirius.business.api.componentization.ViewpointRegistry;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.business.api.session.SessionManagerListener;
import org.eclipse.sirius.viewpoint.description.Viewpoint;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;

class JudoResourceAdapterSessionListener implements SessionManagerListener {
    Set<Session> sessions = ConcurrentHashMap.newKeySet();
    Map<Session, Set<Resource>> trackedResources = new ConcurrentHashMap<Session, Set<Resource>>();

    private void addSessionResources(Session session) {
        if (!sessions.contains(session)) {
            sessions.add(session);
            trackedResources.put(session, ConcurrentHashMap.newKeySet());
        }

        Iterator<Resource> iter = session.getSemanticResources().iterator();

        while (iter.hasNext()) {
            Resource resource = iter.next();
            if (!trackedResources.get(session).contains(resource)) {
                trackedResources.get(session).add(resource);
                Services.buildListeners(resource);
                updateMetaVersion(resource);
            }
        }
    }


    private static void updateMetaVersion(Resource resource) {
        Model d = NamespaceBuilders.newModelBuilder().withName("defaultVersion").build();
        resource.getAllContents().forEachRemaining(n -> {
            if (n instanceof Model) {
                Model m = (Model) n;
                if (m.getMetaVersion() == null || m.getMetaVersion().trim().equals("") || !m.getMetaVersion().equals(d.getMetaVersion())) {

                    TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(m);
                    domain.getCommandStack().execute(new RecordingCommand(domain) {

                        @Override
                        protected void doExecute() {
                            m.setMetaVersion(d.getMetaVersion());
                        }
                    });
                }
            }
        });
    }


    private void removeSessionResources(Session session) {
        if (!trackedResources.containsKey(session)) {
            return;
        }

        TransactionalEditingDomain domain = session.getTransactionalEditingDomain();

        if (domain != null) {
            for (Resource resource : trackedResources.get(session)) {
                Services.removeListeners(resource);
            }
        }
    }

    public void notify(final Session updated, final int notification) {
        addSessionResources(updated);
    }

    public void notifyRemoveSession(final Session removedSession) {
        removeSessionResources(removedSession);
        sessions.remove(removedSession);
        trackedResources.remove(removedSession);

    }

    public void viewpointDeselected(final Viewpoint deselectedSirius) {
    }

    public void viewpointSelected(final Viewpoint selectedSirius) {
    }

    public void notifyAddSession(final Session newSession) {
        addSessionResources(newSession);
    }
}

/**
 * The activator class controls the plug-in life cycle
 */
public class Activator extends AbstractUIPlugin {
    // The plug-in ID
    public static final String PLUGIN_ID = "hu.blackbelt.judo.meta.esm.designer";

    // The shared instance
    private static Activator plugin;

    private static Set<Viewpoint> viewpoints;

    private JudoResourceAdapterSessionListener judoResourceAdapterSessionListener;

    /**
     * The constructor
     */
    public Activator() {
    }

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
        viewpoints.addAll(ViewpointRegistry.getInstance().registerFromPlugin(PLUGIN_ID + "/description/esm.odesign"));

        JudoResourceAdapterSessionListener judoResourceAdapterSessionListener = new JudoResourceAdapterSessionListener();

        for (Session session : SessionManager.INSTANCE.getSessions()) {
            judoResourceAdapterSessionListener.notifyAddSession(session);
        }
        SessionManager.INSTANCE.addSessionsListener(judoResourceAdapterSessionListener);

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
            SessionManager.INSTANCE.removeSessionsListener(judoResourceAdapterSessionListener);
        }
        if (viewpoints != null) {
            for (final Viewpoint viewpoint : viewpoints) {
                ViewpointRegistry.getInstance().disposeFromPlugin(viewpoint);
            }
            viewpoints.clear();
            viewpoints = null;
        }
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
}
