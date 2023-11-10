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

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.core.resources.FileInfoMatcherDescription;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IResourceFilterDescription;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.SubMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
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
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.LoadArguments;


/**
 * This helper class used to create JUDO modeling project or update project to JUDO project.
 */
@SuppressWarnings("restriction")
public class JudoModelingProjectWorkspaceConfigurator {

    private IProject project;
    private IProgressMonitor parentProgressMonitor;
    private ProjectCreationData projectCreationData;
    boolean deleteOnError = false;

    /**
     * Create or update project.
     *
     * @param project When it's not defined new project is created by the name of {@link ProjectCreationData}'s.
     * @param progressMonitor When it's not defined {@link NullProgressMonitor}
     * @param data
     * @param delete project on error
     * @throws Exception
     */
    private JudoModelingProjectWorkspaceConfigurator(IProject project, IProgressMonitor progressMonitor, ProjectCreationData data) throws Exception {
        if (project == null && data == null) {
            throw new Exception("Project or project creation data have to be set");
        }

        if (progressMonitor == null) {
            this.parentProgressMonitor = new NullProgressMonitor();
        } else {
            this.parentProgressMonitor = progressMonitor;
        }

        this.projectCreationData = data;
        this.project = project;
        this.deleteOnError = project == null;
        configureProject();
    }

    public static JudoModelingProjectWorkspaceConfigurator run(IProject project, IProgressMonitor progressMonitor, ProjectCreationData data) throws Exception {
        return new JudoModelingProjectWorkspaceConfigurator(project, progressMonitor, data);
    }

    private void configureProject() throws Exception {
        try {
            SubMonitor progressMonitor = SubMonitor.convert(parentProgressMonitor, 100);
        	boolean newProject = false;
            if (project == null) {
            	newProject = true;
                project = ModelingProjectManager.INSTANCE.createNewModelingProject(projectCreationData.getProjectName(), null, true,
                		progressMonitor.split(10));
            }
            URI modelUri = loadOrCreateEsmModelFile(progressMonitor.split(10));
            if (modelUri != null) {
                processProjectFiles(progressMonitor.split(10));
                fixProjectName(progressMonitor.split(10));

                processExcludeFilter(project, "target", false, false, true, false, true, true, progressMonitor.split(1));
                processExcludeFilter(project, "build", false, false, true, false, true, true, progressMonitor.split(1));
                processExcludeFilter(project, "HornetqJournalStore", false, false, true, false, true, true, progressMonitor.split(1));
                processExcludeFilter(project, "hsqldb", false, false, true, false, true, true, progressMonitor.split(1));
                processExcludeFilter(project, "ObjectStore", false, false, true, false, true, true, progressMonitor.split(1));
                processExcludeFilter(project, ".nodejs", false, false, true, false, true, true, progressMonitor.split(1));
                processExcludeFilter(project, "node_modules", false, false, true, false, true, true, progressMonitor.split(1));

                processExcludeFilter(project, "*-esm.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-ui.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-keycloak.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-asm.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-psm.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-expression.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-measure.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-script.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-rdbms_*.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-psm2asm.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-psm2measure.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-asm2keycloak.model", false, false, true, true, false, true, progressMonitor.split(1));
                processExcludeFilter(project, "*-asm2rdbms_*.model", false, false, true, true, false, true, progressMonitor.split(1));

                ModelingProject nature = (ModelingProject) project.getNature(ModelingProject.NATURE_ID);
                processProjectNatures(progressMonitor.split(10));
                if (newProject) {
                    project.open(progressMonitor.split(10));
                }

                if (project.isOpen()) {
	                Session session = nature.getSession();
	                if (session == null) {
	                	session = ModelingProjectManager.INSTANCE.createLocalRepresentationsFile(project, progressMonitor.split(10));
	                }
	                if (session != null) {
		                addResourceToRepresentation(modelUri, session, progressMonitor.split(10));
		                findAndAddViewpoint(session, progressMonitor.split(10));
		                DRepresentation representation = createRepresentation(session, progressMonitor.split(10));
		                DialectUIManager.INSTANCE.openEditor(session, representation, progressMonitor.split(10));
		
		                saveSessionAndRefresh(session, progressMonitor.split(10));	                	
	                }
	
                }
            }
            progressMonitor.setWorkRemaining(0);
        } catch (Exception e) {
            if (deleteOnError) {
                project.delete(true, null);
                project = null;
                throw e;
            }
        }       
    }

    private void fixProjectName(SubMonitor progressMonitor) throws CoreException {
        final IProjectDescription desc = project.getDescription();

//        if (!projectCreationData.getProjectName().equals(desc.getName())) {
//            desc.setName(projectCreationData.getProjectName());
//            desc.setLocationURI(desc.getLocationURI());
//            project.move(desc, true, progressMonitor);
//        }
        progressMonitor.setWorkRemaining(0);
    }

    private void saveSessionAndRefresh(Session session, IProgressMonitor progressMonitor) throws CoreException {
        session.save(progressMonitor);
        project.refreshLocal(IResource.DEPTH_INFINITE, progressMonitor);
    }

    private DRepresentation createRepresentation(Session session, IProgressMonitor progressMonitor) throws Exception {
        EObject rootObject = session.getSemanticResources().iterator().next().getContents().get(0);
        Collection<RepresentationDescription> descriptions = DialectManager.INSTANCE
                .getAvailableRepresentationDescriptions(session.getSelectedViewpoints(false), rootObject);
        if (descriptions.isEmpty()) {
            throw new Exception("Could not found representation description for object: " + rootObject);
        }

        RepresentationDescription description = null;
        for (RepresentationDescription desc : descriptions) {
            if (desc.getName().equals("diagramEntity")) {
                description = desc;
            }
        }

        if (description == null) {
            throw new Exception("Could not create respresentation, because diagram type not found");
        }

        Collection<DRepresentation> representations = DialectManager.INSTANCE.getRepresentations(description, session);

        if (representations == null || representations.size() == 0) {
            Command createViewCommand = new CreateRepresentationCommand(session, description, rootObject,
                    projectCreationData.getProjectName(), progressMonitor);

            session.getTransactionalEditingDomain().getCommandStack().execute(createViewCommand);
            SessionManager.INSTANCE.notifyRepresentationCreated(session);
        }

        DRepresentation representation = null;
        for (DRepresentation rep : DialectManager.INSTANCE.getRepresentations(description, session)) {
            if (rep.getName().equals(projectCreationData.getProjectName())) {
                representation = rep;
            }
        }
        return representation;
    }

    private void findAndAddViewpoint(Session session, IProgressMonitor progressMonitor) throws Exception {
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

    private void addResourceToRepresentation(URI modelUri, Session session, IProgressMonitor progressMonitor) {
    	
        AddSemanticResourceCommand addCommandToSession = new AddSemanticResourceCommand(session, modelUri,
                progressMonitor);
        session.getTransactionalEditingDomain().getCommandStack().execute(addCommandToSession);
        session.save(progressMonitor);
    }

    private IFolder createFolder(SubMonitor progressMonitor) throws CoreException {
        IFolder folder = project.getFolder("model");
        if (!folder.exists()) {
            folder.create(true, true, progressMonitor.split(1));
        }
        return folder;
    }


    private void processProjectNatures(SubMonitor progressMonitor) throws CoreException {

        IProjectDescription description = project.getDescription();

        String[] natures = description.getNatureIds();

        Set<String> currentNatures = new HashSet<String>();
        for (String nature : natures) {
            currentNatures.add(nature);
        }

        List<String> naturesToAdd = new ArrayList<String>();

        String[] naturesRequired = new String[] {
                //JudoProjectNature.NATURE_ID,
                "org.eclipse.m2e.core.maven2Nature",
                //"org.eclipse.jdt.core.javanature",
                "org.eclipse.sirius.nature.modelingproject"
        };

        for (String nature : naturesRequired) {
            if (!currentNatures.contains(nature)) {
                naturesToAdd.add(nature);
            }
        }

        String[] newNatureArray = new String[natures.length + naturesToAdd.size()];
        System.arraycopy(natures, 0, newNatureArray, 0, natures.length);

        for (int i = 0; i < naturesToAdd.size(); i++) {
            newNatureArray[newNatureArray.length-1-i] = naturesToAdd.get(naturesToAdd.size()-1-i);
        }

        // validate the natures
        IWorkspace workspace = ResourcesPlugin.getWorkspace();
        
        if (naturesToAdd.size() > 0) {
            IStatus status = workspace.validateNatureSet(newNatureArray);

            // only apply new nature, if the status is ok
            if (status.getCode() == IStatus.OK) {
                description.setNatureIds(newNatureArray);
                project.setDescription(description, progressMonitor);
            }        	
        }
        progressMonitor.setWorkRemaining(0);
    }

    private void processExcludeFilter(IProject project, String directory, boolean caseSensitive, boolean regexp,
            boolean excludeAll, boolean files, boolean folders, boolean inheritable, SubMonitor progressMonitor) throws CoreException {

        int flag = 0;

        if (excludeAll) {
            flag += IResourceFilterDescription.EXCLUDE_ALL;
        }
        if (folders) {
            flag += IResourceFilterDescription.FOLDERS;
        }
        if (files) {
            flag += IResourceFilterDescription.FILES;
        }
        if (inheritable) {
            flag += IResourceFilterDescription.INHERITABLE;
        }

        String[] requiredFilterDefinitions = new String[] {
                "1.0-name-matches-" + String.valueOf(caseSensitive) + "-" + String.valueOf(regexp) + "-" + directory
        };

        for (String filterExpression : requiredFilterDefinitions) {
            boolean found = false;
            for (IResourceFilterDescription filter : project.getFilters()) {
                if (filter.getFileInfoMatcherDescription().getId().equals("org.eclipse.ui.ide.multiFilter") &&
                        filter.getFileInfoMatcherDescription().getArguments().equals(filterExpression)
                        ) {
                    found = true;
                }
            }
            if (!found) {
                FileInfoMatcherDescription desc =
                        new FileInfoMatcherDescription("org.eclipse.ui.ide.multiFilter", filterExpression);
                project.createFilter(flag,
                        desc, IResource.BACKGROUND_REFRESH, progressMonitor);
            }
        }
        progressMonitor.setWorkRemaining(0);
    }


    private static boolean matchEsmModelName(String resourceName) {
        if (resourceName == null) {
            return false;
        }
        return resourceName.matches("[_a-zA-Z0-9]*\\.model");
    }

    private URI loadOrCreateEsmModelFile(SubMonitor progressMonitor) throws Exception {

        IFolder modelFolder = createFolder(progressMonitor);

        List<IFile> modelsFound = new ArrayList<>();

        // Scan for model files in model folder
        for (IResource resource : modelFolder.members(IResource.NONE)) {
            if (resource instanceof IFile && matchEsmModelName(resource.getName())) {
                modelsFound.add((IFile) resource);
            }
        }

        // Scan for model files in root folder
        for (IResource resource : project.members(IResource.NONE)) {
            if (resource instanceof IFile && matchEsmModelName(resource.getName())) {
                modelsFound.add((IFile) resource);
            }
        }

        if (modelsFound.size() > 1) {
            throw new Exception("Multiple model found on model directory. Only one .model file can be in project.");
        }

        if (modelsFound.size() == 0 && projectCreationData == null) {
        	return null;
        }

        IResource modelResource = null;
        if (modelsFound.size() == 1) {
            modelResource = modelsFound.get(0);
        }

        // Check pom.xml. If there is one, get groupId, artifactId and version


        EsmModelResourceSupport esmModelResource = null;
        if (modelResource != null) {
            URI modelUriLoaded = URI.createPlatformResourceURI(
                    modelResource.getFullPath().toString(), true);

            EsmModelResourceSupport esmModelResourceLoaded = EsmModelResourceSupport.loadEsm(LoadArguments.esmLoadArgumentsBuilder()
                    .validateModel(false)
                    .uri(modelUriLoaded).build());

            // Collecting data. Get model name.
            Model modelLoaded = esmModelResourceLoaded.getStreamOfEsmNamespaceModel().findFirst()
                    .orElseThrow(() -> new Exception("No Model Namespace entry found in model"));

            if (projectCreationData == null) {
                projectCreationData = ProjectCreationData.builder()
                        .withProjectName(modelLoaded.getName())
                        .withGroupId("com.example")
                        .withArtifactId(modelLoaded.getName())
                        .withVersion("1.0.0-SNAPSHOT")
                        .build();
            } else if (!modelLoaded.getName().equals(projectCreationData.getProjectName())) {
                projectCreationData = ProjectCreationData.builder()
                        .withProjectName(modelLoaded.getName())
                        .withGroupId(projectCreationData.getGroupId())
                        .withArtifactId(projectCreationData.getArtifactId())
                        .withVersion(projectCreationData.getVersion())
                        .build();
            }

            URI modelUri = URI.createPlatformResourceURI(
                    modelFolder.getFullPath().append(modelFileName(projectCreationData)).toString(), true);

            if (modelResource.getParent().equals(project)) {
                esmModelResource = EsmModelResourceSupport.esmModelResourceSupportBuilder().uri(modelUri)
                        .build();

                Model newModel = EcoreUtil.copy(modelLoaded);
                newModel.setName(projectCreationData.getProjectName());

                esmModelResource.addContent(newModel);

                esmModelResource.saveEsm(SaveArguments.esmSaveArgumentsBuilder()
                        .validateModel(false)
                        .toEsmModelResourceSupportSaveArgumentsBuilder());

                modelResource.delete(false, progressMonitor.split(10));
            }
            return modelUri;

        } else {
            URI modelUri = URI.createPlatformResourceURI(
                    modelFolder.getFullPath().append(modelFileName(projectCreationData)).toString(), true);
            esmModelResource = EsmModelResourceSupport.esmModelResourceSupportBuilder().uri(modelUri)
                    .build();

            Model newModel = EcoreUtil.copy(projectCreationData.getTemplateModel());
            newModel.setName(projectCreationData.getProjectName());

            esmModelResource.addContent(newModel);

            esmModelResource.saveEsm(SaveArguments.esmSaveArgumentsBuilder().validateModel(false).toEsmModelResourceSupportSaveArgumentsBuilder());
            return modelUri;
        }

    }

    private static String modelFileName(ProjectCreationData data) {
        return data.getProjectName() + ".model";
    }

    private void processProjectFiles(SubMonitor progressMonitor)
            throws IOException, CoreException, FileNotFoundException {

        if (projectCreationData.getGroupId() != null && projectCreationData.getArtifactId() != null) {
            templateFile("pom.xml", "pom.xml", null, progressMonitor);
        }

        IFolder launcherFolder = project.getFolder("launcher");
        if (!launcherFolder.exists()) {
            launcherFolder.create(false, false, progressMonitor);
        }

        templateFile("Compile Model.launch", "Compile " + projectCreationData.getProjectName() + " Model.launch", launcherFolder, progressMonitor.split(1));
        templateFile("Generate Project.launch", "Generate " + projectCreationData.getProjectName() + ".launch", launcherFolder, progressMonitor.split(1));
        templateFile("Update JUDO Versions.launch", "Update " + projectCreationData.getProjectName() + " JUDO Versions.launch", launcherFolder, progressMonitor.split(1));
        templateFile("Update JUDO Module Versions.launch", "Update " + projectCreationData.getProjectName() + " JUDO Module Versions.launch", launcherFolder, progressMonitor.split(1));

        IFolder mvnFolder = project.getFolder(".mvn");
        if (!mvnFolder.exists()) {
            mvnFolder.create(false, false, progressMonitor.split(1));
        }
        templateFile("jvm.config", "jvm.config", mvnFolder, progressMonitor);
    }

    private void templateFile(String template, String targetFile, IFolder target, SubMonitor progressMonitor) throws CoreException, UnsupportedEncodingException {
        IFile generatedFile;
        if (target == null) {
            generatedFile = project.getFile(targetFile);
        } else {
            generatedFile = target.getFile(targetFile);
        }
        if (!generatedFile.exists()) {
            InputStream templateStream = JudoModelingProjectWorkspaceConfigurator.class.getResourceAsStream("/judo-designer-project-template/" + template);
            String templateString = new BufferedReader(new InputStreamReader(templateStream, "UTF-8")).lines().collect(Collectors.joining(System.lineSeparator()));
            templateString = templateString.replaceAll("__groupId__", projectCreationData.getGroupId());
            templateString = templateString.replaceAll("__artifactId__", projectCreationData.getArtifactId());
            templateString = templateString.replaceAll("__version__", "1.0.0-SNAPSHOT");
            templateString = templateString.replaceAll("__modelFile__", "model/" + modelFileName(projectCreationData));
            templateString = templateString.replaceAll("__modelName__", projectCreationData.getProjectName());

            if (target == null) {
                generatedFile = project.getFile(targetFile);
            } else {
                generatedFile = target.getFile(targetFile);
            }
            generatedFile.create(new ByteArrayInputStream(templateString.getBytes("UTF-8")), true, progressMonitor.split(1));
        }
    }

    public IProject getProject() {
        return project;
    }

    public ProjectCreationData getProjectCreationData() {
        return projectCreationData;
    }
}
