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
import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLauncher.getApplicationBackendDirectory;
import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLauncher.startApplicationBackendServer;

import org.eclipse.jface.action.IAction;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.ActionDelegate;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EclipseRuntimePlugin;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLauncher;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.buildapplication.JudoBuildApplicationLaunchStateTracker.IBuildApplicationStateChangeListener;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener;

public class StartStopApplicatoionBackendActionDelegate extends ActionDelegate
    implements IWorkbenchWindowActionDelegate, IBackendStateChangeListener, IBuildApplicationStateChangeListener {

    BackendState backendState = BackendState.STOPPED;
    BuildApplicationState buildApplicationState = BuildApplicationState.STOPPED;

    boolean enabledInEclipse = false;
    IAction action;
    EsmModelResolver modelResolver = null;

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
    public void init(final IAction action) {
        this.action = action;
        if (this.action != null) {
            this.action.addPropertyChangeListener(new IPropertyChangeListener() {

                @Override
                public void propertyChange(PropertyChangeEvent event) {
                    if (event.getProperty().equals("enabled")) {
                        enabledInEclipse = (boolean) event.getNewValue();
                    }
                }
            });
        }
    }

    @Override
    public void selectionChanged(IAction action, ISelection selection) {
        try {
            EsmModelResolver modelResolver = null;
            if (selection != null && selection instanceof IStructuredSelection) {
                Object element = ((IStructuredSelection) selection).getFirstElement();
                modelResolver = new EsmModelResolver(element);
            }
            this.modelResolver = modelResolver;
        } catch (Exception ex) {
        }
        updateActionState();
    }

    public void run(IAction action) {
        try {

            if (backendState == BackendState.STARTING || backendState == BackendState.RUNNING || backendState == BackendState.ERROR) {
                JudoApplicationBackendLauncher.stopApplicationBackendServer();
            } else {
                if (modelResolver != null && modelResolver.isResolved()) {
                    if (backendState == BackendState.STOPPED) {
                        if (modelResolver.isResolved()) {
                            startApplicationBackendServer(modelResolver.getProject(), modelResolver.getEsmModelName());
                        }
                    }
                } else {
                    PlatformUI.getWorkbench().getDisplay().asyncExec(new Runnable() {
                        public void run() {
                            Shell activeShell = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();

                            // create a dialog with ok and cancel buttons and a question icon
                            MessageBox dialog =
                                new MessageBox(activeShell, SWT.OK | SWT.ICON_ERROR);

                            dialog.setText("Error");
                            dialog.setMessage("No active model selected");

                            // open dialog and await user selection
                            dialog.open();
                        }
                    });
                    return;
                }
            }
            updateActionState();

        } catch (Exception ex) {
            ex.printStackTrace();

            PlatformUI.getWorkbench().getDisplay().asyncExec(new Runnable() {
                public void run() {
                    Shell activeShell = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();

                    // create a dialog with ok and cancel buttons and a question icon
                    MessageBox dialog =
                        new MessageBox(activeShell, SWT.OK | SWT.ICON_ERROR);

                    dialog.setText("Error");
                    dialog.setMessage("Could not execute: " + ex.getMessage());

                    // open dialog and await user selection
                    dialog.open();
                }
            });
            return;
        }
    }


    @Override
    public void status(BackendState state) {
        backendState = state;
        updateActionState();
    }

    @Override
    public void status(BuildApplicationState state) {
        this.buildApplicationState = state;
        updateActionState();
    }

    synchronized private void updateActionState() {
        if (backendState == BackendState.STOPPED) {
            if (modelResolver != null
                    && modelResolver.isResolved()
                    && getApplicationBackendDirectory(modelResolver.getProject()) != null) {
                action.setEnabled(true);
                action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_START_IMG));
                action.setText("Start " + modelResolver.getEsmModelName() + " Application");
                action.setToolTipText("Start " + modelResolver.getEsmModelName() + " Application");

            } else {
                action.setEnabled(false);
                action.setText("No model selected");
                action.setToolTipText("No model selected");
            }
        } else if (backendState == BackendState.RUNNING) {
            action.setEnabled(true);
            action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_STOP_IMG));
            action.setText("Starting " + getJudoApplicationBackendLaunchStateTracker().getProjectName() + " Application");
            action.setToolTipText("Starting " + getJudoApplicationBackendLaunchStateTracker().getProjectName() + " Application");

        } else if (backendState == BackendState.STARTING) {
            action.setEnabled(true);
            action.setImageDescriptor(EclipseRuntimePlugin.getDefault().getImageRegistry().getDescriptor(EclipseRuntimePlugin.JUDO_PLATFOM_STARTING_IMG));
            action.setText("Stop " + getJudoApplicationBackendLaunchStateTracker().getProjectName() + " Application");
            action.setToolTipText("Stop " + getJudoApplicationBackendLaunchStateTracker().getProjectName() + " Application");
        }
        if (buildApplicationState == BuildApplicationState.RUNNING) {
            action.setEnabled(false);
        }
    }
}

