package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;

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


import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EclipseRuntimePlugin.getBuildApplicationLaunchStateTracker;
import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker;
import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLauncher.buildApplication;
import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLauncher.getApplicationDirectory;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jface.action.IAction;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLaunchStateTracker;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLaunchStateTracker.IBuildApplicationStateChangeListener;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.modelcompiler.JudoModelCompilerLauncher;

public class BuildApplicationActionDelegate extends AbstractModelActionDelegate
    implements IBuildApplicationStateChangeListener, IBackendStateChangeListener, IWorkbenchWindowActionDelegate  {

    EsmModelResolver esmModelResolver = null;
    BackendState backendState = BackendState.STOPPED;
    BuildApplicationState buildApplicationState = BuildApplicationState.STOPPED;
    IAction action;

    @Override
    public void dispose() {
        getJudoApplicationBackendLaunchStateTracker().removeBackendStateChangeListener(this);
        getBuildApplicationLaunchStateTracker().removeBuildApplicationStateChangeListener(this);

        super.dispose();
    }

    public void init(IWorkbenchWindow window) {
        getJudoApplicationBackendLaunchStateTracker().addBackendStateChangeListener(this);
        getBuildApplicationLaunchStateTracker().addBuildApplicationStateChangeListener(this);
    }

    @Override
    public void init(IAction action) {
        super.init(action);
        this.action = action;
    }

    @Override
    void process(IAction action, EsmModelResolver modelResolver) {
        if (backendState == BackendState.STOPPED
                && buildApplicationState == BuildApplicationState.STOPPED
                && modelResolver != null
                && modelResolver.isResolved()) {
            try {
                buildApplication(modelResolver.getProject(), new NullProgressMonitor());
            } catch (CoreException e) {
            }
        }
    }

    @Override
    void updateActionState(IAction action, EsmModelResolver modelResolver) {
        esmModelResolver = modelResolver;
        updateState();
    }

    @Override
    public void status(BackendState state) {
        this.backendState = state;
        updateState();
    }

    @Override
    public void status(BuildApplicationState state) {
        this.buildApplicationState = state;
        updateState();
    }

    private void updateState() {
        if (modelResolver != null && modelResolver.isResolved()) {
            action.setText("Build " + modelResolver.getEsmModelName() + " Application");
            action.setToolTipText("Build " + modelResolver.getEsmModelName() + " Application");
        }

        if (backendState == BackendState.STOPPED
                && buildApplicationState == BuildApplicationState.STOPPED
                && modelResolver != null
                && modelResolver.isResolved()
                && getApplicationDirectory(esmModelResolver.getProject()) != null) {
            action.setEnabled(true);
        } else {
            action.setEnabled(false);
        }
    }
}
