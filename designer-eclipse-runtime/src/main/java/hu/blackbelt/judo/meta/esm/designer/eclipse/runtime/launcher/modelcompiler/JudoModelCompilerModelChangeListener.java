package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.modelcompiler;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IResourceChangeEvent;
import org.eclipse.core.resources.IResourceChangeListener;
import org.eclipse.core.resources.IResourceDelta;
import org.eclipse.core.resources.IResourceDeltaVisitor;
import org.eclipse.core.resources.WorkspaceJob;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Status;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.PlatformUI;

public class JudoModelCompilerModelChangeListener implements IResourceChangeListener {

	@Override
	public void resourceChanged(IResourceChangeEvent event) {
	    if (event == null || event.getDelta() == null) {
	        return;
	    }

	    try {
	        event.getDelta().accept(new IResourceDeltaVisitor() {
	            public boolean visit(final IResourceDelta delta) throws CoreException {
	                IResource resource = delta.getResource();
	                if (((resource.getType() & IResource.FILE) != 0)
	                        && resource.getProject().isOpen()
	                        && delta.getKind() == IResourceDelta.CHANGED
	                        && ((delta.getFlags() & IResourceDelta.CONTENT) != 0)) {
	                	
	                	IFile file = (IFile) resource;
	                	if (file.getFileExtension() != null && file.getFileExtension().equals("model") 
	                		&& file.getParent() != null 
	                		&& "model".equals(file.getParent().getName())
	                		&& file.getParent().getParent() instanceof IProject) {
	                		
	                		JudoModelCompilerLauncher.compileModel(file.getProject(), new NullProgressMonitor());
	                	}	                	
	                }
	                return true;
	            }
	        });
	    } catch (CoreException e) {
	        e.printStackTrace();
	    }
	}
}

