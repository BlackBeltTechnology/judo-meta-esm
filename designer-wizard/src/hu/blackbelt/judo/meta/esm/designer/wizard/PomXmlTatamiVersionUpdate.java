package hu.blackbelt.judo.meta.esm.designer.wizard;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IResourceChangeEvent;
import org.eclipse.core.resources.IResourceChangeListener;
import org.eclipse.core.resources.IResourceDelta;
import org.eclipse.core.resources.IResourceDeltaVisitor;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.resources.WorkspaceJob;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IStartup;

public class PomXmlTatamiVersionUpdate implements IStartup {

	private static final String JUDO_TATAMI_VERSION = "<judo-tatami-version>(.*)</judo-tatami-version>";
	private static final Pattern JUDO_TATAMI_VERSION_PATTERN = Pattern.compile(JUDO_TATAMI_VERSION);

	private IResourceChangeListener resourceChangeListener;
	private IWorkspace workspace = ResourcesPlugin.getWorkspace();
	
	public void addOpenProjectListener() {
		
		// Iterate workspaces
		for (IProject project : workspace.getRoot().getProjects()) {
			if (project.isOpen()) {
				updateProject(project);
			}
		}

		resourceChangeListener = new IResourceChangeListener() {
			public void resourceChanged(IResourceChangeEvent event) {

				if (event == null || event.getDelta() == null) {
					return;
				}
				try {
					event.getDelta().accept(new IResourceDeltaVisitor() {
						public boolean visit(IResourceDelta delta) throws CoreException {
							if (delta.getKind() == IResourceDelta.CHANGED && ((delta.getFlags() & IResourceDelta.OPEN) == IResourceDelta.OPEN)) {
								final IResource resource = delta.getResource();
								if (!(resource instanceof IProject)) {
									return false;
								}
								final IProject project = (IProject) resource;
								updateProject(project);
							}
							return true;
						}
					});
				} catch (CoreException e) {
					e.printStackTrace();
				}
			}
		};
		workspace.addResourceChangeListener(resourceChangeListener);
	}

	public void removeOpenProjectListener() {
		if (resourceChangeListener != null && workspace != null) {
			workspace.removeResourceChangeListener(resourceChangeListener);
		}
	}

	public void updateProject(IProject project) {
		IFile pomXml = project.getFile("pom.xml");
		if (pomXml.exists()) {
			updatePonXmlJob(pomXml);
		}
	}

	public void updatePonXmlJob(IFile pomXml) {
	    final WorkspaceJob job = new WorkspaceJob ( String.format ( "Update pom.xml") ) {

	        @Override
	        public IStatus runInWorkspace ( final IProgressMonitor monitor ) throws CoreException {
	            try {
					replaceTatamiVersion(pomXml, Activator.getTatamiVersion());
	            }
	            catch ( final Exception e ) {
	                Activator.getPlugin().getLog().warn ( "Failed to process", e );
	            }
	            return Status.OK_STATUS;
	        }
	    };
	    job.setUser ( true );
	    job.setSystem ( false );
	    job.schedule ();									
	}
	
	public void replaceTatamiVersion(IFile pom, String version) throws IOException, CoreException {

		InputStream inputStream = pom.getContents();

		BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        String line = "", oldtext = "";
        while((line = reader.readLine()) != null) {
            oldtext += line + System.lineSeparator();
        }
        reader.close();

        Matcher matcher = JUDO_TATAMI_VERSION_PATTERN.matcher(oldtext);
        if (matcher.find()) {
        	String versionInPom = matcher.group(1);

        	if (!versionInPom.equals(version)) {
        		

				final int [] returnCode = new int[1];
				
				Display.getDefault().syncExec(new Runnable() {
				        @Override
				        public void run() { 
			                MessageDialog dialog = new MessageDialog(
			                	      null, "Update JUDO version in pom.xml", null, "The tatami versions are different in the pom.xml and in the designer.\n\n"
			                	      		+ "  Version in pom.xml: " + versionInPom + "\n"
			                	      				+ "  Version to update: " + version + "\n"
			                	      						+ "\nUpdate version?"  ,
			                	      MessageDialog.QUESTION,
			                	      new String[] {"Yes", "No"}, 0);
				
				           returnCode[0] = dialog.open();
				        }
				     });

				if (returnCode[0] == 0) {
					String newtext = matcher.replaceAll("<judo-tatami-version>" + version + "</judo-tatami-version>");
				
					// Get bytes using the file's encoding
					byte[] bytes = newtext.getBytes(pom.getCharset());

					InputStream source = new ByteArrayInputStream(bytes);
					pom.setContents(source, IResource.FORCE, null);                  	
                }
        	}
        }
    }

	@Override
	public void earlyStartup() {
		addOpenProjectListener();
	}
}
