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

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.sirius.business.api.modelingproject.ModelingProject;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionStatus;
import org.eclipse.sirius.diagram.ui.edit.api.part.ISiriusEditPart;
import org.eclipse.sirius.ext.base.Option;
import org.eclipse.sirius.ui.tools.api.views.common.item.CommonSessionItem;
import org.eclipse.sirius.viewpoint.IdentifiedElement;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;

public class EsmModelResolver {

    IProject project = null;
    EObject eObject = null;
    IFile modelFile = null;
    EObject esmModel = null;
    boolean dirty = false;
    boolean resolved = false;

    public EsmModelResolver(Object element) throws CoreException, IOException {

        // Wrapping types
        if (element instanceof CommonSessionItem) {
            CommonSessionItem commonSessionItem = (CommonSessionItem) element;
            Option<Session> session = commonSessionItem.getSession();
            if (session != null  && session.get() != null) {
                esmModel = getEsmModelRoot(session.get());
                dirty = SessionStatus.DIRTY == session.get().getStatus();
            }
        } else if (element instanceof IdentifiedElement) {
            eObject = (IdentifiedElement) element;
        } else if (element instanceof EObject) {
            eObject = (EObject) element;
        } else if (element instanceof ISiriusEditPart) {
            project = getProjectEditorWindow();
        } else if (element instanceof IAdaptable) {
            ModelingProject modelingProject = (ModelingProject) ((IAdaptable) element).getAdapter(ModelingProject.class);
            if (modelingProject != null)  {
                Session session = modelingProject.getSession();
                if (session != null) {
                    esmModel = getEsmModelRoot(session);
                    dirty = SessionStatus.DIRTY == session.getStatus();
                }
            } else {
                project = (IProject) ((IAdaptable) element).getAdapter(IProject.class);
                if (project == null) {
                    IResource resource = (IResource) ((IAdaptable) element).getAdapter(IResource.class);
                    if (resource != null)  {
                        project = resource.getProject();
                    }
                }
            }
        }

        if (eObject != null) {
            for (Resource resource : eObject.eResource().getResourceSet().getResources()) {
                esmModel = getEsmModelRoot(resource);
                if (esmModel != null)  {
                    eObject = esmModel;
                    break;
                }
            }
        }

        if (project!= null && !project.isOpen()) {
            return;
        }

        // Resolving modelFile from EObject or ESMModel
        if (esmModel != null) {
            modelFile = getModelFileFromEObject(esmModel);
        }

        // Resolving project from modelFile
        if (project == null && modelFile != null) {
            project = modelFile.getProject();
        }

        // Resolving eObject from project
        if (project != null && project.isOpen()) {
            ModelingProject modelingProject =(ModelingProject) project.getNature(ModelingProject.NATURE_ID);
            if (modelingProject != null) {
                Session session = modelingProject.getSession();
                if (session != null) {
                    if (esmModel == null) {
                        esmModel = getEsmModelRoot(session);
                    }
                    if (modelFile == null) {
                        modelFile = getModelFileFromEObject(esmModel);
                    }
                    dirty = SessionStatus.DIRTY == session.getStatus();
                }
            }
        }

        // Trying to find esm model
        if (esmModel == null && project != null && project.isOpen()) {
            for (IFile file : findAllProjectFiles(project)) {
                if (file.getName().endsWith(".model")) {
                    esmModel = getEsmModelRoot(file);
                    if (esmModel != null) {
                        modelFile = file;
                        break;
                    }
                }
            }
        }

        if (project != null && esmModel != null && modelFile != null) {
            resolved = true;
        }
    }

    public IProject getProject() {
        return project;
    }

    public IFile getModelFile() {
        return modelFile;
    }

    public EObject getEsmModel() {
        return esmModel;
    }

    public boolean isDirty() {
        return dirty;
    }

    public boolean isResolved() {
        return resolved;
    }

    public String getEsmModelName() {
        if (esmModel != null) {
            // use reflection (or duck typing) to obtain the name
            EList<EAttribute> eAllAttributes = esmModel.eClass().getEAllAttributes();
            for (EAttribute attr : eAllAttributes) {
                if ("name".equals(attr.getName())) {
                    final Object value = esmModel.eGet(attr, false);
                    if (value instanceof String) {
                        return (String) value;
                    }
                }
            }
        }
        return null;
    }

    private EObject getEsmModelRoot(Resource res) {
        if (res.getContents().size() > 0 &&
                EcoreUtil.getURI(res.getContents().get(0).eClass())
                .equals(URI.createURI("http://blackbelt.hu/judo/meta/esm#//namespace/Model"))) {
            return res.getContents().get(0);
        }
        return null;
    }

    private EObject getEsmModelRoot(Session session) {
        for (Resource res : session.getSemanticResources()) {
            EObject ret = getEsmModelRoot(res);
            if (ret != null) {
                return ret;
            }
        }
        return null;
    }

    private EObject getEsmModelRoot(IFile file) throws IOException {
        ResourceSetImpl resourceSet = new ResourceSetImpl();
        final Map<Object, Object> options = resourceSet.getLoadOptions();
        options.put(XMLResource.OPTION_USE_XML_NAME_TO_FEATURE_MAP, new HashMap<Object, Object>());
        options.put(XMLResource.OPTION_DEFER_ATTACHMENT, Boolean.TRUE);
        options.put(XMLResource.OPTION_DEFER_IDREF_RESOLUTION, Boolean.TRUE);
        Resource resource = resourceSet.getResource(URI.createFileURI(file.getLocation().toOSString()), true);
        if (resource != null) {
            return getEsmModelRoot(resource);
        }
        return null;
    }

    private IFile getModelFileFromEObject(EObject eObject) {
        Resource eResource = eObject.eResource();
        URI eUri = eResource.getURI();
        if (eUri.isPlatformResource()) {
            String platformString = eUri.toPlatformString(true);
            return (IFile) ResourcesPlugin.getWorkspace().getRoot().findMember(platformString);
        }
        return null;
    }

    private IProject getProjectEditorWindow() {
        IProject project = null;
        IWorkbenchWindow window = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow();
        if (window != null) {
            IWorkbenchPage activePage = window.getActivePage();

            IEditorPart activeEditor = activePage.getActiveEditor();

            if (activeEditor != null) {
               IEditorInput input = activeEditor.getEditorInput();

               project = input.getAdapter(IProject.class);
               if (project == null) {
                  IResource resource = input.getAdapter(IResource.class);
                  if (resource != null) {
                     project = resource.getProject();
                  }
               }
            }
        }
        return project;
    }
    private List<IFile> findAllProjectFiles(IContainer container) throws CoreException {
        IResource[] members = container.members();
        List<IFile> list = new ArrayList<>();

        for (IResource member : members) {
            if (member instanceof IContainer) {
                IContainer c = (IContainer) member;
                list.addAll(findAllProjectFiles(c));
            } else if (member instanceof IFile) {
                list.add((IFile) member);
            }
        }
        return list;
    }
}
