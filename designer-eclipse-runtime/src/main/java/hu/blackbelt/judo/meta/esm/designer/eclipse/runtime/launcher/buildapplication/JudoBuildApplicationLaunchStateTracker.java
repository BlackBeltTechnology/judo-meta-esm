package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication;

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

import java.util.HashSet;
import java.util.Set;

import org.eclipse.debug.core.DebugException;
import org.eclipse.debug.core.ILaunch;
import org.eclipse.debug.core.ILaunchListener;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.LaunchUtil;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLaunchStateTracker.IBuildApplicationStateChangeListener.BuildApplicationState;

public class JudoBuildApplicationLaunchStateTracker implements ILaunchListener {

    public interface IBuildApplicationStateChangeListener {
        enum BuildApplicationState {
            STOPPED,
            RUNNING,
            ERROR
        }

        void status(BuildApplicationState state);
    }

    ILaunch currentLaunch = null;
    Set<IBuildApplicationStateChangeListener> stateChangeListeners = new HashSet<>();
    String projectName;
    CheckHealth checkHealth;
    Thread checkHealthThread;

    public void addBuildApplicationStateChangeListener(IBuildApplicationStateChangeListener listener) {
        stateChangeListeners.add(listener);
    }

    public void removeBuildApplicationStateChangeListener(IBuildApplicationStateChangeListener listener) {
        stateChangeListeners.remove(listener);
    }

    @Override
    public void launchRemoved(ILaunch launch) {
        if (!JudoBuildApplicationLauncher.isBuildApplicationLaunch(launch)) {
            return;
        }
        notifyListeners(BuildApplicationState.STOPPED);
        stopHealthCheck();
    }

    @Override
    public void launchAdded(ILaunch launch) {
        if (!JudoBuildApplicationLauncher.isBuildApplicationLaunch(launch)) {
            return;
        }
        currentLaunch = launch;
        projectName = launch.getAttribute(LaunchUtil.JUDO_PLATFORM_PROJECT);
        notifyListeners(BuildApplicationState.RUNNING);
    }

    @Override
    public void launchChanged(ILaunch launch) {
        if (!JudoBuildApplicationLauncher.isBuildApplicationLaunch(launch)) {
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
        checkHealthThread.setName("JUDO Application Build HealthCheck - " + this.getProjectName());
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
            notifyListeners(BuildApplicationState.RUNNING);
            while (keepRunning()) {
                // keep doing what this thread should do.
                if (currentLaunch == null || currentLaunch.isTerminated()) {
                    notifyListeners(BuildApplicationState.STOPPED);
                    doStop();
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

    private void notifyListeners(BuildApplicationState backendState) {
        for (IBuildApplicationStateChangeListener listener : stateChangeListeners) {
            try {
                listener.status(backendState);
            } catch (Exception e) {
            }
        }
    }
}
