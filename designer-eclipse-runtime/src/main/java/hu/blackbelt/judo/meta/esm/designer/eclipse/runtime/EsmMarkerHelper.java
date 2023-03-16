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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IWorkspace;
import org.eclipse.core.resources.IWorkspaceRunnable;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.emf.common.ui.CommonUIPlugin;
import org.eclipse.emf.common.util.BasicDiagnostic;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EOperation;
import org.eclipse.emf.ecore.EValidator;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IFileEditorInput;
import org.eclipse.ui.actions.WorkspaceModifyDelegatingOperation;
import org.eclipse.ui.ide.IDE;
import org.eclipse.ui.part.FileEditorInput;

/**
 * Provides methods to simplify the work with {@link IMarker}s. The main goal is
 * to simplify the creation of markers using the information described in
 * {@link Diagnostic}s.
 *
 * @since 2.2.0
 */
public class EsmMarkerHelper {

    private static final String MODEL_TREE_EDITOR_ID = "hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.ModelTreeEditor";

    /**
     * Returns the {@link Diagnostic#getSource() source} value used for
     * {@link #getMarkerDiagnostics(Object, IFile) creating diagnostics} from
     * markers.
     *
     * @since 2.9
     */
    public String getDiagnosticSource() {
        return "hu.blackbelt.judo.meta.esm.diagnostic";
    }

  protected String getMarkerID() {
    return "org.eclipse.core.resources.problemmarker";
  }

    /*
      public String getDiagnosticSource()
      {
        return "org.eclipse.emf.common.ui.markers";
      }
    */
    /*
      protected String getMarkerID()
      {
        return "org.eclipse.core.resources.problemmarker";
      }


    protected String getMarkerID() {
        return "org.eclipse.emf.ecore.diagnostic";
    } */



    protected IFile getFile(Diagnostic diagnostic) {
        List<?> data = diagnostic.getData();
        if (data != null) {
            for (Object datum : data) {
                IFile result = getFile(datum);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    protected IFile getFile(URI uri) {
        return uri.isPlatformResource() && uri.segmentCount() > 2
                ? ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(uri.toPlatformString(true)))
                : null;
    }

    /**
     * <p>
     * Creates a marker based on the information available in the specified
     * diagnostic. The marker's id is defined by {@link #getMarkerID()}.
     * </p>
     * <p>
     * The default implementation looks in the diagnostic's data array for objects
     * that would allow an IFile to be computed
     * </p>
     *
     * @param diagnostic
     * @throws CoreException
     */
    public void createMarkers(final Diagnostic diagnostic) throws CoreException {
        ResourcesPlugin.getWorkspace().run(new IWorkspaceRunnable() {
            public void run(IProgressMonitor monitor) throws CoreException {
                if (diagnostic.getChildren().isEmpty()) {
                    createMarkers(getFile(diagnostic), diagnostic, null);
                } else if (diagnostic.getMessage() == null) {
                    for (Diagnostic childDiagnostic : diagnostic.getChildren()) {
                        createMarkers(childDiagnostic);
                    }
                } else {
                    for (Diagnostic childDiagnostic : diagnostic.getChildren()) {
                        createMarkers(getFile(childDiagnostic), childDiagnostic, diagnostic);
                    }
                }
            }
        }, null);
    }

    protected void createMarkers(IResource resource, Diagnostic diagnostic, Diagnostic parentDiagnostic)
            throws CoreException {
        if (resource != null && resource.exists()) {
            IMarker marker = resource.createMarker(getMarkerID());
            int severity = diagnostic.getSeverity();
            if (severity < Diagnostic.WARNING) {
                marker.setAttribute(IMarker.SEVERITY, IMarker.SEVERITY_INFO);
            } else if (severity < Diagnostic.ERROR) {
                marker.setAttribute(IMarker.SEVERITY, IMarker.SEVERITY_WARNING);
            } else {
                marker.setAttribute(IMarker.SEVERITY, IMarker.SEVERITY_ERROR);
            }

            String message = composeMessage(diagnostic, parentDiagnostic);
            if (message != null) {
                marker.setAttribute(IMarker.MESSAGE, message);
            }

            marker.setAttribute(IDE.EDITOR_ID_ATTR, MODEL_TREE_EDITOR_ID);

            adjustMarker(marker, diagnostic, parentDiagnostic);
        }
    }

    public void createMarkers(Resource resource, Diagnostic diagnostic) {
        try {
            createMarkers(getFile(resource), diagnostic, null);
        } catch (CoreException e) {
            EclipseRuntimePlugin.log(e);
        }
    }

    /**
     * Returns the message that will be used with the marker associated with the
     * given diagnostic.
     *
     * @param diagnostic       the diagnostic.
     * @param parentDiagnostic the parent of the diagnostic, if any.
     * @return the message that will be used with the marker associated with the
     *         given diagnostic.
     */
    protected String composeMessage(Diagnostic diagnostic, Diagnostic parentDiagnostic) {
        String message = diagnostic.getMessage();
/*        if (parentDiagnostic != null) {
            String parentMessage = parentDiagnostic.getMessage();
            if (parentMessage != null) {
                message = message != null ? parentMessage + ". " + message : parentMessage;
            }
        } */
        return message;
    }


    /**
     * Returns whether the a maker with id equals to the return of
     * {@link #getMarkerID()} is available in the IResource computed from the
     * specified object.
     *
     * @param object
     * @return boolean
     */
    public boolean hasMarkers(Object object) {
        return hasMarkers(object, false, IResource.DEPTH_ZERO);
    }

    protected boolean hasMarkers(IResource resource, boolean includeSubtypes, int depth) {
        if (resource != null && resource.exists()) {
            try {
                IMarker[] markers = resource.findMarkers(getMarkerID(), includeSubtypes, depth);
                return markers.length > 0;
            } catch (CoreException e) {
                // Ignore
            }
        }
        return false;
    }

    public boolean hasMarkers(Object object, boolean includeSubtypes, int depth) {
        if (object instanceof ResourceSet) {
            ResourceSet resourceSet = (ResourceSet) object;
            List<Resource> resources = resourceSet.getResources();
            for (int i = 0, size = resources.size(); i < size; i++) {
                if (hasMarkers(resources.get(i), includeSubtypes, depth)) {
                    return true;
                }
            }
            return false;
        } else if (object instanceof Diagnostic) {
            List<?> data = ((Diagnostic) object).getData();
            if (data != null) {
                for (Object datum : data) {
                    if (datum instanceof ResourceSet) {
                        return hasMarkers(datum, includeSubtypes, depth);
                    }
                }
            }
        }
        return hasMarkers(getFile(object), includeSubtypes, depth);
    }


    /**
     * Deletes a maker with id equals to the return of {@link #getMarkerID()} from
     * the IResource computed from the specified object.
     *
     * @param object
     */
    public void deleteMarkers(Object object) {
        deleteMarkers(object, false, IResource.DEPTH_ZERO);
    }

    protected void deleteMarkers(final IResource resource, final boolean includeSubtypes, final int depth) {
        if (resource != null && resource.exists()) {
            try {
                resource.getWorkspace().run(new IWorkspaceRunnable() {
                    public void run(IProgressMonitor monitor) throws CoreException {
                        resource.deleteMarkers(getMarkerID(), includeSubtypes, depth);
                    }
                }, null);
            } catch (CoreException e) {
                EclipseRuntimePlugin.log(e);
            }
        }
    }

    public IEditorInput getEditorInput(Object object) {
        IFile file = getFile(object);
        if (file != null) {
            return new FileEditorInput(file);
        } else {
            return null;
        }
    }

    /**
     * @since 2.3
     */
    public List<?> getTargetObjects(Object object, IMarker marker) {
        return getTargetObjects(object, marker, true);
    }


    /**
     * Converts markers in the file to diagnostics.
     *
     * @since 2.9
     */
    public Diagnostic getMarkerDiagnostics(Object object, IFile file) {
        return getMarkerDiagnostics(object, file, true);
    }


    /**
     * Returns any additional diagnostics associated in some way with the given
     * object.
     * <p>
     * This method is final because the older wrongly spelled method
     * {@link #getInstrinciDiagnostics(Object, boolean)} may have been used to
     * specialize the behavior, so developers needing to specialize the behavior of
     * this method should continue to use the older wrongly spelled method.
     * </p>
     *
     * @since 2.14
     */
    public final List<? extends Diagnostic> getIntrinsicDiagnostics(Object object, boolean wrap) {
        return getInstrinciDiagnostics(object, wrap);
    }

    /**
     * Returns any additional diagnostics associated in some way with the given
     * object.
     * <p>
     * The method has a typo so please avoid calling this method and rather the
     * fixed spelling of {@link #getIntrinsicDiagnostics(Object, boolean)}. Use this
     * method only in a derived class to specialize the behavior.
     * </p>
     *
     * @since 2.13
     */
    public List<? extends Diagnostic> getInstrinciDiagnostics(Object object, boolean wrap) {
        if (object instanceof Resource) {
            Resource resource = (Resource) object;
            List<Diagnostic> diagnostics = new ArrayList<Diagnostic>();
            for (Resource.Diagnostic resourceDiagnostic : resource.getWarnings()) {
                diagnostics.add(new BasicDiagnostic(Diagnostic.WARNING, null, 0, resourceDiagnostic.getMessage(),
                        getDiagnosticData(resource, resourceDiagnostic, wrap)));
            }
            for (Resource.Diagnostic resourceDiagnostic : resource.getErrors()) {
                diagnostics.add(new BasicDiagnostic(Diagnostic.ERROR, null, 0, resourceDiagnostic.getMessage(),
                        getDiagnosticData(resource, resourceDiagnostic, wrap)));
            }
            return diagnostics;
        } else {
            // Super
            return Collections.emptyList();
        }
    }

    /**
     * @since 2.13
     */
    protected Object[] getDiagnosticData(Resource resource, Resource.Diagnostic resourceDiagnostic, boolean wrap) {
        List<Object> result = new ArrayList<Object>();
        EditingDomain editingDomain = AdapterFactoryEditingDomain.getEditingDomainFor(resource.getResourceSet());
        try {
            Method getObjectMethod = resourceDiagnostic.getClass().getMethod("getObject");
            Object object = getObjectMethod.invoke(resourceDiagnostic);
            if (object instanceof EObject) {
                result.add(wrap && editingDomain instanceof AdapterFactoryEditingDomain
                        ? ((AdapterFactoryEditingDomain) editingDomain).getWrapper(object)
                        : object);

                Method getFeatureMethod = resourceDiagnostic.getClass().getMethod("getFeature");
                Object feature = getFeatureMethod.invoke(resourceDiagnostic);
                if (feature instanceof EObject) {
                    result.add(wrap && editingDomain instanceof AdapterFactoryEditingDomain
                            ? ((AdapterFactoryEditingDomain) editingDomain).getWrapper(feature)
                            : feature);
                    result.add(feature);
                }
            }
        } catch (Throwable throwable) {
            // Ignore.
        }

        return result.isEmpty() ? new Object[] { resource } : result.toArray();
    }



    /**
     * {@link #deleteMarkers(Object) deletes} any markers associated with the
     * resource of the given diagnostic and the {@link #createMarkers(Diagnostic)
     * creates} new markers for it. All processing is done with as a single
     * {@link IWorkspace#run(IWorkspaceRunnable, IProgressMonitor) workspace
     * operation}.
     *
     * @param diagnostic the diagnostic to process.
     * @throws CoreException if creating markers results in a core exception.
     * @since 2.13
     */
    public void updateMarkers(final Diagnostic diagnostic) throws CoreException {
        ResourcesPlugin.getWorkspace().run(new IWorkspaceRunnable() {
            public void run(IProgressMonitor monitor) throws CoreException {
                deleteMarkers(diagnostic);
                if (diagnostic.getSeverity() != Diagnostic.OK) {
                    createMarkers(diagnostic);
                }
            }
        }, null);
    }

    protected IFile getFile(Object datum) {
        if (datum instanceof Resource) {
            Resource resource = (Resource) datum;
            URI uri = resource.getURI();
            if (uri == null) {
                return null;
            } else {
                ResourceSet resourceSet = resource.getResourceSet();
                if (resourceSet != null) {
                    uri = resourceSet.getURIConverter().normalize(uri);
                }
                return getFile(uri);
            }
        } else if (datum instanceof EObject) {
            return getFile(((EObject) datum).eResource());
        } else if (datum instanceof Resource.Diagnostic) {
            String location = ((Resource.Diagnostic) datum).getLocation();
            if (location != null) {
                return getFile(URI.createURI(location));
            }
        }

        // Super
        if (datum instanceof IFileEditorInput) {
            return ((IFileEditorInput) datum).getFile();
        } else if (datum instanceof IFile) {
            return (IFile) datum;
        } else if (datum instanceof Diagnostic) {
            return getFile((Diagnostic) datum);
        }
        return null;
    }

    public void deleteMarkers(Object object, boolean includeSubtypes, int depth) {
        if (object instanceof ResourceSet) {
            ResourceSet resourceSet = (ResourceSet) object;
            List<Resource> resources = resourceSet.getResources();
            for (int i = 0, size = resources.size(); i < size; i++) {
                deleteMarkers(resources.get(i), includeSubtypes, depth);
            }
        } else if (object instanceof Diagnostic) {
            List<?> data = ((Diagnostic) object).getData();
            if (data != null) {
                for (Object datum : data) {
                    if (datum instanceof ResourceSet) {
                        deleteMarkers(datum, includeSubtypes, depth);
                        return;
                    }
                }
            }
        }

        // Super
        deleteMarkers(getFile(object), includeSubtypes, depth);
    }

    /**
     * @since 2.11
     */
    public List<?> getTargetObjects(Object object, IMarker marker, boolean wrap) {
        if (object instanceof AdapterFactoryEditingDomain) {
            ArrayList<Object> result = new ArrayList<Object>();
            AdapterFactoryEditingDomain editingDomain = (AdapterFactoryEditingDomain) object;
            String uriAttribute = marker.getAttribute(EValidator.URI_ATTRIBUTE, null);
            if (uriAttribute == null) {
                uriAttribute = marker.getAttribute("URI_KEY", null);
            }
            if (uriAttribute != null) {
                URI uri = URI.createURI(uriAttribute);
                try {
                    EObject eObject = editingDomain.getResourceSet().getEObject(uri, true);
                    if (eObject != null) {
                        result.add(wrap ? editingDomain.getWrapper(eObject) : eObject);
                    }
                } catch (Throwable throwable) {
                    // Ignore if we can resolve the object.
                }
            }
            String relatedURIsAttribute = marker.getAttribute(EValidator.RELATED_URIS_ATTRIBUTE, null);
            if (relatedURIsAttribute != null) {
                for (String relatedURI : relatedURIsAttribute.split(" ")) {
                    URI uri = URI.createURI(URI.decode(relatedURI));
                    try {
                        EObject eObject = editingDomain.getResourceSet().getEObject(uri, true);
                        if (eObject != null) {
                            result.add(wrap ? editingDomain.getWrapper(eObject) : eObject);
                        }
                    } catch (Throwable throwable) {
                        // Ignore if we can't resolve the object.
                    }
                }
            } else {
                relatedURIsAttribute = marker.getAttribute("DATA_KEY", null);
                if (relatedURIsAttribute != null) {
                    int start = 0;
                    int length = relatedURIsAttribute.length();
                    for (int index = relatedURIsAttribute.indexOf(':'); start < length; index = relatedURIsAttribute
                            .indexOf(':', start)) {
                        int itemLength = Integer
                                .parseInt(relatedURIsAttribute.substring(start, index == -1 ? length : index));
                        start = index + itemLength + 1;
                        String uriLiteral = relatedURIsAttribute.substring(index + 1, start);
                        try {
                            URI uri = URI.createURI(uriLiteral);
                            if (uri.hasFragment()) {
                                EObject eObject = editingDomain.getResourceSet().getEObject(uri, true);
                                if (eObject != null) {
                                    result.add(wrap ? editingDomain.getWrapper(eObject) : eObject);
                                }
                            }
                        } catch (Throwable throwable) {
                            // Ignore if it's not a URI or we can't load the object.

                        }
                    }
                }
            }
            return result;
        } else {
            // Super
            return Collections.EMPTY_LIST;
        }
    }

    /**
     * @since 2.11
     */
    public Diagnostic getMarkerDiagnostics(Object object, IFile file, boolean wrap) {
        if (file == null) {
            file = getFile(object);
        }
        if (object instanceof Resource) {
            Resource resource = (Resource) object;
            EditingDomain editingDomain = AdapterFactoryEditingDomain.getEditingDomainFor(resource.getResourceSet());
            BasicDiagnostic diagnostic = new BasicDiagnostic(getDiagnosticSource(), 0, null, new Object[] { resource });
            if (file != null && file.isAccessible()) {
                try {
                    for (IMarker marker : file.findMarkers(null, true, IResource.DEPTH_ZERO)) {
                        String message = marker.getAttribute(IMarker.MESSAGE, "");
                        int severity = marker.getAttribute(IMarker.SEVERITY, IMarker.SEVERITY_INFO);
                        String sourceID = marker.getAttribute(IMarker.SOURCE_ID, "");
                        List<?> data = wrap ? getTargetObjects(editingDomain, marker)
                                : getTargetObjects(editingDomain, marker, false);
                        diagnostic
                                .add(new BasicDiagnostic(
                                        severity == IMarker.SEVERITY_ERROR ? Diagnostic.ERROR
                                                : severity == IMarker.SEVERITY_WARNING ? Diagnostic.WARNING
                                                        : Diagnostic.INFO,
                                        sourceID, 0, message, data.toArray(new Object[data.size()])));
                    }
                } catch (CoreException exception) {
                    CommonUIPlugin.INSTANCE.log(exception);
                }
            }
            for (Diagnostic intrinsicDiagnostic : getIntrinsicDiagnostics(resource, wrap)) {
                diagnostic.add(intrinsicDiagnostic);
            }
            return diagnostic;
        } else {
            // Super
            BasicDiagnostic diagnostic = new BasicDiagnostic(null, 0, getDiagnosticSource(), new Object[] { object });
            try {
                for (IMarker marker : file.findMarkers(null, true, IResource.DEPTH_ZERO)) {
                    String message = marker.getAttribute(IMarker.MESSAGE, "");
                    int severity = marker.getAttribute(IMarker.SEVERITY, Diagnostic.INFO);
                    String sourceID = marker.getAttribute(IMarker.SOURCE_ID, "");
                    diagnostic.add(new BasicDiagnostic(
                            severity == IMarker.SEVERITY_ERROR ? Diagnostic.ERROR
                                    : severity == IMarker.SEVERITY_WARNING ? Diagnostic.WARNING : Diagnostic.INFO,
                            sourceID, 0, message, null));
                }

                for (Diagnostic instrincDiagnostic : getIntrinsicDiagnostics(object, wrap)) {
                    diagnostic.add(instrincDiagnostic);
                }
            } catch (CoreException exception) {
                EclipseRuntimePlugin.log(exception);
            }
            return diagnostic;
        }
    }

    public IRunnableWithProgress getWorkspaceModifyOperation(IRunnableWithProgress runnableWithProgress) {
        try {
            return new WorkspaceModifyDelegatingOperation(runnableWithProgress);
        } catch (NoClassDefFoundError exception) {
            return runnableWithProgress;
        }
    }


    /**
     * Clients should override this method to update the marker associated with the
     * diagnostic.
     *
     * @param marker           the marker to be updated.
     * @param diagnostic       the diagnostic associated with the marker.
     * @param parentDiagnostic the parent of the diagnostic, if any.
     * @throws CoreException
     */
    protected void adjustMarker(IMarker marker, Diagnostic diagnostic, Diagnostic parentDiagnostic)
            throws CoreException {
        List<?> data = diagnostic.getData();
        StringBuilder relatedURIs = new StringBuilder();
        boolean first = true;
        for (Object object : data) {
            if (object instanceof EObject) {
                EObject eObject = (EObject) object;
                if (first) {
                    first = false;
                    marker.setAttribute(EValidator.URI_ATTRIBUTE, EcoreUtil.getURI(eObject).toString());

                    String fqName = null;
                    for (EOperation op : eObject.eClass().getEAllOperations()) {
                        if (op.getName().equalsIgnoreCase("getFQName")) {
                            try {
                                fqName = (String) eObject.eInvoke(op, ECollections.EMPTY_ELIST);
                                break;
                            } catch (ClassCastException | InvocationTargetException e) {
                                // TODO: handle exception
                            }
                        }
                    }

                    if (fqName != null) {
                        marker.setAttribute(IMarker.LOCATION,fqName);
                    } else {
                        marker.setAttribute(IMarker.LOCATION, EcoreUtil.getURI(eObject).toString());
                    }
                } else {
                    if (relatedURIs.length() != 0) {
                        relatedURIs.append(' ');
                    }
                    relatedURIs.append(URI.encodeFragment(EcoreUtil.getURI(eObject).toString(), false));
                }
            }
        }

        if (relatedURIs.length() > 0) {
            marker.setAttribute(EValidator.RELATED_URIS_ATTRIBUTE, relatedURIs.toString());
        }

        /*
        if (!adjustMarker(marker, diagnostic) && parentDiagnostic != null) {
            adjustMarker(marker, parentDiagnostic);
        } */
    }


    protected boolean hasError(IResource resource) {
        if (resource != null && resource.exists()) {
            try {
                IMarker[] markers = resource.findMarkers(getMarkerID(), false, IResource.DEPTH_ZERO);
                for (IMarker marker : markers) {
                    if (marker.getAttribute(IMarker.SEVERITY).equals(IMarker.SEVERITY_ERROR)) {
                        return true;
                    }
                }
                return false;
            } catch (CoreException e) {
                // Ignore
            }
        }
        return true;
    }


    /*
    protected boolean adjustMarker(IMarker marker, Diagnostic diagnostic) throws CoreException {
        if (diagnostic.getData() != null) {
            for (Object element : diagnostic.getData()) {
                if (element instanceof Resource.Diagnostic) {
                    Resource.Diagnostic resourceDiagnostic = (Resource.Diagnostic) element;
                    if (resourceDiagnostic.getLocation() != null) {
                        marker.setAttribute(IMarker.LOCATION,
                                EMFEditUIPlugin.getPlugin().getString("_UI_MarkerLocation",
                                        new String[] { Integer.toString(resourceDiagnostic.getLine()),
                                                Integer.toString(resourceDiagnostic.getColumn()) }));

                        marker.setAttribute(IMarker.LINE_NUMBER, resourceDiagnostic.getLine());

                        try {
                            Method getObjectMethod = resourceDiagnostic.getClass().getMethod("getObject");
                            Object object = getObjectMethod.invoke(resourceDiagnostic);
                            if (object instanceof EObject) {
                                marker.setAttribute(EValidator.URI_ATTRIBUTE,
                                        EcoreUtil.getURI((EObject) object).toString());
                                Method getFeatureMethod = resourceDiagnostic.getClass().getMethod("getFeature");
                                Object feature = getFeatureMethod.invoke(resourceDiagnostic);
                                if (feature instanceof EObject) {
                                    marker.setAttribute(EValidator.RELATED_URIS_ATTRIBUTE,
                                            EcoreUtil.getURI((EObject) feature).toString());
                                }
                            }
                        } catch (Throwable throwable) {
                            // Ignore.
                        }

                        return true;
                    }
                }
            }
        }
        return false;
    } */
}
