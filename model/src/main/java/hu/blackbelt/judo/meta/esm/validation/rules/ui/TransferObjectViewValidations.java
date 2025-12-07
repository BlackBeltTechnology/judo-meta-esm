package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.TitleFrom;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    TransferObjectView.class
)
public class TransferObjectViewValidations {

    // ==================== Constraint Name Constants ====================
    public static final String CONSTRAINT_TITLE_ATTRIBUTE_IS_SET_WHEN_TITLE_FROM_IS_ATTRIBUTE =
        "TitleAttributeIsSetWhenTitleFromIsAttribute";

    // ==================== Guard Method Name Constants ====================
    public static final String GUARD_TITLE_ATTRIBUTE_IS_SET_WHEN_TITLE_FROM_IS_ATTRIBUTE =
        "guardTitleAttributeIsSetWhenTitleFromIsAttribute";

    @Constraint(
        name = CONSTRAINT_TITLE_ATTRIBUTE_IS_SET_WHEN_TITLE_FROM_IS_ATTRIBUTE,
        message = "The Title Attribute has to be set"
    )
    @Guard(method = GUARD_TITLE_ATTRIBUTE_IS_SET_WHEN_TITLE_FROM_IS_ATTRIBUTE)
    public ValidationRule titleAttributeIsSetWhenTitleFromIsAttribute() {
        return (element, ctx) -> {
            TransferObjectView self = (TransferObjectView) element;

            if (self.getTitleAttribute() == null) {
                return ValidationResult.fail(
                    "The Title Attribute has to be set for " + self.getFQName()
                );
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTitleAttributeIsSetWhenTitleFromIsAttribute(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        TransferObjectView self = (TransferObjectView) element;
        return self.getTitleFrom() == TitleFrom.ATTRIBUTE;
    }
}
