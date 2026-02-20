package hu.blackbelt.judo.meta.esm.designer;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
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

import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.viewers.DoubleClickEvent;
import org.eclipse.jface.viewers.IDoubleClickListener;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredViewer;
import org.eclipse.ui.IActionBars;
import org.eclipse.ui.navigator.CommonActionProvider;
import org.eclipse.ui.navigator.ICommonActionExtensionSite;
import org.eclipse.ui.navigator.ICommonViewerSite;
import org.eclipse.ui.navigator.ICommonViewerWorkbenchSite;

/**
 * Action provider that handles double-click on closed projects to open them.
 * This allows users to quickly open a closed project by double-clicking on it
 * in the Model Explorer.
 */
public class OpenClosedProjectActionProvider extends CommonActionProvider {

    private static final boolean DEBUG = false;

    private static void debug(String message) {
        if (DEBUG) {
            System.out.println("[OPEN-PROJECT] " + message);
        }
    }

    private IDoubleClickListener doubleClickListener;
    private StructuredViewer viewer;

    @Override
    public void init(ICommonActionExtensionSite site) {
        super.init(site);
        debug("init() called, site=" + site);

        ICommonViewerSite viewerSite = site.getViewSite();
        debug(
            "viewerSite=" +
                viewerSite +
                ", type=" +
                (viewerSite != null ? viewerSite.getClass().getName() : "null")
        );

        if (viewerSite instanceof ICommonViewerWorkbenchSite) {
            viewer = site.getStructuredViewer();
            debug("viewer=" + viewer);

            doubleClickListener = new IDoubleClickListener() {
                @Override
                public void doubleClick(DoubleClickEvent event) {
                    debug("doubleClick event received!");
                    handleDoubleClick(event);
                }
            };

            viewer.addDoubleClickListener(doubleClickListener);
            debug("Double-click listener added to viewer");
        } else {
            debug(
                "viewerSite is NOT ICommonViewerWorkbenchSite, skipping listener registration"
            );
        }
    }

    @Override
    public void dispose() {
        if (viewer != null && doubleClickListener != null) {
            viewer.removeDoubleClickListener(doubleClickListener);
        }
        super.dispose();
    }

    private void handleDoubleClick(DoubleClickEvent event) {
        ISelection selection = event.getSelection();
        debug("handleDoubleClick: selection=" + selection);

        if (selection instanceof IStructuredSelection) {
            IStructuredSelection structuredSelection =
                (IStructuredSelection) selection;
            Object element = structuredSelection.getFirstElement();
            debug(
                "handleDoubleClick: element=" +
                    element +
                    ", type=" +
                    (element != null ? element.getClass().getName() : "null")
            );

            if (element instanceof IProject) {
                IProject project = (IProject) element;
                debug(
                    "handleDoubleClick: IProject found, isOpen=" +
                        project.isOpen()
                );
                if (!project.isOpen()) {
                    debug(
                        "handleDoubleClick: Opening closed project: " +
                            project.getName()
                    );
                    openProject(project);
                }
            }
        }
    }

    private void openProject(final IProject project) {
        Job openJob = new Job("Opening project: " + project.getName()) {
            @Override
            protected IStatus run(IProgressMonitor monitor) {
                try {
                    project.open(monitor);
                    debug("Project opened successfully: " + project.getName());
                    return Status.OK_STATUS;
                } catch (CoreException e) {
                    debug("Failed to open project: " + e.getMessage());
                    return new Status(
                        IStatus.ERROR,
                        Activator.PLUGIN_ID,
                        "Failed to open project: " + project.getName(),
                        e
                    );
                }
            }
        };
        openJob.setUser(true);
        openJob.schedule();
    }

    @Override
    public void fillContextMenu(IMenuManager menu) {
        // No context menu contributions needed
    }

    @Override
    public void fillActionBars(IActionBars actionBars) {
        // No action bar contributions needed
    }
}
