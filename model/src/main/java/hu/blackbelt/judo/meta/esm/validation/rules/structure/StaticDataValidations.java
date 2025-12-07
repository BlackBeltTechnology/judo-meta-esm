package hu.blackbelt.judo.meta.esm.validation.rules.structure;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Validation rules for StaticData from staticData.evl
 * Total: 2 rules (1 constraint + 1 critique)
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    StaticData.class
)
public class StaticDataValidations {

    // Constraint names
    public static final String CONSTRAINT_STATIC_DATA_GETTER_CANNOT_BE_EMPTY =
        "StaticDataGetterCannotBeEmpty";

    // Critique names
    public static final String CRITIQUE_STATIC_DATA_NAMES_ARE_UNIQUE =
        "StaticDataNamesAreUnique";

    /**
     * Helper method to get all StaticData from the resource set using cached retrieval.
     */
    private Collection<StaticData> getAllStaticDataElements(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), StaticData.class);
    }

    // ==================== Name Uniqueness ====================

    @Critique(
        name = CRITIQUE_STATIC_DATA_NAMES_ARE_UNIQUE,
        message = "There are two or more static data of the same name"
    )
    public ValidationRule staticDataNamesAreUnique() {
        return (element, ctx) -> {
            StaticData self = (StaticData) element;

            // Get all StaticData from the model
            List<StaticData> allStaticData = getAllStaticDataElements(ctx)
                .stream()
                .filter(t -> t != self)
                .collect(Collectors.toList());

            boolean hasDuplicate = allStaticData
                .stream()
                .anyMatch(
                    t ->
                        t.getName() != null &&
                        t.getName().equalsIgnoreCase(self.getName())
                );

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "There are two or more static data of the same name: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    // ==================== Getter Expression ====================

    @Constraint(
        name = CONSTRAINT_STATIC_DATA_GETTER_CANNOT_BE_EMPTY,
        message = "Getter expression of static data cannot be empty"
    )
    public ValidationRule staticDataGetterCannotBeEmpty() {
        return (element, ctx) -> {
            StaticData self = (StaticData) element;

            boolean hasGetter =
                self.getGetterExpression() != null &&
                self.getGetterExpression().trim().length() > 0;

            if (!hasGetter) {
                return ValidationResult.fail(
                    "Getter expression of static data: " +
                        self.getName() +
                        " cannot be empty."
                );
            }

            return ValidationResult.pass();
        };
    }
}
