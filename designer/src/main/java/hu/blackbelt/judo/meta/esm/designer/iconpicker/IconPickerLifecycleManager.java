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
import org.eclipse.eef.EEFWidgetDescription;
import org.eclipse.eef.common.ui.api.IEEFFormContainer;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.IEEFWidgetController;
import org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager;
import org.eclipse.jface.window.Window;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;

/**
 * EEF lifecycle manager for the IconPicker custom widget.
 * Creates a text field + browse button + icon preview composite.
 */
public class IconPickerLifecycleManager extends AbstractEEFWidgetLifecycleManager {

    private EEFCustomWidgetDescription description;
    private IconPickerController controller;
    private Text text;
    private Label iconPreview;
    private Button browseButton;
    private Composite widgetComposite;
    private String currentValue = "";

    public IconPickerLifecycleManager(EEFCustomWidgetDescription description, IVariableManager variableManager,
            IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        super(variableManager, interpreter, editingContextAdapter);
        this.description = description;
    }

    @Override
    protected void createMainControl(Composite parent, IEEFFormContainer formContainer) {
        widgetComposite = new Composite(parent, SWT.NONE);
        GridLayout layout = new GridLayout(3, false);
        layout.marginWidth = 0;
        layout.marginHeight = 0;
        layout.horizontalSpacing = 5;
        widgetComposite.setLayout(layout);
        widgetComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

        // Icon preview (16x16)
        iconPreview = new Label(widgetComposite, SWT.NONE);
        GridData previewGd = new GridData(SWT.CENTER, SWT.CENTER, false, false);
        previewGd.widthHint = 20;
        previewGd.heightHint = 20;
        iconPreview.setLayoutData(previewGd);

        // Text field for icon name
        text = new Text(widgetComposite, SWT.BORDER);
        text.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
        text.addListener(SWT.DefaultSelection, e -> {
            currentValue = text.getText().trim();
            controller.updateValue(currentValue);
            updatePreview();
        });
        text.addListener(SWT.FocusOut, e -> {
            String newVal = text.getText().trim();
            if (!newVal.equals(currentValue)) {
                currentValue = newVal;
                controller.updateValue(currentValue);
                updatePreview();
            }
        });

        // Browse button
        browseButton = new Button(widgetComposite, SWT.PUSH);
        browseButton.setText("...");
        GridData buttonGd = new GridData(SWT.RIGHT, SWT.CENTER, false, false);
        buttonGd.widthHint = 30;
        browseButton.setLayoutData(buttonGd);
        browseButton.addListener(SWT.Selection, e -> {
            IconBrowserDialog dialog = new IconBrowserDialog(browseButton.getShell(), currentValue);
            if (dialog.open() == Window.OK) {
                String selected = dialog.getSelectedIconName();
                if (selected != null) {
                    currentValue = selected;
                    text.setText(currentValue);
                    controller.updateValue(currentValue);
                    updatePreview();
                }
            }
        });

        this.controller = new IconPickerController(this.description, this.variableManager,
                this.interpreter, this.editingContextAdapter);
    }

    private void updatePreview() {
        if (iconPreview.isDisposed()) return;
        if (currentValue != null && !currentValue.isEmpty()) {
            Image img = MdiIconRegistry.getInstance().getIcon(currentValue, 16);
            iconPreview.setImage(img);
        } else {
            iconPreview.setImage(null);
        }
    }

    @Override
    protected IEEFWidgetController getController() {
        return this.controller;
    }

    @Override
    protected EEFWidgetDescription getWidgetDescription() {
        return this.description;
    }

    @Override
    public void aboutToBeShown() {
        super.aboutToBeShown();
        this.controller.onNewValue(value -> {
            currentValue = value != null ? value : "";
            if (!text.isDisposed() && !text.getText().equals(currentValue)) {
                text.setText(currentValue);
            }
            updatePreview();
        });
    }

    @Override
    protected Control getValidationControl() {
        return this.text;
    }

    @Override
    protected void setEnabled(boolean isEnabled) {
        // Not supporting read-only for now
    }

    @Override
    public void aboutToBeHidden() {
        this.controller.removeNewValueConsumer();
        super.aboutToBeHidden();
    }
}
