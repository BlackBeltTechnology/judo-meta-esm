package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfiguration;
import org.eclipse.debug.core.ILaunchListener;
import org.eclipse.debug.core.model.IProcess;
import org.eclipse.debug.internal.ui.views.console.ProcessConsole;
import org.eclipse.debug.ui.IDebugUIConstants;
import org.eclipse.jface.text.IDocument;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.console.ConsolePlugin;
import org.eclipse.ui.console.IConsole;
import org.eclipse.ui.console.IConsoleConstants;
import org.eclipse.ui.console.IConsoleManager;
import org.eclipse.ui.console.IConsoleView;


public class JudoApplicationBackendConsoleLaunchListener implements ILaunchListener {

    /**
     * Returns the console for the given {@link IProcess}, or {@code null}
     * if none.
     *
     * @param process the {@code IProcess} whose console is to be found
     * @return the console for the given process, or {@code null} if none
     */
    public IConsole findJudoPlatformConsole(final IProcess process) {
        final IConsoleManager manager = ConsolePlugin.getDefault().getConsoleManager();

        for (final IConsole console : manager.getConsoles()) {
            if (console instanceof JudoApplicationBackendConsole) {
                final JudoApplicationBackendConsole judoPlatformConsole = (JudoApplicationBackendConsole) console;
                if (judoPlatformConsole.getProcess().equals(process)) {
                    return judoPlatformConsole;
                }
            }
        }

        return null;
    }

    /**
     * Returns the {@link IDocument} for the {@link IProcess}, or
     * {@code null} if none is available.
     *
     * @param process the {@code IProcess} whose document is to be retrieved
     * @return the {@code IDocument} for the specified {@code IProcess} or
     * {@code null} if one could not be found
     */
    public IDocument getConsoleDocument(final IProcess process) {
        final JudoApplicationBackendConsole console = (JudoApplicationBackendConsole) findJudoPlatformConsole(process);
        return console != null ? console.getDocument() : null;
    }

    @Override
    public void launchAdded(final ILaunch launch) {
        launchChanged(launch);
    }

    @Override
    public void launchChanged(final ILaunch launch) {
        if (!isJudoPlatformConsoleLaunch(launch)) {
            return;
        }
        
        for (final IProcess process : launch.getProcesses()) {
            if (getConsoleDocument(process) != null) {
                continue;
            }

            if (process.getStreamsProxy() == null) {
                continue;
            }

            /*
            // Removing old console to replace new one
			for (IConsole c : ConsolePlugin.getDefault().getConsoleManager().getConsoles()) {
				if (process instanceof ProcessConsole) {
					if (((ProcessConsole) c).getAttribute(IDebugUIConstants.ATTR_CONSOLE_PROCESS).equals(process)) {
						ConsolePlugin.getDefault().getConsoleManager().removeConsoles(new IConsole[] { c }) ;									
					}
				}
			}
			*/

            /*
            final String encoding = launch.getAttribute(DebugPlugin.ATTR_CONSOLE_ENCODING);
            final String projectName = launch.getAttribute(JudoApplicationBackendLauncher.PROJECT);
            
            final JudoApplicationBackendConsole judoPlatformConsole = new JudoApplicationBackendConsole(
            		launch,
                    process,
                    launch.getLaunchConfiguration().getName() + " " + projectName,
                    encoding);

            openConsole(judoPlatformConsole);
            judoPlatformConsole.setAttribute(IDebugUIConstants.ATTR_CONSOLE_PROCESS, process);

            ConsolePlugin.getDefault().getConsoleManager().addConsoles(new IConsole[] { judoPlatformConsole });
            */

        }
    }

    @Override
    public void launchRemoved(final ILaunch launch) {
        if (!isJudoPlatformConsoleLaunch(launch)) {
            return;
        }

        for (final IProcess process : launch.getProcesses()) {
            final IConsole judoPlatformConsole = findJudoPlatformConsole(process);

            if (judoPlatformConsole != null) {
                final IConsoleManager manager = ConsolePlugin.getDefault().getConsoleManager();
                manager.removeConsoles(new IConsole[] { judoPlatformConsole });
            }
        }
    }

    /**
     * Determines whether or not the {@link ILaunch}
     *
     * @param launch the {@code ILaunch} to evaluate JUDO Platform
     * @return true if the {@code ILaunch} is an JUDO Platform launch
     */
    public static boolean isJudoPlatformConsoleLaunch(final ILaunch launch) {
        try {
            final ILaunchConfiguration configuration = launch.getLaunchConfiguration();
            if (!configuration.getAttributes().containsKey(JudoApplicationBackendConsole.JUDO_PLATFORM_CONSOLE_TYPE)) {
                return false;
            }

            return true;
        } catch (final CoreException e) {
            return false;
        }
    }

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