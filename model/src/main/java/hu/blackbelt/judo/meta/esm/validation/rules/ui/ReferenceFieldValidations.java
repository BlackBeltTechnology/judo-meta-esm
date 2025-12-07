package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    ReferenceField.class
)
public class ReferenceFieldValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_RELATION_FEATURE_IS_VALID =
        "RelationFeatureIsValid";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_RELATION_FEATURE_IS_VALID =
        "guardRelationFeatureIsValid";

    @Constraint(
        name = CONSTRAINT_RELATION_FEATURE_IS_VALID,
        message = "Reference of reference field must belong to the root type"
    )
    @Guard(method = GUARD_RELATION_FEATURE_IS_VALID)
    public ValidationRule relationFeatureIsValid() {
        return (element, ctx) -> {
            ReferenceField self = (ReferenceField) element;
            TransferObjectType root = (TransferObjectType) self
                .getRoot()
                .eContainer();

            boolean isValid = EsmUtils.getAllRelationFeatures(root)
                .stream()
                .anyMatch(rf -> rf == self.getRelationFeature().getMember());

            if (!isValid) {
                return ValidationResult.fail(
                    "Reference: " +
                        self.getRelationFeature().getMember().getName() +
                        " of reference field " +
                        self.getFQName() +
                        " must belong to the root type: " +
                        root.getName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardRelationFeatureIsValid(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ReferenceField self = (ReferenceField) element;
        boolean result = (self.getRelationFeature() != null &&
            self.getRelationFeature().getMember() != null &&
            self.getRoot() != null &&
            self.getRoot().eContainer() instanceof TransferObjectType);
        if (
            !result &&
            self instanceof hu.blackbelt.judo.meta.esm.ui.TabularReferenceField
        ) {
            System.out.println(
                "DEBUG RelationFeatureIsValid guard failed for TabularReferenceField: " +
                    self
            );
            System.out.println(
                "  relationFeature: " + self.getRelationFeature()
            );
            if (self.getRelationFeature() != null) {
                System.out.println(
                    "  member: " + self.getRelationFeature().getMember()
                );
            }
            System.out.println("  root: " + self.getRoot());
            if (self.getRoot() != null) {
                System.out.println(
                    "  eContainer: " + self.getRoot().eContainer()
                );
                System.out.println(
                    "  eContainer class: " +
                        (self.getRoot().eContainer() != null
                            ? self.getRoot().eContainer().getClass()
                            : "null")
                );
            }
        }
        return result;
    }
}
