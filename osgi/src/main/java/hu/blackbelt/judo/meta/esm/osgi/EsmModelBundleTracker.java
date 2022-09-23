package hu.blackbelt.judo.meta.esm.osgi;

/*-
 * #%L
 * Judo :: Esm :: Model :: OSGi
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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.osgi.utils.osgi.api.BundleCallback;
import hu.blackbelt.osgi.utils.osgi.api.BundleTrackerManager;
import hu.blackbelt.osgi.utils.osgi.api.BundleUtil;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.framework.VersionRange;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Optional.ofNullable;

@Component(immediate = true)
@Slf4j
@Designate(ocd = EsmModelBundleTracker.TrackerConfig.class)
public class EsmModelBundleTracker {
    public static final String ESM_MODELS = "Esm-Models";

    @ObjectClassDefinition(name="Esm Model Bundle Tracker")
    public @interface TrackerConfig {
        @AttributeDefinition(
                name = "Tags",
                description = "Which tags are on the loaded model when there is no one defined in bundle"
        )
        String tags() default "";
    }

    @Reference
    BundleTrackerManager bundleTrackerManager;

    Map<String, ServiceRegistration<EsmModel>> esmModelRegistrations = new ConcurrentHashMap<>();

    Map<String, EsmModel> esmModels = new HashMap<>();

    TrackerConfig config;

    @Activate
    public void activate(final ComponentContext componentContext, final TrackerConfig trackerConfig) {
        this.config = trackerConfig;
        bundleTrackerManager.registerBundleCallback(this.getClass().getName(),
                new EsmRegisterCallback(componentContext.getBundleContext()),
                new EsmUnregisterCallback(),
                new EsmBundlePredicate());
    }

    @Deactivate
    public void deactivate(final ComponentContext componentContext) {
        bundleTrackerManager.unregisterBundleCallback(this.getClass().getName());
    }

    private static class EsmBundlePredicate implements Predicate<Bundle> {
        @Override
        public boolean test(Bundle trackedBundle) {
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


            for (Map<String, String> params : entries) {
                String key = params.get(EsmModel.NAME);
                if (esmModelRegistrations.containsKey(key)) {
                    log.error("Esm model already loaded: " + key);
                } else {
                    if (params.containsKey(EsmModel.META_VERSION_RANGE)) {
                        VersionRange versionRange = new VersionRange(params.get(EsmModel.META_VERSION_RANGE).replaceAll("\"", ""));
                        if (versionRange.includes(bundleContext.getBundle().getVersion())) {
                            // Unpack model
                            try {
                                        EsmModel esmModel = EsmModel.loadEsmModel(
                                        EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                                                .inputStream(trackedBundle.getEntry(params.get("file")).openStream())
                                                .name(params.get(EsmModel.NAME))
                                                .version(trackedBundle.getVersion().toString())
                                                .checksum(Optional.ofNullable(params.get(EsmModel.CHECKSUM)).orElse("notset"))
                                                .tags(Stream.of(ofNullable(params.get(EsmModel.TAGS)).orElse(config.tags()).split(",")).collect(Collectors.toSet()))
                                                .acceptedMetaVersionRange(Optional.of(versionRange.toString()).orElse("[0,99)")));

                                log.info("Registering Esm model: " + esmModel);

                                ServiceRegistration<EsmModel> modelServiceRegistration = bundleContext.registerService(EsmModel.class, esmModel, esmModel.toDictionary());
                                esmModels.put(key, esmModel);
                                esmModelRegistrations.put(key, modelServiceRegistration);

                            } catch (IOException | EsmModel.EsmValidationException e) {
                                log.error("Could not load Psm model: " + params.get(EsmModel.NAME) + " from bundle: " + trackedBundle.getBundleId(), e);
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

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, ESM_MODELS);
            for (Map<String, String> params : entries) {
                String key = params.get(EsmModel.NAME);

                if (esmModels.containsKey(key)) {
                    ServiceRegistration<EsmModel> modelServiceRegistration = esmModelRegistrations.get(key);

                    if (modelServiceRegistration != null) {
                        log.info("Unregistering Esm model: " + esmModels.get(key));
                        modelServiceRegistration.unregister();
                        esmModelRegistrations.remove(key);
                        esmModels.remove(key);
                    }
                } else {
                    log.error("Esm Model is not registered: " + key);
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

}
