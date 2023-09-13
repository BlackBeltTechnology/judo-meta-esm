package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher;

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

import javax.swing.ProgressMonitor;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchConfigurationWorkingCopy;
import org.eclipse.debug.core.ILaunchManager;
import org.eclipse.debug.ui.IDebugUIConstants;
import org.eclipse.debug.ui.RefreshTab;
import org.eclipse.jdt.core.IClasspathEntry;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.launching.IJavaLaunchConfigurationConstants;
import org.eclipse.jdt.launching.JavaRuntime;
import org.eclipse.m2e.actions.MavenLaunchConstants;
import org.eclipse.m2e.core.MavenPlugin;
import org.eclipse.m2e.core.internal.IMavenConstants;
import org.eclipse.m2e.core.project.IMavenProjectFacade;
import org.eclipse.m2e.core.project.IMavenProjectRegistry;
import org.eclipse.m2e.core.project.IProjectConfiguration;
import org.eclipse.m2e.core.project.ResolverConfiguration;
import org.eclipse.m2e.internal.launch.Messages;
import org.eclipse.osgi.util.NLS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("restriction")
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

    public static ILaunchConfigurationWorkingCopy launch(String name, ILaunchConfigurationType launchConfigurationType, IContainer basecon, String goals, IProgressMonitor progressMonitor) {
        if (basecon == null) {
            return null;
        }

        IContainer basedir = findPomXmlBasedir(basecon);

        ILaunchConfigurationWorkingCopy launchConfiguration = createLaunchConfiguration(name, launchConfigurationType, basedir, goals, progressMonitor);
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
    }

      private static ILaunchConfigurationWorkingCopy createLaunchConfiguration(String name, ILaunchConfigurationType launchConfigurationType, IContainer basedir, String goal, IProgressMonitor progressMonitor) {
            try {
              ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
              //ILaunchConfigurationType launchConfigurationType = launchManager
              //    .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);

              String rawConfigName = NLS.bind(Messages.ExecutePomAction_executing, goal, basedir.getLocation().toString() + name);
              String safeConfigName = launchManager.generateLaunchConfigurationName(rawConfigName);

              ILaunchConfigurationWorkingCopy workingCopy = launchConfigurationType.newInstance(null, safeConfigName);
              workingCopy.setAttribute(MavenLaunchConstants.ATTR_POM_DIR, basedir.getLocation().toOSString());
              workingCopy.setAttribute(MavenLaunchConstants.ATTR_GOALS, goal);
              workingCopy.setAttribute(IDebugUIConstants.ATTR_PRIVATE, true);
              workingCopy.setAttribute(RefreshTab.ATTR_REFRESH_SCOPE, "${project}"); //$NON-NLS-1$
              workingCopy.setAttribute(RefreshTab.ATTR_REFRESH_RECURSIVE, true);

              setProjectConfiguration(workingCopy, basedir, progressMonitor);

              IPath path = getJREContainerPath(basedir);
              if(path != null) {
                workingCopy.setAttribute(IJavaLaunchConfigurationConstants.ATTR_JRE_CONTAINER_PATH, path.toPortableString());
              }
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

    private static void setProjectConfiguration(ILaunchConfigurationWorkingCopy workingCopy, IContainer basedir, IProgressMonitor progressMonitor) {
        IMavenProjectRegistry projectManager = MavenPlugin.getMavenProjectRegistry();
        IFile pomFile = basedir.getFile(new Path(IMavenConstants.POM_FILE_NAME));
        IMavenProjectFacade projectFacade = projectManager.create(pomFile, false, progressMonitor);
        if (projectFacade != null) {
            IProjectConfiguration configuration = projectFacade.getConfiguration();

            String selectedProfiles = configuration.getSelectedProfiles();
            if (selectedProfiles != null && selectedProfiles.length() > 0) {
                workingCopy.setAttribute(MavenLaunchConstants.ATTR_PROFILES, selectedProfiles);
            }
        }
    }

}
