package hu.blackbelt.judo.meta.esm.designer.colorpicker;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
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

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EEFExpressionUtils;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.AbstractEEFCustomWidgetController;
import org.eclipse.eef.core.api.utils.EvalFactory;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.RGBA;

/**
 * This class is used to provide utilities to single reference viewer controller.
 */
public class ColorPickerController extends AbstractEEFCustomWidgetController implements IColorPickerController {

	/**
	 * Value expression id.
	 */
	private static final String VALUE_EXPRESSION_ID = "valueExpression"; //$NON-NLS-1$

	/**
	 * Add expression id.
	 */
	private static final String EDIT_EXPRESSION_ID = "editExpression"; //$NON-NLS-1$

	/**
	 * The consumer of a new value of the color.
	 */
	private Consumer<Color> newValueConsumer;
	
	/**
	 * The constructor.
	 *
	 * @param description
	 *            The description
	 * @param variableManager
	 *            The variable manager
	 * @param interpreter
	 *            The interpreter
	 * @param editingContextAdapter
	 *            The editing context adapter
	 */
	public ColorPickerController(EEFCustomWidgetDescription description, IVariableManager variableManager, IInterpreter interpreter,
			EditingContextAdapter editingContextAdapter) {
		super(description, variableManager, interpreter, editingContextAdapter);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.core.api.controllers.AbstractEEFWidgetController.refresh()
	 */
	@Override
	public void refresh() {
		super.refresh();

		Optional<String> optionalValueExpression = this.getCustomExpression(VALUE_EXPRESSION_ID);
		optionalValueExpression.ifPresent(valueExpression -> {
			this.newEval().logIfInvalidType(String.class).call(valueExpression, (value) -> {
				this.computeNewColorValue(value);
			});
		});
	}

	/**
	 * Computes the new value of the color.
	 *
	 * @param value
	 *            The string representation of the new color
	 */
	private void computeNewColorValue(String value) {
		final Color color = ColorHelper.parseColor(value);
		if (color != null) {
			Optional.ofNullable(this.newValueConsumer).ifPresent(consumer -> {
				consumer.accept(color);
			});			
		}
	}

	@Override
	public void onNewValue(Consumer<Color> consumer) {
		this.newValueConsumer = consumer;
	}

	@Override
	public void removeNewValueConsumer() {
		this.newValueConsumer = null;
	}

	@Override
	protected EEFCustomWidgetDescription getDescription() {
		return this.description;
	}

	@Override
	public void updateValue(final RGBA color) {
		this.editingContextAdapter.performModelChange(() -> {
			this.getCustomExpression(EDIT_EXPRESSION_ID).ifPresent(editExpression -> {
				Map<String, Object> variables = new HashMap<String, Object>();
				variables.putAll(this.variableManager.getVariables());
				variables.put(EEFExpressionUtils.EEFText.NEW_VALUE, ColorHelper.toColor(new Color(color.rgb.red, color.rgb.green, color.rgb.blue, color.alpha)));
				EvalFactory.of(this.interpreter, variables).call(editExpression);
			});
		});
	}
}
