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

import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.jface.action.IAction;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;

public class SortModelActionDelegate extends AbstractModelActionDelegate {

    @Override
    void process(IAction action, EsmModelResolver modelResolver) {
        if (modelResolver.isResolved()) {
            if (modelResolver.isResolved()) {
            	Model model = (Model) modelResolver.getEsmModel();
                TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(model);
                domain.getCommandStack().execute(new RecordingCommand(domain) {
                    @Override
                    protected void doExecute() {
                    	EsmUtils.sortModelElements(model);
                    }
                });
            }
        }
    }

    @Override
    void updateActionState(IAction action, EsmModelResolver modelResolver) {
        if (modelResolver.isResolved()) {
            action.setText("Sort model: " + modelResolver.getEsmModelName());
            action.setToolTipText("Sort model: " + modelResolver.getEsmModelName());
        }
    }
}
