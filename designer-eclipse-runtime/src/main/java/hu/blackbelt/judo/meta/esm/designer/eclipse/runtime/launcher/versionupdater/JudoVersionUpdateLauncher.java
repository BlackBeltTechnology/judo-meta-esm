package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.versionupdater;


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

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.LaunchUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.MavenUtil;

@SuppressWarnings("restriction")
public class JudoVersionUpdateLauncher {

	public static ILaunchConfigurationType getLaunchConfigurationType() {
	    return DebugPlugin.getDefault().getLaunchManager()
	              .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
}

    public static void updateVersions(IProject project, IProgressMonitor progress) throws CoreException {
    	
		String[] runSteps = new String[] { "updateJudoVersions", "updateJudoModuleVersions" };
		
		for (String step : runSteps) {

			ILaunchConfigurationWorkingCopy config = MavenUtil
					.launch("UpdateVersions-" + step, getLaunchConfigurationType(), project, "validate -U", progress);
			
			config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoVersionUpdateLauncher.class.getName());
			config.setAttribute("org.eclipse.jdt.launching.VM_ARGUMENTS", "-D" + step + "=true");
			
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
}
