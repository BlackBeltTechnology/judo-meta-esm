package hu.blackbelt.judo.meta.esm.validation.rules.structure;

/*-
 * #%L
 * Judo :: Esm :: Model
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

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.stream.Stream;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for DataMember.
 * Translated from: validations/structure/dataMember.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    DataMember.class
)
public class DataMemberValidations {

    // ==================== DERIVED Data Members ====================

    public boolean guardDerived(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataMember self = (DataMember) element;
        return (
            self.getMemberType() == MemberType.DERIVED &&
            ctx.satisfies(element, "NamedElementHasContainer")
        );
    }

    @Constraint(
        name = "GetterIsNotEmptyIfTypeIsDerived",
        message = "Getter of derived data member cannot be empty"
    )
    @Guard(method = "guardDerived")
    public ValidationRule getterIsNotEmptyIfTypeIsDerived() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            boolean hasGetter =
                self.getGetterExpression() != null &&
                self.getGetterExpression().trim().length() > 0;

            if (!hasGetter) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Getter of derived data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be empty."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Critique(
        name = "NotIdentifierIfTypeIsDerived",
        message = "Derived data member cannot be identifier"
    )
    @Guard(method = "guardDerived")
    public ValidationRule notIdentifierIfTypeIsDerived() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.isIdentifier()) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.warn(
                    "Derived data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be identifier."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardDerivedAndOwnerIsEntityType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataMember self = (DataMember) element;
        return (
            guardDerived(element, ctx) &&
            self.eContainer() instanceof EntityType
        );
    }

    @Critique(
        name = "BindingIsSelfIfDerivedAndOwnerIsEntityType",
        message = "Derived data member must bind itself"
    )
    @Guard(method = "guardDerivedAndOwnerIsEntityType")
    public ValidationRule bindingIsSelfIfDerivedAndOwnerIsEntityType() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.getBinding() == null || self.getBinding() != self) {
                EntityType container = (EntityType) self.eContainer();
                return ValidationResult.warn(
                    "Derived data member: " +
                        self.getName() +
                        " (in entity type: " +
                        container.getName() +
                        ") must bind itself."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "DerivedDataMemberCannotBeRequired",
        message = "Derived data member cannot be required"
    )
    @Guard(method = "guardDerived")
    public ValidationRule derivedDataMemberCannotBeRequired() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.isRequired()) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Derived data member: " +
                        self.getName() +
                        " in: " +
                        containerName +
                        " cannot be required."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== MAPPED Data Members ====================

    public boolean guardMapped(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataMember self = (DataMember) element;
        return (
            self.getMemberType() == MemberType.MAPPED &&
            ctx.satisfies(element, "NamedElementHasContainer")
        );
    }

    @Constraint(
        name = "ContainerIsNotEntityTypeIfMapped",
        message = "Entity type cannot contain mapped data member"
    )
    @Guard(method = "guardMapped")
    public ValidationRule containerIsNotEntityTypeIfMapped() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.eContainer() instanceof EntityType) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Entity type cannot contain mapped data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ")."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "NotIdentifierIfMapped",
        message = "Mapped data member cannot be identifier"
    )
    @Guard(method = "guardMapped")
    public ValidationRule notIdentifierIfMapped() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.isIdentifier()) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Mapped data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be identifier."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "BindingIsDefinedIfMapped",
        message = "Mapped data member must have binding"
    )
    @Guard(method = "guardMapped")
    public ValidationRule bindingIsDefinedIfMapped() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.getBinding() == null) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Mapped data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") must have binding."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardMappedWithBinding(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return (
            guardMapped(element, ctx) &&
            ctx.satisfies(element, "BindingIsDefinedIfMapped")
        );
    }

    @Constraint(
        name = "ContainerHasMappingIfMapped",
        message = "Container of mapped data member must have mapping"
    )
    @Guard(method = "guardMappedWithBinding")
    public ValidationRule containerHasMappingIfMapped() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            if (container.getMapping() == null) {
                return ValidationResult.fail(
                    "Container of mapped data member: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") must have mapping."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardMappedWithContainerMapping(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return (
            guardMappedWithBinding(element, ctx) &&
            ctx.satisfies(element, "ContainerHasMappingIfMapped")
        );
    }

    @Constraint(
        name = "BindingIsValid",
        message = "Binding of data member must match the container's mapping"
    )
    @Guard(method = "guardMappedWithContainerMapping")
    public ValidationRule bindingIsValid() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;
            TransferObjectType container =
                (TransferObjectType) self.eContainer();

            // Get all attributes from mapping target and its super types
            boolean bindingValid = Stream.concat(
                Stream.of(container.getMapping().getTarget()),
                EsmUtils.getAllSuperTypes(
                    container.getMapping().getTarget()
                ).stream()
            )
                .flatMap(t -> t.getAttributes().stream())
                .anyMatch(attr -> attr == self.getBinding());

            if (!bindingValid) {
                return ValidationResult.fail(
                    "Binding of data member: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") must match the container's mapping."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "BindingIsNotMappedByOtherMappedAttribute",
        message = "Binding is mapped by other mapped data members"
    )
    @Guard(method = "guardMappedWithContainerMapping")
    @Satisfies(constraints = "BindingIsValid")
    public ValidationRule bindingIsNotMappedByOtherMappedAttribute() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            boolean hasDuplicate = EsmUtils.getAllDataMembers(container)
                .stream()
                .filter(a -> a.getMemberType() == MemberType.MAPPED)
                .filter(a -> a != self)
                .anyMatch(
                    a ->
                        a.getBinding() != null &&
                        a.getBinding() == self.getBinding()
                );

            if (hasDuplicate) {
                String bindingContainerName = self
                            .getBinding()
                            .eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self
                              .getBinding()
                              .eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Binding: " +
                        self.getBinding().getName() +
                        " (in: " +
                        bindingContainerName +
                        ") of mapped data member: " +
                        self.getName() +
                        " (in: " +
                        container.getName() +
                        ") is mapped by other mapped data members."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "BindingDataTypeIsValid",
        message = "Data type of data member must match the data type of its binding"
    )
    @Guard(method = "guardMappedWithContainerMapping")
    @Satisfies(constraints = "BindingIsValid")
    public ValidationRule bindingDataTypeIsValid() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.getBinding().getDataType() != self.getDataType()) {
                return ValidationResult.fail(
                    "Data type of data member: " +
                        self.getName() +
                        " (in: " +
                        ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName() +
                        ") must match the data type of its binding: " +
                        self.getBinding().getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "MappedAttributeRequiredMatchesBindingRequired",
        message = "Required flag of data member must match the required flag of its binding"
    )
    @Guard(method = "guardMappedWithContainerMapping")
    @Satisfies(constraints = "BindingIsValid")
    public ValidationRule mappedAttributeRequiredMatchesBindingRequired() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.getBinding().isRequired() != self.isRequired()) {
                return ValidationResult.fail(
                    "Required flag of data member: " +
                        self.getName() +
                        " (in: " +
                        ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName() +
                        ") must match the required flag of its binding"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== STORED Data Members ====================

    public boolean guardStored(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataMember self = (DataMember) element;
        return (
            self.getMemberType() == MemberType.STORED &&
            ctx.satisfies(element, "NamedElementHasContainer")
        );
    }

    @Constraint(
        name = "ContainerIsEntityTypeIfStored",
        message = "Container of stored data member must be in entity type"
    )
    @Guard(method = "guardStored")
    public ValidationRule containerIsEntityTypeIfStored() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (!(self.eContainer() instanceof EntityType)) {
                return ValidationResult.fail(
                    "Container of stored data member: " +
                        self.getName() +
                        " must be in entity type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardStoredIdentifier(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataMember self = (DataMember) element;
        return (
            guardStored(element, ctx) &&
            ctx.satisfies(element, "ContainerIsEntityTypeIfStored") &&
            self.isIdentifier() &&
            self.getDataType() instanceof NumericType
        );
    }

    @Constraint(
        name = "IdentifierCannotBeNumberWithScale",
        message = "Identifier stored data member cannot be numeric type with scale"
    )
    @Guard(method = "guardStoredIdentifier")
    public ValidationRule identifierCannotBeNumberWithScale() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;
            NumericType numericType = (NumericType) self.getDataType();

            if (numericType.getScale() != 0) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Identifier stored data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be numeric type with scale."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardStoredInEntityType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return (
            guardStored(element, ctx) &&
            ctx.satisfies(element, "ContainerIsEntityTypeIfStored")
        );
    }

    @Critique(
        name = "BindingIsSelfIfStored",
        message = "Stored data member should bind itself"
    )
    @Guard(method = "guardStoredInEntityType")
    public ValidationRule bindingIsSelfIfStored() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.getBinding() == null || self.getBinding() != self) {
                String containerName =
                    ((EntityType) self.eContainer()).getName();
                return ValidationResult.warn(
                    "Stored data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") should bind itself."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== TRANSIENT Data Members ====================

    public boolean guardTransient(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        DataMember self = (DataMember) element;
        return (
            self.getMemberType() == MemberType.TRANSIENT &&
            ctx.satisfies(element, "NamedElementHasContainer")
        );
    }

    @Constraint(
        name = "ContainerIsNotEntityTypeIfTransient",
        message = "Container of transient data member cannot be entity type"
    )
    @Guard(method = "guardTransient")
    public ValidationRule containerIsNotEntityTypeIfTransient() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (
                !(self.eContainer() instanceof TransferObjectType) ||
                self.eContainer() instanceof EntityType
            ) {
                return ValidationResult.fail(
                    "Container of transient data member: " +
                        self.getName() +
                        " cannot be entity type."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = "NotIdentifierIfTransient",
        message = "Transient data member cannot be identifier"
    )
    @Guard(method = "guardTransient")
    public ValidationRule notIdentifierIfTransient() {
        return (element, ctx) -> {
            DataMember self = (DataMember) element;

            if (self.isIdentifier()) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Transient data member: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be identifier."
                );
            }

            return ValidationResult.pass();
        };
    }
}
