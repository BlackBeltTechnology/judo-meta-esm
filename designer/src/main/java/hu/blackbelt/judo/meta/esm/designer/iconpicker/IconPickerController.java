package hu.blackbelt.judo.meta.esm.designer.iconpicker;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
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

import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EEFExpressionUtils;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.AbstractEEFCustomWidgetController;
import org.eclipse.eef.core.api.utils.EvalFactory;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Controller for the IconPicker EEF custom widget.
 * Reads/writes the icon name string property via EEF expressions.
 */
public class IconPickerController extends AbstractEEFCustomWidgetController {

    private static final String VALUE_EXPRESSION_ID = "valueExpression";
    private static final String EDIT_EXPRESSION_ID = "editExpression";

    private Consumer<String> newValueConsumer;

    public IconPickerController(EEFCustomWidgetDescription description, IVariableManager variableManager,
            IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        super(description, variableManager, interpreter, editingContextAdapter);
    }

    @Override
    public void refresh() {
        super.refresh();
        Optional<String> optionalValueExpression = this.getCustomExpression(VALUE_EXPRESSION_ID);
        optionalValueExpression.ifPresent(valueExpression -> {
            this.newEval().logIfInvalidType(String.class).call(valueExpression, (value) -> {
                Optional.ofNullable(this.newValueConsumer).ifPresent(consumer -> {
                    consumer.accept(value);
                });
            });
        });
    }

    public void onNewValue(Consumer<String> consumer) {
        this.newValueConsumer = consumer;
    }

    public void removeNewValueConsumer() {
        this.newValueConsumer = null;
    }

    @Override
    protected EEFCustomWidgetDescription getDescription() {
        return this.description;
    }

    public void updateValue(String iconName) {
        this.editingContextAdapter.performModelChange(() -> {
            this.getCustomExpression(EDIT_EXPRESSION_ID).ifPresent(editExpression -> {
                Map<String, Object> variables = new HashMap<>();
                variables.putAll(this.variableManager.getVariables());
                variables.put(EEFExpressionUtils.EEFText.NEW_VALUE, iconName != null ? iconName : "");
                EvalFactory.of(this.interpreter, variables).call(editExpression);
            });
        });
    }
}
