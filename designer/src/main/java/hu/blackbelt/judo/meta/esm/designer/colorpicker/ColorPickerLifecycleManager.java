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

import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.EEFWidgetDescription;
import org.eclipse.eef.common.ui.api.EEFWidgetFactory;
import org.eclipse.eef.common.ui.api.IEEFFormContainer;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.IEEFWidgetController;
import org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.RGBA;
import org.eclipse.swt.layout.RowData;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.ColorDialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Scale;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

/**
 * This class will be used in order to manager the lifecycle of a color picker.
 */
public class ColorPickerLifecycleManager extends AbstractEEFWidgetLifecycleManager {
	/**
	 * The description.
	 */
	private EEFCustomWidgetDescription description;

	/**
	 * Color as string
	 */
	private Text text;
	
	/**
	 * The color picker.
	 */
	private ColorPicker colorPicker;
	
	
	/**
	 * Alpha settings
	 */
	private Scale scale;
	
	private RGB color;
	private int alpha = -1;

	/**
	 * The controller.
	 */
	private IColorPickerController controller;

	/**
	 * The mouse listener.
	 */
	private MouseAdapter mouseListener;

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
	 * @param singleReferenceViewerProvider
	 */
	public ColorPickerLifecycleManager(EEFCustomWidgetDescription description, IVariableManager variableManager, IInterpreter interpreter,
			EditingContextAdapter editingContextAdapter) {
		super(variableManager, interpreter, editingContextAdapter);
		this.description = description;
	}

	@Override
	protected void createMainControl(Composite parent, IEEFFormContainer formContainer) {
		EEFWidgetFactory widgetFactory = formContainer.getWidgetFactory();

        RowLayout rowLayout = new RowLayout();
        rowLayout.marginLeft = 10;
        rowLayout.spacing = 15;		
                
		Composite pageComposite = new Composite(parent, SWT.NONE);
		pageComposite.setLayout(rowLayout);

		// Create the color text
		this.text = new Text(pageComposite, SWT.BORDER);
		RowData textLayoutData = new RowData();
		textLayoutData.width = 80;
		this.text.setLayoutData(textLayoutData);
		this.text.redraw();
		
		// Create the color picker
		this.colorPicker = new ColorPicker(pageComposite);
		RowData colorPickerLayoutData = new RowData();
		colorPickerLayoutData.width = 76;
        this.colorPicker.setLayoutData(colorPickerLayoutData);
        this.colorPicker.redraw();

		// Create alpha scale
        this.scale = new Scale (pageComposite, SWT.BORDER);
        this.scale.setMinimum(0);
        this.scale.setMaximum (255);
        this.scale.setPageIncrement(16);
        this.scale.redraw();
		RowData scalePickerLayoutData = new RowData();
		scalePickerLayoutData.width = 100;
        this.scale.setLayoutData(scalePickerLayoutData);
    	
    	
    	scale.addListener(SWT.Selection, e -> {
    		this.alpha = scale.getSelection();
			controller.updateValue(new RGBA(color.red, color.green, color.blue, alpha));
	    });
    	
    	text.addListener(SWT.Modify, e -> {
    		Color updatedColor = ColorHelper.parseColor(text.getText());
    		if (updatedColor != null) {
        		this.color = updatedColor.getRGB();
        		this.alpha = updatedColor.getAlpha();
    			controller.updateValue(new RGBA(color.red, color.green, color.blue, alpha));    			
    		}
    	});

		this.controller = new ColorPickerController(this.description, this.variableManager, this.interpreter, this.editingContextAdapter);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager#getController()
	 */
	@Override
	protected IEEFWidgetController getController() {
		return this.controller;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager#getWidgetDescription()
	 */
	@Override
	protected EEFWidgetDescription getWidgetDescription() {
		return this.description;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager#aboutToBeShown()
	 */
	@Override
	public void aboutToBeShown() {
		super.aboutToBeShown();

		this.mouseListener = new MouseAdapter() {
			@Override
			public void mouseDown(MouseEvent e) {
				ColorDialog dialog = new ColorDialog(new Shell(Display.getDefault(), SWT.SHELL_TRIM));
				if (colorPicker.getSelectedColor() != null && colorPicker.getSelectedColor().getRGB() != null) {
					dialog.setRGB(colorPicker.getSelectedColor().getRGB());
				}
				color = dialog.open();
				if (color != null) {
					controller.updateValue(new RGBA(color.red, color.green, color.blue, alpha));
				}
			}
		};
		this.colorPicker.addMouseListener(mouseListener);

		this.controller.onNewValue((value) -> {
			this.color = value.getRGB();
			if (!colorPicker.isDisposed() && !(colorPicker.getBackground() != null && colorPicker.getBackground().equals(value))) {
				colorPicker.setImage(colorPicker.getColorImage(value));
				if (!colorPicker.isEnabled()) {
					colorPicker.setEnabled(true);
				}
			}
			if (!scale.isDisposed() && scale.getSelection() != value.getAlpha()) {
				this.alpha = value.getAlpha();				
				scale.setSelection(value.getAlpha());
			}
			String valueAsString = ColorHelper.toColor(value);
			if (!text.isDisposed() && !text.getText().equals(valueAsString)) {
				text.setText(valueAsString);
			}
		});
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.ide.ui.api.widgets.AbstractEEFLifecycleManager#getValidationControl()
	 */
	@Override
	protected Control getValidationControl() {
		return this.colorPicker;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager#setEnabled(boolean)
	 */
	@Override
	protected void setEnabled(boolean isEnabled) {
		// do not support read only for now
	}

	/**
	 * {@inheritDoc}
	 *
	 * @see org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManager#aboutToBeHidden()
	 */
	@Override
	public void aboutToBeHidden() {
		if (!this.colorPicker.isDisposed()) {
			this.colorPicker.removeMouseListener(mouseListener);
		}
		this.controller.removeNewValueConsumer();
		super.aboutToBeHidden();
	}
}
