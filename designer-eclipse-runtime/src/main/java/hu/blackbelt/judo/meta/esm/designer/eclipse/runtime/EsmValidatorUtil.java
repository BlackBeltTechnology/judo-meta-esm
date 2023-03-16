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

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.ecore.EValidator;
import org.eclipse.emf.ecore.util.Diagnostician;
// import org.eclipse.emf.edit.ui.action.ValidateAction.EclipseResourcesUtil;

public class EsmValidatorUtil {

    // Hacked - additional packages not used by EMF for validation
    // resolver. We wrapping registry and trying ESM root package (namespace)
    public static boolean validateAndMark(EsmModelResolver modelResolver) {
        @SuppressWarnings("serial")
        Diagnostic diag = new Diagnostician(
                new org.eclipse.emf.ecore.impl.EValidatorRegistryImpl(EValidator.Registry.INSTANCE) {
                    public Object get(Object key) {
                        Object ret = super.get(key);
                        if (ret == null) {
                            ret = super.get(modelResolver.getEsmModel().eClass().eContainer());
                            // ret = super.get(NamespacePackage.Literals.MODEL.eContainer());
                        }
                        return ret;
                    };
                }).validate(modelResolver.getEsmModel());

        EsmMarkerHelper markerHelper = new EsmMarkerHelper();

        try {
            markerHelper.updateMarkers(diag);
        } catch (CoreException e) {
            e.printStackTrace();
        }

        return !markerHelper.hasError(modelResolver.getModelFile());
    }
}
