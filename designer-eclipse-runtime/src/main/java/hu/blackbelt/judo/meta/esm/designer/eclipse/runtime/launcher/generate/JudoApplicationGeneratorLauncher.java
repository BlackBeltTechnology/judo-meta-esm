package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.generate;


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
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.versionupdater.JudoVersionUpdateLauncher;

@SuppressWarnings("restriction")
public class JudoApplicationGeneratorLauncher {

	public static ILaunchConfigurationType getLaunchConfigurationType() {
	    return DebugPlugin.getDefault().getLaunchManager()
	              .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
}

    public static void generateApplication(IProject project, IProgressMonitor progress) throws CoreException {
    	
			ILaunchConfigurationWorkingCopy config = MavenUtil
					.launch("GenerateApplication", getLaunchConfigurationType(), project, "install", progress);
			
			config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoApplicationGeneratorLauncher.class.getName());
			config.setAttribute("org.eclipse.jdt.launching.VM_ARGUMENTS", "-DgenerateProject=true -DskipModels=true");
			
			
			//DebugUITools.launch(config, ILaunchManager.RUN_MODE);
			ILaunch launch = DebugUITools.buildAndLaunch(config, ILaunchManager.RUN_MODE, progress);

	}		
}
