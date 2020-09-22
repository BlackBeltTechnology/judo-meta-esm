package hu.blackbelt.judo.meta.esm.designer;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.sirius.business.api.componentization.ViewpointRegistry;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.business.api.session.SessionManagerListener;
import org.eclipse.sirius.viewpoint.description.Viewpoint;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

class MySessionListener implements SessionManagerListener {
    public void notify(final Session updated, final int notification) {
    }

    public void notifyRemoveSession(final Session removedSession) {
    }

    public void viewpointDeselected(final Viewpoint deselectedSirius) {
    }

    public void viewpointSelected(final Viewpoint selectedSirius) {
    }

    public void notifyAddSession(final Session newSession) {
		TransactionalEditingDomain domain = newSession.getTransactionalEditingDomain();
		
		if (domain != null) {
			newSession.getTransactionalEditingDomain().getCommandStack().execute(new RecordingCommand(domain) {
				@Override
				protected void doExecute() {
					Iterator<Resource> iter = newSession.getSemanticResources().iterator();

					while (iter.hasNext()) {
						Resource resource = iter.next();
						Services.buildListeners(resource);
						resource.setModified(true);
					}
				}
			});			
		}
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

    /**
     * The constructor
     */
    public Activator() {
    }

    /*
     * (non-Javadoc)
     * 
     * @see org.eclipse.ui.plugin.AbstractUIPlugin#start(org.osgi.framework.BundleContext)
     */
    public void start(BundleContext context) throws Exception {
      super.start(context);
	  plugin = this;
	  viewpoints = new HashSet<Viewpoint>();
	  viewpoints.addAll(ViewpointRegistry.getInstance().registerFromPlugin(PLUGIN_ID + "/description/esm.odesign")); 

  	  SessionManager.INSTANCE.addSessionsListener(new MySessionListener());
    }

    /*
     * (non-Javadoc)
     * 
     * @see org.eclipse.ui.plugin.AbstractUIPlugin#stop(org.osgi.framework.BundleContext)
     */
    public void stop(BundleContext context) throws Exception {
	plugin = null;
	if (viewpoints != null) {
	    for (final Viewpoint viewpoint: viewpoints) {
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
