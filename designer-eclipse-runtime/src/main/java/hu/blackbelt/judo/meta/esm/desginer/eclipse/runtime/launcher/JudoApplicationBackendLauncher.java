package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher;


import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchConfigurationWorkingCopy;
import org.eclipse.debug.core.ILaunchManager;
import org.eclipse.debug.core.model.IProcess;
import org.eclipse.debug.internal.ui.views.console.ProcessConsole;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.debug.ui.IDebugUIConstants;
import org.eclipse.jface.text.IDocument;
import org.eclipse.m2e.actions.MavenLaunchConstants;
import org.eclipse.m2e.core.MavenPlugin;
import org.eclipse.m2e.core.internal.IMavenConstants;
import org.eclipse.m2e.core.project.IMavenProjectFacade;
import org.eclipse.m2e.core.project.IMavenProjectRegistry;
import org.eclipse.m2e.core.project.MavenProjectUtils;
import org.eclipse.m2e.core.project.ResolverConfiguration;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.console.ConsolePlugin;
import org.eclipse.ui.console.IConsole;
import org.eclipse.ui.console.IConsoleConstants;
import org.eclipse.ui.console.IConsoleManager;
import org.eclipse.ui.console.IConsoleView;

/**
 * Utility class for launching a JUDO Platform default launches
 * 
 */
public class JudoApplicationBackendLauncher {

	public static final String MODE = "judoApplicationBackend.mode";
	public static final String START = "judoApplicationBackend.start";
//	public static final String STOP = "judoBackendApplication.stop";
	public static final String PROJECT = "judoApplicationBackend.project";

	//public boolean isStopping() throws CoreException {
	//	return isPlatformLaunchRunnig(STOP);
	//}

	public boolean isRunning() throws CoreException {
		return isPlatformLaunchRunnig(START);
	}

	public static ILaunchConfigurationType getLaunchConfigurationType() {
		//return DebugPlugin.getDefault().getLaunchManager().getLaunchConfigurationType("hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.judoApplicationBackendLaunchConfiguration");

	    return DebugPlugin.getDefault().getLaunchManager()
	              .getLaunchConfigurationType(MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID);
}

	public boolean isPlatformLaunchRunnig(String mode) throws CoreException {
		ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
		for (ILaunch launch : launchManager.getLaunches()) {
			if (launch.getLaunchConfiguration().getType().equals(getLaunchConfigurationType())) {
				if (launch.getAttribute(MODE) != null && launch.getAttribute(MODE).equals(mode) && !launch.isTerminated()) {
					return true;
				}
			}
		}
		return false;
	}

    /**
     * Returns the running for the given {@link ILaunch}, or {@code null}
     * if none.
     */
	public ILaunch getCurrentLaunch() throws CoreException {
		ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();
		for (ILaunch launch : launchManager.getLaunches()) {
			if (launch.getLaunchConfiguration().getType().equals(getLaunchConfigurationType())) {
				if (launch.getAttribute(MODE).equals(START) && !launch.isTerminated()) {
					return launch;
				}
			}
		}
		return null;
	}

    /**
     * Returns the running for the given {@link ILaunch}, or {@code null}
     * if none.
     *
     * @param process the {@code ILaunch} whose console is to be found
     * @return the console for the given process, or {@code null} if none
     */
    public JudoApplicationBackendConsole findJudoPlatformConsole(final ILaunch launch) {
    	if (launch == null) {
    		return null;
    	}
        final IConsoleManager manager = ConsolePlugin.getDefault().getConsoleManager();

        for (final IConsole console : manager.getConsoles()) {
            if (console instanceof JudoApplicationBackendConsole) {
                final JudoApplicationBackendConsole judoPlatformConsole = (JudoApplicationBackendConsole) console;
                if (judoPlatformConsole.getLauunch().equals(launch)) {
                    return judoPlatformConsole;
                }
            }
        }

        return null;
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
    
    /**
     * Starts Backend application karaf.
     * 
     * @param project
     * @param label
     * @param debug
     * @param saveConfig
     * @throws CoreException
     */
    public void startApplicationBackendServer(IProject project, String label, boolean debug, boolean saveConfig, IProgressMonitor monitor)
		throws CoreException {
		//if (isStopping()) {
		//	ResourcesPlugin.getPlugin().getLog().info("|= VM =|> Server is stopping, wait until stopped");
		//	return;
		//}

		if (isRunning()) {
			ResourcesPlugin.getPlugin().getLog().info("|= VM =|> Server already running, nothing to do");			
			JudoApplicationBackendConsole console = findJudoPlatformConsole(getCurrentLaunch());
			console.clearConsole();
			return;
		}
		
		
        //IPath basedirLocation = project.getLocation();
        // String newName = DebugPlugin.getDefault().getLaunchManager().generateLaunchConfigurationName( basedirLocation.lastSegment() );
		
		IFolder backendRoot = getApplicationBackendDirectory(project);
		if (backendRoot == null) {
			return;
		}
        
		/*
        ILaunchConfigurationWorkingCopy config = MavenUtil.getMavenExecution(project, backendRoot, label, debug, saveConfig, monitor);
		config.setAttribute(START, true);
		config.setAttribute(PROJECT, project.getName());
		*/
		String mode = "";
		if (debug)
			mode = ILaunchManager.DEBUG_MODE;
		else
			mode = ILaunchManager.RUN_MODE;

		/*
		config.setAttribute(mode, saveConfig);
		*/
		ILaunchConfigurationWorkingCopy config = MavenUtil.launch(getLaunchConfigurationType(), backendRoot, "clean install");
//		config.setAttribute(JudoApplicationBackendConsole.JUDO_PLATFORM_CONSOLE_TYPE, JudoApplicationBackendLauncher.class.getName());
		config.setAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, JudoApplicationBackendLauncher.class.getName());
//		ILaunch launch = config.launch(mode, null);
		


		DebugUITools.launch(config, mode);
		ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();

		ILaunch launch = null;

		while (launch == null) {
			ILaunch[] launches = launchManager.getLaunches();

			for (ILaunch iLaunch : launches) {
				if (config.contentsEqual(iLaunch.getLaunchConfiguration())) {
					launch = iLaunch;
				}
			}
			try {
				Thread.sleep(100L);
			} catch (InterruptedException e) {
			}			
		}
		final ILaunch launchFinal = launch;		

		/*
		Thread terminalRemoveThread = new Thread(() -> {
			IProcess process = null;

			// Remove maven default console to use JUDO Console
			while (!launchFinal.isTerminated() && process == null) {
				for (IConsole c : ConsolePlugin.getDefault().getConsoleManager().getConsoles()) {
					for (IProcess p : launchFinal.getProcesses()) {
						if ((c instanceof ProcessConsole)) {
							ProcessConsole pc = (ProcessConsole) c;
							//  && ((ProcessConsole) c).getDocument() == null && process.getStreamsProxy()
							//pc.getDocument() == null
							if (pc.getAttribute(IDebugUIConstants.ATTR_CONSOLE_PROCESS).equals(p) && 
									p.getStreamsProxy() != null) {
								process = p;
								ConsolePlugin.getDefault().getConsoleManager().removeConsoles(new IConsole[] { c }) ;									
							}
						}
					}
				}			
			}
            
			if (launchFinal.isTerminated()) {
				return;
			}
			final String encoding = launchFinal.getAttribute(DebugPlugin.ATTR_CONSOLE_ENCODING);
            final String projectName = launchFinal.getAttribute(JudoApplicationBackendLauncher.PROJECT);
            
            final JudoApplicationBackendConsole judoPlatformConsole = new JudoApplicationBackendConsole(
            		launchFinal,
                    process,
                    launchFinal.getLaunchConfiguration().getName() + " " + projectName,
                    encoding);

            openConsole(judoPlatformConsole);
            judoPlatformConsole.setAttribute(IDebugUIConstants.ATTR_CONSOLE_PROCESS, process);

            ConsolePlugin.getDefault().getConsoleManager().addConsoles(new IConsole[] { judoPlatformConsole });

			*
			boolean processConsoleFound = false;
			while (!launchFinal.isTerminated() && !processConsoleFound) {
				for (IConsole c : ConsolePlugin.getDefault().getConsoleManager().getConsoles()) {
					if (c instanceof JudoApplicationBackendConsole) {
						JudoApplicationBackendConsole console = (JudoApplicationBackendConsole) c;
						if (console.getAttribute(PROJECT) == project.getName()) {
							processConsoleFound = true;
							ConsolePlugin.getDefault().getConsoleManager().removeConsoles(new IConsole[] { c }) ;											
						}
					}
				}
			} *
			
		});
		terminalRemoveThread.setName("JUDO Backend Application Console remover - " + project.getName());
		terminalRemoveThread.start();
		*/
	
        /*
        final IMavenProjectFacade facade = MavenUtil.getProjectFacade(project, monitor);
        
		ILaunchConfigurationWorkingCopy config = createConfig(label, debug, saveConfig);
		config.setAttribute(JudoApplicationBackendConsole.JUDO_PLATFORM_CONSOLE_TYPE, true);
		config.setAttribute(START, true);
		config.setAttribute(mode, saveConfig);
		config.setAttribute(PROJECT, project.getName());
		

		
        config.setAttribute(MavenLaunchConstants.ATTR_POM_DIR, basedirLocation.toString() );
		config.setAttribute(MavenLaunchConstants.ATTR_DEBUG_OUTPUT, false);
		config.setAttribute(MavenLaunchConstants.ATTR_GOALS, "clean install");
		config.setAttribute(MavenLaunchConstants.ATTR_NON_RECURSIVE, false);
		config.setAttribute(MavenLaunchConstants.ATTR_OFFLINE, false);
		config.setAttribute(MavenLaunchConstants.ATTR_PROFILES, "");
		config.setAttribute(MavenLaunchConstants.ATTR_SKIP_TESTS, false);
		config.setAttribute(MavenLaunchConstants.ATTR_THREADS, 1);
		config.setAttribute(MavenLaunchConstants.ATTR_UPDATE_SNAPSHOTS, false);
		config.setAttribute(MavenLaunchConstants.ATTR_WORKSPACE_RESOLUTION, false );
		
        if (facade != null) {
            final ResolverConfiguration configuration = facade.getResolverConfiguration();

            final String selectedProfiles = configuration.getSelectedProfiles();

            if (selectedProfiles != null && selectedProfiles.length() > 0) {
                config.setAttribute( MavenLaunchConstants.ATTR_PROFILES, selectedProfiles );
            }
        }
		*/
		
/*
    <booleanAttribute key="M2_DEBUG_OUTPUT" value="false"/>
    <stringAttribute key="M2_GOALS" value="clean install"/>
    <booleanAttribute key="M2_NON_RECURSIVE" value="false"/>
    <booleanAttribute key="M2_OFFLINE" value="false"/>
    <stringAttribute key="M2_PROFILES" value=""/>
    <listAttribute key="M2_PROPERTIES"/>
    <stringAttribute key="M2_RUNTIME" value="EMBEDDED"/>
    <booleanAttribute key="M2_SKIP_TESTS" value="false"/>
    <intAttribute key="M2_THREADS" value="1"/>
    <booleanAttribute key="M2_UPDATE_SNAPSHOTS" value="false"/>
    <stringAttribute key="M2_USER_SETTINGS" value=""/>
    <booleanAttribute key="M2_WORKSPACE_RESOLUTION" value="false"/>
    <stringAttribute key="bad_container_name" value="{project_loc}"/>
    <listAttribute key="org.eclipse.debug.ui.favoriteGroups">
        <listEntry value="org.eclipse.debug.ui.launchGroup.run"/>
    </listAttribute>
    <booleanAttribute key="org.eclipse.jdt.launching.ATTR_ATTR_USE_ARGFILE" value="false"/>
    <booleanAttribute key="org.eclipse.jdt.launching.ATTR_USE_CLASSPATH_ONLY_JAR" value="false"/>
    <booleanAttribute key="org.eclipse.jdt.launching.ATTR_USE_START_ON_FIRST_THREAD" value="true"/>
    <stringAttribute key="org.eclipse.jdt.launching.WORKING_DIRECTORY" value="${project_loc:Judo_Default_Project2}"/>







    public MavenUIProjectBuilder( IProject project )
    {
        super( project );
    }

    public MavenUIProjectBuilder( IMavenProject liferayMavenProject )
    {
        super( liferayMavenProject.getProject() );
    }

    @Override
    public IStatus buildLang( IFile langFile, IProgressMonitor monitor ) throws CoreException
    {
        final IProgressMonitor sub = new SubProgressMonitor( monitor, 100 );

        sub.beginTask( Msgs.buildingLanguages, 100 );

        final IFile pomFile = getProject().getFile( new Path( IMavenConstants.POM_FILE_NAME ) );
        final IMavenProjectFacade projectFacade = projectManager.create( pomFile, false, new NullProgressMonitor() );

        sub.worked( 10 );

        final IStatus retval = runMavenGoal( projectFacade, ILiferayMavenConstants.PLUGIN_GOAL_BUILD_LANG, "run", monitor );

        sub.done();

        return retval;
    }

    @Override
    public IStatus buildSB( IFile serviceXmlFile, final String goal, IProgressMonitor monitor ) throws CoreException
    {
        final IFile pomFile = getProject().getFile( new Path( IMavenConstants.POM_FILE_NAME ) );
        final IMavenProjectFacade projectFacade = projectManager.create( pomFile, false, new NullProgressMonitor() );

        monitor.worked( 10 );

        IStatus status = runMavenGoal( projectFacade, goal, "run", monitor );

        refreshSiblingProject( projectFacade, monitor );

        monitor.worked( 10 );
        monitor.done();

        return status;
    }

    public IStatus runMavenGoal( final IMavenProjectFacade projectFacade,
                                 final String goal,
                                 final String mode,
                                 final IProgressMonitor monitor ) throws CoreException
    {
        IStatus retval = Status.OK_STATUS;

        ILaunchManager launchManager = DebugPlugin.getDefault().getLaunchManager();

        ILaunchConfigurationType launchConfigurationType =
            launchManager.getLaunchConfigurationType( MavenLaunchConstants.LAUNCH_CONFIGURATION_TYPE_ID );

        IPath basedirLocation = getProject().getLocation();

        String newName = launchManager.generateLaunchConfigurationName( basedirLocation.lastSegment() );

        final ILaunchConfigurationWorkingCopy workingCopy = launchConfigurationType.newInstance( null, newName );

        workingCopy.setAttribute( MavenLaunchConstants.ATTR_POM_DIR, basedirLocation.toString() );
        workingCopy.setAttribute( MavenLaunchConstants.ATTR_GOALS, goal );
        workingCopy.setAttribute( MavenLaunchConstants.ATTR_UPDATE_SNAPSHOTS, true );
        workingCopy.setAttribute( MavenLaunchConstants.ATTR_WORKSPACE_RESOLUTION, true );
        workingCopy.setAttribute( MavenLaunchConstants.ATTR_SKIP_TESTS, true );

        if( projectFacade != null )
        {
            final ResolverConfiguration configuration = projectFacade.getResolverConfiguration();

            final String selectedProfiles = configuration.getSelectedProfiles();

            if( selectedProfiles != null && selectedProfiles.length() > 0 )
            {
                workingCopy.setAttribute( MavenLaunchConstants.ATTR_PROFILES, selectedProfiles );
            }

            UIJob launchJob = new UIJob( "maven launch" )
            {
                @Override
                public IStatus runInUIThread( IProgressMonitor monitor )
                {
                    DebugUITools.launch( workingCopy, mode );

                    return Status.OK_STATUS;
                }
            };

            final boolean[] launchTerminated = new boolean[1];
            final ILaunchListener[] listener = new ILaunchListener[1];

            listener[0] = new LaunchAdapter()
            {
                public void launchChanged( final ILaunch launch )
                {
                    if( launch.getLaunchConfiguration().equals( workingCopy ) )
                    {
                        Thread t = new Thread()
                        {
                            @Override
                            public void run()
                            {
                                while( launch.getProcesses().length > 0 && ! launch.getProcesses()[0].isTerminated() )
                                {
                                    try
                                    {
                                        sleep(100);
                                    }
                                    catch( InterruptedException e )
                                    {
                                    }
                                }

                                launchTerminated[0] = true;
                                DebugPlugin.getDefault().getLaunchManager().removeLaunchListener( listener[0] );
                            }
                        };

                        t.start();
                    }
                }
            };

            DebugPlugin.getDefault().getLaunchManager().addLaunchListener( listener[0] );

            launchJob.schedule();

            // make sure that we aren't on display thread before sleeping
            while( Display.getCurrent() == null && ! launchTerminated[0] )
            {
                try
                {
                    Thread.sleep( 100 );
                }
                catch( InterruptedException e )
                {
                }
            }
        }

        return retval;
    }










 */
		
	}
	
	public void stopApplicationBackendServer()
			throws CoreException {

		//if (isStopping()) {
		//	ResourcesPlugin.getPlugin().getLog().info("|= VM =|> Server is stopping, nothing to do");
		//	return;
		//}

		if (!isRunning()) {
			ResourcesPlugin.getPlugin().getLog().info("|= VM =|> Server is not running running, nothing to do");
			return;
		}
		
		ILaunch launch = getCurrentLaunch();
		if (launch.canTerminate()) {
			launch.terminate();
		}

		//ILaunchConfigurationWorkingCopy config = createConfig(label, debug, saveConfig);
		//config.setAttribute(STOP, true);
		//config.launch(ILaunchManager.RUN_MODE, null);
	}
		
	/*
	public void log(String label, String classToLaunch, String[] classpath, String[] bootClasspath, String vmArgs, boolean debug, boolean showInDebugger) {
		StringBuffer trace = new StringBuffer("\n-------- Judo Platform Runtime Launcher settings --------");
		trace.append("\n-> Label : " + label);
		trace.append("\n-> ClassToLaunch : " + classToLaunch);
		trace.append("\n-> Classpath : ");
		for (int i = 0; i < classpath.length; i++) {
			trace.append(" | " + classpath[i] + " | ");
		}
		trace.append("\n-> BootClasspath : ");
		for (int i = 0; i < bootClasspath.length; i++) {
			trace.append(" | " + bootClasspath[i] + " | ");
		}
		trace.append("\n-> Vmargs : " + vmArgs);
		trace.append("\n-> Debug : " + debug);
		trace.append("\n-> Source lookup : \n");
		ResourcesPlugin.getPlugin().getLog().info(trace.toString());		

		try {
			ILaunchConfigurationWorkingCopy config = createConfig(label, classToLaunch, classpath, bootClasspath, vmArgs, debug, showInDebugger, false);
			getSourceLocator(true);
		} catch (CoreException e) {
			ResourcesPlugin.getPlugin().getLog().info("getSourceLocator failed");
		}		
	}
	*/

	/*
	public ILaunchConfigurationType getLaunchType() {
		return DebugPlugin.getDefault().getLaunchManager().getLaunchConfigurationType("hu.blackbelt.judo.platform.eclipse.runtime.launcher.judoPlatform");

	}
	*/

	public ILaunchConfigurationWorkingCopy createConfig(String label, boolean debug, boolean saveConfig) throws CoreException {
		ILaunchConfigurationWorkingCopy config = getLaunchConfigurationType().newInstance(null, label);
		config.setAttribute(IDebugUIConstants.ATTR_PRIVATE, !saveConfig);

		if (saveConfig) {
			config.doSave();
		} 
		return config;
	}

	
	/*
	public ILaunchConfigurationWorkingCopy createConfig(String label, String classToLaunch, String[] classpath, String[] bootClasspath, String vmArgs, boolean debug, boolean showInDebugger, boolean saveConfig) throws CoreException {
		IVMInstall vmInstall = getVMInstall();

		ILaunchConfigurationWorkingCopy config = getLaunchType().newInstance(null, label);
		config.setAttribute(IDebugUIConstants.ATTR_PRIVATE, !saveConfig);
		config.setAttribute(ILaunchConfiguration.ATTR_SOURCE_LOCATOR_ID, "org.eclipse.jdt.launching.sourceLocator.JavaSourceLookupDirector");
		//config.setAttribute(ILaunchConfiguration.ATTR_CAPTURE_IN_CONSOLE, false);
		
		ISourceLookupDirector locator = (ISourceLookupDirector) getSourceLocator(false);
		config.setAttribute(ILaunchConfiguration.ATTR_SOURCE_LOCATOR_MEMENTO, locator.getMemento());
		
		ArrayList classpathMementos = new ArrayList();
		for (int i = 0; i < classpath.length; i++) {
			IRuntimeClasspathEntry cpEntry = JavaRuntime.newArchiveRuntimeClasspathEntry(new Path(classpath[i]));
			cpEntry.setClasspathProperty(IRuntimeClasspathEntry.USER_CLASSES);
			classpathMementos.add(cpEntry.getMemento());
		}
		
		if (bootClasspath.length == 0) {
			IPath path = new Path(JavaRuntime.JRE_CONTAINER);

			try {
				IClasspathEntry cpEntry = JavaCore.newContainerEntry(path);
				// from org.eclipse.jdt.internal.debug.ui.actions.AddLibraryAction run()
				IRuntimeClasspathEntry rcpEntry = JavaRuntime.newRuntimeContainerClasspathEntry(cpEntry.getPath(), IRuntimeClasspathEntry.STANDARD_CLASSES);
				classpathMementos.add(rcpEntry.getMemento());
			} catch (CoreException ex) {
				PlatformLauncherPlugin.log(ex);
			}

		} else {
			for (int i = 0; i < bootClasspath.length; i++) {
				IRuntimeClasspathEntry cpEntry = JavaRuntime.newArchiveRuntimeClasspathEntry(new Path(bootClasspath[i]));
				cpEntry.setClasspathProperty(IRuntimeClasspathEntry.BOOTSTRAP_CLASSES);
				classpathMementos.add(cpEntry.getMemento());
			}
		}

		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_VM_INSTALL_TYPE, vmInstall.getVMInstallType().getId());
		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_VM_INSTALL_NAME, vmInstall.getName());
		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_DEFAULT_CLASSPATH, false);
		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_CLASSPATH, classpathMementos);
		// config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_PROGRAM_ARGUMENTS, prgArgs);
		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_VM_ARGUMENTS, vmArgs);
		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_MAIN_TYPE_NAME, classToLaunch);
		String platformRuntimeBase = PlatformLauncherPlugin.getDefault().getPlatformRuntimeDir();
		config.setAttribute(IJavaLaunchConfigurationConstants.ATTR_WORKING_DIRECTORY, platformRuntimeBase);

		config.setAttribute(
				DebugPlugin.ATTR_PROCESS_FACTORY_ID, 
				"hu.blackbelt.judo.platform.eclipse.runtime.launcher.judoPlatformProcessFactory");
		

		if(saveConfig) {
			getSourceLocator(false);
			config.doSave();
		} 

		return config;
	}
	*/

	/*
	private ISourceLocator getSourceLocator(boolean trace) throws CoreException {
		ArrayList tempList = new ArrayList();
		StringBuffer traceBuffer = new StringBuffer();

		ISourceLookupDirector sourceLocator = null;
		
		sourceLocator = new JavaSourceLookupDirector();
		ISourcePathComputer computer = DebugPlugin.getDefault().getLaunchManager().getSourcePathComputer("org.eclipse.jdt.launching.sourceLookup.javaSourcePathComputer");
		sourceLocator.setSourcePathComputer(computer); //$NON-NLS-1$
		
		ArrayList sourceContainers = new ArrayList();

		if (!tempList.isEmpty()) {
			IJavaProject[] javaProjects = (IJavaProject[]) tempList.toArray(new IJavaProject[1]);

			
			// Eclipse stops looking for source if it finds a jar containing the source code
			// despite this jar as no attached source (the user will have to use 'Attach source' button).
			// So we have to enforce that sources in project are searched before jar files,
			// To do so we add source containers in this orders :
			// - First project source containers.
			// - second packageFragmentRoot container (jar files in projects build path will be added to source path)
			// - third DefaultSourceContainer (jar files added to classpath will be added to source path)

	
			// First add all projects source containers
			for (int i = 0; i < javaProjects.length; i++) {
				IJavaProject project = javaProjects[i];
				traceBuffer.append("  -> Add JavaProjectSourceContainer for " + project.getProject().getName() + "\n");
				sourceContainers.add(new JavaProjectSourceContainer(project));
			}

			// Adding packageFragmentRoot source containers, so classes in jar files associated to a project will be seen 
			HashSet external = new HashSet();

			for (int i = 0; i < javaProjects.length; i++) {
				IJavaProject project = javaProjects[i];
				traceBuffer.append("  -> Compute SourceContainers for " + project.getProject().getName() + " :\n");

				IPackageFragmentRoot[] roots = project.getPackageFragmentRoots();
				for (int ri = 0; ri < roots.length; ri++) {
					IPackageFragmentRoot root = roots[ri];					
					if (root.isExternal()) {
						IPath location = root.getPath();
						if (external.contains(location)) {
							continue;
						}
						external.add(location);
					}
					sourceContainers.add(new PackageFragmentRootSourceContainer(root));
					traceBuffer.append("     RootSourceContainer created for : " + root.getPath().toPortableString() + "\n");
				}
			}			
		}
		
		// Last add DefaultSourceContainer, classes in jar files added to classpath will be visible
		sourceContainers.add(new DefaultSourceContainer());

		sourceLocator.setSourceContainers((ISourceContainer[])sourceContainers.toArray(new ISourceContainer[sourceContainers.size()]));
		sourceLocator.initializeParticipants();
			

		if (trace) ResourcesPlugin.getPlugin().getLog().info(traceBuffer.toString());	
		return sourceLocator;
	} */
	
    public void openConsole(IConsole console) {
    	Display.getDefault().asyncExec(new Runnable() {
    	    @Override
    	    public void run() {
    	        IWorkbenchPage page = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
    	        String id = IConsoleConstants.ID_CONSOLE_VIEW;
    	        IConsoleView view;
    	        try {
    	            view = (IConsoleView) page.showView(id);
    	            view.display(console);
    	        } catch (PartInitException e) {
    	            e.printStackTrace();
    	        }
    	    }
    	});
    }

}
