package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime;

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

import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IResourceChangeEvent;
import org.eclipse.core.resources.IResourceChangeListener;
import org.eclipse.core.resources.IResourceDelta;
import org.eclipse.core.resources.IResourceDeltaVisitor;
import org.eclipse.core.resources.WorkspaceJob;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.PlatformUI;

public class JudoProjectCheckListener implements IResourceChangeListener {

    @Override
    public void resourceChanged(IResourceChangeEvent event) {
        if (event == null || event.getDelta() == null) {
            return;
        }

        try {
            event.getDelta().accept(new IResourceDeltaVisitor() {
                public boolean visit(final IResourceDelta delta) throws CoreException {
                    IResource resource = delta.getResource();
                    if (((resource.getType() & IResource.PROJECT) != 0)
                            && resource.getProject().isOpen()
                            && delta.getKind() == IResourceDelta.CHANGED
                            && ((delta.getFlags() & IResourceDelta.OPEN) != 0)) {

                        IProject project = (IProject) resource;
                        processProject(project);
                    }
                    return true;
                }
            });
        } catch (CoreException e) {
            e.printStackTrace();
        }
    }


    public void processProject(IProject project) {
        final WorkspaceJob job = new WorkspaceJob ( String.format ( "Checking and updating JUDO project") ) {

            @Override
            public IStatus runInWorkspace(final IProgressMonitor monitor) throws CoreException {
                try {
                    if (!project.getName().contains("templatemodel")) {
                        JudoModelingProjectWorkspaceConfigurator.run(project, monitor, null);
                    }
                }
                catch (final Exception e) {
                    PlatformUI.getWorkbench().getDisplay().asyncExec(new Runnable() {
                        public void run() {
                            Shell activeShell = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();

                            // create a dialog with ok and cancel buttons and a question icon
                            MessageBox dialog =
                                new MessageBox(activeShell, SWT.OK | SWT.ICON_ERROR);

                            dialog.setText("Error");
                            dialog.setMessage(e.getMessage());

                            // open dialog and await user selection
                            dialog.open();
                        }
                    });

                }
                return Status.OK_STATUS;
            }
        };
        job.setUser ( true );
        job.setSystem ( false );
        job.schedule ();
    }
    }

