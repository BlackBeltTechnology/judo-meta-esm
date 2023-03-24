package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;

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

import java.lang.reflect.InvocationTargetException;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmValidatorUtil;

public class ModelValidationActionDelegate extends AbstractModelActionDelegate {
    @Override
    void process(IAction action, EsmModelResolver modelResolver) {
        if (modelResolver.isResolved()) {
            try {
                PlatformUI.getWorkbench().getProgressService().run(true, true, new IRunnableWithProgress() {
                    @Override
                    public void run(IProgressMonitor monitor) throws InvocationTargetException, InterruptedException {
                        EsmValidatorUtil.validateAndMark(modelResolver);
                    }});
                PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().showView("org.eclipse.ui.views.ProblemView");

            } catch (InvocationTargetException | InterruptedException | PartInitException e) {
            }
        }
    }

    @Override
    void updateActionState(IAction action, EsmModelResolver modelResolver) {
        if (modelResolver.isResolved()) {
            action.setText("Validate " + modelResolver.getEsmModelName() + " Model");
            action.setToolTipText("Validate " + modelResolver.getEsmModelName() + " Model");
        }
    }
}
