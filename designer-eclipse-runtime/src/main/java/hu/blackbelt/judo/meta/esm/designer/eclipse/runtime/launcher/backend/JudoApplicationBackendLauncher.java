package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend;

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


import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchConfigurationWorkingCopy;
import org.eclipse.debug.core.ILaunchManager;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.m2e.actions.MavenLaunchConstants;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.LaunchUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.MavenUtil;

/**
 * Utility class for launching a JUDO Application Backend
 *
 */
@SuppressWarnings("restriction")
public class JudoApplicationBackendLauncher {

    public static ILaunchConfigurationType getLaunchConfigurationType() {
        return DebugPlugin.getDefault().getLaunchManager()
                  .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
}

    public static boolean isRunnig() throws CoreException {
        return getCurrentLaunch() != null;
    }

    /**
     * Returns the running for the given {@link ILaunch}, or {@code null}
     * if none.
     */
    public static ILaunch getCurrentLaunch() throws CoreException {
        ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
        for (ILaunch launch : launchManager.getLaunches()) {
            if (isBackendLaunch(launch) && !launch.isTerminated()) {
                return launch;
            }
        }
        return null;
    }

    public static boolean isBackendLaunch(ILaunch launch) {
        if (launch == null) {
            return false;
        }
        try {
            if (launch.getLaunchConfiguration().getAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, "").equals(JudoApplicationBackendLauncher.class.getName())) {
                return true;
            }
        } catch (CoreException e) {
        }
        return false;
    }

    public static IFolder getApplicationBackendDirectory(IProject project) {
        IFolder backendRoot = project.getFolder("application");
        if (!backendRoot.exists()) {
            return null;
        }
        backendRoot = backendRoot.getFolder("karaf-offline");
        if (!backendRoot.exists()) {
            return null;
        }
        return backendRoot;
    }

    public static void startApplicationBackendServer(IProject project, String label)
        throws CoreException {
        if (isRunnig()) {
            ResourcesPlugin.getPlugin().getLog().info("|= VM =|> BackendApplicationServer already running, nothing to do");
            return;
        }

        IFolder backendRoot = getApplicationBackendDirectory(project);
        if (backendRoot == null) {
            return;
        }

        ILaunchConfigurationWorkingCopy config = MavenUtil.launch("BackendApplicationServer", getLaunchConfigurationType(), backendRoot, "clean install", new NullProgressMonitor());
        config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoApplicationBackendLauncher.class.getName());
        config.setAttribute(LaunchUtil.JUDO_PLATFORM_PROJECT, project.getName());
        config.setAttribute("org.eclipse.jdt.launching.VM_ARGUMENTS", "-DrunKaraf=true");

        DebugUITools.launch(config, ILaunchManager.RUN_MODE);
    }

    public static void stopApplicationBackendServer()
            throws CoreException {

        if (!isRunnig()) {
            ResourcesPlugin.getPlugin().getLog().info("|= VM =|> BackendApplicationServer is not running running, nothing to do");
            return;
        }

        ILaunch launch = getCurrentLaunch();
        if (launch.canTerminate()) {
            launch.terminate();
        }
    }
}
