package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.modelcompiler;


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

@SuppressWarnings("restriction")
public class JudoModelCompilerLauncher {

	public static ILaunchConfigurationType getLaunchConfigurationType() {
	    return DebugPlugin.getDefault().getLaunchManager()
	              .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
}

    public static void compileModel(IProject project, IProgressMonitor progress) throws CoreException {
    	
			ILaunchConfigurationWorkingCopy config = MavenUtil
					.launch("CompileModel", getLaunchConfigurationType(), project, "clean install", progress);
			
			config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoModelCompilerLauncher.class.getName());
			
			//DebugUITools.launch(config, ILaunchManager.RUN_MODE);
			ILaunch launch = DebugUITools.buildAndLaunch(config, ILaunchManager.RUN_MODE, progress);

	}		
}
