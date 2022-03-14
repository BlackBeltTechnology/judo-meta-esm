package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher;

import org.eclipse.m2e.actions.MavenLaunchConstants;
import org.eclipse.m2e.internal.launch.MavenLaunchDelegate;

/*
import org.eclipse.jdt.internal.launching.LaunchingMessages;
import org.eclipse.jdt.launching.AbstractJavaLaunchConfigurationDelegate;
import org.eclipse.jdt.launching.ExecutionArguments;
import org.eclipse.jdt.launching.IJavaLaunchConfigurationConstants;
import org.eclipse.jdt.launching.IVMInstall;
import org.eclipse.jdt.launching.IVMRunner;
import org.eclipse.jdt.launching.VMRunnerConfiguration;

import hu.blackbelt.judo.platform.eclipse.runtime.PlatformLauncherPlugin;
*/

@SuppressWarnings("restriction")
public class JudoApplicationBackendLaunchConfigurationDelegate extends MavenLaunchDelegate implements MavenLaunchConstants {

	/*	
	@Override
	public void launch(ILaunchConfiguration configuration, String mode, ILaunch launch, IProgressMonitor monitor)
			throws CoreException {

		if (configuration.getAttribute(JudoPlatformProcess.STOP, false)) {
			launch.setAttribute(JudoPlatformProcess.MODE, JudoPlatformProcess.STOP);
		} else {
			launch.setAttribute(JudoPlatformProcess.MODE, JudoPlatformProcess.START);			
		}
		

		if (monitor == null) {
			monitor = new NullProgressMonitor();
		}

		monitor.beginTask(MessageFormat.format("{0}...", new String[]{configuration.getName()}), 3); //$NON-NLS-1$
		// check for cancellation
		if (monitor.isCanceled()) {
			return;
		}

		monitor.subTask("Verify"); //$NON-NLS-1$

		String mainTypeName = verifyMainTypeName(configuration);

		IVMInstall vm = verifyVMInstall(configuration);

		IVMRunner runner = vm.getVMRunner(mode);
		if (runner == null) {
			abort(MessageFormat.format("Running platform: {0} Mode: {1}", new String[]{vm.getName(), mode}), null, IJavaLaunchConfigurationConstants.ERR_VM_RUNNER_DOES_NOT_EXIST); //$NON-NLS-1$
		}

		File workingDir = verifyWorkingDirectory(configuration);
		String workingDirName = null;
		if (workingDir != null) {
			workingDirName = workingDir.getAbsolutePath();
		}

		PlatformLauncherPlugin.log("Environment");			

		// Environment variables
		//String[] envp = new String[0];
		List<String> envs = new ArrayList<String>();
		
		if (DebugPlugin.getDefault().getLaunchManager().getEnvironment(configuration) != null) {
			for (String str : DebugPlugin.getDefault().getLaunchManager().getEnvironment(configuration)) {
				envs.add(str);
			}			
		}
		
		// Get all system environment
		Map<String, String> sysenv = System.getenv();
		for (String envName : sysenv.keySet()) {
		    envs.add(String.format("%s=%s", envName, sysenv.get(envName)));
		}

		envs.add("JUDO_STARTUP_FEATURE=judo-platform-designer-runtime");
		envs.add("JUDO_IDENTIFIER_SIGNER_SECRET=tJ0lt0h9X2WvVydp4SoDIahBdBcctMxlTn6UJ1xTbQYltBF//qPLmyZPU6X02ETnsP/X7G3IDhGttNXISwyi1uJk5haBj3MI88baDxckmOKpAd6Fy93KSZJgPoGuICD0bPYKeXMSSqEKypt4NkY0NiNL2aLVwL3UDCWHsWQsCfk=");
		
		String[] envp = envs.toArray(new String[envs.size()]);
		

		// Program & VM args
		String pgmArgs = getProgramArguments(configuration);
		String vmArgs = getVMArguments(configuration);
		ExecutionArguments execArgs = new ExecutionArguments(vmArgs, pgmArgs);

		// VM-specific attributes
		Map vmAttributesMap = getVMSpecificAttributesMap(configuration);

		// Classpath
		String[] classpath = getClasspath(configuration);

		// Create VM config
		VMRunnerConfiguration runConfig = new VMRunnerConfiguration(mainTypeName, classpath);
		runConfig.setProgramArguments(execArgs.getProgramArgumentsArray());
		runConfig.setEnvironment(envp);
		runConfig.setVMArguments(execArgs.getVMArgumentsArray());
		runConfig.setWorkingDirectory(workingDirName);
		runConfig.setVMSpecificAttributesMap(vmAttributesMap);

		// Bootpath
		runConfig.setBootClassPath(getBootpath(configuration));

		// check for cancellation
		if (monitor.isCanceled()) {
			return;
		}    

		// stop in main
		prepareStopInMain(configuration);

		// done the verification phase
		monitor.worked(1);

		monitor.subTask("Creating source locator"); //$NON-NLS-1$
		// set the default source locator if required
		setDefaultSourceLocator(launch, configuration);
		monitor.worked(1);    

		// Launch the configuration - 1 unit of work
		runner.run(runConfig, launch, monitor);

		// check for cancellation
		if (monitor.isCanceled()) {
			return;
		}  

		monitor.done();
	}
	*/
}
