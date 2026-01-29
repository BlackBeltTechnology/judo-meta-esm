package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationReference;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.Placeholder;
import hu.blackbelt.judo.meta.esm.ui.Stepper;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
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

import org.eclipse.jface.viewers.ILabelProvider;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.swt.graphics.Image;

/**
 * Label provider for ESM model elements in the Model Explorer.
 * Provides labels and icons for virtual folder nodes and ESM elements.
 */
public class EsmNavigatorLabelProvider implements ILabelProvider {

    @Override
    public Image getImage(Object element) {
        String iconPath = getIconPath(element);
        if (iconPath != null) {
            return Activator.getDefault().getImage(iconPath);
        }
        return null;
    }

    @Override
    public String getText(Object element) {
        // Handle virtual folder nodes
        if (element instanceof VirtualFolderNode) {
            return ((VirtualFolderNode) element).getLabel();
        }

        // Get type name
        String typeName = element.getClass().getSimpleName();
        if (typeName.endsWith("Impl")) {
            typeName = typeName.substring(0, typeName.length() - 4);
        }
        typeName = typeName.replaceAll("([a-z])([A-Z])", "$1 $2");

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
                return ref.getMember().getName() + " : " + typeName;
            }
            return typeName;
        }

        // Handle RelationFeatureReference
        if (element instanceof RelationFeatureReference) {
            RelationFeatureReference ref = (RelationFeatureReference) element;
            if (ref.getMember() != null && ref.getMember().getName() != null) {
                return ref.getMember().getName() + " : " + typeName;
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
            if (dm.isIsQuery()) {
                return "icons/derivedattribute.gif";
            }
            return "icons/attribute.png";
        }
        if (element instanceof OneWayRelationMember) {
            return "icons/one-to-one-1-dir.png";
        }
        if (element instanceof TwoWayRelationMember) {
            return "icons/one-to-one-2-dir.png";
        }
        if (element instanceof EnumerationType) {
            return "icons/enum.gif";
        }
        if (element instanceof EnumerationMember) {
            return "icons/literal.gif";
        }

        // Operation elements
        if (element instanceof Operation) {
            Operation op = (Operation) element;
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

        // Measure elements
        if (element instanceof Measure) {
            return "icons/datatype.gif";
        }
        if (element instanceof Unit) {
            return "icons/literal.gif";
        }

        // Reference elements
        if (element instanceof DataFeatureReference) {
            return "icons/attribute.png";
        }
        if (element instanceof RelationFeatureReference) {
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
