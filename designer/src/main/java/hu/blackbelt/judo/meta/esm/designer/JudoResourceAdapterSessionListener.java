package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.emf.common.notify.AdapterFactory;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManagerListener;
import org.eclipse.sirius.viewpoint.description.Viewpoint;

class JudoResourceAdapterSessionListener implements SessionManagerListener {

    Set<Session> sessions = ConcurrentHashMap.newKeySet();
    Map<Session, Set<Resource>> trackedResources = new ConcurrentHashMap<
        Session,
        Set<Resource>
    >();

    private void addSessionResources(Session session) {
        if (!sessions.contains(session)) {
            sessions.add(session);
            trackedResources.put(session, ConcurrentHashMap.newKeySet());

            // Inject our adapter factory into the session's composed adapter factory
            injectVirtualFolderAdapterFactory(session);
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

    /**
     * Injects our EsmItemProviderAdapterFactory into the session's composed adapter factory
     * to enable proper handling of VirtualFolderNode objects.
     */
    private void injectVirtualFolderAdapterFactory(Session session) {
        TransactionalEditingDomain domain =
            session.getTransactionalEditingDomain();
        if (domain != null) {
            for (AdapterFactory af : domain
                .getResourceSet()
                .getAdapterFactories()) {
                if (af instanceof ComposedAdapterFactory) {
                    ComposedAdapterFactory composedFactory =
                        (ComposedAdapterFactory) af;
                    // Insert our factory at the FRONT to handle VirtualFolderNode
                    // before other factories can intercept the adapt() call
                    composedFactory.insertAdapterFactory(
                        new EsmItemProviderAdapterFactory()
                    );
                    System.out.println(
                        "[ESM-ADAPTER] Inserted EsmItemProviderAdapterFactory at front of ComposedAdapterFactory"
                    );
                    break;
                }
            }
        }
    }

    private static void updateMetaVersion(Resource resource) {
        Model d = NamespaceBuilders.newModelBuilder()
            .withName("defaultVersion")
            .build();
        resource
            .getAllContents()
            .forEachRemaining(n -> {
                if (n instanceof Model) {
                    Model m = (Model) n;
                    if (
                        m.getMetaVersion() == null ||
                        m.getMetaVersion().trim().equals("") ||
                        !m.getMetaVersion().equals(d.getMetaVersion())
                    ) {
                        TransactionalEditingDomain domain =
                            TransactionUtil.getEditingDomain(m);
                        domain
                            .getCommandStack()
                            .execute(
                                new RecordingCommand(domain) {
                                    @Override
                                    protected void doExecute() {
                                        m.setMetaVersion(d.getMetaVersion());
                                    }
                                }
                            );
                    }
                }
            });
    }

    private void removeSessionResources(Session session) {
        if (!trackedResources.containsKey(session)) {
            return;
        }

        TransactionalEditingDomain domain =
            session.getTransactionalEditingDomain();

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

    public void viewpointDeselected(final Viewpoint deselectedSirius) {}

    public void viewpointSelected(final Viewpoint selectedSirius) {}

    public void notifyAddSession(final Session newSession) {
        addSessionResources(newSession);
    }
}
