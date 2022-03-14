package hu.blackbelt.judo.meta.esm.designer.wizard;

import static org.eclipse.jface.dialogs.IMessageProvider.ERROR;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.JudoModelingProjectWorkspaceProcessor;
import hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.ProjectCreationData;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public class EsmModelWizard extends Wizard implements INewWizard {
	protected EsmModelWizardPageOne pageOne;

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
								.build();
						JudoModelingProjectWorkspaceProcessor.run(null, monitor, data);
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

}
