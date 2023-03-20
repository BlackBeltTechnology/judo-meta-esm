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
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

@Slf4j
public class NorthwindEsmModelTest {

    @Test
    public void testModelIsValid() throws Exception {
        EsmModel esmModel = NorthwindEsmModel.fullDemo();
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            EsmEpsilonValidator.validateEsm(bufferedLog, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
        }
    }
}
