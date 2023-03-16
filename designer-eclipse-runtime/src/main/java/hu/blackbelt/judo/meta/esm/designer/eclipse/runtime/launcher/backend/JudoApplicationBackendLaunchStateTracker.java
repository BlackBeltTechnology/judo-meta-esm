package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend;

/*-
 * #%L
 * Judo :: Esm :: Model :: Designer eclipse runtime plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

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

import org.eclipse.debug.core.DebugException;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchListener;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.LaunchUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener.BackendState;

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
        if (!JudoApplicationBackendLauncher.isBackendLaunch(launch)) {
            return;
        }
        stopHealthCheck();
        notifyListeners(BackendState.STOPPED);
    }

    @Override
    public void launchAdded(ILaunch launch) {
        if (!JudoApplicationBackendLauncher.isBackendLaunch(launch)) {
            return;
        }
        currentLaunch = launch;
        projectName = launch.getAttribute(LaunchUtil.JUDO_PLATFORM_PROJECT);
        notifyListeners(BackendState.STARTING);
    }

    @Override
    public void launchChanged(ILaunch launch) {
        if (!JudoApplicationBackendLauncher.isBackendLaunch(launch)) {
            return;
        }
        currentLaunch = launch;
        projectName = launch.getAttribute(LaunchUtil.JUDO_PLATFORM_PROJECT);
        stopHealthCheck();
        startHealthCheck();
    }

    public boolean isRunning() {
        return currentLaunch != null && !currentLaunch.isTerminated();
    }

    private void startHealthCheck() {
        checkHealth = new CheckHealth(projectName);
        checkHealthThread = new Thread(checkHealth);
        checkHealthThread.setName("JUDO Application Backend HealthCheck - " + this.getProjectName());
        checkHealthThread.start();
    }

    private void stopHealthCheck() {
        if (checkHealth != null && checkHealthThread.isAlive()) {
            checkHealth.doStop();
        }
    }

    public class CheckHealth implements Runnable {

        private boolean doStop = false;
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
                notifyListeners(BackendState.STARTING);
                BackendState lastState = BackendState.STARTING;
                // keep doing what this thread should do.
                try {
                    if (currentLaunch == null || currentLaunch.isTerminated()) {
                        notifyListeners(BackendState.STOPPED);
                        doStop();
                    } else {
                        HttpRequest request = HttpRequest.newBuilder()
                                  .uri(new URI("http://localhost:8181/system/health?tags=" + projectName))
                                  .timeout(Duration.of(1, ChronoUnit.SECONDS))
                                  .GET()
                                  .build();
                        HttpResponse<String> response = client.send(request, BodyHandlers.ofString());

                        if (response.statusCode() == 200) {
                            if (lastState != BackendState.RUNNING) {
                                notifyListeners(BackendState.RUNNING);
                                lastState = BackendState.RUNNING;
                            }
                        } else {
                            if (lastState != BackendState.STARTING) {
                                notifyListeners(BackendState.STARTING);
                                lastState = BackendState.STARTING;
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
