package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.versionupdater;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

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


import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchConfigurationWorkingCopy;
import org.eclipse.debug.core.ILaunchManager;
import org.eclipse.debug.core.model.IProcess;
import org.eclipse.debug.internal.ui.views.console.ProcessConsole;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.debug.ui.IDebugUIConstants;
import org.eclipse.m2e.actions.MavenLaunchConstants;
import org.eclipse.ui.console.ConsolePlugin;
import org.eclipse.ui.console.IConsole;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.ProjectCreationData;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.LaunchUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.MavenUtil;

@SuppressWarnings("restriction")
public class JudoProjectGeneratorLauncher {

	public static String getUpdaterVersion() {
    	// Read updater maven plugin version
    	InputStream input = JudoProjectGeneratorLauncher.class.getClassLoader().getResourceAsStream("judo-version.properties");
    	Properties prop = new Properties();;
    	try {
			prop.load(input);
	    	String updaterVersion = (String) prop.get("judo-version-updater-maven-plugin-version");
	    	return updaterVersion;
    	} catch (IOException e) {
    		return null;
		}
	}
	
    public static ILaunchConfigurationType getLaunchConfigurationType() {
        return DebugPlugin.getDefault().getLaunchManager()
                  .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
    }

    public static void createNewProject(IProject project, ProjectCreationData data, IProgressMonitor progress) throws CoreException {

    	String updaterVersion = getUpdaterVersion();
    	if (updaterVersion == null) {
    		return;
    	}

        ILaunchConfigurationWorkingCopy config = MavenUtil
                .launch("CreateNewProject", getLaunchConfigurationType(), project, 
                		"hu.blackbelt.judo:judo-version-updater-maven-plugin:" + updaterVersion + ":create-judo-project -U", progress);

        config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoProjectGeneratorLauncher.class.getName());
        config.setAttribute("org.eclipse.jdt.launching.VM_ARGUMENTS", "-DmodelName=" + data.getProjectName() + 
        		" -DprojectGroupId=" + data.getGroupId() + 
        		" -DprojectArtifactId=" + data.getArtifactId() +             		
        		" -DprojectVersion=" + data.getVersion());

        ILaunch launch = DebugUITools.buildAndLaunch(config, ILaunchManager.RUN_MODE, progress);
        if (launch != null) {
            while (!launch.isTerminated()) {
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }
            }
        }
    }


    public static void updateVersions(IProject project, IProgressMonitor progress) throws CoreException {

    	String updaterVersion = getUpdaterVersion();
    	if (updaterVersion == null) {
    		return;
    	}	

        ILaunchConfigurationWorkingCopy config = MavenUtil
                .launch("UpdateJudoVersions", getLaunchConfigurationType(), project, 
                		"hu.blackbelt.judo:judo-version-updater-maven-plugin:" + updaterVersion + ":update-judo-versions -U", progress);

        config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoProjectGeneratorLauncher.class.getName());
        config.setAttribute("org.eclipse.jdt.launching.VM_ARGUMENTS", "-DskipApplicationBuild=true"); 
        
        ILaunch launch = DebugUITools.buildAndLaunch(config, ILaunchManager.RUN_MODE, progress);
        if (launch != null) {
            while (!launch.isTerminated()) {
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }
            }
        }
    }

}
