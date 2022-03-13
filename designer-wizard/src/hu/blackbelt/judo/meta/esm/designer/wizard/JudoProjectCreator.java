package hu.blackbelt.judo.meta.esm.designer.wizard;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.core.resources.FileInfoMatcherDescription;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IResourceFilterDescription;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.wizard.IWizardContainer;
import org.eclipse.sirius.business.api.dialect.DialectManager;
import org.eclipse.sirius.business.api.dialect.command.CreateRepresentationCommand;
import org.eclipse.sirius.business.api.helper.SiriusResourceHelper;
import org.eclipse.sirius.business.api.modelingproject.ModelingProject;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.tools.api.command.semantic.AddSemanticResourceCommand;
import org.eclipse.sirius.ui.business.api.dialect.DialectUIManager;
import org.eclipse.sirius.ui.business.api.viewpoint.ViewpointSelection;
import org.eclipse.sirius.ui.business.api.viewpoint.ViewpointSelectionCallbackWithConfimation;
import org.eclipse.sirius.ui.business.internal.commands.ChangeViewpointSelectionCommand;
import org.eclipse.sirius.ui.tools.api.project.ModelingProjectManager;
import org.eclipse.sirius.viewpoint.DRepresentation;
import org.eclipse.sirius.viewpoint.description.RepresentationDescription;
import org.eclipse.sirius.viewpoint.description.Viewpoint;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.EsmValidationException;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.SaveArguments.SaveArgumentsBuilder;

@SuppressWarnings("restriction")
public class JudoProjectCreator {

	private IProject project;
	private IProgressMonitor progressMonitor;
	private ProjectCreationData data;

	public JudoProjectCreator(IWizardContainer container, IProgressMonitor progressMonitor, ProjectCreationData data) {
		this.progressMonitor = progressMonitor;
		this.data = data;
	}

	public void createProject() throws Exception {
		try {
			Session session = createModelingProject();
			IFolder folder = createFolder();
			createFiles();
			URI modelUri = createEsmModelFile(folder);
			addResourceToRepresentation(modelUri, session);
			findAndAddViewpoint(session);
			RepresentationDescription description = createRepresentation(session);
			openEditor(session, description);
			saveSessionAndRefresh(session);
		} catch (Exception e) {
			project.delete(true, null);
			project = null;
			throw e;
		}
	}

	private void saveSessionAndRefresh(Session session) throws CoreException {
		session.save(progressMonitor);
		project.refreshLocal(IResource.DEPTH_INFINITE, progressMonitor);
	}

	private void openEditor(Session session, RepresentationDescription description) {
		DialectManager viewpointDialectManager = DialectManager.INSTANCE;
		DRepresentation myDiagramRepresentation = viewpointDialectManager.getRepresentations(description, session)
				.iterator().next();
		DialectUIManager dialectUIManager = DialectUIManager.INSTANCE;
		dialectUIManager.openEditor(session, myDiagramRepresentation, progressMonitor);
	}

	private RepresentationDescription createRepresentation(Session session) throws Exception {
		EObject rootObject = session.getSemanticResources().iterator().next().getContents().get(0);
		Collection<RepresentationDescription> descriptions = DialectManager.INSTANCE
				.getAvailableRepresentationDescriptions(session.getSelectedViewpoints(false), rootObject);
		if (descriptions.isEmpty()) {
			throw new Exception("Could not found representation description for object: " + rootObject);
		}

		// TODO: Select by name
		RepresentationDescription description = descriptions.iterator().next();

		Command createViewCommand = new CreateRepresentationCommand(session, description, rootObject,
				data.getProjectName(), progressMonitor);

		session.getTransactionalEditingDomain().getCommandStack().execute(createViewCommand);

		SessionManager.INSTANCE.notifyRepresentationCreated(session);
		return description;
	}

	private void findAndAddViewpoint(Session session) throws Exception {
		Set<Viewpoint> availableViewpoints = ViewpointSelection.getViewpoints("model");
		if (availableViewpoints.isEmpty()) {
			throw new Exception("Could not found viewport for model file extension ");
		}
		Set<Viewpoint> viewpoints = new HashSet<Viewpoint>();
		for (Viewpoint p : availableViewpoints) {
			viewpoints.add(SiriusResourceHelper.getCorrespondingViewpoint(session, p));
		}

		ViewpointSelection.Callback callback = new ViewpointSelectionCallbackWithConfimation();
		RecordingCommand command = new ChangeViewpointSelectionCommand(session, callback, viewpoints,
				new HashSet<Viewpoint>(), true, progressMonitor);
		TransactionalEditingDomain domain = session.getTransactionalEditingDomain();
		domain.getCommandStack().execute(command);
	}

	private void addResourceToRepresentation(URI modelUri, Session session) {
		AddSemanticResourceCommand addCommandToSession = new AddSemanticResourceCommand(session, modelUri,
				progressMonitor);
		session.getTransactionalEditingDomain().getCommandStack().execute(addCommandToSession);
		session.save(progressMonitor);
	}

	private IFolder createFolder() throws CoreException {
		IFolder folder = project.getFolder("model");
		folder.create(true, true, progressMonitor);
		return folder;
	}

	private Session createModelingProject() throws CoreException {
		project = ModelingProjectManager.INSTANCE.createNewModelingProject(data.getProjectName(), null, true,
				progressMonitor);
		addExcludeFolderFilter(project, "target", false, false);
		addExcludeFolderFilter(project, "flutter-client", false, false);
		ModelingProject nature = (ModelingProject) project.getNature(ModelingProject.NATURE_ID);
		project.open(progressMonitor);
		return nature.getSession();
	}

	private void addExcludeFolderFilter(IProject project, String directory, boolean caseSensitive, boolean regexp) throws CoreException {

		FileInfoMatcherDescription fileInfoMatcherDescription = 
				new FileInfoMatcherDescription("org.eclipse.ui.ide.multiFilter", "1.0-name-matches-" 
						+ String.valueOf(caseSensitive) + "-" + String.valueOf(regexp) + "-" + directory);
		project.createFilter(
				IResourceFilterDescription.EXCLUDE_ALL +
				IResourceFilterDescription.FOLDERS +
				IResourceFilterDescription.INHERITABLE,
				fileInfoMatcherDescription, IResource.BACKGROUND_REFRESH, null);
		
	}
	
	private URI createEsmModelFile(IFolder modelFolder) throws IOException, EsmValidationException {
		URI modelUri = URI.createPlatformResourceURI(
				modelFolder.getFullPath().append(modelFileName()).toString(), true);

		EsmModelResourceSupport esmModel = EsmModelResourceSupport.esmModelResourceSupportBuilder().uri(modelUri)
				.build();

		Model newModel = EcoreUtil.copy(data.getTemplateModel());
		newModel.setName(data.getProjectName());

		esmModel.addContent(newModel);

		esmModel.saveEsm(SaveArguments.esmSaveArgumentsBuilder().validateModel(false).toEsmModelResourceSupportSaveArgumentsBuilder());
		return modelUri;
	}

	private String modelFileName() {
		return data.getProjectName() + ".model";
	}

	private void createFiles()
			throws IOException, CoreException, FileNotFoundException {
		if (data.getGroupId() != null && data.getArtifactId() != null) {
			templateFile("pom.xml", "pom.xml", null);
		}
		
		IFolder launcherFolder = project.getFolder("launcher");
		if (!launcherFolder.exists()) {
			launcherFolder.create(false, false, progressMonitor);
		}

		templateFile("Compile Model.launch", "Compile " + data.getProjectName() + " Model.launch", launcherFolder);
		templateFile("Generate Project.launch", "Generate " + data.getProjectName() + ".launch", launcherFolder);
		templateFile("Update JUDO Versions.launch", "Update " + data.getProjectName() + " JUDO Versions.launch", launcherFolder);
	}
	
	private void templateFile(String template, String targetFile, IFolder target) throws CoreException, UnsupportedEncodingException {

		InputStream templateStream = getClass().getResourceAsStream("/pom-template/" + template);
		String templateString = new BufferedReader(new InputStreamReader(templateStream, "UTF-8")).lines().collect(Collectors.joining(System.lineSeparator()));
		templateString = templateString.replaceAll("__groupId__", data.getGroupId());
		templateString = templateString.replaceAll("__artifactId__", data.getArtifactId());
		templateString = templateString.replaceAll("__version__", "1.0.0-SNAPSHOT");
		templateString = templateString.replaceAll("__modelFile__", "model/" + modelFileName());
		templateString = templateString.replaceAll("__modelName__", data.getProjectName());

		IFile generatedFile;
		if (target == null) {
			generatedFile = project.getFile(targetFile);			
		} else {
			generatedFile = target.getFile(targetFile);
		}
		generatedFile.create(new ByteArrayInputStream(templateString.getBytes("UTF-8")), true, progressMonitor); 			

	}
	
}
