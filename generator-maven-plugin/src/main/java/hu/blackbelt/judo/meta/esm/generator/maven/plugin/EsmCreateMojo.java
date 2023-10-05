package hu.blackbelt.judo.meta.esm.generator.maven.plugin;

/*-
 * #%L
 * Judo :: ESM :: Model :: Generator :: Maven :: Plugin
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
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

import com.google.common.base.Charsets;
import com.google.common.collect.Maps;
import hu.blackbelt.judo.generator.commons.ModelGenerator;
import hu.blackbelt.judo.generator.commons.TemplateHelperFinder;
import hu.blackbelt.judo.meta.esm.generator.engine.EsmGenerator;
import hu.blackbelt.judo.meta.esm.generator.engine.EsmGeneratorParameter;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;

@Mojo(name = "create",
        defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
        requiresDependencyResolution = ResolutionScope.NONE)
public class EsmCreateMojo extends AbstractEsmProjectMojo {

    @Parameter(property = "modelName", required = true)
    private String modelName;

    @Parameter(property = "groupId", required = true)
    private String groupId;

    @Parameter(property = "version", defaultValue = "1.0.0-SNAPSHOT")
    private String version;

    @Parameter(property = "type", defaultValue = "fullstack-project")
    private String type;

    @Parameter(property = "uris", defaultValue = "mvn:hu.blackbelt.judo.template:judo-esm-fullstack-project-template-common:${judo-esm-fullstack-project-template-version}," +
            "mvn:hu.blackbelt.judo.template:judo-esm-fullstack-project-template-root:${judo-esm-fullstack-project-template-version}")
    private List<String> uris = new ArrayList<>();

    @Parameter(property = "helpers")
    private List<String> helpers = new ArrayList<>();


    @Parameter(property = "parameterDirectory", defaultValue = "${project.basedir}")
    protected File parameterDirectory;

    @Parameter(property="parameterFiles", defaultValue = "judo-version.properties")
    private List<File> parameterFiles;

    @Parameter(property="contextAccessor")
    private String contextAccessor;

    @Parameter(property="scanDependencies", defaultValue = "true")
    private Boolean scanDependencies;

    @Parameter(property="validateChecksum", defaultValue = "true")
    private Boolean validateChecksum;

    @Parameter(property="scanPackages")
    private List<String> scanPackages;


    LinkedHashMap<String, URI> uriMap = new LinkedHashMap<>();

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        try {
            EsmModel esmModel = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                    .inputStream(this.getClass().getClassLoader().getResource("DefaultModel.model").openStream())
                    .validateModel(false));

            esmModel.saveEsmModel();
        } catch (IOException | EsmModel.EsmValidationException e) {
            throw new MojoExecutionException("Could not load model: ", e);
        }

        super.execute();
    }

    @Override
    public Map<String, URI> provideUriMap() throws MojoExecutionException {
        if (uris != null) {
            for (String uri : uris) {
                uriMap.put(uri, getResolvedTemplateDirectory(uri).toURI());
            }
        }
        return uriMap;
    }

    @Override
    public void performExecutionOnEsmParameters(EsmGeneratorParameter.EsmGeneratorParameterBuilder esmGeneratorParameterBuilder) throws Exception {

        Collection<Class> resolvedHelpers = new HashSet<>();
        for (String helperClass : helpers) {
            try {
                Class clazz = Thread.currentThread().getContextClassLoader().loadClass(helperClass);
                resolvedHelpers.add(clazz);
            } catch (Exception e) {
                getLog().error("Could not load helper class: " + helperClass);
            }
        }

        AtomicReference<Class> contextAccessorClass = new AtomicReference<>();

        if (scanDependencies) {
            getLog().debug("Scanning classpath for helpers...");
            try {
                Collection<Class> scannedHelpers = TemplateHelperFinder.collectHelpersAsClass(scanPackages, Thread.currentThread().getContextClassLoader());
                for (Class helper : scannedHelpers) {
                    getLog().debug("Helper found: " + helper.getName());
                }
                if (scannedHelpers.size() == 0) {
                    getLog().warn("No class with @TemplateHelper found");
                }
                resolvedHelpers.addAll(scannedHelpers);
            } catch (IOException e) {
                throw new MojoExecutionException("Could not scan dependencies", e);
            }

            if (contextAccessor == null || contextAccessor.isBlank()) {
                TemplateHelperFinder.findContextAccessorAsClass(scanPackages, Thread.currentThread().getContextClassLoader()).ifPresent(c -> {
                    getLog().debug("ContextAccessor class found: " + c.getName());
                    contextAccessorClass.set(c);
                });
            }
        }

        if (contextAccessor != null && !"".equals(contextAccessor.trim())) {
            try {
                contextAccessorClass.set(Thread.currentThread().getContextClassLoader().loadClass(contextAccessor));
            } catch (Exception e) {
                throw new IllegalArgumentException("Could not load contextAccessor class: " + contextAccessor, e);
            }
        }

        Map<String, Object> extras = new LinkedHashMap<>();
        if (parameterFiles != null && parameterFiles.size() > 0) {
            for (File parameterFile : parameterFiles) {
                if (parameterFile != null) {
                    if (!parameterFile.exists() && parameterDirectory != null) {
                        parameterFile = new File(parameterDirectory, parameterFile.getName());
                    }
                    if (!parameterFile.exists()) {
                        parameterFile = new File(destination, parameterFile.getName());
                    }
                    if (parameterFile.exists()) {
                        Properties prop = new Properties();
                        prop.load(new FileReader(parameterFile, Charsets.UTF_8));
                        extras.putAll(generalizeTemplateVariableNames(Maps.fromProperties(prop)));
                    } else {
                        getLog().warn("File is missing:" + parameterFile.getAbsolutePath());
                    }
                }
            }
        }
        extras.put("modelName", modelName);
        extras.put("groupId", groupId);
        extras.put("version", version);

        esmGeneratorParameterBuilder.generatorContext(ModelGenerator.createGeneratorContext(
                        ModelGenerator.CreateGeneratorContextArgument.builder()
                                .descriptorName(type)
                                .uris(uriMap)
                                .helpers(resolvedHelpers)
                                .contextAccessor(contextAccessorClass.get())
                                .build()))
                .validateChecksum(validateChecksum)
                .extraContextVariables(() -> extras);

        EsmGenerator.generateToDirectory(esmGeneratorParameterBuilder);
    }


    private Map<String, String> generalizeTemplateVariableNames(Map<String, String> parametrers) {
        return parametrers.entrySet().stream().collect(
                Collectors.toMap(
                        e -> EsmGenerator.generalizeName(String.valueOf(e.getKey())),
                        e -> e.getValue(),
                        (prev, next) -> next, HashMap::new
                ));
    }


}
