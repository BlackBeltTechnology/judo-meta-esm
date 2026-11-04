package hu.blackbelt.judo.meta.esm.osgi.itest;

/*-
 * #%L
 * Judo :: Esm :: Model :: OSGi :: Integration Test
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

import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.osgi.utils.osgi.api.BundleTrackerManager;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.ops4j.pax.exam.Configuration;
import org.ops4j.pax.exam.Option;
import org.ops4j.pax.exam.junit.PaxExam;
import org.ops4j.pax.exam.spi.reactors.ExamReactorStrategy;
import org.ops4j.pax.exam.spi.reactors.PerClass;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;

import javax.inject.Inject;
import java.io.*;
import java.net.MalformedURLException;

import static hu.blackbelt.judo.meta.esm.osgi.itest.KarafFeatureProvider.karafConfig;
import static hu.blackbelt.judo.meta.esm.osgi.itest.KarafFeatureProvider.testTargetDir;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static org.ops4j.pax.exam.CoreOptions.*;
import static org.ops4j.pax.exam.OptionUtils.combine;
import static org.ops4j.pax.tinybundles.core.TinyBundles.bundle;
import static org.ops4j.pax.tinybundles.core.TinyBundles.withBnd;

@RunWith(PaxExam.class)
@ExamReactorStrategy(PerClass.class)
@Slf4j
public class EsmModelLoadITest {

    private static final String DEMO = "northwind-esm";

    @Inject
    protected BundleTrackerManager bundleTrackerManager;

    @Inject
    BundleContext bundleContext;

    @Inject
    EsmModel esmModel;

    @Configuration
    public Option[] config() throws IOException, EsmModel.EsmValidationException {

        return combine(karafConfig(this.getClass()),
                mavenBundle(maven()
                        .groupId("hu.blackbelt.judo.meta")
                        .artifactId("hu.blackbelt.judo.meta.esm.osgi")
                        .versionAsInProject()),
                getProvisonModelBundle());
    }

    public Option getProvisonModelBundle() throws IOException, EsmModel.EsmValidationException {
        return provision(
                getEsmModelBundle()
        );
    }

    private InputStream getEsmModelBundle() throws IOException, EsmModel.EsmValidationException {

        EsmModel esmModel = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                .file(new File(testTargetDir(getClass()).getAbsolutePath(),  "northwind-esm.model"))
                .build());

        return bundle()
                .add( "model/" + esmModel.getName() + "-esm.model",
                        new FileInputStream(new File(testTargetDir(getClass()).getAbsolutePath(),  "northwind-esm.model")))
                .set( Constants.BUNDLE_MANIFESTVERSION, "2")
                .set( Constants.BUNDLE_SYMBOLICNAME, esmModel.getName() + "-esm" )
                .set( "Esm-Models", "name=" + esmModel.getName() + ";file=model/" + esmModel.getName() + "-esm.model")
                .build( withBnd());
    }

    /** The icon catalog resource loads from the OSGi bundle (change place-owner-operations-as-table-actions). */
    @Test
    public void testIconCatalogLoads() {
        java.util.List<String> icons = hu.blackbelt.judo.meta.esm.runtime.EsmUtils.getIconNames();
        org.junit.Assert.assertTrue("icon catalog empty in OSGi", icons.size() > 7000);
        org.junit.Assert.assertTrue(icons.contains("plus"));
        org.junit.Assert.assertTrue(hu.blackbelt.judo.meta.esm.runtime.EsmUtils.searchIcons("warehouse").contains("warehouse"));
    }

    @Test
    public void testModelValidation() throws Exception {
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            EsmEpsilonValidator.validateEsm(bufferedLog, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
        }
    }
}
