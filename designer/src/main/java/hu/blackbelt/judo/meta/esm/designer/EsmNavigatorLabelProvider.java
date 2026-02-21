package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.designer.iconpicker.MdiIconRegistry;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationReference;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.Placeholder;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.Stepper;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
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

import org.eclipse.jface.viewers.DelegatingStyledCellLabelProvider.IStyledLabelProvider;
import org.eclipse.jface.viewers.ILabelProvider;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.jface.viewers.StyledString.Styler;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.TextStyle;
import org.eclipse.swt.widgets.Display;

/**
 * Label provider for ESM model elements in the Model Explorer.
 * Provides labels and icons for virtual folder nodes and ESM elements.
 * Implements IStyledLabelProvider for bold text support.
 */
public class EsmNavigatorLabelProvider
    implements ILabelProvider, IStyledLabelProvider
{

    private static final boolean DEBUG = false;

    private static void debug(String message) {
        if (DEBUG) {
            System.out.println("[ESM-NAV-LABEL] " + message);
        }
    }

    private static final Styler BOLD_STYLER = new Styler() {
        @Override
        public void applyStyles(TextStyle textStyle) {
            textStyle.font = getBoldFont();
        }
    };

    private static Font getBoldFont() {
        Display display = Display.getCurrent();
        if (display == null) {
            display = Display.getDefault();
        }
        Font systemFont = display.getSystemFont();
        FontData[] fontData = systemFont.getFontData();
        for (FontData fd : fontData) {
            fd.setStyle(fd.getStyle() | SWT.BOLD);
        }
        return new Font(display, fontData);
    }

    @Override
    public Image getImage(Object element) {
        Object unwrapped = unwrap(element);

        // Check for MDI icon on VisualElement (covers DataColumn, DataField, etc.)
        if (unwrapped instanceof VisualElement) {
            String iconName = ((VisualElement) unwrapped).getIconName();
            if (iconName != null && !iconName.isEmpty()) {
                Image mdiIcon = MdiIconRegistry.getInstance().getIcon(
                    iconName,
                    16
                );
                if (mdiIcon != null) {
                    return mdiIcon;
                }
            }
        }

        // Check for MDI icon on ActorType.applicationIcon
        if (unwrapped instanceof ActorType) {
            String appIcon = ((ActorType) unwrapped).getApplicationIcon();
            if (appIcon != null && !appIcon.isEmpty()) {
                Image mdiIcon = MdiIconRegistry.getInstance().getIcon(
                    appIcon,
                    16
                );
                if (mdiIcon != null) {
                    return mdiIcon;
                }
            }
        }

        String iconPath = getIconPath(element);
        if (iconPath != null) {
            return Activator.getDefault().getImage(iconPath);
        }
        return null;
    }

    @Override
    public String getText(Object element) {
        // Handle null elements
        if (element == null) {
            return "<null>";
        }

        // Handle virtual folder nodes
        if (element instanceof VirtualFolderNode) {
            String label = ((VirtualFolderNode) element).getLabel();
            return (label != null && !label.isEmpty()) ? label : "Folder";
        }

        // Unwrap element if it's wrapped by an adapter
        element = unwrap(element);

        // Get type name
        String typeName = element.getClass().getSimpleName();
        if (typeName.endsWith("Impl")) {
            typeName = typeName.substring(0, typeName.length() - 4);
        }
        typeName = typeName.replaceAll("([a-z])([A-Z])", "$1 $2");

        // Ensure typeName is never empty
        if (typeName == null || typeName.isEmpty()) {
            typeName = element.getClass().getName();
        }

        // Handle EntityType with generalizations - show generalized class FQN
        if (element instanceof EntityType) {
            EntityType et = (EntityType) element;
            String name = et.getName();
            if (!et.getGeneralizations().isEmpty()) {
                // Get first generalization target's FQN
                Generalization gen = et.getGeneralizations().get(0);
                if (gen.getTarget() != null) {
                    String superFqn = getFullyQualifiedName(
                        (NamedElement) gen.getTarget()
                    );
                    if (name != null && !name.isEmpty()) {
                        return name + " extends " + superFqn;
                    }
                    return typeName + " extends " + superFqn;
                }
            }
            if (name != null && !name.isEmpty()) {
                return name + " : " + typeName;
            }
            return typeName;
        }

        // Handle TransferObjectType with mapping - show mapped entity FQN
        if (element instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) element;
            String name = tot.getName();
            if (
                tot.getMapping() != null && tot.getMapping().getTarget() != null
            ) {
                String entityFqn = getFullyQualifiedName(
                    tot.getMapping().getTarget()
                );
                if (name != null && !name.isEmpty()) {
                    return name + " -> " + entityFqn;
                }
                return typeName + " -> " + entityFqn;
            }
            if (name != null && !name.isEmpty()) {
                return name + " : Transient";
            }
            return typeName;
        }

        // Handle DataMember (direct, not through reference)
        if (element instanceof DataMember) {
            DataMember dm = (DataMember) element;
            String name = dm.getName();
            String prefix = "";
            if (dm.getMemberType() == MemberType.DERIVED) {
                prefix = "/";
            }
            if (name != null && !name.isEmpty()) {
                return prefix + name + " : " + typeName;
            }
            return typeName;
        }

        // Handle TwoWayRelationMember - show opposite partner FQN
        if (element instanceof TwoWayRelationMember) {
            TwoWayRelationMember twm = (TwoWayRelationMember) element;
            String name = twm.getName();
            String prefix = "";
            if (twm.getMemberType() == MemberType.DERIVED) {
                prefix = "/";
            }
            if (name != null && !name.isEmpty()) {
                TwoWayRelationMember partner = twm.getPartner();
                if (partner != null && partner.getName() != null) {
                    String partnerFqn =
                        getFullyQualifiedName(
                            (NamedElement) partner.eContainer()
                        ) +
                        "." +
                        partner.getName();
                    return prefix + name + " <-> " + partnerFqn;
                }
                // Fallback: show target class FQN if partner is not set
                if (twm.getTarget() != null) {
                    String targetFqn = getFullyQualifiedName(
                        (NamedElement) twm.getTarget()
                    );
                    return prefix + name + " <-> " + targetFqn;
                }
                return prefix + name + " : " + typeName;
            }
            return typeName;
        }

        // Handle RelationFeature (direct, not through reference)
        if (element instanceof RelationFeature) {
            RelationFeature rf = (RelationFeature) element;
            String name = rf.getName();
            String prefix = "";
            if (rf.getMemberType() == MemberType.DERIVED) {
                prefix = "/";
            }
            if (name != null && !name.isEmpty()) {
                return prefix + name + " : " + typeName;
            }
            return typeName;
        }

        // Handle EnumerationMember - show ordinal after name
        if (element instanceof EnumerationMember) {
            EnumerationMember em = (EnumerationMember) element;
            String name = em.getName();
            if (name != null && !name.isEmpty()) {
                return name + " = " + em.getOrdinal();
            }
            return typeName;
        }

        // Handle TableOperation - show operation name with ()
        if (element instanceof TableOperation) {
            TableOperation top = (TableOperation) element;
            String name = top.getName();
            if (name != null && !name.isEmpty()) {
                return name + "()";
            }
            if (
                top.getOperation() != null &&
                top.getOperation().getName() != null
            ) {
                return top.getOperation().getName() + "()";
            }
            return "Table Operation";
        }

        // Handle Operation - show name() : operationType
        if (element instanceof Operation) {
            Operation op = (Operation) element;
            String name = op.getName();
            if (name == null || name.isEmpty()) {
                name = "Operation";
            }
            String opType = "";
            if (op.isInitializer()) {
                opType = "initializer";
            } else if (op.getOperationType() != null) {
                opType = op.getOperationType().getName().toLowerCase();
            }
            return name + "() : " + opType;
        }

        // Handle Parameter - show target TransferObjectType FQN
        if (element instanceof Parameter) {
            Parameter param = (Parameter) element;
            String targetFqn = "";
            if (param.getTarget() instanceof NamedElement) {
                targetFqn = getFullyQualifiedName(
                    (NamedElement) param.getTarget()
                );
            }
            // Determine parameter role from its containment
            String role = "Parameter";
            if (param.eContainmentFeature() != null) {
                String featureName = param.eContainmentFeature().getName();
                if ("input".equals(featureName)) {
                    role = "Input";
                } else if ("output".equals(featureName)) {
                    role = "Output";
                } else if ("faults".equals(featureName)) {
                    role = "Fault";
                }
            }
            if (!targetFqn.isEmpty()) {
                return role + " : " + targetFqn;
            }
            return role;
        }

        // Handle Access - show target TransferObjectType FQN
        if (element instanceof Access) {
            Access acc = (Access) element;
            String name = acc.getName();
            if (name != null && !name.isEmpty()) {
                if (acc.getTarget() != null) {
                    String targetFqn = getFullyQualifiedName(
                        (NamedElement) acc.getTarget()
                    );
                    return name + " -> " + targetFqn;
                }
                return name + " : Access";
            }
            return "Access";
        }

        // Handle MenuItemAccess - show target via access reference
        if (element instanceof MenuItemAccess) {
            MenuItemAccess mia = (MenuItemAccess) element;
            String name = mia.getName();
            if (name != null && !name.isEmpty()) {
                Access acc = mia.getAccess();
                if (acc != null && acc.getTarget() != null) {
                    String targetFqn = getFullyQualifiedName(
                        (NamedElement) acc.getTarget()
                    );
                    return name + " -> " + targetFqn;
                }
                return name + " : Menu Item Access";
            }
            return "Menu Item Access";
        }

        // Handle OperationForm - show operation name and parent context
        if (element instanceof OperationForm) {
            OperationForm opForm = (OperationForm) element;
            String opName = opForm.getOperation();
            if (opName == null || opName.isEmpty()) {
                opName = opForm.getName();
            }
            if (opName == null || opName.isEmpty()) {
                opName = "Operation Form";
            }
            // Show parent container in label
            org.eclipse.emf.ecore.EObject parent = opForm.eContainer();
            if (parent instanceof ActionGroup) {
                String agName = ((ActionGroup) parent).getName();
                if (agName != null && !agName.isEmpty()) {
                    return opName + "() in " + agName;
                }
            } else if (parent instanceof NamedElement) {
                String parentName = ((NamedElement) parent).getName();
                if (parentName != null && !parentName.isEmpty()) {
                    return opName + "() in " + parentName;
                }
            }
            return opName + "() : " + typeName;
        }

        // Handle NamedElement
        if (element instanceof NamedElement) {
            NamedElement named = (NamedElement) element;
            String name = named.getName();
            if (name != null && !name.isEmpty()) {
                return name + " : " + typeName;
            }
            return typeName;
        }

        // Handle DataFeatureReference
        if (element instanceof DataFeatureReference) {
            DataFeatureReference ref = (DataFeatureReference) element;
            if (ref.getMember() != null && ref.getMember().getName() != null) {
                String prefix = "";
                if (ref.getMember() instanceof DataMember) {
                    DataMember dm = (DataMember) ref.getMember();
                    if (dm.getMemberType() == MemberType.DERIVED) {
                        prefix = "/";
                    }
                }
                return prefix + ref.getMember().getName() + " : " + typeName;
            }
            return typeName;
        }

        // Handle RelationFeatureReference
        if (element instanceof RelationFeatureReference) {
            RelationFeatureReference ref = (RelationFeatureReference) element;
            if (ref.getMember() != null && ref.getMember().getName() != null) {
                String prefix = "";
                if (ref.getMember().getMemberType() == MemberType.DERIVED) {
                    prefix = "/";
                }
                return prefix + ref.getMember().getName() + " : " + typeName;
            }
            return typeName;
        }

        // Handle OperationReference
        if (element instanceof OperationReference) {
            OperationReference ref = (OperationReference) element;
            if (ref.getMember() != null && ref.getMember().getName() != null) {
                return ref.getMember().getName() + " : " + typeName;
            }
            return typeName;
        }

        // Handle Annotation
        if (element instanceof Annotation) {
            Annotation ann = (Annotation) element;
            String name = ann.getName();
            if (name != null && !name.isEmpty()) {
                return name + " : " + typeName;
            }
            return typeName;
        }

        // Handle Mapping
        if (element instanceof Mapping) {
            Mapping mapping = (Mapping) element;
            if (
                mapping.getTarget() != null &&
                mapping.getTarget().getName() != null
            ) {
                return mapping.getTarget().getName() + " : " + typeName;
            }
            return typeName;
        }

        return typeName;
    }

    @Override
    public StyledString getStyledText(Object element) {
        debug("getStyledText called for: " + element.getClass().getName());
        Object unwrapped = unwrap(element);
        debug(
            "  unwrapped to: " +
                (unwrapped != null ? unwrapped.getClass().getName() : "null")
        );

        // Build label for TwoWayRelationMember with partner FQN
        if (unwrapped instanceof TwoWayRelationMember) {
            TwoWayRelationMember twm = (TwoWayRelationMember) unwrapped;
            String name = twm.getName();
            if (name != null && !name.isEmpty()) {
                String prefix = "";
                if (twm.getMemberType() == MemberType.DERIVED) {
                    prefix = "/";
                }
                TwoWayRelationMember partner = twm.getPartner();
                if (partner != null && partner.getName() != null) {
                    String partnerFqn =
                        getFullyQualifiedName(
                            (NamedElement) partner.eContainer()
                        ) +
                        "." +
                        partner.getName();
                    StyledString s = new StyledString();
                    s.append(prefix + name, BOLD_STYLER);
                    s.append(" <-> " + partnerFqn);
                    return s;
                }
                if (twm.getTarget() != null) {
                    String targetFqn = getFullyQualifiedName(
                        (NamedElement) twm.getTarget()
                    );
                    StyledString s = new StyledString();
                    s.append(prefix + name, BOLD_STYLER);
                    s.append(" <-> " + targetFqn);
                    return s;
                }
            }
        }

        // Build label for RelationColumn: Label ► relationName : Relation Column
        if (unwrapped instanceof RelationColumn) {
            RelationColumn rc = (RelationColumn) unwrapped;
            StyledString s = new StyledString();
            String label = rc.getLabel();
            String featureName = rc.getName();
            if (label != null && !label.isEmpty()) {
                s.append(label, BOLD_STYLER);
                s.append(" \u25B6 ");
            }
            if (featureName != null && !featureName.isEmpty()) {
                s.append(featureName);
            }
            // Show the target type from the relation feature
            if (
                rc.getRelationFeature() != null &&
                rc.getRelationFeature().getMember() != null &&
                rc.getRelationFeature().getMember().getTarget() != null
            ) {
                s.append(
                    " : " +
                        rc.getRelationFeature()
                            .getMember()
                            .getTarget()
                            .getName()
                );
            }
            if (s.length() == 0) {
                s.append("RelationColumn", BOLD_STYLER);
            }
            return s;
        }

        // Build label for DataColumn: Label ► featureName : TypeName
        if (unwrapped instanceof DataColumn) {
            DataColumn dc = (DataColumn) unwrapped;
            StyledString s = new StyledString();
            String label = dc.getLabel();
            String featureName = dc.getName();
            if (label != null && !label.isEmpty()) {
                s.append(label, BOLD_STYLER);
                s.append(" \u25B6 ");
            }
            if (featureName != null && !featureName.isEmpty()) {
                s.append(featureName);
            }
            // Show data type from the referenced data feature
            if (
                dc.getDataFeature() != null &&
                dc.getDataFeature().getMember() != null
            ) {
                DataMember dm = dc.getDataFeature().getMember();
                if (
                    dm.getDataType() != null &&
                    dm.getDataType().getName() != null
                ) {
                    s.append(" : " + dm.getDataType().getName());
                }
            }
            if (s.length() == 0) {
                s.append("DataColumn", BOLD_STYLER);
            }
            return s;
        }

        // Build label for DataFilter: Label ► featureName : TypeName
        if (unwrapped instanceof DataFilter) {
            DataFilter df = (DataFilter) unwrapped;
            StyledString s = new StyledString();
            String label = df.getLabel();
            String featureName = df.getName();
            if (label != null && !label.isEmpty()) {
                s.append(label, BOLD_STYLER);
                s.append(" \u25B6 ");
            }
            if (featureName != null && !featureName.isEmpty()) {
                s.append(featureName);
            }
            // Show data type from the referenced data feature
            if (
                df.getDataFeature() != null &&
                df.getDataFeature().getMember() != null
            ) {
                DataMember dm = df.getDataFeature().getMember();
                if (
                    dm.getDataType() != null &&
                    dm.getDataType().getName() != null
                ) {
                    s.append(" : " + dm.getDataType().getName());
                }
            }
            if (s.length() == 0) {
                s.append("DataFilter", BOLD_STYLER);
            }
            return s;
        }

        // Build label for OneWayRelationMember with target FQN
        if (unwrapped instanceof OneWayRelationMember) {
            OneWayRelationMember owm = (OneWayRelationMember) unwrapped;
            String name = owm.getName();
            if (name != null && !name.isEmpty()) {
                String prefix = "";
                if (owm.getMemberType() == MemberType.DERIVED) {
                    prefix = "/";
                }
                if (owm.getTarget() != null) {
                    String targetFqn = getFullyQualifiedName(
                        (NamedElement) owm.getTarget()
                    );
                    StyledString s = new StyledString();
                    s.append(prefix + name);
                    s.append(" -> " + targetFqn);
                    return s;
                }
            }
        }

        String text = getText(element);
        if (text == null || text.isEmpty()) {
            text = element.getClass().getSimpleName();
        }
        StyledString styledString = new StyledString();

        // Apply bold styling for specific element types
        if (shouldBeBold(unwrapped)) {
            // For elements with " : ", " -> ", or " <-> ", only make the name part bold
            int separatorIndex = text.indexOf(" : ");
            if (separatorIndex == -1) {
                separatorIndex = text.indexOf(" -> ");
            }
            if (separatorIndex == -1) {
                separatorIndex = text.indexOf(" <-> ");
            }

            if (separatorIndex > 0) {
                styledString.append(
                    text.substring(0, separatorIndex),
                    BOLD_STYLER
                );
                styledString.append(text.substring(separatorIndex));
            } else {
                styledString.append(text, BOLD_STYLER);
            }
        } else {
            styledString.append(text);
        }

        return styledString;
    }

    /**
     * Determines if an element's label should be displayed in bold.
     */
    private boolean shouldBeBold(Object element) {
        if (element == null) {
            return false;
        }
        return (
            element instanceof EntityType ||
            element instanceof TransferObjectType ||
            element instanceof ActorType ||
            element instanceof EnumerationType ||
            element instanceof Primitive ||
            element instanceof Package ||
            element instanceof TransferObjectView ||
            element instanceof TransferObjectForm ||
            element instanceof TransferObjectTable ||
            element instanceof Access ||
            element instanceof MenuItemAccess ||
            element instanceof VirtualFolderNode
        );
    }

    /**
     * Unwraps an element if it's wrapped by an adapter or wrapper class.
     * This handles cases where Sirius wraps model elements.
     */
    private Object unwrap(Object element) {
        if (element == null) {
            return null;
        }

        // If already an ESM type, return as-is
        if (
            element instanceof EntityType ||
            element instanceof TransferObjectType ||
            element instanceof ActorType ||
            element instanceof EnumerationType ||
            element instanceof Primitive ||
            element instanceof Package ||
            element instanceof TransferObjectView ||
            element instanceof TransferObjectForm ||
            element instanceof TransferObjectTable ||
            element instanceof VirtualFolderNode
        ) {
            return element;
        }

        // Try to get the underlying EObject via IAdaptable
        if (element instanceof org.eclipse.core.runtime.IAdaptable) {
            Object adapted = (
                (org.eclipse.core.runtime.IAdaptable) element
            ).getAdapter(org.eclipse.emf.ecore.EObject.class);
            if (adapted != null) {
                debug(
                    "  -> Adapted via IAdaptable to: " +
                        adapted.getClass().getName()
                );
                return adapted;
            }
        }

        // Try Platform adapter manager
        Object adapted =
            org.eclipse.core.runtime.Platform.getAdapterManager().getAdapter(
                element,
                org.eclipse.emf.ecore.EObject.class
            );
        if (adapted != null) {
            debug(
                "  -> Adapted via Platform to: " + adapted.getClass().getName()
            );
            return adapted;
        }

        return element;
    }

    /**
     * Gets the fully qualified name of a NamedElement by traversing its package hierarchy.
     * Excludes the model name - only includes package hierarchy.
     */
    private String getFullyQualifiedName(NamedElement element) {
        if (element == null) {
            return "";
        }

        StringBuilder fqn = new StringBuilder();
        fqn.append(element.getName() != null ? element.getName() : "");

        // Traverse up the containment hierarchy to build FQN (excluding Model)
        org.eclipse.emf.ecore.EObject container = element.eContainer();
        while (container != null) {
            if (container instanceof Package) {
                Package pkg = (Package) container;
                if (pkg.getName() != null && !pkg.getName().isEmpty()) {
                    fqn.insert(0, pkg.getName() + "::");
                }
            }
            // Stop at Model - don't include model name in FQN
            if (container instanceof Model) {
                break;
            }
            container = container.eContainer();
        }

        return fqn.toString();
    }

    private String getIconPath(Object element) {
        // Handle virtual folder nodes
        if (element instanceof VirtualFolderNode) {
            return ((VirtualFolderNode) element).getIconPath();
        }

        // Model and Namespace elements
        if (element instanceof Model) {
            return "icons/package.png";
        }
        if (element instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
            return "icons/package.png";
        }

        // Structure elements
        if (element instanceof EntityType) {
            return "icons/entity.png";
        }
        if (element instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) element;
            if (tot.getMapping() != null) {
                return "icons/mappedtransferobject.png";
            }
            return "icons/unmappedtransferobject.png";
        }
        if (element instanceof Mapping) {
            return "icons/mapping.png";
        }
        if (element instanceof DataMember) {
            DataMember dm = (DataMember) element;
            if (dm.getMemberType() == MemberType.DERIVED || dm.isIsQuery()) {
                return "icons/attribute_ro.png";
            }
            return "icons/attribute.png";
        }
        if (element instanceof OneWayRelationMember) {
            OneWayRelationMember rel = (OneWayRelationMember) element;
            if (rel.getMemberType() == MemberType.DERIVED) {
                if (rel.isAggregation()) {
                    return "icons/derived-aggregation.png";
                }
                return "icons/derived-association.png";
            }
            return "icons/one-to-one-1-dir.png";
        }
        if (element instanceof TwoWayRelationMember) {
            TwoWayRelationMember rel = (TwoWayRelationMember) element;
            if (rel.getMemberType() == MemberType.DERIVED) {
                if (rel.isAggregation()) {
                    return "icons/derived-aggregation.png";
                }
                return "icons/derived-association.png";
            }
            return "icons/one-to-one-2-dir.png";
        }
        if (element instanceof EnumerationType) {
            return "icons/enum.gif";
        }
        if (element instanceof Primitive) {
            return "icons/datatype.gif";
        }
        if (element instanceof EnumerationMember) {
            return "icons/literal.gif";
        }

        // Parameter elements (must be before Operation since Parameter is a containment child)
        if (element instanceof Parameter) {
            Parameter param = (Parameter) element;
            if (param.eContainmentFeature() != null) {
                String featureName = param.eContainmentFeature().getName();
                if ("input".equals(featureName)) {
                    return "icons/form.png";
                } else if ("output".equals(featureName)) {
                    return "icons/function.png";
                } else if ("faults".equals(featureName)) {
                    return "icons/delete.gif";
                }
            }
            return "icons/data.gif";
        }

        // Operation elements - icon based on operationType
        if (element instanceof Operation) {
            Operation op = (Operation) element;
            if (
                op.isInitializer() ||
                op.getOperationType() == OperationType.INITIALIZER
            ) {
                return "icons/initializer.gif";
            }
            if (op.getOperationType() == OperationType.STATIC) {
                return "icons/action.png";
            }
            if (op.getOutput() != null) {
                return "icons/function.png";
            }
            return "icons/action.png";
        }

        // UI elements
        if (element instanceof TransferObjectView) {
            return "icons/view.gif";
        }
        if (element instanceof TransferObjectForm) {
            return "icons/form.png";
        }
        if (element instanceof TransferObjectTable) {
            return "icons/table.gif";
        }
        if (element instanceof RelationColumn) {
            return "icons/one-to-one-1-dir.png";
        }
        if (element instanceof DataColumn) {
            return "icons/column.gif";
        }
        if (element instanceof DataField) {
            return "icons/datafield.gif";
        }
        if (element instanceof OperationForm) {
            return "icons/operationform.gif";
        }
        if (element instanceof TabularReferenceField) {
            return "icons/referencefield.gif";
        }
        if (element instanceof Group) {
            return "icons/group.gif";
        }
        if (element instanceof TabBar) {
            return "icons/tabbar.gif";
        }
        if (element instanceof Stepper) {
            return "icons/stepper.gif";
        }
        if (element instanceof TextField) {
            return "icons/text.gif";
        }
        if (element instanceof ActionButton) {
            return "icons/button.gif";
        }
        if (element instanceof ActionGroup) {
            return "icons/action_group.gif";
        }
        if (element instanceof Divider) {
            return "icons/divider.png";
        }
        if (element instanceof Placeholder) {
            return "icons/placeholder.gif";
        }
        if (element instanceof Icon) {
            return "icons/icon.gif";
        }

        // Access point elements
        if (element instanceof ActorType) {
            return "icons/actor.png";
        }
        if (element instanceof Access) {
            return "icons/accesspoint.png";
        }
        if (element instanceof MenuItemAccess) {
            return "icons/menu_item.gif";
        }

        // Measure elements
        if (element instanceof Measure) {
            return "icons/datatype.gif";
        }
        if (element instanceof Unit) {
            return "icons/literal.gif";
        }

        // Reference elements
        if (element instanceof DataFeatureReference) {
            DataFeatureReference ref = (DataFeatureReference) element;
            if (ref.getMember() instanceof DataMember) {
                DataMember dm = (DataMember) ref.getMember();
                if (
                    dm.getMemberType() == MemberType.DERIVED || dm.isIsQuery()
                ) {
                    return "icons/attribute_ro.png";
                }
            }
            return "icons/attribute.png";
        }
        if (element instanceof RelationFeatureReference) {
            RelationFeatureReference ref = (RelationFeatureReference) element;
            RelationFeature member = ref.getMember();
            if (
                member != null && member.getMemberType() == MemberType.DERIVED
            ) {
                // Use derived icons based on aggregation/association
                if (member.isAggregation()) {
                    return "icons/derived-aggregation.png";
                }
                return "icons/derived-association.png";
            }
            if (member instanceof TwoWayRelationMember) {
                return "icons/one-to-one-2-dir.png";
            }
            return "icons/one-to-one-1-dir.png";
        }
        if (element instanceof OperationReference) {
            OperationReference ref = (OperationReference) element;
            if (
                ref.getMember() != null && ref.getMember().getOutput() != null
            ) {
                return "icons/function.png";
            }
            return "icons/action.png";
        }

        // Annotation
        if (element instanceof Annotation) {
            return "icons/data.gif";
        }

        return null;
    }

    @Override
    public void addListener(ILabelProviderListener listener) {
        // Not needed
    }

    @Override
    public void dispose() {
        // Nothing to dispose
    }

    @Override
    public boolean isLabelProperty(Object element, String property) {
        return false;
    }

    @Override
    public void removeListener(ILabelProviderListener listener) {
        // Not needed
    }
}
