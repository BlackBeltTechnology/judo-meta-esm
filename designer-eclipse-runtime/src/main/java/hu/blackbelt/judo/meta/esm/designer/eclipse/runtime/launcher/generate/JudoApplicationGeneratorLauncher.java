package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.generate;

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
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchConfigurationWorkingCopy;
import org.eclipse.debug.core.ILaunchManager;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.m2e.actions.MavenLaunchConstants;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.LaunchUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.MavenUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.versionupdater.JudoProjectGeneratorLauncher;

@SuppressWarnings("restriction")
public class JudoApplicationGeneratorLauncher {

    public static ILaunchConfigurationType getLaunchConfigurationType() {
        return DebugPlugin.getDefault().getLaunchManager()
                  .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
    }

    public static void generateApplication(IProject project, IProgressMonitor progress) throws CoreException {

            ILaunchConfigurationWorkingCopy config = MavenUtil
                    .launch("GenerateApplication", getLaunchConfigurationType(), project, "compile", progress);

            config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoApplicationGeneratorLauncher.class.getName());
            config.setAttribute("org.eclipse.jdt.launching.VM_ARGUMENTS", "-DgenerateRoot=true -DgenerateApplication=true -DskipApplicationBuild=true");


            //DebugUITools.launch(config, ILaunchManager.RUN_MODE);
            ILaunch launch = DebugUITools.buildAndLaunch(config, ILaunchManager.RUN_MODE, progress);

    }
}
