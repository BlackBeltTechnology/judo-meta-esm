package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher;

import java.io.IOException;
import java.text.MessageFormat;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.debug.core.DebugEvent;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.IDebugEventSetListener;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfiguration;
import org.eclipse.debug.core.IStreamListener;
import org.eclipse.debug.core.model.IProcess;
import org.eclipse.debug.core.model.IStreamMonitor;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.ui.console.IOConsole;
import org.eclipse.ui.console.IOConsoleOutputStream;
import org.eclipse.ui.progress.UIJob;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.EclipseRuntimePlugin;

//import hu.blackbelt.judo.platform.eclipse.runtime.PlatformLauncherPlugin;

public class JudoApplicationBackendConsole extends IOConsole implements IDebugEventSetListener {

    public static final String JUDO_PLATFORM_CONSOLE_TYPE = "hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.judoApplicationBakcendConsole";

    /*
    
	public static String LOGO = 
			
			"\u001B[49m\u001B[K\u001B[0m\u001B[48;5;231m \u001B[48;5;188m \u001B[48;5;145m                             \u001B[48;5;231m \u001B[49m\u001B[0m\u001B[49m\u001B[K\u001B[0m\u001B[48;5;17m \u001B[48;5;18m \u001B[48;5;19m  \u001B[48;5;20m  \u001B[48;5;21m   \u001B[48;5;63m   \u001B[48;5;69m \u001B[48;5;105m \u001B[48;5;111m  \u001B[48;5;147m \u001B[48;5;153m  \u001B[48;5;152m   \u001B[48;5;151m \u001B[48;5;115m  \u001B[48;5;114m \u001B[48;5;78m \u001B[48;5;77m   \u001B[48;5;40m  \u001B[48;5;76m  \u001B[48;5;112m \u001B[48;5;148m \u001B[48;5;154m \u001B[48;5;190m \u001B[48;5;226m   \u001B[48;5;220m   \u001B[48;5;214m   \u001B[48;5;208m   \u001B[48;5;202m    \u001B[48;5;196m    \u001B[48;5;203m \u001B[48;5;167m    \u001B[48;5;174m    \u001B[48;5;138m  \u001B[48;5;145m    \u001B[48;5;188m     \u001B[48;5;231m \u001B[0m\r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;145m                          \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;145m \u001B[48;5;231m \u001B[48;5;195m                        \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;145m \u001B[48;5;195m \u001B[48;5;188m    \u001B[48;5;223m               \u001B[48;5;188m   \u001B[48;5;195m \u001B[48;5;188m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;145m \u001B[48;5;231m \u001B[48;5;223m                      \u001B[48;5;195m \u001B[48;5;188m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;17m           8 8888 8 8888      88 8 888888888o.          ,o888888o.              \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;145m \u001B[48;5;188m \u001B[48;5;144m  \u001B[48;5;223m                  \u001B[48;5;144m   \u001B[48;5;188m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;20m           8 8888 8 8888      88 8 8888    `^888.    . 8888     `88.            \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;144m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;16m   \u001B[48;5;59m   \u001B[48;5;144m \u001B[48;5;223m    \u001B[48;5;144m \u001B[48;5;59m   \u001B[48;5;16m   \u001B[48;5;59m \u001B[48;5;16m  \u001B[48;5;144m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;69m           8 8888 8 8888      88 8 8888        `88. ,8 8888       `8b           \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;144m \u001B[48;5;102m  \u001B[48;5;145m \u001B[48;5;16m   \u001B[48;5;59m \u001B[48;5;145m \u001B[48;5;16m \u001B[48;5;144m \u001B[48;5;223m     \u001B[48;5;16m \u001B[48;5;102m  \u001B[48;5;16m   \u001B[48;5;59m \u001B[48;5;145m \u001B[48;5;59m \u001B[48;5;144m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;147m           8 8888 8 8888      88 8 8888         `88 88 8888        `8b         \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;223m \u001B[48;5;144m \u001B[48;5;59m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;102m \u001B[48;5;59m \u001B[48;5;223m      \u001B[48;5;145m \u001B[48;5;59m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;102m  \u001B[48;5;223m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;151m           8 8888 8 8888      88 8 8888          88 88 8888         88         \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;144m \u001B[48;5;223m \u001B[48;5;144m  \u001B[48;5;145m \u001B[48;5;144m \u001B[48;5;145m \u001B[48;5;144m  \u001B[48;5;223m  \u001B[48;5;144m  \u001B[48;5;223m \u001B[48;5;144m \u001B[48;5;223m   \u001B[48;5;144m \u001B[48;5;145m  \u001B[48;5;144m \u001B[48;5;145m \u001B[48;5;144m \u001B[48;5;223m  \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;78m           8 8888 8 8888      88 8 8888          88 88 8888         88          \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;144m \u001B[48;5;223m        \u001B[48;5;144m \u001B[48;5;59m  \u001B[48;5;102m \u001B[48;5;59m  \u001B[48;5;16m \u001B[48;5;144m \u001B[48;5;223m         \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;76m88.        8 8888 8 8888      88 8 8888         ,88 88 8888        ,8P          \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;59m  \u001B[48;5;16m \u001B[48;5;102m    \u001B[48;5;16m  \u001B[48;5;102m \u001B[48;5;16m  \u001B[48;5;59m  \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;145m \u001B[48;5;102m  \u001B[48;5;59m \u001B[48;5;16m  \u001B[48;5;59m  \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;188m \u001B[49m\u001B[0m\u001B  \u001B[38;5;154m`88.       8 888' ` 8888     ,8P 8 8888        ,88' `8 8888       ,8P          \r\n" + 
			"\u001B[48;5;231m  \u001B[48;5;145m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;195m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;188m \u001B[48;5;231m   \u001B[48;5;188m \u001B[48;5;102m  \u001B[48;5;144m \u001B[48;5;223m \u001B[48;5;144m \u001B[48;5;59m \u001B[48;5;145m \u001B[48;5;188m \u001B[48;5;145m \u001B[48;5;195m  \u001B[48;5;16m  \u001B[48;5;145m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;188m \u001B[48;5;231m \u001B[48;5;195m \u001B[49m\u001B[0m\u001B  \u001B[38;5;220m  `88o.    8 88'    8888   ,d8P  8 8888    ,o88P'    ` 8888     ,88'           \r\n" + 
			"\u001B[48;5;195m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;145m \u001B[48;5;231m  \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;188m \u001B[48;5;231m     \u001B[48;5;188m \u001B[48;5;102m \u001B[48;5;144m \u001B[48;5;145m \u001B[48;5;231m   \u001B[48;5;102m \u001B[48;5;145m \u001B[48;5;231m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;231m \u001B[48;5;195m \u001B[48;5;59m  \u001B[48;5;188m \u001B[48;5;231m \u001B[49m\u001B[0m\u001B  \u001B[38;5;202m    `Y888888 '       `Y88888P'   8 888888888P'          `8888888P'             \r\n" + 
			"\u001B[48;5;145m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;102m \u001B[48;5;144m \u001B[48;5;145m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;102m  \u001B[48;5;145m   \u001B[48;5;188m \u001B[48;5;145m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;188m  \u001B[48;5;145m  \u001B[48;5;102m   \u001B[48;5;16m  \u001B[48;5;144m \u001B[48;5;145m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;102m \u001B[48;5;195m \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;231m \u001B[48;5;195m \u001B[48;5;102m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;102m \u001B[48;5;16m  \u001B[48;5;145m  \u001B[48;5;16m     \u001B[48;5;102m  \u001B[48;5;16m     \u001B[48;5;102m \u001B[48;5;145m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;102m \u001B[48;5;59m  \u001B[48;5;188m \u001B[48;5;231m \u001B[48;5;195m \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;231m   \u001B[48;5;188m  \u001B[48;5;145m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;102m \u001B[48;5;145m    \u001B[48;5;188m \u001B[48;5;102m \u001B[48;5;59m \u001B[48;5;188m \u001B[48;5;145m     \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;59m \u001B[48;5;145m \u001B[48;5;188m \u001B[48;5;195m \u001B[48;5;231m   \u001B[49m\u001B[0m              \u001B[1m                 Judo Platform\r\n" + 
			"\u001B[48;5;231m      \u001B[48;5;195m \u001B[48;5;145m \u001B[48;5;16m \u001B[48;5;145m \u001B[48;5;231m \u001B[48;5;195m    \u001B[48;5;59m  \u001B[48;5;195m    \u001B[48;5;231m \u001B[48;5;188m \u001B[48;5;16m \u001B[48;5;102m \u001B[48;5;195m \u001B[48;5;231m      \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;231m       \u001B[48;5;188m \u001B[48;5;102m \u001B[48;5;16m  \u001B[48;5;59m   \u001B[48;5;102m \u001B[48;5;59m \u001B[48;5;16m \u001B[48;5;59m    \u001B[48;5;16m  \u001B[48;5;59m \u001B[48;5;145m \u001B[48;5;231m       \u001B[49m\u001B[0m\r\n" + 
			"\u001B[48;5;231m         \u001B[48;5;188m \u001B[48;5;102m            \u001B[48;5;145m \u001B[48;5;231m         \u001B[0m\u001B[0m\u001B[0m\u001B[49m\u001B[K\u001B[0m\u001B[48;5;17m \u001B[48;5;18m \u001B[48;5;19m  \u001B[48;5;20m  \u001B[48;5;21m   \u001B[48;5;63m   \u001B[48;5;69m \u001B[48;5;105m \u001B[48;5;111m  \u001B[48;5;147m \u001B[48;5;153m  \u001B[48;5;152m   \u001B[48;5;151m \u001B[48;5;115m  \u001B[48;5;114m \u001B[48;5;78m \u001B[48;5;77m   \u001B[48;5;40m  \u001B[48;5;76m  \u001B[48;5;112m \u001B[48;5;148m \u001B[48;5;154m \u001B[48;5;190m \u001B[48;5;226m   \u001B[48;5;220m   \u001B[48;5;214m   \u001B[48;5;208m   \u001B[48;5;202m    \u001B[48;5;196m    \u001B[48;5;203m \u001B[48;5;167m    \u001B[48;5;174m    \u001B[48;5;138m  \u001B[48;5;145m    \u001B[48;5;188m     \u001B[48;5;231m \u001B[0m\r\n" + 
			"\r\n" + 
			"";
	
	*/
    
    private final IProcess process;
    private final ILaunch launch;

    public JudoApplicationBackendConsole(
    		final ILaunch launch,
            final IProcess process,
            final String name,
            final String encoding) {

    	super(
            name,
            JUDO_PLATFORM_CONSOLE_TYPE,
            EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_CONSOLE_IMG),
            encoding,
            true);

        this.process = process;
        this.launch = launch;
        setName(computeName());

        boolean judoPlatformLaunch = false;
        try {
            final ILaunchConfiguration configuration = process.getLaunch().getLaunchConfiguration();
            judoPlatformLaunch = configuration.getAttribute(JUDO_PLATFORM_CONSOLE_TYPE, false);
        } catch (final CoreException e) {
            return;
        }

        if (judoPlatformLaunch) {

            final IOConsoleOutputStream outputStream = newOutputStream();
            
            try {
//				outputStream.write(LOGO);
//	            outputStream.write("\n");
	            outputStream.flush();
            } catch (IOException e1) {
			}

            process.getStreamsProxy().getOutputStreamMonitor().addListener(new IStreamListener() {
    			@Override
    			public void streamAppended(String text, IStreamMonitor monitor) {
    				try {
    					outputStream.write(text);
    				} catch (IOException e) {
    				}
    			}
    		});
        }
    }

    
    /**
     * Returns the {@link IProcess} for this console
     *
     * @return the {@code IProcess} for this console
     */
    public IProcess getProcess() {
    	return process;
    }

    /**
     * Returns the {@link ILaunch} for this console
     *
     * @return the {@code ILaunch} for this console
     */
    public ILaunch getLauunch() {
    	return launch;
    }

    @Override
    public void handleDebugEvents(final DebugEvent[] events) {
        for (final DebugEvent event : events) {
            if (event.getSource().equals(process)) {
                if (event.getKind() == DebugEvent.TERMINATE) {
                    DebugPlugin.getDefault().removeDebugEventListener(this);
                    resetName();
                }
            }
        }
    }

    /**
     * Computes and returns the current name of this console.
     *
     * @return a name for this console
     */
    protected String computeName() {
        String label = null;
        final IProcess process = getProcess();
        final ILaunchConfiguration config = process.getLaunch().getLaunchConfiguration();

        label = process.getAttribute(IProcess.ATTR_PROCESS_LABEL);
        if (label == null) {
            if (config == null) {
                label = process.getLabel();
            } else {
                // check if PRIVATE config
                if (DebugUITools.isPrivate(config)) {
                    label = process.getLabel();
                } else {
                    String type = null;
                    try {
                        type = config.getType().getName();
                    } catch (final CoreException e) {
                    }
                    final StringBuffer buffer = new StringBuffer();
                    buffer.append("Remote shell connection to: ");
                    buffer.append(config.getName());
                    if (type != null) {
                        buffer.append(" ["); //$NON-NLS-1$
                        buffer.append(type);
                        buffer.append("] "); //$NON-NLS-1$
                    }
                    buffer.append(process.getLabel());
                    label = buffer.toString();
                }
            }
        }

        if (process.isTerminated()) {
            return MessageFormat.format("<terminated> {0}", (Object[]) new String[] { label });
        }
        return label;
    }

    @Override
    protected void dispose() {
        super.dispose();

        if (DebugPlugin.getDefault() != null) {
            DebugPlugin.getDefault().removeDebugEventListener(this);
        }
    }

    @Override
    protected void init() {
        super.init();

        if (!process.isTerminated()) {
            DebugPlugin.getDefault().addDebugEventListener(this);
        }
    }

    private void resetName() {
        final String newName = computeName();
        final String name = getName();
        if (!name.equals(newName)) {
            final UIJob job = new UIJob("Update console title") { //$NON-NLS-1$
                @Override
                public IStatus runInUIThread(final IProgressMonitor monitor) {
                     JudoApplicationBackendConsole.this.setName(newName);
                     return Status.OK_STATUS;
                }
            };
            job.setSystem(true);
            job.schedule();
        }
    }

}