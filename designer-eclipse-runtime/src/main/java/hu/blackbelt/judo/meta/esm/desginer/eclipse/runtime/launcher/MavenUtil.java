package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher;

import java.util.ArrayList;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunchConfiguration;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchConfigurationWorkingCopy;
import org.eclipse.debug.core.ILaunchManager;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.debug.ui.IDebugModelPresentation;
import org.eclipse.debug.ui.IDebugUIConstants;
import org.eclipse.debug.ui.ILaunchGroup;
import org.eclipse.debug.ui.RefreshTab;
import org.eclipse.jdt.core.IClasspathEntry;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.launching.IJavaLaunchConfigurationConstants;
import org.eclipse.jdt.launching.JavaRuntime;
import org.eclipse.jface.viewers.ILabelProvider;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.window.Window;
import org.eclipse.m2e.actions.ExecutePomAction;
import org.eclipse.m2e.actions.MavenLaunchConstants;
import org.eclipse.m2e.core.MavenPlugin;
import org.eclipse.m2e.core.internal.IMavenConstants;
import org.eclipse.m2e.core.project.IMavenProjectFacade;
import org.eclipse.m2e.core.project.IMavenProjectRegistry;
import org.eclipse.m2e.core.project.ResolverConfiguration;
import org.eclipse.m2e.internal.launch.LaunchingUtils;
import org.eclipse.m2e.internal.launch.Messages;
import org.eclipse.m2e.ui.internal.launch.MavenLaunchMainTab;
import org.eclipse.osgi.util.NLS;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.dialogs.ElementListSelectionDialog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MavenUtil {
	private static final Logger log = LoggerFactory.getLogger(MavenUtil.class);

	public static IMavenProjectFacade getProjectFacade(IProject project, IProgressMonitor monitor) {
		IMavenProjectRegistry projectManager = MavenPlugin.getMavenProjectRegistry();
		IFile pomResource = project.getFile(IMavenConstants.POM_FILE_NAME);
		if (pomResource.exists()) {
			return projectManager.create(pomResource, true, monitor);
		}

		return null;
	}

	public static ILaunchConfigurationWorkingCopy getMavenExecution(IProject project, IFolder path, String label,
			boolean debug, boolean saveConfig, IProgressMonitor monitor) throws CoreException {

		final IMavenProjectFacade facade = getProjectFacade(project, monitor);

		ILaunchConfigurationWorkingCopy config = createConfig(label, debug, saveConfig);
		config.setAttribute(JudoApplicationBackendConsole.JUDO_PLATFORM_CONSOLE_TYPE, true);

//		IWorkspace workspace = ResourcesPlugin.getWorkspace();
//		IWorkspaceRoot root = workspace.getRoot();

		config.setAttribute(MavenLaunchConstants.ATTR_POM_DIR, path.getLocation().toFile().getAbsolutePath());
		config.setAttribute(MavenLaunchConstants.ATTR_DEBUG_OUTPUT, false);
		config.setAttribute(MavenLaunchConstants.ATTR_GOALS, "clean install");
		config.setAttribute(MavenLaunchConstants.ATTR_NON_RECURSIVE, false);
		config.setAttribute(MavenLaunchConstants.ATTR_OFFLINE, false);
		config.setAttribute(MavenLaunchConstants.ATTR_PROFILES, "");
		config.setAttribute(MavenLaunchConstants.ATTR_SKIP_TESTS, false);
		config.setAttribute(MavenLaunchConstants.ATTR_THREADS, 1);
		config.setAttribute(MavenLaunchConstants.ATTR_UPDATE_SNAPSHOTS, false);
		config.setAttribute(MavenLaunchConstants.ATTR_WORKSPACE_RESOLUTION, false);

		if (facade != null) {
			final ResolverConfiguration configuration = facade.getResolverConfiguration();

			final String selectedProfiles = configuration.getSelectedProfiles();

			if (selectedProfiles != null && selectedProfiles.length() > 0) {
				config.setAttribute(MavenLaunchConstants.ATTR_PROFILES, selectedProfiles);
			}
		}

		return config;
	}

	public static ILaunchConfigurationType getLaunchType() {
		return DebugPlugin.getDefault().getLaunchManager().getLaunchConfigurationType(
				"hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.judoApplicationBackendLaunchConfiguration");
	}

	public static ILaunchConfigurationWorkingCopy createConfig(String label, boolean debug, boolean saveConfig)
			throws CoreException {
		ILaunchConfigurationWorkingCopy config = getLaunchType().newInstance(null, label);
		config.setAttribute(IDebugUIConstants.ATTR_PRIVATE, !saveConfig);

		if (saveConfig) {
			config.doSave();
		}
		return config;
	}

	private static IContainer findPomXmlBasedir(IContainer dir) {
		if (dir == null) {
			return null;
		}

		try {
			// loop upwards through the parents as long as we do not cross the project
			// boundary
			while (dir.exists() && dir.getProject() != null && dir.getProject() != dir) {
				// see if pom.xml exists
				if (dir.getType() == IResource.FOLDER) {
					IFolder folder = (IFolder) dir;
					if (folder.findMember(IMavenConstants.POM_FILE_NAME) != null) {
						return folder;
					}
				} else if (dir.getType() == IResource.FILE) {
					if (IMavenConstants.POM_FILE_NAME.equals(((IFile) dir).getName())) {
						return dir.getParent();
					}
				}
				dir = dir.getParent();
			}
		} catch (Exception e) {
			return dir;
		}
		return dir;
	}

	public static ILaunchConfigurationWorkingCopy launch(ILaunchConfigurationType launchConfigurationType, IContainer basecon, String goals) {
		if (basecon == null) {
			return null;
		}

		IContainer basedir = findPomXmlBasedir(basecon);

		ILaunchConfigurationWorkingCopy launchConfiguration = createLaunchConfiguration(launchConfigurationType, basedir, goals);
		if (launchConfiguration == null) {
			return null;
		}

		try {
			// if no goals specified
			launchConfiguration.getAttribute(MavenLaunchConstants.ATTR_GOALS, (String) null);
		} catch (CoreException ex) {
			log.error(ex.getMessage(), ex);
		}

		return launchConfiguration;
		/*
		 * 
		 * boolean openDialog = showDialog; if(!openDialog) { try { // if no goals
		 * specified String goals =
		 * launchConfiguration.getAttribute(MavenLaunchConstants.ATTR_GOALS, (String)
		 * null); openDialog = goals == null || goals.trim().length() == 0; }
		 * catch(CoreException ex) { log.error(ex.getMessage(), ex); } }
		 * 
		 * if(openDialog) { ILaunchGroup group =
		 * DebugUITools.getLaunchGroup(launchConfiguration, mode); String groupId =
		 * group != null ? group.getIdentifier() :
		 * MavenLaunchMainTab.ID_EXTERNAL_TOOLS_LAUNCH_GROUP;
		 * DebugUITools.openLaunchConfigurationDialog(getShell(), launchConfiguration,
		 * groupId, null); } else { DebugUITools.launch(launchConfiguration, mode); }
		 */
	}

	  private static ILaunchConfigurationWorkingCopy createLaunchConfiguration(ILaunchConfigurationType launchConfigurationType, IContainer basedir, String goal) {
		    try {
		      ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
		      //ILaunchConfigurationType launchConfigurationType = launchManager
		      //    .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);

		      String rawConfigName = NLS.bind(Messages.ExecutePomAction_executing, goal, basedir.getLocation().toString());
		      String safeConfigName = launchManager.generateLaunchConfigurationName(rawConfigName);

		      ILaunchConfigurationWorkingCopy workingCopy = launchConfigurationType.newInstance(null, safeConfigName);
		      workingCopy.setAttribute(MavenLaunchConstants.ATTR_POM_DIR, basedir.getLocation().toOSString());
		      workingCopy.setAttribute(MavenLaunchConstants.ATTR_GOALS, goal);
		      workingCopy.setAttribute(IDebugUIConstants.ATTR_PRIVATE, true);
		      workingCopy.setAttribute(RefreshTab.ATTR_REFRESH_SCOPE, "${project}"); //$NON-NLS-1$
		      workingCopy.setAttribute(RefreshTab.ATTR_REFRESH_RECURSIVE, true);

		      setProjectConfiguration(workingCopy, basedir);

		      IPath path = getJREContainerPath(basedir);
		      if(path != null) {
		        workingCopy.setAttribute(IJavaLaunchConfigurationConstants.ATTR_JRE_CONTAINER_PATH, path.toPortableString());
		      }

		      // TODO when launching Maven with debugger consider to add the following property
		      // -Dmaven.surefire.debug="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=8000 -Xnoagent -Djava.compiler=NONE"

		      return workingCopy;
		    } catch(CoreException ex) {
		      log.error(ex.getMessage(), ex);
		    }
		    return null;
		  }

	  // TODO ideally it should use MavenProject, but it is faster to scan IJavaProjects
	  private static IPath getJREContainerPath(IContainer basedir) throws CoreException {
	    IProject project = basedir.getProject();
	    if(project != null && project.hasNature(JavaCore.NATURE_ID)) {
	      IJavaProject javaProject = JavaCore.create(project);
	      IClasspathEntry[] entries = javaProject.getRawClasspath();
	      for(IClasspathEntry entry : entries) {
	        if(JavaRuntime.JRE_CONTAINER.equals(entry.getPath().segment(0))) {
	          return entry.getPath();
	        }
	      }
	    }
	    return null;
	  }
	
	/*
	private static ILaunchConfiguration getLaunchConfiguration(IContainer basedir, String mode) {
		ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
		ILaunchConfigurationType launchConfigurationType = launchManager
				.getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);

		// scan existing launch configurations
		IPath basedirLocation = basedir.getLocation();
		try {
			ILaunchConfiguration[] launchConfigurations = launchManager
					.getLaunchConfigurations(launchConfigurationType);
			ArrayList<ILaunchConfiguration> matchingConfigs = new ArrayList<>();
			for (ILaunchConfiguration configuration : launchConfigurations) {
				try {
					// substitute variables (may throw exceptions)
					String workDir = LaunchingUtils.substituteVar(
							configuration.getAttribute(MavenLaunchConstants.ATTR_POM_DIR, (String) null));
					if (workDir == null) {
						continue;
					}
					IPath workPath = new Path(workDir);
					if (basedirLocation.equals(workPath)) {
						matchingConfigs.add(configuration);
					}
				} catch (CoreException e) {
					log.error("Skipping launch configuration {}", configuration.getName(), e);
				}

			}

			if (matchingConfigs.size() == 1) {
				log.info("Using existing launch configuration");
				return matchingConfigs.get(0);
			} else if (matchingConfigs.size() > 1) {
				final IDebugModelPresentation labelProvider = DebugUITools.newDebugModelPresentation();
				ElementListSelectionDialog dialog = new ElementListSelectionDialog(getShell(), //
						new ILabelProvider() {
							public Image getImage(Object element) {
								return labelProvider.getImage(element);
							}

							public String getText(Object element) {
								if (element instanceof ILaunchConfiguration) {
									ILaunchConfiguration configuration = (ILaunchConfiguration) element;
									try {
										return labelProvider.getText(element) + " : "
												+ configuration.getAttribute(MavenLaunchConstants.ATTR_GOALS, "");
									} catch (CoreException ex) {
										// ignore
									}
								}
								return labelProvider.getText(element);
							}

							public boolean isLabelProperty(Object element, String property) {
								return labelProvider.isLabelProperty(element, property);
							}

							public void addListener(ILabelProviderListener listener) {
								labelProvider.addListener(listener);
							}

							public void removeListener(ILabelProviderListener listener) {
								labelProvider.removeListener(listener);
							}

							public void dispose() {
								labelProvider.dispose();
							}
						});
				dialog.setElements(matchingConfigs.toArray(new ILaunchConfiguration[matchingConfigs.size()]));
				dialog.setTitle(Messages.ExecutePomAction_dialog_title);
				if (ILaunchManager.DEBUG_MODE.equals(mode)) {
					dialog.setMessage(Messages.ExecutePomAction_dialog_debug_message);
				} else {
					dialog.setMessage(Messages.ExecutePomAction_dialog_run_message);
				}
				dialog.setMultipleSelection(false);
				int result = dialog.open();
				labelProvider.dispose();
				return result == Window.OK ? (ILaunchConfiguration) dialog.getFirstResult() : null;
			}

		} catch (CoreException ex) {
			log.error(ex.getMessage(), ex);
		}
//		    }

		log.info("Creating new launch configuration");

		String newName = launchManager.generateLaunchConfigurationName(basedirLocation.lastSegment());
		try {
			ILaunchConfigurationWorkingCopy workingCopy = launchConfigurationType.newInstance(null, newName);
			workingCopy.setAttribute(MavenLaunchConstants.ATTR_POM_DIR,
					LaunchingUtils.generateProjectLocationVariableExpression(basedir.getProject()));

			setProjectConfiguration(workingCopy, basedir);

			// set other defaults if needed
			// MavenLaunchMainTab maintab = new MavenLaunchMainTab();
			// maintab.setDefaults(workingCopy);
			// maintab.dispose();

			return workingCopy.doSave();
		} catch (Exception ex) {
			log.error("Error creating new launch configuration", ex);
		}
		return null;
	} */

	private static Shell getShell() {
		return PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();
	}

	private static void setProjectConfiguration(ILaunchConfigurationWorkingCopy workingCopy, IContainer basedir) {
		IMavenProjectRegistry projectManager = MavenPlugin.getMavenProjectRegistry();
		IFile pomFile = basedir.getFile(new Path(IMavenConstants.POM_FILE_NAME));
		IMavenProjectFacade projectFacade = projectManager.create(pomFile, false, new NullProgressMonitor());
		if (projectFacade != null) {
			ResolverConfiguration configuration = projectFacade.getResolverConfiguration();

			String selectedProfiles = configuration.getSelectedProfiles();
			if (selectedProfiles != null && selectedProfiles.length() > 0) {
				workingCopy.setAttribute(MavenLaunchConstants.ATTR_PROFILES, selectedProfiles);
			}
		}
	}

}
