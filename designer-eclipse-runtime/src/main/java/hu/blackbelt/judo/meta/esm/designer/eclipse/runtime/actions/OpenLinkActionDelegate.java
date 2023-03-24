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

import static hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EclipseRuntimePlugin.getJudoApplicationBackendLaunchStateTracker;

import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.jface.action.IAction;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.IWorkbenchWindowActionDelegate;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.ActionDelegate;
import org.eclipse.ui.browser.IWebBrowser;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.backend.JudoApplicationBackendLaunchStateTracker.IBackendStateChangeListener.BackendState;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EclipseRuntimePlugin;

public class OpenLinkActionDelegate extends ActionDelegate implements IBackendStateChangeListener, IWorkbenchWindowActionDelegate {

    BackendState backendState = BackendState.STOPPED;
    boolean enabledInEclipse = false;
    IAction action;

    public void dispose() {
        getJudoApplicationBackendLaunchStateTracker().removeBackendStateChangeListener(this);
        super.dispose();
    }

    public void init(IWorkbenchWindow window) {
        getJudoApplicationBackendLaunchStateTracker().addBackendStateChangeListener(this);
    }

    @Override
    public void init(final IAction action) {
        super.init(action);
        this.action = action;
        updateState();
    }

    @Override
    public void status(BackendState state) {
        this.backendState = state;
        updateState();
    }

    @Override
    public void selectionChanged(IAction action, ISelection selection) {
        super.selectionChanged(action, selection);
        this.action = action;
        updateState();
    }

    @Override
    public void run(IAction action) {
        IWebBrowser browser;
        try {
            browser = PlatformUI.getWorkbench().getBrowserSupport().getExternalBrowser();
            browser.openURL(new URL("http://localhost:8181/apps/"));
        } catch (PartInitException | MalformedURLException e) {
            EclipseRuntimePlugin.log("Models url cannot be open");
            EclipseRuntimePlugin.log(e);
        }
    }

    private void updateState() {
        action.setEnabled(backendState == BackendState.RUNNING);
    }
}
