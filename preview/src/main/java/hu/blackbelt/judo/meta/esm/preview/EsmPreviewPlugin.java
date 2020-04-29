package hu.blackbelt.judo.meta.esm.preview;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeEditor;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.IPartListener;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

// import hu.blackbelt.judo.meta.esm.preview.formpreview.EsmPreviewOutlineView;

/**
 * The activator class controls the plug-in life cycle
 */
public class EsmPreviewPlugin extends AbstractUIPlugin {
	// The plug-in ID
	public static final String PLUGIN_ID = "hu.blackbelt.judo.meta.esm.preview";

	// The shared instance
	private static EsmPreviewPlugin plugin;

	/**
	 * The constructor
	 */
	public EsmPreviewPlugin() {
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
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * org.eclipse.ui.plugin.AbstractUIPlugin#stop(org.osgi.framework.BundleContext)
	 */
	public void stop(BundleContext context) throws Exception {
		plugin = null;
		super.stop(context);
	}

	/**
	 * Returns the shared instance
	 * 
	 * @return the shared instance
	 */
	public static EsmPreviewPlugin getDefault() {
		return plugin;
	}
}
