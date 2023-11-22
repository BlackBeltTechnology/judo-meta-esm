package hu.blackbelt.judo.meta.esm.designer.wizard;

/*-
 * #%L
 * Judo :: ESM :: Model :: Designer :: Wizard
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

import static org.eclipse.jface.dialogs.IMessageProvider.ERROR;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.IJobFunction;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.emf.validation.internal.util.Log;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.JudoModelingProjectWorkspaceConfigurator;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.launcher.versionupdater.JudoProjectGeneratorLauncher;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.ProjectCreationData;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public class EsmModelWizard extends Wizard implements INewWizard {
    protected EsmModelWizardPageOne pageOne;
    JudoModelingProjectWorkspaceConfigurator configurator;

    public EsmModelWizard() {
        super();
        setNeedsProgressMonitor(true);
    }

    @Override
    public void init(IWorkbench workbench, IStructuredSelection selection) {
    }

    @Override
    public String getWindowTitle() {
        return "Creating new Judo project";
    }

    @Override
    public void addPages() {
        pageOne = new EsmModelWizardPageOne();
        addPage(pageOne);
    }

    @SuppressWarnings("restriction")
    @Override
    public boolean performFinish() {
        String projectName = pageOne.getProjectName();
        Model selectedModel = pageOne.getSelectedModel();
        String groupId = pageOne.getGroupdID();
        configurator = null;

        try {
            getContainer().run(true, true, new IRunnableWithProgress() {
                @Override
                public void run(IProgressMonitor monitor) {
                    try {
                        ProjectCreationData data = new ProjectCreationData.Builder()
                                .withProjectName(projectName)
                                .withTemplateModel(selectedModel)
                                .withGroupId(groupId)
                                .withArtifactId(projectName)
                                .withVersion("1.0.0-SNAPSHOT")
                                .build();
                        configurator = JudoModelingProjectWorkspaceConfigurator.run(null, monitor, data);
                        //JudoProjectGeneratorLauncher.createNewProject(configurator.getProject(), data, monitor);

                    } catch (Exception e) {
                        Activator.log.error(e, "Error on project create (creator): ");
                        MessageBox msg = new MessageBox(getShell(), ERROR);

                        if (e instanceof CoreException) {
                            msg.setMessage("An error occured while creating new judo project: " + e.getMessage());
                        } else if (e instanceof FileNotFoundException) {
                            msg.setMessage("Unable to find selected model");
                        } else if (e instanceof IOException) {
                            msg.setMessage("Unable to create file to save model: " + e.getMessage());
                        } else if (e instanceof EsmValidationException) {
                            msg.setMessage("Unable to validate model: " + e.getMessage());
                        } else {
                            msg.setMessage("Unknown exception: " + e.getMessage());
                        }

                        msg.open();
                    }
                }
            });
        } catch (InvocationTargetException | InterruptedException e) {
            Activator.log.error(e, "Error on project create: ");
            MessageBox msg = new MessageBox(getShell(), ERROR);
            msg.setMessage("Got exception: " + e.getMessage());
            msg.open();
        }

        return true;
    }

    /*
    @Override
    public void dispose() {
        super.dispose();

        if (configurator != null) {
            Job.create("Update Versions", new IJobFunction() {
                @Override
                public IStatus run(IProgressMonitor monitor) {
                    try {
                        JudoVersionUpdateLauncher.updateVersions(configurator.getProject());
                        return Status.OK_STATUS;
                    } catch (Exception e) {
                        return new Status(IStatus.ERROR, Activator.PLUGIN_ID, e.getMessage(), e);
                    }
                }
            }).schedule(1000L);;
        }
    } */

}
