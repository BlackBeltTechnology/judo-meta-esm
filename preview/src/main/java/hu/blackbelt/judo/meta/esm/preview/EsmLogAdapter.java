package hu.blackbelt.judo.meta.esm.preview;

import org.eclipse.core.runtime.ILog;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;

public class EsmLogAdapter {

	public static final EsmLogAdapter INSTANCE = new EsmLogAdapter();
	
	private EsmLogAdapter(){
	}

	
	public void logInfo(String info) {
        getLog().log(new Status(IStatus.INFO, EsmPreviewPlugin.PLUGIN_ID, info));
    }

    public void logWarn(String warning) {
        getLog().log(new Status(IStatus.WARNING, EsmPreviewPlugin.PLUGIN_ID, warning));
    }

    public void logError(String error, Throwable t) {
        getLog().log(new Status(IStatus.ERROR, EsmPreviewPlugin.PLUGIN_ID, error, t));
    }

    private static ILog getLog() {
        ILog log = EsmPreviewPlugin.getDefault().getLog();
        return log;
    }
	
}