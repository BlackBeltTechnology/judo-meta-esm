package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.extension.ExtensionPackage;
import hu.blackbelt.judo.meta.esm.util.EsmResourceFactoryImpl;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.URIHandler;
import org.eclipse.emf.ecore.resource.impl.ResourceFactoryRegistryImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.URIHandlerImpl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EsmExtensionModelLoader {

    public static void registerEsmExtensionMetamodel(ResourceSet resourceSet) {
        resourceSet.getPackageRegistry().put(ExtensionPackage.eINSTANCE.getNsURI(), ExtensionPackage.eINSTANCE);
    }


    public static Resource.Factory getEsmFactory() {
        return new EsmResourceFactoryImpl();
    }

    public static ResourceSet createEsmExtensionResourceSet() {
        return createEsmExtensionResourceSet(null);
    }

    public static ResourceSet createEsmExtensionResourceSet(URIHandler uriHandler) {
        ResourceSet resourceSet = new ResourceSetImpl();
        registerEsmExtensionMetamodel(resourceSet);
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put(ResourceFactoryRegistryImpl.DEFAULT_EXTENSION, getEsmFactory());
        if (uriHandler != null) {
            resourceSet.getURIConverter().getURIHandlers().add(0, uriHandler);
        }
        return resourceSet;
    }


    public static EsmExtensionModel loadEsmExtensionModel(URI uri, String name, String version) throws IOException {
        return loadEsmExtensionModel(createEsmExtensionResourceSet(), uri, name, version, null, null);
    }

    public static EsmExtensionModel loadEsmExtensionModel(ResourceSet resourceSet, URI uri, String name, String version) throws IOException {
        return loadEsmExtensionModel(resourceSet, uri, name, version, null, null);
    }

    public static EsmExtensionModel loadEsmExtensionModel(ResourceSet resourceSet, URI uri, String name, String version, String checksum, String acceptedMetaVersionRange) throws IOException {
        registerEsmExtensionMetamodel(resourceSet);
        Resource resource = resourceSet.createResource(uri);
        Map<Object, Object> loadOptions = new HashMap<>();
        //loadOptions.put(XMLResource.OPTION_RECORD_UNKNOWN_FEATURE, Boolean.TRUE);
        //loadOptions.put(XMLResource.OPTION_EXTENDED_META_DATA, Boolean.TRUE);
        loadOptions.put(XMLResource.OPTION_DEFER_IDREF_RESOLUTION, Boolean.TRUE);
        loadOptions.put(XMLResource.OPTION_LAX_FEATURE_PROCESSING, Boolean.TRUE);
        loadOptions.put(XMLResource.OPTION_PROCESS_DANGLING_HREF, XMLResource.OPTION_PROCESS_DANGLING_HREF_DISCARD);
        resource.load(loadOptions);

        EsmExtensionModel.EsmExtensionModelBuilder b = EsmExtensionModel.buildEsmExtensionModel();

        b.name(name)
                .version(version)
                .uri(uri)
                .checksum(checksum)
                .resourceSet(resourceSet);

        if (checksum != null) {
            b.checksum(checksum);
        }

        if (acceptedMetaVersionRange != null)  {
            b.metaVersionRange(acceptedMetaVersionRange);
        }
        return b.build();
    }

    public static Map<Object, Object> getEsmExtensionModelDefaultSaveOptions() {
        Map<Object, Object> saveOptions = new HashMap<>();
        saveOptions.put("DECLARE_XML", Boolean.TRUE);
        saveOptions.put("PROCESS_DANGLING_HREF", "DISCARD");
        saveOptions.put("URI_HANDLER", new URIHandlerImpl() {
            public URI deresolve(URI uri) {
                return uri.hasFragment() && uri.hasOpaquePart() && this.baseURI.hasOpaquePart() && uri.opaquePart().equals(this.baseURI.opaquePart()) ? URI.createURI("#" + uri.fragment()) : super.deresolve(uri);
            }
        });
        saveOptions.put("SCHEMA_LOCATION", Boolean.TRUE);
        saveOptions.put("DEFER_IDREF_RESOLUTION", Boolean.TRUE);
        saveOptions.put("SKIP_ESCAPE_URI", Boolean.FALSE);
        saveOptions.put("ENCODING", "UTF-8");
        return saveOptions;
    }

    public static void saveEsmExtensionModel(EsmExtensionModel esmExtensionModel) throws IOException {
        esmExtensionModel.getResourceSet().getResource(esmExtensionModel.getUri(), false).save(getEsmExtensionModelDefaultSaveOptions());
    }


}
