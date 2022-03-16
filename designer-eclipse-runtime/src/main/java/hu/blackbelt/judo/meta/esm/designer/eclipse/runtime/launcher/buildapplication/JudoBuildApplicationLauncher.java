package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication;


import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.ResourcesPlugin;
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

@SuppressWarnings("restriction")
public class JudoBuildApplicationLauncher {

	public static boolean isRunnig() throws CoreException {
		return getCurrentLaunch() != null;
	}

	public static ILaunch getCurrentLaunch() throws CoreException {
		ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
		for (ILaunch launch : launchManager.getLaunches()) {
			if (isBuildApplicationLaunch(launch) && !launch.isTerminated()) {
				return launch;
			}
		}
		return null;
	}

	public static boolean isBuildApplicationLaunch(ILaunch launch) {
		if (launch == null) {
			return false;
		}
		try {
			if (launch.getLaunchConfiguration().getAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, "").equals(JudoBuildApplicationLauncher.class.getName())) {
				return true;
			}
		} catch (CoreException e) {
		}
		return false;
	}

    public static IFolder getApplicationDirectory(IProject project) {
    	IFolder application = project.getFolder("application");
    	if (!application.exists()) {
    		return null;
    	}
    	return application;
    }

	public static ILaunchConfigurationType getLaunchConfigurationType() {
	    return DebugPlugin.getDefault().getLaunchManager()
	              .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
	}

    public static void buildApplication(IProject project, IProgressMonitor progress) throws CoreException {
		if (isRunnig()) {
			ResourcesPlugin.getPlugin().getLog().info("|= VM =|> Server already running, nothing to do");			
			return;
		}
				
		IFolder applicationRoot = getApplicationDirectory(project);
		if (applicationRoot == null) {
			return;
		}

		ILaunchConfigurationWorkingCopy config = MavenUtil
				.launch("BuildApplication", getLaunchConfigurationType(), applicationRoot, "clean install", progress);
		
		config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoBuildApplicationLauncher.class.getName());
		config.setAttribute(LaunchUtil.JUDO_PLATFORM_PROJECT, project.getName());

		//DebugUITools.launch(config, ILaunchManager.RUN_MODE);
		ILaunch launch = DebugUITools.buildAndLaunch(config, ILaunchManager.RUN_MODE, progress);

	}		
}
