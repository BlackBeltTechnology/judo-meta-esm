package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.*;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for TransferObjectType from transferObjectType.evl
 * Total: 16 rules (13 constraints + 3 critiques)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TransferObjectType.class
)
public class TransferObjectTypeValidations {

    // Constraint names
    public static final String CONSTRAINT_TARGET_OF_MAPPING_MUST_BE_ENTITY_TYPE =
        "TargetOfMappingMustBeEntityType";
    public static final String CONSTRAINT_INHERITED_STATIC_OPERATION_PARAMETERS_ARE_VALID =
        "InheritedStaticOperationParametersAreValid";
    public static final String CONSTRAINT_INHERITED_NON_STATIC_OPERATION_PARAMETERS_ARE_VALID =
        "InheritedNonStaticOperationParametersAreValid";
    public static final String CONSTRAINT_INHERITED_STATIC_AND_NON_STATIC_OPERATION_NAMES_ARE_UNIQUE =
        "InheritedStaticAndNonStaticOperationNamesAreUnique";
    public static final String CONSTRAINT_NEED_TO_OVERRIDE_MULTIPLE_NON_STATIC_OPERATION_IMPLEMENTATIONS =
        "NeedToOverrideMultipleNonStaticOperationImplementations";
    public static final String CONSTRAINT_NEED_TO_OVERRIDE_MULTIPLE_STATIC_OPERATION_IMPLEMENTATIONS =
        "NeedToOverrideMultipleStaticOperationImplementations";
    public static final String CONSTRAINT_ALL_REQUIRED_FEATURES_HAVE_BINDING_IF_CREATABLE =
        "AllRequiredFeaturesHaveBindingIfCreatable";
    public static final String CONSTRAINT_VIEW_IS_DEFINED_IF_OUTPUT_TYPE =
        "ViewIsDefinedIfOutputType";
    public static final String CONSTRAINT_TABLE_IS_DEFINED_IF_OUTPUT_TYPE =
        "TableIsDefinedIfOutputType";
    public static final String CONSTRAINT_TABLE_IS_DEFINED_IF_INPUT_TYPE =
        "TableIsDefinedIfInputType";
    public static final String CONSTRAINT_FORM_IS_DEFINED_IF_INPUT_TYPE =
        "FormIsDefinedIfInputType";
    public static final String CONSTRAINT_REQUIRED_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE =
        "RequiredAbstractTypeHasNonAbstractSubType";

    // Critique names
    public static final String CRITIQUE_TRANSFER_OBJECT_TYPE_NAMES_ARE_UNIQUE =
        "TransferObjectTypeNamesAreUnique";
    public static final String CRITIQUE_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE =
        "AbstractTypeHasNonAbstractSubType";
    public static final String CRITIQUE_QUERY_PARAMETER_TYPE_SHOULD_BE_FLAT =
        "QueryParameterTypeShouldBeFlat";

    // Guard method names
    public static final String GUARD_TRANSFER_OBJECT_TYPE_NAMES_ARE_UNIQUE =
        "guardTransferObjectTypeNamesAreUnique";
    public static final String GUARD_TARGET_OF_MAPPING_MUST_BE_ENTITY_TYPE =
        "guardTargetOfMappingMustBeEntityType";
    public static final String GUARD_NEED_TO_OVERRIDE_MULTIPLE_NON_STATIC_OPERATION_IMPLEMENTATIONS =
        "guardNeedToOverrideMultipleNonStaticOperationImplementations";
    public static final String GUARD_NEED_TO_OVERRIDE_MULTIPLE_STATIC_OPERATION_IMPLEMENTATIONS =
        "guardNeedToOverrideMultipleStaticOperationImplementations";
    public static final String GUARD_ALL_REQUIRED_FEATURES_HAVE_BINDING_IF_CREATABLE =
        "guardAllRequiredFeaturesHaveBindingIfCreatable";
    public static final String GUARD_VIEW_IS_DEFINED_IF_OUTPUT_TYPE =
        "guardViewIsDefinedIfOutputType";
    public static final String GUARD_TABLE_IS_DEFINED_IF_OUTPUT_TYPE =
        "guardTableIsDefinedIfOutputType";
    public static final String GUARD_TABLE_IS_DEFINED_IF_INPUT_TYPE =
        "guardTableIsDefinedIfInputType";
    public static final String GUARD_FORM_IS_DEFINED_IF_INPUT_TYPE =
        "guardFormIsDefinedIfInputType";
    public static final String GUARD_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE =
        "guardAbstractTypeHasNonAbstractSubType";
    public static final String GUARD_REQUIRED_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE =
        "guardRequiredAbstractTypeHasNonAbstractSubType";
    public static final String GUARD_QUERY_PARAMETER_TYPE_SHOULD_BE_FLAT =
        "guardQueryParameterTypeShouldBeFlat";

    /**
     * Helper method to get all TransferObjectTypes from the resource set using cached retrieval.
     */
    private Collection<TransferObjectType> getAllTransferObjectTypes(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(
            ctx.getResourceSet(),
            TransferObjectType.class
        );
    }

    /**
     * Helper method to get all OneWayRelationMembers from the resource set using cached retrieval.
     */
    private Collection<OneWayRelationMember> getAllOneWayRelationMembers(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(
            ctx.getResourceSet(),
            OneWayRelationMember.class
        );
    }

    /**
     * Helper method to get all Accesses from the resource set using cached retrieval.
     */
    private Collection<Access> getAllAccesses(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), Access.class);
    }

    /**
     * Helper method to get all DataMembers from the resource set using cached retrieval.
     */
    private Collection<DataMember> getAllDataMembers(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), DataMember.class);
    }

    /**
     * Helper method to get all StaticNavigations from the resource set using cached retrieval.
     */
    private Collection<StaticNavigation> getAllStaticNavigations(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(
            ctx.getResourceSet(),
            StaticNavigation.class
        );
    }

    /**
     * Helper method to get all StaticData from the resource set using cached retrieval.
     */
    private Collection<StaticData> getAllStaticData(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), StaticData.class);
    }

    // ==================== Name Uniqueness ====================

    public boolean guardTransferObjectTypeNamesAreUnique(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return (
            !(self instanceof EntityType) &&
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_IS_UNIQUE_IN_ITS_CONTAINER
            )
        );
    }

    @Critique(
        name = CRITIQUE_TRANSFER_OBJECT_TYPE_NAMES_ARE_UNIQUE,
        message = "There are two or more transfer object types of the same name"
    )
    @Guard(method = GUARD_TRANSFER_OBJECT_TYPE_NAMES_ARE_UNIQUE)
    public ValidationRule transferObjectTypeNamesAreUnique() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all TransferObjectTypes from the model (excluding EntityTypes)
            List<TransferObjectType> allTransferObjectTypes =
                getAllTransferObjectTypes(ctx)
                    .stream()
                    .filter(t -> !(t instanceof EntityType))
                    .filter(t -> t != self)
                    .collect(Collectors.toList());

            boolean hasDuplicate = allTransferObjectTypes
                .stream()
                .anyMatch(
                    t ->
                        t.getName() != null &&
                        t.getName().equalsIgnoreCase(self.getName())
                );

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "There are two or more transfer object types of the same name: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Mapping Validation ====================

    public boolean guardTargetOfMappingMustBeEntityType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return self.getMapping() != null;
    }

    @Constraint(
        name = CONSTRAINT_TARGET_OF_MAPPING_MUST_BE_ENTITY_TYPE,
        message = "Target of transfer object type mapping must be entity type"
    )
    @Guard(method = GUARD_TARGET_OF_MAPPING_MUST_BE_ENTITY_TYPE)
    public ValidationRule targetOfMappingMustBeEntityType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (!(self.getMapping().getTarget() instanceof EntityType)) {
                return ValidationResult.fail(
                    "Target of transfer object type (" +
                        self.getName() +
                        ") mapping must be entity type"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Inherited Operation Parameter Validations ====================

    @Constraint(
        name = CONSTRAINT_INHERITED_STATIC_OPERATION_PARAMETERS_ARE_VALID,
        message = "Inherited static operations must have the same parameters"
    )
    public ValidationRule inheritedStaticOperationParametersAreValid() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all inherited static operations
            List<Operation> staticOperations = EsmUtils.getAllSuperTypes(self)
                .stream()
                .filter(TransferObjectType.class::isInstance)
                .map(TransferObjectType.class::cast)
                .flatMap(s -> s.getOperations().stream())
                .filter(o -> o.getOperationType() == OperationType.STATIC)
                .collect(Collectors.toList());

            // Check if any operations with the same name have incompatible parameters using Stream
            boolean hasIncompatibleParams = staticOperations
                .stream()
                .anyMatch(op ->
                    staticOperations
                        .stream()
                        .anyMatch(
                            other ->
                                op != other &&
                                op.getName() != null &&
                                op
                                    .getName()
                                    .equalsIgnoreCase(other.getName()) &&
                                !EsmUtils.parametersAreCompatible(op, other)
                        )
                );

            if (hasIncompatibleParams) {
                return ValidationResult.fail(
                    "Inherited static operations of " +
                        self.getName() +
                        " must have the same parameters."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_INHERITED_NON_STATIC_OPERATION_PARAMETERS_ARE_VALID,
        message = "Inherited operations must have the same parameters"
    )
    public ValidationRule inheritedNonStaticOperationParametersAreValid() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all inherited non-static operations
            List<Operation> nonStaticOperations = EsmUtils.getAllSuperTypes(
                self
            )
                .stream()
                .filter(TransferObjectType.class::isInstance)
                .map(TransferObjectType.class::cast)
                .flatMap(s -> s.getOperations().stream())
                .filter(o -> o.getOperationType() != OperationType.STATIC)
                .collect(Collectors.toList());

            // Check if any operations with the same name have incompatible parameters using Stream
            boolean hasIncompatibleParams = nonStaticOperations
                .stream()
                .anyMatch(op ->
                    nonStaticOperations
                        .stream()
                        .anyMatch(
                            other ->
                                op != other &&
                                op.getName() != null &&
                                op
                                    .getName()
                                    .equalsIgnoreCase(other.getName()) &&
                                !EsmUtils.parametersAreCompatible(op, other)
                        )
                );

            if (hasIncompatibleParams) {
                return ValidationResult.fail(
                    "Inherited operations of " +
                        self.getName() +
                        " must have the same parameters."
                );
            }

            return ValidationResult.pass();
        };
    }

    @Constraint(
        name = CONSTRAINT_INHERITED_STATIC_AND_NON_STATIC_OPERATION_NAMES_ARE_UNIQUE,
        message = "Transfer object type is inheriting static and non static operations of the same name"
    )
    public ValidationRule inheritedStaticAndNonStaticOperationNamesAreUnique() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            Set<String> staticOpNames =
                EsmUtils.getInheritedStaticOperationNames(self);
            Set<String> nonStaticOpNames =
                EsmUtils.getInheritedNonStaticOperationNames(self);

            boolean hasConflict = staticOpNames
                .stream()
                .anyMatch(name ->
                    nonStaticOpNames
                        .stream()
                        .anyMatch(other -> name.equalsIgnoreCase(other))
                );

            if (hasConflict) {
                return ValidationResult.fail(
                    self.getName() +
                        " is inheriting static and non static operations of the same name."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Multiple Inheritance Override Requirements ====================

    public boolean guardNeedToOverrideMultipleNonStaticOperationImplementations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        if (
            !ctx.satisfies(
                element,
                ClassValidations.CONSTRAINT_INHERITANCE_IS_NOT_RECURSIVE
            )
        ) {
            return false;
        }

        // Check that all super types satisfy this constraint
        return EsmUtils.getAllSuperTypes(self)
            .stream()
            .filter(s -> s != self)
            .allMatch(s ->
                ctx.satisfies(
                    s,
                    CONSTRAINT_NEED_TO_OVERRIDE_MULTIPLE_NON_STATIC_OPERATION_IMPLEMENTATIONS
                )
            );
    }

    @Constraint(
        name = CONSTRAINT_NEED_TO_OVERRIDE_MULTIPLE_NON_STATIC_OPERATION_IMPLEMENTATIONS,
        message = "Operations must be implemented, because more than one implementations of the same operations are inherited"
    )
    @Guard(
        method = GUARD_NEED_TO_OVERRIDE_MULTIPLE_NON_STATIC_OPERATION_IMPLEMENTATIONS
    )
    public ValidationRule needToOverrideMultipleNonStaticOperationImplementations() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            List<String> multipleInherited =
                EsmUtils.getAllMultipleInheritedOperationsWithoutImplementation(
                    self
                );

            if (!multipleInherited.isEmpty()) {
                return ValidationResult.fail(
                    "Operations in " +
                        self.getName() +
                        " must be implemented, because more than one implementations of the same operations are inherited: " +
                        String.join(", ", multipleInherited)
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardNeedToOverrideMultipleStaticOperationImplementations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        if (
            !ctx.satisfies(
                element,
                ClassValidations.CONSTRAINT_INHERITANCE_IS_NOT_RECURSIVE
            )
        ) {
            return false;
        }

        // Check that all super types satisfy this constraint
        return EsmUtils.getAllSuperTypes(self)
            .stream()
            .filter(s -> s != self)
            .allMatch(s ->
                ctx.satisfies(
                    s,
                    CONSTRAINT_NEED_TO_OVERRIDE_MULTIPLE_STATIC_OPERATION_IMPLEMENTATIONS
                )
            );
    }

    @Constraint(
        name = CONSTRAINT_NEED_TO_OVERRIDE_MULTIPLE_STATIC_OPERATION_IMPLEMENTATIONS,
        message = "Static operations must be implemented, because more than one implementations of the same operations are inherited"
    )
    @Guard(
        method = GUARD_NEED_TO_OVERRIDE_MULTIPLE_STATIC_OPERATION_IMPLEMENTATIONS
    )
    public ValidationRule needToOverrideMultipleStaticOperationImplementations() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            // Get all static operation names from super types
            Set<String> staticOpNames = EsmUtils.getAllSuperTypes(self)
                .stream()
                .filter(TransferObjectType.class::isInstance)
                .map(TransferObjectType.class::cast)
                .flatMap(s -> s.getOperations().stream())
                .filter(o -> o.getOperationType() == OperationType.STATIC)
                .map(o -> o.getName().toLowerCase())
                .collect(Collectors.toSet());

            // Check if any operation name needs to be overridden but isn't using Stream
            boolean needsOverride = staticOpNames
                .stream()
                .anyMatch(opName -> {
                    List<Operation> inheritedOps =
                        EsmUtils.getInheritedStaticOperationsByName(
                            self,
                            opName
                        );

                    if (inheritedOps.size() > 1) {
                        // Check if self has an override
                        boolean hasOverride = self
                            .getOperations()
                            .stream()
                            .anyMatch(
                                o ->
                                    o.getName() != null &&
                                    o.getName().equalsIgnoreCase(opName) &&
                                    o.getOperationType() == OperationType.STATIC
                            );
                        return !hasOverride;
                    }
                    return false;
                });

            if (needsOverride) {
                return ValidationResult.fail(
                    "Static operations in " +
                        self.getName() +
                        " must be implemented, because more than one implementations of the same operations are inherited"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Required Feature Binding ====================

    public boolean guardAllRequiredFeaturesHaveBindingIfCreatable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        if (self instanceof EntityType) {
            return false;
        }

        // Check if used by create operation
        boolean usedByCreateRelation = getAllOneWayRelationMembers(ctx)
            .stream()
            .anyMatch(r -> r.isCreateAllowed() && r.getTarget() == self);

        boolean usedByCreateAccess = getAllAccesses(ctx)
            .stream()
            .anyMatch(a -> a.isCreateAllowed() && a.getTarget() == self);

        boolean usedByCreate = usedByCreateRelation || usedByCreateAccess;

        if (!usedByCreate) {
            return false;
        }

        // Check that all mapped relations have bindings
        boolean allMappedRelationsHaveBinding = EsmUtils.getAllRelationFeatures(
            self
        )
            .stream()
            .filter(r -> r.getMemberType() == MemberType.MAPPED)
            .allMatch(r ->
                ctx.satisfies(
                    r,
                    OneWayRelationMemberValidations.CONSTRAINT_BINDING_IS_SET_IF_MAPPED
                )
            );

        // Check that all mapped data members have bindings
        boolean allMappedDataMembersHaveBinding = EsmUtils.getAllDataMembers(
            self
        )
            .stream()
            .filter(d -> d.getMemberType() == MemberType.MAPPED)
            .allMatch(d ->
                ctx.satisfies(
                    d,
                    DataMemberValidations.CONSTRAINT_BINDING_IS_DEFINED_IF_MAPPED
                )
            );

        return allMappedRelationsHaveBinding && allMappedDataMembersHaveBinding;
    }

    @Constraint(
        name = CONSTRAINT_ALL_REQUIRED_FEATURES_HAVE_BINDING_IF_CREATABLE,
        message = "Transfer object type is used by create operation and excludes required features"
    )
    @Guard(method = GUARD_ALL_REQUIRED_FEATURES_HAVE_BINDING_IF_CREATABLE)
    public ValidationRule allRequiredFeaturesHaveBindingIfCreatable() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            Set<String> unboundRequired =
                EsmUtils.getUnboundRequiredFeaturesOfMappingTarget(self);

            if (!unboundRequired.isEmpty()) {
                return ValidationResult.fail(
                    self.getName() +
                        " is used by create operation and excludes required features: " +
                        String.join(", ", unboundRequired)
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== UI Type Validations ====================

    public boolean guardViewIsDefinedIfOutputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiOutputType(self);
    }

    @Constraint(
        name = CONSTRAINT_VIEW_IS_DEFINED_IF_OUTPUT_TYPE,
        message = "View must be defined, because it's used as an output type"
    )
    @Guard(method = GUARD_VIEW_IS_DEFINED_IF_OUTPUT_TYPE)
    public ValidationRule viewIsDefinedIfOutputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getView() == null) {
                return ValidationResult.fail(
                    "View of: " +
                        self.getName() +
                        " must be defined, because it's used as an output type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTableIsDefinedIfOutputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiOutputType(self);
    }

    @Constraint(
        name = CONSTRAINT_TABLE_IS_DEFINED_IF_OUTPUT_TYPE,
        message = "Table must be defined, because it's used as an output type"
    )
    @Guard(method = GUARD_TABLE_IS_DEFINED_IF_OUTPUT_TYPE)
    public ValidationRule tableIsDefinedIfOutputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getTable() == null) {
                return ValidationResult.fail(
                    "Table of: " +
                        self.getName() +
                        " must be defined, because it's used as an output type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardTableIsDefinedIfInputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiInputType(self);
    }

    @Constraint(
        name = CONSTRAINT_TABLE_IS_DEFINED_IF_INPUT_TYPE,
        message = "Table must be defined, because it's used as an input type"
    )
    @Guard(method = GUARD_TABLE_IS_DEFINED_IF_INPUT_TYPE)
    public ValidationRule tableIsDefinedIfInputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getTable() == null) {
                return ValidationResult.fail(
                    "Table of: " +
                        self.getName() +
                        " must be defined, because it's used as an input type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardFormIsDefinedIfInputType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return EsmUtils.isUiInputType(self);
    }

    @Constraint(
        name = CONSTRAINT_FORM_IS_DEFINED_IF_INPUT_TYPE,
        message = "Form must be defined, because it's used as an input type"
    )
    @Guard(method = GUARD_FORM_IS_DEFINED_IF_INPUT_TYPE)
    public ValidationRule formIsDefinedIfInputType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (self.getForm() == null) {
                return ValidationResult.fail(
                    "Form of: " +
                        self.getName() +
                        " must be defined, because it's used as an input type."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Abstract Type Validations ====================

    public boolean guardAbstractTypeHasNonAbstractSubType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return self.isAbstract();
    }

    @Critique(
        name = CRITIQUE_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE,
        message = "Abstract type should have a non abstract sub type"
    )
    @Guard(method = GUARD_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE)
    public ValidationRule abstractTypeHasNonAbstractSubType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            boolean hasNonAbstractSubType = self
                .getSubClasses()
                .stream()
                .anyMatch(c -> !c.isAbstract());

            if (!hasNonAbstractSubType) {
                return ValidationResult.fail(
                    "Abstract type: " +
                        self.getName() +
                        " should have a non abstract sub type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardRequiredAbstractTypeHasNonAbstractSubType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;
        return self.isAbstract() && EsmUtils.isTargetOfRequiredRelation(self);
    }

    @Constraint(
        name = CONSTRAINT_REQUIRED_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE,
        message = "Required abstract type must have a non abstract sub type"
    )
    @Guard(method = GUARD_REQUIRED_ABSTRACT_TYPE_HAS_NON_ABSTRACT_SUB_TYPE)
    public ValidationRule requiredAbstractTypeHasNonAbstractSubType() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            boolean hasNonAbstractSubType = self
                .getSubClasses()
                .stream()
                .anyMatch(c -> !c.isAbstract());

            if (!hasNonAbstractSubType) {
                return ValidationResult.fail(
                    "Required abstract type: " +
                        self.getName() +
                        " must have a non abstract sub type."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Query Parameter Type Validation ====================

    public boolean guardQueryParameterTypeShouldBeFlat(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectType self = (TransferObjectType) element;

        // Check if this transfer object type is used as input for any query feature
        boolean usedByDataMember = getAllDataMembers(ctx)
            .stream()
            .anyMatch(d -> d.getInput() == self);

        boolean usedByRelation = getAllOneWayRelationMembers(ctx)
            .stream()
            .anyMatch(r -> r.getInput() == self);

        boolean usedByAccess = getAllAccesses(ctx)
            .stream()
            .anyMatch(a -> a.getInput() == self);

        boolean usedByStaticNavigation = getAllStaticNavigations(ctx)
            .stream()
            .anyMatch(n -> n.getInput() == self);

        boolean usedByStaticData = getAllStaticData(ctx)
            .stream()
            .anyMatch(d -> d.getInput() == self);

        return (
            usedByDataMember ||
            usedByRelation ||
            usedByAccess ||
            usedByStaticNavigation ||
            usedByStaticData
        );
    }

    @Critique(
        name = CRITIQUE_QUERY_PARAMETER_TYPE_SHOULD_BE_FLAT,
        message = "Transfer object type should have no relations"
    )
    @Guard(method = GUARD_QUERY_PARAMETER_TYPE_SHOULD_BE_FLAT)
    public ValidationRule queryParameterTypeShouldBeFlat() {
        return (element, ctx) -> {
            TransferObjectType self = (TransferObjectType) element;

            if (!self.getRelations().isEmpty()) {
                return ValidationResult.fail(
                    "Transfer object type: " +
                        self.getName() +
                        " should have no relations."
                );
            }

            return ValidationResult.pass();
        };
    }
}
