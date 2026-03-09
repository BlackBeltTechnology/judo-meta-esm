package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for RelationFeature from relationFeature.evl
 * Includes 12 rules (11 constraints + 1 critique)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    RelationFeature.class
)
public class RelationFeatureValidations {

    // Constraint names
    public static final String CONSTRAINT_INHERITED_NAMES_AND_OWN_RELATION_NAME_ARE_UNIQUE =
        "InheritedNamesAndOwnRelationNameAreUnique";
    public static final String CONSTRAINT_RELATION_OF_ENTITY_TYPE_TARGETS_ENTITY_TYPE =
        "RelationOfEntityTypeTargetsEntityType";
    public static final String CONSTRAINT_RELATION_OF_TRANSFER_OBJECT_TYPE_TARGETS_TRANSFER_OBJECT_TYPE =
        "RelationOfTransferObjectTypeTargetsTransferObjectType";
    public static final String CONSTRAINT_REVERSE_CASCADE_DELETE_CARDINALITY_IS_VALID =
        "ReverseCascadeDeleteCardinalityIsValid";
    public static final String CONSTRAINT_REVERSE_CASCADE_DELETE_CONTAINER_IS_VALID =
        "ReverseCascadeDeleteContainerIsValid";
    public static final String CONSTRAINT_TARGET_IS_NOT_ABSTRACT =
        "TargetIsNotAbstract";
    public static final String CONSTRAINT_AGGREGATION_IF_CONTAINER_IS_UNMAPPED =
        "AggregationIfContainerIsUnmapped";
    public static final String CONSTRAINT_DERIVED_RANGE_HAS_RANGE_EXPRESSION =
        "DerivedRangeHasRangeExpression";
    public static final String CONSTRAINT_QUERY_MUST_BE_ASSOCIATION =
        "QueryMustBeAssociation";
    public static final String CONSTRAINT_RELATION_FEATURE_TARGET_MUST_BE_DEFINED =
        "RelationFeatureTargetMustBeDefined";

    // Critique names
    public static final String CRITIQUE_ANY_RANGE_IS_EXPOSED_BY_HUMAN_ACTOR =
        "AnyRangeIsExposedByHumanActor";

    // Guard method names
    public static final String GUARD_INHERITED_NAMES_AND_OWN_RELATION_NAME_ARE_UNIQUE =
        "guardInheritedNamesAndOwnRelationNameAreUnique";
    public static final String GUARD_RELATION_OF_ENTITY_TYPE_TARGETS_ENTITY_TYPE =
        "guardRelationOfEntityTypeTargetsEntityType";
    public static final String GUARD_RELATION_OF_TRANSFER_OBJECT_TYPE_TARGETS_TRANSFER_OBJECT_TYPE =
        "guardRelationOfTransferObjectTypeTargetsTransferObjectType";
    public static final String GUARD_REVERSE_CASCADE_DELETE_CARDINALITY_IS_VALID =
        "guardReverseCascadeDeleteCardinalityIsValid";
    public static final String GUARD_REVERSE_CASCADE_DELETE_CONTAINER_IS_VALID =
        "guardReverseCascadeDeleteContainerIsValid";
    public static final String GUARD_TARGET_IS_NOT_ABSTRACT =
        "guardTargetIsNotAbstract";
    public static final String GUARD_AGGREGATION_IF_CONTAINER_IS_UNMAPPED =
        "guardAggregationIfContainerIsUnmapped";
    public static final String GUARD_DERIVED_RANGE_HAS_RANGE_EXPRESSION =
        "guardDerivedRangeHasRangeExpression";
    public static final String GUARD_QUERY_MUST_BE_ASSOCIATION =
        "guardQueryMustBeAssociation";
    public static final String GUARD_ANY_RANGE_IS_EXPOSED_BY_HUMAN_ACTOR =
        "guardAnyRangeIsExposedByHumanActor";

    // ==================== Target Must Be Defined ====================

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_TARGET_MUST_BE_DEFINED,
        message = "RelationFeature must have a target defined"
    )
    public ValidationRule relationFeatureTargetMustBeDefined() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            if (self.getTarget() == null) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.namespace.NamedElement
                    ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "RelationFeature: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must have a target defined."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Inherited Names ====================

    public boolean guardInheritedNamesAndOwnRelationNameAreUnique(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return (
            ctx.satisfies(
                element,
                NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
            ) &&
            self.eContainer() instanceof
                hu.blackbelt.judo.meta.esm.structure.Class &&
            !((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getGeneralizations().isEmpty()
        );
    }

    @Constraint(
        name = CONSTRAINT_INHERITED_NAMES_AND_OWN_RELATION_NAME_ARE_UNIQUE,
        message = "Relation has the same name as inherited content(s)"
    )
    @Guard(method = GUARD_INHERITED_NAMES_AND_OWN_RELATION_NAME_ARE_UNIQUE)
    public ValidationRule inheritedNamesAndOwnRelationNameAreUnique() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;
            hu.blackbelt.judo.meta.esm.structure.Class container =
                (hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer();

            boolean hasNameConflict =
                EsmUtils.getInheritedNamedElementNamesWithOperations(container)
                    .stream()
                    .anyMatch(n -> n.equalsIgnoreCase(self.getName()));

            if (hasNameConflict) {
                return ValidationResult.fail(
                    "Relation: " +
                        container.getName() +
                        "." +
                        self.getName() +
                        " has the same name as inherited content(s)"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Target Type Matching ====================

    public boolean guardRelationOfEntityTypeTargetsEntityType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return self.eContainer() instanceof EntityType;
    }

    @Constraint(
        name = CONSTRAINT_RELATION_OF_ENTITY_TYPE_TARGETS_ENTITY_TYPE,
        message = "Target of relation must be entity type, because its container is entity type"
    )
    @Guard(method = GUARD_RELATION_OF_ENTITY_TYPE_TARGETS_ENTITY_TYPE)
    public ValidationRule relationOfEntityTypeTargetsEntityType() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            if (!(self.getTarget() instanceof EntityType)) {
                return ValidationResult.fail(
                    "Target of relation: " +
                        self.getName() +
                        " must be entity type, because its container is entity type."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardRelationOfTransferObjectTypeTargetsTransferObjectType(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return (
            self.eContainer() instanceof TransferObjectType &&
            !(self.eContainer() instanceof EntityType)
        );
    }

    @Constraint(
        name = CONSTRAINT_RELATION_OF_TRANSFER_OBJECT_TYPE_TARGETS_TRANSFER_OBJECT_TYPE,
        message = "Target of relation must be transfer object type, because its container is transfer object type"
    )
    @Guard(
        method = GUARD_RELATION_OF_TRANSFER_OBJECT_TYPE_TARGETS_TRANSFER_OBJECT_TYPE
    )
    public ValidationRule relationOfTransferObjectTypeTargetsTransferObjectType() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            if (!(self.getTarget() instanceof TransferObjectType)) {
                return ValidationResult.fail(
                    "Target of relation: " +
                        self.getName() +
                        " must be transfer object type, because its container is transfer object type."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Reverse Cascade Delete ====================

    public boolean guardReverseCascadeDeleteCardinalityIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return self.isReverseCascadeDelete();
    }

    @Constraint(
        name = CONSTRAINT_REVERSE_CASCADE_DELETE_CARDINALITY_IS_VALID,
        message = "Cascade delete behavior only allowed on endpoints if their upper cardinality is 1"
    )
    @Guard(method = GUARD_REVERSE_CASCADE_DELETE_CARDINALITY_IS_VALID)
    public ValidationRule reverseCascadeDeleteCardinalityIsValid() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            if (self.getUpper() != 1) {
                return ValidationResult.fail(
                    "Cascade delete behavior only allowed on endpoints if their upper cardinality is 1: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardReverseCascadeDeleteContainerIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return (
            self.eContainer() instanceof TransferObjectType &&
            !(self.eContainer() instanceof EntityType)
        );
    }

    @Constraint(
        name = CONSTRAINT_REVERSE_CASCADE_DELETE_CONTAINER_IS_VALID,
        message = "Relation feature cannot be reverse cascade delete, because container is transfer object type and not entity type"
    )
    @Guard(method = GUARD_REVERSE_CASCADE_DELETE_CONTAINER_IS_VALID)
    public ValidationRule reverseCascadeDeleteContainerIsValid() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            if (self.isReverseCascadeDelete()) {
                String containerName =
                    ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName();
                return ValidationResult.fail(
                    "Relation feature: " +
                        self.getName() +
                        " (in: " +
                        containerName +
                        ") cannot be reverse cascade delete, because container is transfer object type and not entity type."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Target Mapping ====================

    public boolean guardTargetIsNotAbstract(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return (
            self.getRelationKind() == RelationKind.COMPOSITION &&
            self.getTarget() instanceof TransferObjectType &&
            ((TransferObjectType) self.getTarget()).getMapping() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_TARGET_IS_NOT_ABSTRACT,
        message = "Relation's target must be mapped to non abstract entity type"
    )
    @Guard(method = GUARD_TARGET_IS_NOT_ABSTRACT)
    public ValidationRule targetIsNotAbstract() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;
            TransferObjectType target = (TransferObjectType) self.getTarget();
            hu.blackbelt.judo.meta.esm.structure.Class mappingTarget = target
                .getMapping()
                .getTarget();

            if (
                mappingTarget instanceof EntityType &&
                ((EntityType) mappingTarget).isAbstract()
            ) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Relation's (" +
                        containerName +
                        "." +
                        self.getName() +
                        ") target must be mapped to non abstract entity type: " +
                        mappingTarget.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Unmapped Container ====================

    public boolean guardAggregationIfContainerIsUnmapped(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        if (!(self.eContainer() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType container = (TransferObjectType) self.eContainer();
        return container.getMapping() == null && !self.isIsQuery();
    }

    @Constraint(
        name = CONSTRAINT_AGGREGATION_IF_CONTAINER_IS_UNMAPPED,
        message = "Unmapped transfer object type can only have aggregation kind relations"
    )
    @Guard(method = GUARD_AGGREGATION_IF_CONTAINER_IS_UNMAPPED)
    public ValidationRule aggregationIfContainerIsUnmapped() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;
            String containerName =
                ((TransferObjectType) self.eContainer()).getName();

            if (self.getRelationKind() != RelationKind.AGGREGATION) {
                return ValidationResult.fail(
                    "Unmapped transfer object type: " +
                        containerName +
                        " can only have aggregation kind relations. " +
                        self.getName() +
                        " is not aggregation."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Derived Range ====================

    public boolean guardDerivedRangeHasRangeExpression(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;

        // Check basic conditions
        if (
            self.getRangeType() != RangeType.DERIVED ||
            self.getMemberType() == MemberType.DERIVED
        ) {
            return false;
        }

        // Additional check for OneWayRelationMember with MAPPED memberType
        if (self instanceof OneWayRelationMember) {
            OneWayRelationMember oneWay = (OneWayRelationMember) self;
            if (
                oneWay.getMemberType() == MemberType.MAPPED &&
                oneWay.getBinding() != null &&
                oneWay.getBinding() instanceof RelationFeature
            ) {
                RelationFeature binding = (RelationFeature) oneWay.getBinding();
                if (binding.getMemberType() == MemberType.DERIVED) {
                    return false;
                }
            }
        }

        return true;
    }

    @Constraint(
        name = CONSTRAINT_DERIVED_RANGE_HAS_RANGE_EXPRESSION,
        message = "Derived range expression must be defined"
    )
    @Guard(method = GUARD_DERIVED_RANGE_HAS_RANGE_EXPRESSION)
    public ValidationRule derivedRangeHasRangeExpression() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            boolean hasRangeExpression =
                self.getRangeExpression() != null &&
                self.getRangeExpression().trim().length() > 0;

            if (!hasRangeExpression) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Derived range expression: " +
                        containerName +
                        "." +
                        self.getName() +
                        " must be defined."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Query Relations ====================

    public boolean guardQueryMustBeAssociation(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;
        return self.isIsQuery();
    }

    @Constraint(
        name = CONSTRAINT_QUERY_MUST_BE_ASSOCIATION,
        message = "Query relation must be derived association"
    )
    @Guard(method = GUARD_QUERY_MUST_BE_ASSOCIATION)
    public ValidationRule queryMustBeAssociation() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            if (
                self.getRelationKind() != RelationKind.ASSOCIATION ||
                self.getMemberType() != MemberType.DERIVED
            ) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.structure.Class
                    ? ((hu.blackbelt.judo.meta.esm.structure.Class) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Query relation " +
                        containerName +
                        "." +
                        self.getName() +
                        " must be derived association."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Any Range Type Critique ====================

    public boolean guardAnyRangeIsExposedByHumanActor(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationFeature self = (RelationFeature) element;

        // Check basic conditions
        if (
            self.getRangeType() != RangeType.ANY ||
            self.getMemberType() == MemberType.DERIVED
        ) {
            return false;
        }

        // Additional check for OneWayRelationMember with MAPPED memberType
        if (self instanceof OneWayRelationMember) {
            OneWayRelationMember oneWay = (OneWayRelationMember) self;
            if (
                oneWay.getMemberType() == MemberType.MAPPED &&
                oneWay.getBinding() != null &&
                oneWay.getBinding() instanceof RelationFeature
            ) {
                RelationFeature binding = (RelationFeature) oneWay.getBinding();
                if (binding.getMemberType() == MemberType.DERIVED) {
                    return false;
                }
            }
        }

        return true;
    }

    @Critique(
        name = CRITIQUE_ANY_RANGE_IS_EXPOSED_BY_HUMAN_ACTOR,
        message = "Reference with 'any' range type is exposed by both HUMAN and SYSTEM actors"
    )
    @Guard(method = GUARD_ANY_RANGE_IS_EXPOSED_BY_HUMAN_ACTOR)
    public ValidationRule anyRangeIsExposedByHumanActor() {
        return (element, ctx) -> {
            RelationFeature self = (RelationFeature) element;

            // Check if exposed by both HUMAN and SYSTEM actors
            // Note: isExposedBySystemActorKind(RelationFeature) doesn't exist, so we check the container
            if (!(self.eContainer() instanceof TransferObjectType)) {
                return ValidationResult.pass();
            }

            TransferObjectType container =
                (TransferObjectType) self.eContainer();
            boolean exposedByBoth =
                EsmUtils.isExposedByHumanActorKind(container) &&
                EsmUtils.isExposedBySystemActorKind(container);

            if (exposedByBoth) {
                return ValidationResult.fail(
                    "Reference with 'any' range type: " +
                        container.getName() +
                        "." +
                        self.getName() +
                        " is exposed by both HUMAN and SYSTEM actors."
                );
            }

            return ValidationResult.pass();
        };
    }
}
