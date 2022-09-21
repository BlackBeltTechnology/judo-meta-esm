package hu.blackbelt.model.northwind.esm;

/*-
 * #%L
 * Judo :: Esm :: Model :: Northwind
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

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.URISyntaxException;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;

@Slf4j
public class NorthwindEsmModel {

    public static EsmModel fullDemo() throws Exception {
        EsmModel esmModel = loadEsmModel(esmLoadArgumentsBuilder()
                .name("northwind")
                .uri(org.eclipse.emf.common.util.URI.createURI(getNorthwindEsmModelUri().toString())));
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        return esmModel;
    }

    public static URI getNorthwindEsmModelUri() throws URISyntaxException {
        URI northwindModel = NorthwindEsmModel.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (northwindModel.toString().endsWith(".jar")) {
            northwindModel = new URI("jar:" + northwindModel.toString() + "!/northwind-esm.model");
        } else if (northwindModel.toString().startsWith("jar:bundle:")) {
            // bundle://37.0:0/validations/
            // jar:bundle://37.0:0/!/validations/esm.evl
            northwindModel = new URI(northwindModel.toString().substring(4, northwindModel.toString().indexOf("!")) + "northwind-esm.model");
        } else {
            northwindModel = new URI(northwindModel.toString() + "/northwind-esm.model");
        }
        return northwindModel;
    }

}
