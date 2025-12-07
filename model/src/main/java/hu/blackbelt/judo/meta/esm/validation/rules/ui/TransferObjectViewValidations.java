package hu.blackbelt.judo.meta.esm.validation.rules.ui;

import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.TitleFrom;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import org.eclipse.emf.ecore.EObject;

@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(TransferObjectView.class)
public class TransferObjectViewValidations {

    @Constraint(
        name = "TitleAttributeIsSetWhenTitleFromIsAttribute",
        message = "The Title Attribute has to be set"
    )
    @Guard(method = "guardTitleAttributeIsSetWhenTitleFromIsAttribute")
    public ValidationRule titleAttributeIsSetWhenTitleFromIsAttribute() {
        return (element, ctx) -> {
            TransferObjectView self = (TransferObjectView) element;

            if (self.getTitleAttribute() == null) {
                return ValidationResult.fail("The Title Attribute has to be set for " + self.getFQName());
            }
            return ValidationResult.pass();
        };
    }

    public boolean guardTitleAttributeIsSetWhenTitleFromIsAttribute(EObject element, hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx) {
        TransferObjectView self = (TransferObjectView) element;
        return self.getTitleFrom() == TitleFrom.ATTRIBUTE;
    }
}
