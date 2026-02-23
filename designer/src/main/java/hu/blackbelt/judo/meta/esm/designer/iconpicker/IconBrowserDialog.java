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

import org.eclipse.jface.dialogs.TitleAreaDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Dialog for browsing and selecting Material Design Icons.
 * Displays a searchable grid of 32x32 icons.
 */
public class IconBrowserDialog extends TitleAreaDialog {

    private static final int ICON_SIZE = 32;
    private static final int ICON_CELL_SIZE = 48;
    private static final int COLUMNS = 12;

    private String selectedIconName;
    private String initialValue;
    private Text searchText;
    private ScrolledComposite scrolledComposite;
    private Composite gridComposite;
    private List<IconCell> iconCells = new ArrayList<>();

    public IconBrowserDialog(Shell parentShell, String initialValue) {
        super(parentShell);
        this.initialValue = initialValue;
        setShellStyle(getShellStyle() | SWT.RESIZE | SWT.MAX);
    }

    @Override
    protected void configureShell(Shell shell) {
        super.configureShell(shell);
        shell.setText("Select Icon");
        shell.setSize(640, 520);
    }

    @Override
    protected Control createDialogArea(Composite parent) {
        setTitle("Material Design Icons");
        setMessage("Search and select an icon. Type to filter by name, alias, or tag.");

        Composite area = (Composite) super.createDialogArea(parent);

        Composite container = new Composite(area, SWT.NONE);
        container.setLayoutData(new GridData(GridData.FILL_BOTH));
        container.setLayout(new GridLayout(1, false));

        // Search field
        searchText = new Text(container, SWT.BORDER | SWT.SEARCH | SWT.ICON_SEARCH | SWT.ICON_CANCEL);
        searchText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
        searchText.setMessage("Search icons...");

        // Scrolled composite for icon grid
        scrolledComposite = new ScrolledComposite(container, SWT.V_SCROLL | SWT.BORDER);
        scrolledComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
        scrolledComposite.setExpandHorizontal(true);
        scrolledComposite.setExpandVertical(true);

        gridComposite = new Composite(scrolledComposite, SWT.NONE);
        GridLayout gridLayout = new GridLayout(COLUMNS, true);
        gridLayout.horizontalSpacing = 2;
        gridLayout.verticalSpacing = 2;
        gridLayout.marginWidth = 4;
        gridLayout.marginHeight = 4;
        gridComposite.setLayout(gridLayout);

        scrolledComposite.setContent(gridComposite);

        // Populate with all icons
        populateGrid("");

        // Search listener - filter as user types
        searchText.addModifyListener(e -> populateGrid(searchText.getText()));

        // Pre-select initial value
        if (initialValue != null && !initialValue.isEmpty()) {
            searchText.setText(initialValue);
        }

        return area;
    }

    private void populateGrid(String query) {
        // Dispose existing cells
        for (IconCell cell : iconCells) {
            cell.dispose();
        }
        iconCells.clear();

        // Dispose old children
        for (Control child : gridComposite.getChildren()) {
            child.dispose();
        }

        MdiIconRegistry registry = MdiIconRegistry.getInstance();
        List<MdiIconRegistry.IconEntry> results = registry.searchIcons(query);

        // Limit display for performance (show first 500 matches)
        int limit = Math.min(results.size(), 500);
        for (int i = 0; i < limit; i++) {
            MdiIconRegistry.IconEntry entry = results.get(i);
            IconCell cell = new IconCell(gridComposite, entry);
            iconCells.add(cell);
        }

        if (results.size() > limit) {
            Label moreLabel = new Label(gridComposite, SWT.NONE);
            moreLabel.setText("+" + (results.size() - limit) + " more...");
            GridData gd = new GridData();
            gd.horizontalSpan = COLUMNS;
            moreLabel.setLayoutData(gd);
        }

        gridComposite.layout(true);
        scrolledComposite.setMinSize(gridComposite.computeSize(SWT.DEFAULT, SWT.DEFAULT));
    }

    /**
     * @return the selected icon name, or null if cancelled
     */
    public String getSelectedIconName() {
        return selectedIconName;
    }

    @Override
    protected void okPressed() {
        super.okPressed();
    }

    /**
     * A single icon cell in the grid.
     */
    private class IconCell {
        private final Composite composite;
        private final String iconName;

        IconCell(Composite parent, MdiIconRegistry.IconEntry entry) {
            this.iconName = entry.name;

            composite = new Composite(parent, SWT.NONE);
            GridData gd = new GridData(ICON_CELL_SIZE, ICON_CELL_SIZE);
            composite.setLayoutData(gd);
            composite.setLayout(new GridLayout(1, false));
            ((GridLayout) composite.getLayout()).marginWidth = 0;
            ((GridLayout) composite.getLayout()).marginHeight = 0;
            ((GridLayout) composite.getLayout()).horizontalSpacing = 0;
            ((GridLayout) composite.getLayout()).verticalSpacing = 0;

            composite.setToolTipText(entry.name);

            // Icon label
            Label iconLabel = new Label(composite, SWT.CENTER);
            iconLabel.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, true));
            Image img = MdiIconRegistry.getInstance().getIcon(entry.name, ICON_SIZE);
            if (img != null) {
                iconLabel.setImage(img);
            } else {
                iconLabel.setText("?");
            }
            iconLabel.setToolTipText(entry.name);

            // Highlight on hover
            Listener hoverListener = event -> {
                if (event.type == SWT.MouseEnter) {
                    composite.setBackground(parent.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION));
                } else if (event.type == SWT.MouseExit) {
                    if (!iconName.equals(selectedIconName)) {
                        composite.setBackground(null);
                    }
                }
            };
            composite.addListener(SWT.MouseEnter, hoverListener);
            composite.addListener(SWT.MouseExit, hoverListener);
            iconLabel.addListener(SWT.MouseEnter, hoverListener);
            iconLabel.addListener(SWT.MouseExit, hoverListener);

            // Click to select
            Listener clickListener = event -> selectIcon(iconName);
            composite.addListener(SWT.MouseUp, clickListener);
            iconLabel.addListener(SWT.MouseUp, clickListener);

            // Highlight if this is the currently selected icon
            if (iconName.equals(selectedIconName)) {
                composite.setBackground(parent.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION));
            }
        }

        void dispose() {
            if (!composite.isDisposed()) {
                composite.dispose();
            }
        }
    }

    private void selectIcon(String name) {
        // Deselect previous
        for (IconCell cell : iconCells) {
            if (!cell.composite.isDisposed()) {
                cell.composite.setBackground(null);
            }
        }
        // Select new
        selectedIconName = name;
        for (IconCell cell : iconCells) {
            if (cell.iconName.equals(name) && !cell.composite.isDisposed()) {
                cell.composite.setBackground(cell.composite.getDisplay().getSystemColor(SWT.COLOR_LIST_SELECTION));
            }
        }
        setMessage("Selected: " + name);
    }
}
