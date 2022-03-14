package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.debug.core.DebugException;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchConfigurationType;
import org.eclipse.debug.core.ILaunchListener;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.launcher.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener.BackendState;

public class JudoApplicationBackendLaunchStateTracker implements ILaunchListener {

	public interface IBackendStateChangeListener {
		enum BackendState {
			STARTING,
			STOPPED,
			RUNNING,
			ERROR
		}
		
		void status(BackendState state);
	}
	
	ILaunch currentLaunch = null;
	//ILaunchConfigurationType judoApplicationBackendLaunchConfigurationType = JudoApplicationBackendLauncher.getLaunchConfigurationType();
	Set<IBackendStateChangeListener> stateChangeListeners = new HashSet<>();
	CheckHealth checkHealth;
	Thread checkHealthThread; 
	String projectName;
	
	public void addBackendStateChangeListener(IBackendStateChangeListener listener) {
		stateChangeListeners.add(listener);		
	}

	public void removeBackendStateChangeListener(IBackendStateChangeListener listener) {
		stateChangeListeners.remove(listener);		
	}

	@Override
	public void launchRemoved(ILaunch launch) {
		try {
			if (launch.getLaunchConfiguration().getAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, "").equals(JudoApplicationBackendLauncher.class.toString())) {
				stopHealthCheck();
				notifyListeners(BackendState.STOPPED);		
			}
		} catch (CoreException e) {
			stopHealthCheck();			
			notifyListeners(BackendState.ERROR);		
		}
	}

	@Override
	public void launchAdded(ILaunch launch) {
		try {
			if (launch.getLaunchConfiguration().getAttribute(LaunchUtil.JUDO_PLATFORM_LAUNCHER_TYPE, "").equals(JudoApplicationBackendLauncher.class.toString())) {
				currentLaunch = launch;
				projectName = launch.getAttribute(JudoApplicationBackendLauncher.PROJECT);
				notifyListeners(BackendState.STARTING);		
			}
		} catch (CoreException e) {
		}
	}

	@Override
	public void launchChanged(ILaunch launch) {
		currentLaunch = launch;
		stopHealthCheck();
		startHealthCheck();
	}
	
	public boolean isRunning() {
		return currentLaunch != null && !currentLaunch.isTerminated();
	}
	
	public void reset() throws DebugException {
		try {
			if (currentLaunch != null && currentLaunch.canTerminate()) {
				currentLaunch.terminate();
			}			
		} catch (Exception e) {
		}
		notifyListeners(BackendState.STOPPED);		
	}

	private void startHealthCheck() {
		checkHealth = new CheckHealth(projectName);
        checkHealthThread = new Thread(checkHealth);
        checkHealthThread.setName("JUDO Application Backend HealtthCheck - " + this.getProjectName());
        checkHealthThread.start();
	}

	private void stopHealthCheck() {
		if (checkHealth != null && checkHealthThread.isAlive()) {
			checkHealth.doStop();
		}
	}

	public class CheckHealth implements Runnable {

	    private boolean doStop = false;
	    private long firstHttpResponseTime = -1;
	    private long firstHealthOkTime = -1;
	    private String projectName;
		HttpClient client = HttpClient.newHttpClient();

	    public CheckHealth(String projectName) {
	    	this.projectName = projectName;
	    }
	    
	    public synchronized void doStop() {
	        this.doStop = true;
	    }

	    private synchronized boolean keepRunning() {
	        return this.doStop == false;
	    }

	    @Override
	    public void run() {
	        while (keepRunning()) {
	            // keep doing what this thread should do.
	            try {
	            	if (currentLaunch == null || currentLaunch.isTerminated()) {
						notifyListeners(BackendState.STOPPED);
						doStop();
	            	} else {
						notifyListeners(BackendState.STARTING);

		            	HttpRequest request = HttpRequest.newBuilder()
								  .uri(new URI("http://localhost:8181/system/health?tags=" + projectName))
								  .timeout(Duration.of(1, ChronoUnit.SECONDS))
								  .GET()
								  .build();
						HttpResponse<String> response = client.send(request, BodyHandlers.ofString());

						if (firstHttpResponseTime == -1) {
							firstHttpResponseTime = System.currentTimeMillis();
						}
						if (response.statusCode() == 200 && firstHealthOkTime == -1) {
							if (System.currentTimeMillis() > firstHttpResponseTime + 15 * 1000L) {
								firstHealthOkTime = System.currentTimeMillis();		
								notifyListeners(BackendState.RUNNING);
							}
						}	
	            	}
	            } catch (URISyntaxException | IOException | InterruptedException e) {
	            }
            	try {
					Thread.sleep(3L * 1000L);
				} catch (InterruptedException e) {
				}
	        }
	    }
	}
	
	public String getProjectName() {
		return projectName;
	}
	
	private void notifyListeners(BackendState backendState) {
		for (IBackendStateChangeListener listener : stateChangeListeners) {
			try {
				listener.status(backendState);
			} catch (Exception e) {
			}
		}
	}

}
