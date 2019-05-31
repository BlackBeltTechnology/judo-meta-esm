package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.osgi.utils.osgi.api.BundleCallback;
import hu.blackbelt.osgi.utils.osgi.api.BundleTrackerManager;
import hu.blackbelt.osgi.utils.osgi.api.BundleUtil;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.framework.*;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import static hu.blackbelt.judo.meta.esm.runtime.EsmExtensionModelLoader.createEsmExtensionResourceSet;
import static hu.blackbelt.judo.meta.esm.runtime.EsmExtensionModelLoader.loadEsmExtensionModel;

@Component(immediate = true)
@Slf4j
public class EsmExtensionModelBundleTracker {

    public static final String ESM_EXTENSION_MODELS = "Esm-Extension-Models";

    @Reference
    BundleTrackerManager bundleTrackerManager;

    Map<String, ServiceRegistration<EsmExtensionModel>> esmExtensionModelRegistrations = new ConcurrentHashMap<>();

    Map<String, EsmExtensionModel> esmExtensionModels = new HashMap<>();

    @Activate
    public void activate(final ComponentContext componentContext) {
        bundleTrackerManager.registerBundleCallback(this.getClass().getName(),
                new EsmExtensionRegisterCallback(componentContext.getBundleContext()),
                new EsmExtensionUnregisterCallback(componentContext.getBundleContext()),
                new EsmExtensionBundlePredicate());
    }

    @Deactivate
    public void deactivate(final ComponentContext componentContext) {
        bundleTrackerManager.unregisterBundleCallback(this.getClass().getName());
    }

    private static class EsmExtensionBundlePredicate implements Predicate<Bundle> {
        @Override
        public boolean test(Bundle trackedBundle) {
            if (log.isDebugEnabled()) {
                log.debug("Checking bundle form Esm-Models header: " + trackedBundle.getSymbolicName());
            }
            return BundleUtil.hasHeader(trackedBundle, ESM_EXTENSION_MODELS);
        }
    }

    private class EsmExtensionRegisterCallback implements BundleCallback {

        BundleContext bundleContext;

        public EsmExtensionRegisterCallback(BundleContext bundleContext) {
            this.bundleContext = bundleContext;
        }

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, ESM_EXTENSION_MODELS);

            if (log.isDebugEnabled()) {
                log.debug("Esm-Extension-Models header found: " + trackedBundle.getSymbolicName());
            }

            for (Map<String, String> params : entries) {
                String key = params.get(EsmExtensionModel.NAME);
                if (esmExtensionModelRegistrations.containsKey(key)) {
                    log.error("Model already loaded: " + key);
                } else {
                    if (params.containsKey(EsmExtensionModel.META_VERSION_RANGE)) {
                        VersionRange versionRange = new VersionRange(params.get(EsmExtensionModel.META_VERSION_RANGE).replaceAll("\"", ""));
                        if (versionRange.includes(bundleContext.getBundle().getVersion())) {
                            // Unpack model
                            try {
                                File file = BundleUtil.copyBundleFileToPersistentStorage(trackedBundle, key + ".judo-meta-esm", params.get("file"));
                                log.info("Loading ESM Model file: " + file.getAbsoluteFile());
                                Version version = trackedBundle.getVersion();

                                EsmExtensionModel esmExtensionModel = loadEsmExtensionModel(
                                        createEsmExtensionResourceSet(),
                                        URI.createURI(file.getAbsolutePath()),
                                        params.get(EsmExtensionModel.NAME),
                                        version.toString(),
                                        params.get(EsmExtensionModel.CHECKSUM),
                                        versionRange.toString());

                                log.info("Registering model: " + esmExtensionModel);

                                ServiceRegistration<EsmExtensionModel> modelServiceRegistration = bundleContext.registerService(EsmExtensionModel.class, esmExtensionModel, esmExtensionModel.toDictionary());
                                esmExtensionModels.put(key, esmExtensionModel);
                                esmExtensionModelRegistrations.put(key, modelServiceRegistration);

                            } catch (IOException e) {
                                log.error("Could not load model: " + params.get(EsmExtensionModel.NAME) + " from bundle: " + trackedBundle.getBundleId());
                            }
                        }
                    }
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

    private class EsmExtensionUnregisterCallback implements BundleCallback {
        BundleContext bundleContext;

        public EsmExtensionUnregisterCallback(BundleContext bundleContext) {
            this.bundleContext = bundleContext;
        }

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, ESM_EXTENSION_MODELS);
            for (Map<String, String> params : entries) {
                String key = params.get(EsmExtensionModel.NAME);

                if (esmExtensionModels.containsKey(key)) {
                    ServiceRegistration<EsmExtensionModel> modelServiceRegistration = esmExtensionModelRegistrations.get(key);

                    if (modelServiceRegistration != null) {
                        log.info("Unregistering moodel: " + esmExtensionModels.get(key));
                        modelServiceRegistration.unregister();
                        esmExtensionModelRegistrations.remove(key);
                        esmExtensionModels.remove(key);
                    }
                } else {
                    log.error("Model is not registered: " + key);
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

}
