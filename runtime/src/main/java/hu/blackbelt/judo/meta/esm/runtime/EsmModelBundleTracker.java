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

import static hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader.createEsmResourceSet;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModelLoader.loadEsmModel;

@Component(immediate = true)
@Slf4j
public class EsmModelBundleTracker {

    public static final String ESM_MODELS = "Esm-Models";

    @Reference
    BundleTrackerManager bundleTrackerManager;

    Map<String, ServiceRegistration<EsmModel>> esmModelRegistrations = new ConcurrentHashMap<>();

    Map<String, EsmModel> esmModels = new HashMap<>();

    @Activate
    public void activate(final ComponentContext componentContext) {
        bundleTrackerManager.registerBundleCallback(this.getClass().getName(),
                new EsmRegisterCallback(componentContext.getBundleContext()),
                new EsmUnregisterCallback(componentContext.getBundleContext()),
                new EsmBundlePredicate());
    }

    @Deactivate
    public void deactivate(final ComponentContext componentContext) {
        bundleTrackerManager.unregisterBundleCallback(this.getClass().getName());
    }

    private static class EsmBundlePredicate implements Predicate<Bundle> {
        @Override
        public boolean test(Bundle trackedBundle) {
            if (log.isDebugEnabled()) {
                log.debug("Checking bundle form Esm-Models header: " + trackedBundle.getSymbolicName());
            }
            return BundleUtil.hasHeader(trackedBundle, ESM_MODELS);
        }
    }

    private class EsmRegisterCallback implements BundleCallback {

        BundleContext bundleContext;

        public EsmRegisterCallback(BundleContext bundleContext) {
            this.bundleContext = bundleContext;
        }

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, ESM_MODELS);

            if (log.isDebugEnabled()) {
                log.debug("Esm-Models header found: " + trackedBundle.getSymbolicName());
            }

            for (Map<String, String> params : entries) {
                String key = params.get(EsmModel.NAME);
                if (esmModelRegistrations.containsKey(key)) {
                    log.error("Model already loaded: " + key);
                } else {
                    if (params.containsKey(EsmModel.META_VERSION_RANGE)) {
                        VersionRange versionRange = new VersionRange(params.get(EsmModel.META_VERSION_RANGE).replaceAll("\"", ""));
                        if (versionRange.includes(bundleContext.getBundle().getVersion())) {
                            // Unpack model
                            try {
                                File file = BundleUtil.copyBundleFileToPersistentStorage(trackedBundle, key + ".judo-meta-esm", params.get("file"));
                                log.info("Loading ESM Model file: " + file.getAbsoluteFile());
                                Version version = trackedBundle.getVersion();

                                EsmModel esmModel = loadEsmModel(
                                        createEsmResourceSet(),
                                        URI.createURI(file.getAbsolutePath()),
                                        params.get(EsmModel.NAME),
                                        version.toString(),
                                        params.get(EsmModel.CHECKSUM),
                                        versionRange.toString());

                                log.info("Registering model: " + esmModel);

                                ServiceRegistration<EsmModel> modelServiceRegistration = bundleContext.registerService(EsmModel.class, esmModel, esmModel.toDictionary());
                                esmModels.put(key, esmModel);
                                esmModelRegistrations.put(key, modelServiceRegistration);

                            } catch (IOException e) {
                                log.error("Could not load model: " + params.get(EsmModel.NAME) + " from bundle: " + trackedBundle.getBundleId());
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

    private class EsmUnregisterCallback implements BundleCallback {
        BundleContext bundleContext;

        public EsmUnregisterCallback(BundleContext bundleContext) {
            this.bundleContext = bundleContext;
        }

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, ESM_MODELS);
            for (Map<String, String> params : entries) {
                String key = params.get(EsmModel.NAME);

                if (esmModels.containsKey(key)) {
                    ServiceRegistration<EsmModel> modelServiceRegistration = esmModelRegistrations.get(key);

                    if (modelServiceRegistration != null) {
                        log.info("Unregistering moodel: " + esmModels.get(key));
                        modelServiceRegistration.unregister();
                        esmModelRegistrations.remove(key);
                        esmModels.remove(key);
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
