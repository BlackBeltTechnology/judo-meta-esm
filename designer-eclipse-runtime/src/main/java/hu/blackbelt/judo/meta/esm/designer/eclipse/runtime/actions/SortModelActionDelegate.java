package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.actions;

import hu.blackbelt.judo.meta.esm.designer.eclipse.runtime.EsmModelResolver;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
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
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.handlers.IHandlerService;

public class SortModelActionDelegate extends AbstractModelActionDelegate {

    private static final String MODEL_EXPLORER_VIEW_ID =
        "org.eclipse.sirius.ui.tools.views.model.explorer";

    @Override
    void process(IAction action, EsmModelResolver modelResolver) {
        if (modelResolver.isResolved()) {
            final Model model = (Model) modelResolver.getEsmModel();
            TransactionalEditingDomain domain =
                TransactionUtil.getEditingDomain(model);
            domain
                .getCommandStack()
                .execute(
                    new RecordingCommand(domain) {
                        @Override
                        protected void doExecute() {
                            EsmUtils.sortModelElements(model);
                        }
                    }
                );

            // Refresh the Model Explorer view after sorting - use asyncExec to ensure
            // the refresh happens after the transaction is fully committed
            PlatformUI.getWorkbench()
                .getDisplay()
                .asyncExec(
                    new Runnable() {
                        @Override
                        public void run() {
                            refreshModelExplorer();
                        }
                    }
                );
        }
    }

    /**
     * Refresh the Sirius Model Explorer view to reflect the new sort order.
     * Executes the standard Eclipse Refresh command (F5).
     */
    private void refreshModelExplorer() {
        try {
            // First, activate the Model Explorer view
            IViewPart viewPart = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage()
                .showView(MODEL_EXPLORER_VIEW_ID);

            if (viewPart != null) {
                // Execute the standard refresh command (same as F5 or right-click Refresh)
                IHandlerService handlerService = viewPart
                    .getSite()
                    .getService(IHandlerService.class);
                if (handlerService != null) {
                    handlerService.executeCommand(
                        "org.eclipse.ui.file.refresh",
                        null
                    );
                }
            }
        } catch (Exception e) {
            // Silently ignore - refresh is best-effort
        }
    }

    @Override
    void updateActionState(IAction action, EsmModelResolver modelResolver) {
        if (modelResolver.isResolved()) {
            action.setText("Sort model: " + modelResolver.getEsmModelName());
            action.setToolTipText(
                "Sort model: " + modelResolver.getEsmModelName()
            );
        }
    }
}
