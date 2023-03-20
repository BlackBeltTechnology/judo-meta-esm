package hu.blackbelt.judo.meta.esm.designer.templatemodel.defaulttemplatemodel;

/*-
 * #%L
 * Judo :: ESM :: Model :: Designer :: Default model template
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

import org.eclipse.core.runtime.Platform;
import org.eclipse.core.runtime.Plugin;
import org.eclipse.core.runtime.Status;
import org.eclipse.emf.common.util.URI;

import hu.blackbelt.judo.meta.esm.designer.wizard.EsmTemplateModelProvider;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.LoadArguments;

public class DefaultEsmTemplateModelProvider extends Plugin implements EsmTemplateModelProvider {

    @Override
    public Model getProvidedModel() {
        try {
            EsmModelResourceSupport esmModelResourceSupport = EsmModelResourceSupport.loadEsm(LoadArguments
                    .esmLoadArgumentsBuilder()
                    .validateModel(false)
                    .uri(URI.createURI("DefaultModel.model"))
                    .inputStream(getBundle().getEntry("model/DefaultModel.model").openStream()));

            return esmModelResourceSupport.getStreamOfEsmNamespaceModel().findFirst().orElse(
                        NamespaceBuilders.newModelBuilder().withName("Could not determinate model from DefaultModel").build());
        } catch (IOException e) {
            Platform.getLog(getBundle()).log(new Status(Status.ERROR, getBundle().getSymbolicName(), "Could not load default model", e));
        } catch (hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.EsmValidationException e) {
            Platform.getLog(getBundle()).log(new Status(Status.ERROR, getBundle().getSymbolicName(), "Validation error on default model", e));
        }
        return null;
    }

}
