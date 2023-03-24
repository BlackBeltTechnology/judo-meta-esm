package hu.blackbelt.judo.meta.esm.designer.wizard;

/*-
 * #%L
 * Judo :: ESM :: Model :: Designer :: Wizard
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

import static hu.blackbelt.judo.meta.esm.designer.wizard.Activator.log;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IConfigurationElement;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import hu.blackbelt.judo.meta.esm.namespace.Model;

public class EsmModelWizardPageOne extends WizardPage {
    public static final String WORKSPACE_ROOT_LOCATION_STRING = getWorkspace().getRoot().getLocation().toString();

    public static final String REGEX = "^[a-zA-Z](_?[0-9a-zA-Z])*$";
    public static final String REGEX_DESCRIPTION =
            "Name's length must be at least 1 character and can contain: "
            + "English letters (a-z, A-Z)"
            + ", digits (0-9) (but cannot start with digit)"
            + ", underscore (_) (only one between any two character).";

    public static final String DEFAULT_PROJECT_NAME = "Judo_Default_Project";

    private Composite container;
    private Text projectNameText;
    private ComboViewer projectTemplateCombo;
    private Text groupIDText;

    private Model selectedModel;

    public EsmModelWizardPageOne() {
        super("Create new Judo project");
        setTitle("Create new Judo project");
        setDescription("Name the new Judo project and select a template or create a new one.");
    }

    @Override
    public void createControl(Composite parent) {
        container = new Composite(parent, SWT.NONE);
        container.setLayout(new GridLayout(2, false));


        /*
         *               |--------------------|
         * Project name: | projectName        |
         *               |--------------------|
         */
        Label projectNameLabel = new Label(container, SWT.NONE);
        projectNameLabel.setText("Project name:");

        projectNameText = new Text(container, SWT.BORDER);
        projectNameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
        projectNameText.setText(generateDefaultName());
        projectNameText.setToolTipText(REGEX_DESCRIPTION);


        /*
         *                   |---------------------------------------|
         * Project template: | /projectName/model/projectName.model  |
         *                   |---------------------------------------|
         */
        Label projectTemplateLabel = new Label(container, SWT.NONE);
        projectTemplateLabel.setText("Project template:");

        projectTemplateCombo = new ComboViewer(container, SWT.READ_ONLY);
        projectTemplateCombo.getCombo().setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));

        projectTemplateCombo.setContentProvider(ArrayContentProvider.getInstance());
        projectTemplateCombo.setLabelProvider(new LabelProvider() {
            @Override
            public String getText(Object element) {
                if (element instanceof SelectableModel) {
                    try {
                        return ((SelectableModel) element).getModel().getName();
                    } catch (Exception e) {
                        return "Could not determinate name";
                    }
                }
                return super.getText(element);
            }
        });


        List<SelectableModel> selectable = collectTemplates();
        Collections.sort(selectable);
        projectTemplateCombo.setInput(selectable);

        projectTemplateCombo.addSelectionChangedListener(new ISelectionChangedListener() {
            @Override
            public void selectionChanged(SelectionChangedEvent event) {
                IStructuredSelection selection = (IStructuredSelection) event.getSelection();
                selectedModel = ((SelectableModel) selection.getFirstElement()).getModel();

                setPageComplete(true);
            }
        });


        // Configuring the selected model template
        for (SelectableModel mps : selectable) {
            if(Activator.getDefaultTemplateName().equals(mps.getModel().getName())) {
                projectTemplateCombo.setSelection(new StructuredSelection(mps));
                break;
            }

        }

        /*
         *           |--------------------|
         * Group ID: | group ID           |
         *           |--------------------|
         */
        Label groupIDLabel = new Label(container, SWT.NONE);
        groupIDLabel.setText("Group ID:");

        groupIDText = new Text(container, SWT.BORDER);
        groupIDText.setEnabled(true);
        groupIDText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
        groupIDText.setText("com.example");
        groupIDText.setToolTipText("Group ID of the Maven artifacts generated from the model.");
        groupIDText.addKeyListener(new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) { }
            @Override
            public void keyReleased(KeyEvent e) {
                boolean validGroupId = groupIDText.getText().matches("[a-zA-Z](\\.?[a-zA-Z])*");
                groupIDText.setForeground(validGroupId ? null : new Color(Display.getCurrent(), 255, 0, 0));
                setPageComplete(validGroupId);
            }
        });

        projectNameText.addKeyListener(new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) { }
            @Override
            public void keyReleased(KeyEvent e) {
                boolean validName = validateModelName(projectNameText.getText());
                projectNameText.setForeground(validName ? null : new Color(Display.getCurrent(), 255, 0, 0));
                setPageComplete(validName);
            }
        });

        setControl(container);
    }

    /////////////////////////////////////////////
    //  GETTERS  ////////////////////////////////

    public String getProjectName() {
        return projectNameText.getText();
    }

    public Model getSelectedModel() {
        return selectedModel;
    }

    public String getGroupdID() {
        return groupIDText.getText();
    }

    /////////////////////////////////////////////
    //  HELPER METHODS  /////////////////////////

    @SuppressWarnings("restriction")
    private List<SelectableModel> collectTemplates() {

        List<SelectableModel> selectable = new ArrayList<>();
        selectable.clear();

        // The following will read all existing extensions for the defined ID
        IConfigurationElement[] configELements = Platform.getExtensionRegistry()
                .getConfigurationElementsFor("hu.blackbelt.judo.eclipse.designer.newmodelwizard");


        for (IConfigurationElement configurationElement : configELements) {
            try {
                final Object modelProviderObj = configurationElement.createExecutableExtension("modelProvider");
                if (modelProviderObj instanceof EsmTemplateModelProvider) {
                    EsmTemplateModelProvider emEsmTemplateModelProvider = (EsmTemplateModelProvider) modelProviderObj;
                    final String rank = configurationElement.getAttribute("rank");
                    selectable.add(new SelectableModel(emEsmTemplateModelProvider.getProvidedModel(), rank));
                }
            } catch (CoreException e) {
                log.error("Unable to collect extension point template", e);
            }
        }

        return selectable;
    }


    private boolean validateModelName(final String name) {
        if (name.isEmpty()) {
            setErrorMessage("Project name can't be empty");
            return false;
        }
        if (!name.matches(REGEX)) {
            setErrorMessage("Invalid project name");
            return false;
        }
        final File isDirectoryExists = new File(WORKSPACE_ROOT_LOCATION_STRING, name);
        if(isDirectoryExists.exists() && isDirectoryExists.isDirectory()) {
            setErrorMessage("Project " + name + " already exists.");
            return false;
        }
        setErrorMessage(null);
        return true;
    }

    private String generateDefaultName() {
        int i = 0;
        String toReturn = DEFAULT_PROJECT_NAME;
        while (!validateModelName(toReturn)) {
            toReturn = DEFAULT_PROJECT_NAME + "_" + (++i);
        }
        return toReturn;
    }

}
