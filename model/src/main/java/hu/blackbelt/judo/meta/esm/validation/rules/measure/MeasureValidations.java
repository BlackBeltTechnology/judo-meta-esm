package hu.blackbelt.judo.meta.esm.validation.rules.measure;

import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Measure.
 *
 * Source EVL file:
 * - validations/measure/measure.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    Measure.class
)
public class MeasureValidations {

    // Constraint names
    public static final String CONSTRAINT_NO_CIRCULAR_REFERENCES_OF_MEASURE_WITH_TERMS =
        "NoCircularReferencesOfMeasureWithTerms";
    public static final String CONSTRAINT_MEASURE_SYMBOL_IS_UNIQUE =
        "MeasureSymbolIsUnique";

    // Critique names
    public static final String CRITIQUE_BASE_UNIT_SHOULD_BE_DEFINED =
        "BaseUnitShouldBeDefined";
    public static final String CRITIQUE_MEASURE_NAME_IS_UNIQUE =
        "MeasureNameIsUnique";

    // Guard method names
    public static final String GUARD_NO_CIRCULAR_REFERENCES_OF_MEASURE_WITH_TERMS =
        "guardNoCircularReferencesOfMeasureWithTerms";
    public static final String GUARD_MEASURE_SYMBOL_IS_UNIQUE =
        "guardMeasureSymbolIsUnique";

    /**
     * Helper method to get all Measures from the resource set using cached retrieval.
     */
    private Collection<Measure> getAllMeasures(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), Measure.class);
    }

    /**
     * EVL: NoCircularReferencesOfMeasureWithTerms (constraint)
     * Check: not esmUtils.getAllTermMeasures(self).contains(self)
     */
    @Constraint(
        name = CONSTRAINT_NO_CIRCULAR_REFERENCES_OF_MEASURE_WITH_TERMS,
        message = "Derived measure definition is recursive"
    )
    @Guard(method = GUARD_NO_CIRCULAR_REFERENCES_OF_MEASURE_WITH_TERMS)
    public ValidationRule noCircularReferencesOfMeasureWithTerms() {
        return (element, ctx) -> {
            Measure self = (Measure) element;

            if (EsmUtils.getAllTermMeasures(self).contains(self)) {
                return ValidationResult.fail(
                    "Derived measure definition " +
                        self.getName() +
                        " is recursive"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardNoCircularReferencesOfMeasureWithTerms(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Measure self = (Measure) element;
        return self.getTerms() != null && !self.getTerms().isEmpty();
    }

    /**
     * EVL: BaseUnitShouldBeDefined (critique)
     * Check: self.units.exists(u | u.rateDividend == u.rateDivisor)
     */
    @Critique(
        name = CRITIQUE_BASE_UNIT_SHOULD_BE_DEFINED,
        message = "No base unit is defined for measure"
    )
    public ValidationRule baseUnitShouldBeDefined() {
        return (element, ctx) -> {
            Measure self = (Measure) element;

            boolean hasBaseUnit = self
                .getUnits()
                .stream()
                .anyMatch(u -> u.getRateDividend() == u.getRateDivisor());

            if (!hasBaseUnit) {
                return ValidationResult.fail(
                    "No base unit is defined for measure: " + self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: MeasureNameIsUnique (critique)
     * Check: not ESM!Measure.all.excluding(self).exists(m | m.name.toLowerCase() == self.name.toLowerCase())
     */
    @Critique(
        name = CRITIQUE_MEASURE_NAME_IS_UNIQUE,
        message = "There are two or more measures of the same name"
    )
    public ValidationRule measureNameIsUnique() {
        return (element, ctx) -> {
            Measure self = (Measure) element;

            List<Measure> allMeasures = getAllMeasures(ctx)
                .stream()
                .filter(m -> m != self)
                .collect(Collectors.toList());

            boolean hasDuplicate = allMeasures
                .stream()
                .anyMatch(
                    m ->
                        m.getName() != null &&
                        self.getName() != null &&
                        m.getName().equalsIgnoreCase(self.getName())
                );

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "There are two or more measures of the same name: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: MeasureSymbolIsUnique (constraint)
     * Check: not ESM!Measure.all.excluding(self).exists(m | m.symbol == self.symbol)
     */
    @Constraint(
        name = CONSTRAINT_MEASURE_SYMBOL_IS_UNIQUE,
        message = "Measure symbol is not unique"
    )
    @Guard(method = GUARD_MEASURE_SYMBOL_IS_UNIQUE)
    public ValidationRule measureSymbolIsUnique() {
        return (element, ctx) -> {
            Measure self = (Measure) element;

            List<Measure> allMeasures = getAllMeasures(ctx)
                .stream()
                .filter(m -> m != self)
                .collect(Collectors.toList());

            boolean hasDuplicate = allMeasures
                .stream()
                .anyMatch(
                    m ->
                        m.getSymbol() != null &&
                        m.getSymbol().equals(self.getSymbol())
                );

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "Measure symbol is not unique: " +
                        self.getSymbol() +
                        " (measure: " +
                        self.getName() +
                        ")"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardMeasureSymbolIsUnique(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Measure self = (Measure) element;
        return self.getSymbol() != null && !self.getSymbol().isEmpty();
    }
}
