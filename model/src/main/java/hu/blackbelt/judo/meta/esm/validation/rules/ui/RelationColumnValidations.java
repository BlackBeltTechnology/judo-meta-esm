package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    RelationColumn.class
)
public class RelationColumnValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_RELATION_COLUMN_MEMBER_IS_RESOLVABLE =
        "RelationColumnMemberIsResolvable";
    public static final String CONSTRAINT_RELATION_COLUMN_DATA_FEATURE_MEMBER_IS_RESOLVABLE =
        "RelationColumnDataFeatureMemberIsResolvable";
    public static final String CONSTRAINT_RELATION_FEATURE_IN_TABLE_IS_VALID =
        "RelationFeatureInTableIsValid";
    public static final String CONSTRAINT_RELATION_FEATURE_IN_TABLE_REFERENCE_IS_VALID =
        "RelationFeatureInTableReferenceIsValid";
    public static final String CONSTRAINT_RELATION_FEATURE_IS_COLLECTION =
        "RelationFeatureIsCollection";
    public static final String CONSTRAINT_RELATION_FEATURE_IS_AGGREGATED_OR_COMPOSITION =
        "RelationFeatureIsAggregatedOrComposition";
    public static final String CONSTRAINT_DATA_FEATURE_OF_RELATION_FEATURE_IS_VALID =
        "DataFeatureOfRelationFeatureIsValid";

    // ==================== Critique Name Constants ====================
    public static final String CRITIQUE_RELATION_COLUMN_HAS_LABEL =
        "RelationColumnHasLabel";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_RELATION_COLUMN_MEMBER_IS_RESOLVABLE =
        "guardRelationColumnMemberIsResolvable";
    public static final String GUARD_RELATION_COLUMN_DATA_FEATURE_MEMBER_IS_RESOLVABLE =
        "guardRelationColumnDataFeatureMemberIsResolvable";
    public static final String GUARD_RELATION_FEATURE_IN_TABLE_IS_VALID =
        "guardRelationFeatureInTableIsValid";
    public static final String GUARD_RELATION_FEATURE_IN_TABLE_REFERENCE_IS_VALID =
        "guardRelationFeatureInTableReferenceIsValid";
    public static final String GUARD_RELATION_FEATURE_IS_COLLECTION =
        "guardRelationFeatureIsCollection";
    public static final String GUARD_RELATION_FEATURE_IS_AGGREGATED_OR_COMPOSITION =
        "guardRelationFeatureIsAggregatedOrComposition";
    public static final String GUARD_DATA_FEATURE_OF_RELATION_FEATURE_IS_VALID =
        "guardDataFeatureOfRelationFeatureIsValid";

    // ==================== RelationColumnMemberIsResolvable ====================

    public boolean guardRelationColumnMemberIsResolvable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return self.getRelationFeature() != null;
    }

    @Constraint(
        name = CONSTRAINT_RELATION_COLUMN_MEMBER_IS_RESOLVABLE,
        message = "RelationColumn relationFeature cannot be resolved to a member"
    )
    @Guard(method = GUARD_RELATION_COLUMN_MEMBER_IS_RESOLVABLE)
    public ValidationRule relationColumnMemberIsResolvable() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;

            if (self.getRelationFeature().getMember() == null) {
                return ValidationResult.fail(
                    "RelationColumn: " +
                        self.getFQName() +
                        " relationFeature cannot be resolved to a member."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== RelationColumnDataFeatureMemberIsResolvable ====================

    public boolean guardRelationColumnDataFeatureMemberIsResolvable(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return self.getDataFeatureOfRelationFeature() != null;
    }

    @Constraint(
        name = CONSTRAINT_RELATION_COLUMN_DATA_FEATURE_MEMBER_IS_RESOLVABLE,
        message = "RelationColumn dataFeatureOfRelationFeature cannot be resolved to a member"
    )
    @Guard(method = GUARD_RELATION_COLUMN_DATA_FEATURE_MEMBER_IS_RESOLVABLE)
    public ValidationRule relationColumnDataFeatureMemberIsResolvable() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;

            if (self.getDataFeatureOfRelationFeature().getMember() == null) {
                return ValidationResult.fail(
                    "RelationColumn: " +
                        self.getFQName() +
                        " dataFeatureOfRelationFeature cannot be resolved to a member."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== RelationFeatureInTableIsValid ====================

    public boolean guardRelationFeatureInTableIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return (
            self.eContainer() instanceof TransferObjectTable &&
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_IN_TABLE_IS_VALID,
        message = "Reference of relation column must belong to the root type"
    )
    @Guard(method = GUARD_RELATION_FEATURE_IN_TABLE_IS_VALID)
    public ValidationRule relationFeatureInTableIsValid() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;

            boolean isValid = EsmUtils.getAllRelationFeatures(
                (TransferObjectType) self.eContainer().eContainer()
            ).contains(self.getRelationFeature().getMember());

            if (!isValid) {
                return ValidationResult.fail(
                    "Reference: " +
                        self.getRelationFeature().getMember().getName() +
                        " of relation column " +
                        self.getFQName() +
                        " must belong to the root type: " +
                        ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer().eContainer()).getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    // ==================== RelationFeatureInTableReferenceIsValid ====================

    public boolean guardRelationFeatureInTableReferenceIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return (
            self.eContainer() instanceof TabularReferenceField &&
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType
        );
    }

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_IN_TABLE_REFERENCE_IS_VALID,
        message = "Reference of relation column must belong to a reference of the root type"
    )
    @Guard(method = GUARD_RELATION_FEATURE_IN_TABLE_REFERENCE_IS_VALID)
    public ValidationRule relationFeatureInTableReferenceIsValid() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;
            // EVL: self.getRoot().eContainer (the field's container is the view, not the root type)
            TransferObjectType rootType =
                (TransferObjectType) self.getRoot().eContainer();

            boolean isValid = EsmUtils.getAllRelationFeatures(rootType)
                .stream()
                .flatMap(r ->
                    EsmUtils.getAllRelationFeatures(r.getTarget()).stream()
                )
                .anyMatch(rf -> rf == self.getRelationFeature().getMember());

            if (!isValid) {
                String rootName =
                    ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) rootType).getName();
                return ValidationResult.fail(
                    "Reference: " +
                        self.getRelationFeature().getMember().getName() +
                        " of relation column " +
                        self.getFQName() +
                        " must belong to a reference of the root type: " +
                        rootName
                );
            }
            return ValidationResult.pass();
        };
    }

    // ==================== RelationFeatureIsCollection ====================

    public boolean guardRelationFeatureIsCollection(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_IS_COLLECTION,
        message = "Relation must be a collection to display as tags in column"
    )
    @Guard(method = GUARD_RELATION_FEATURE_IS_COLLECTION)
    public ValidationRule relationFeatureIsCollection() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;

            if (self.getRelationFeature().getMember().getUpper() == 1) {
                return ValidationResult.fail(
                    "Relation: " +
                        self.getRelationFeature().getMember().getName() +
                        " must be a collection (upper > 1) to display as tags in column " +
                        self.getFQName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== RelationFeatureIsAggregatedOrComposition ====================

    public boolean guardRelationFeatureIsAggregatedOrComposition(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_IS_AGGREGATED_OR_COMPOSITION,
        message = "Relation must be an aggregation or composition relation in column"
    )
    @Guard(method = GUARD_RELATION_FEATURE_IS_AGGREGATED_OR_COMPOSITION)
    public ValidationRule relationFeatureIsAggregatedOrComposition() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;
            RelationFeature member = self.getRelationFeature().getMember();

            boolean isValid = member instanceof OneWayRelationMember &&
                (((OneWayRelationMember) member).isComposition() ||
                 member.getRelationKind() == RelationKind.AGGREGATION);

            if (!isValid) {
                return ValidationResult.fail(
                    "Relation: " +
                        member.getName() +
                        " must be an aggregation or composition relation in column " +
                        self.getFQName() +
                        ". Association relations are not allowed because they cause N+1 select problems on the frontend."
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== DataFeatureOfRelationFeatureIsValid ====================

    public boolean guardDataFeatureOfRelationFeatureIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        RelationColumn self = (RelationColumn) element;
        return (
            self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getDataFeatureOfRelationFeature() != null &&
            self.getDataFeatureOfRelationFeature().getMember() != null
        );
    }

    @Constraint(
        name = CONSTRAINT_DATA_FEATURE_OF_RELATION_FEATURE_IS_VALID,
        message = "dataFeatureOfRelationFeature must belong to the type of the target of the relationFeature"
    )
    @Guard(method = GUARD_DATA_FEATURE_OF_RELATION_FEATURE_IS_VALID)
    public ValidationRule dataFeatureOfRelationFeatureIsValid() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;
            RelationFeature rfMember = self.getRelationFeature().getMember();
            hu.blackbelt.judo.meta.esm.structure.DataMember dfMember =
                self.getDataFeatureOfRelationFeature().getMember();

            boolean isValid = EsmUtils.getAllDataMembers(
                rfMember.getTarget()
            ).contains(dfMember);

            if (!isValid) {
                return ValidationResult.fail(
                    "'dataFeatureOfRelationFeature': " +
                        dfMember.getFQName() +
                        " must belong to the type of the target of the 'relationFeature' " +
                        rfMember.getTarget().getFQName()
                );
            }
            return ValidationResult.pass();
        };
    }

    // ==================== RelationColumnHasLabel ====================

    @Critique(
        name = CRITIQUE_RELATION_COLUMN_HAS_LABEL,
        message = "Relation column should have a label defined"
    )
    public ValidationRule relationColumnHasLabel() {
        return (element, ctx) -> {
            RelationColumn self = (RelationColumn) element;

            if (self.getLabel() == null || self.getLabel().trim().isEmpty()) {
                return ValidationResult.fail(
                    "Relation column should have a label defined (" +
                        self.getFQName() +
                        ")"
                );
            }
            return ValidationResult.pass();
        };
    }
}
