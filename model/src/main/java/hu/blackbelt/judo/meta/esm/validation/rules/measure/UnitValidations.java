package hu.blackbelt.judo.meta.esm.validation.rules.measure;

import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import hu.blackbelt.judo.meta.esm.validation.rules.namespace.NamedElementValidations;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for Unit.
 *
 * Source EVL file:
 * - validations/measure/unit.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(Unit.class)
public class UnitValidations {

    // Constraint names
    public static final String CONSTRAINT_UNIT_SYMBOL_IS_UNIQUE_IN_MEASURE =
        "UnitSymbolIsUniqueInMeasure";

    // Critique names
    public static final String CRITIQUE_UNIT_NAME_IS_UNIQUE =
        "UnitNameIsUnique";
    public static final String CRITIQUE_UNIT_SYMBOL_IS_UNIQUE =
        "UnitSymbolIsUnique";

    // Guard method names
    public static final String GUARD_UNIT_SYMBOL_IS_UNIQUE =
        "guardUnitSymbolIsUnique";
    public static final String GUARD_UNIT_SYMBOL_IS_UNIQUE_IN_MEASURE =
        "guardUnitSymbolIsUniqueInMeasure";

    /**
     * Helper method to get all Units from the resource set using cached retrieval.
     */
    private Collection<Unit> getAllUnits(
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return EsmUtils.getAllContents(ctx.getResourceSet(), Unit.class);
    }

    /**
     * EVL: UnitNameIsUnique (critique)
     * Check: not ESM!Unit.all.excluding(self).exists(u |
     *          u.name.toLowerCase() == self.name.toLowerCase() or
     *          (u.symbol.isDefined() and u.symbol.toLowerCase() == self.name.toLowerCase()))
     */
    @Critique(
        name = CRITIQUE_UNIT_NAME_IS_UNIQUE,
        message = "There are two or more units of the same name"
    )
    public ValidationRule unitNameIsUnique() {
        return (element, ctx) -> {
            Unit self = (Unit) element;

            List<Unit> allUnits = getAllUnits(ctx)
                .stream()
                .filter(u -> u != self)
                .collect(Collectors.toList());

            boolean hasDuplicate = allUnits
                .stream()
                .anyMatch(u -> {
                    if (
                        u.getName() != null &&
                        self.getName() != null &&
                        u.getName().equalsIgnoreCase(self.getName())
                    ) {
                        return true;
                    }
                    if (
                        u.getSymbol() != null &&
                        self.getName() != null &&
                        u.getSymbol().equalsIgnoreCase(self.getName())
                    ) {
                        return true;
                    }
                    return false;
                });

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "There are two or more units of the same name: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: UnitSymbolIsUnique (critique)
     * Check: not ESM!Unit.all.excluding(self).exists(u |
     *          u.name.toLowerCase() == self.symbol.toLowerCase() or
     *          (u.symbol.isDefined() and u.symbol == self.symbol))
     */
    @Critique(
        name = CRITIQUE_UNIT_SYMBOL_IS_UNIQUE,
        message = "There are two or more units that have the same symbol"
    )
    @Guard(method = GUARD_UNIT_SYMBOL_IS_UNIQUE)
    @Satisfies(constraints = CONSTRAINT_UNIT_SYMBOL_IS_UNIQUE_IN_MEASURE)
    public ValidationRule unitSymbolIsUnique() {
        return (element, ctx) -> {
            Unit self = (Unit) element;

            List<Unit> allUnits = getAllUnits(ctx)
                .stream()
                .filter(u -> u != self)
                .collect(Collectors.toList());

            boolean hasDuplicate = allUnits
                .stream()
                .anyMatch(u -> {
                    if (
                        u.getName() != null &&
                        self.getSymbol() != null &&
                        u.getName().equalsIgnoreCase(self.getSymbol())
                    ) {
                        return true;
                    }
                    if (
                        u.getSymbol() != null &&
                        self.getSymbol() != null &&
                        u.getSymbol().equals(self.getSymbol())
                    ) {
                        return true;
                    }
                    return false;
                });

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "There are two or more units that have the same symbol: " +
                        self.getSymbol()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardUnitSymbolIsUnique(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Unit self = (Unit) element;
        return (
            self.getSymbol() != null &&
            !self.getSymbol().isEmpty() &&
            self.eContainer() != null
        );
    }

    /**
     * EVL: UnitSymbolIsUniqueInMeasure (constraint)
     * Check: not self.eContainer.units.excluding(self).exists(u |
     *          u.symbol.isDefined() and u.symbol == self.symbol)
     */
    @Constraint(
        name = CONSTRAINT_UNIT_SYMBOL_IS_UNIQUE_IN_MEASURE,
        message = "Unit symbol is not unique in its measure"
    )
    @Guard(method = GUARD_UNIT_SYMBOL_IS_UNIQUE_IN_MEASURE)
    @Satisfies(
        constraints = NamedElementValidations.CONSTRAINT_NAMED_ELEMENT_HAS_CONTAINER
    )
    public ValidationRule unitSymbolIsUniqueInMeasure() {
        return (element, ctx) -> {
            Unit self = (Unit) element;
            Measure container = (Measure) self.eContainer();

            boolean hasDuplicate = container
                .getUnits()
                .stream()
                .filter(u -> u != self)
                .anyMatch(
                    u ->
                        u.getSymbol() != null &&
                        u.getSymbol().equals(self.getSymbol())
                );

            if (hasDuplicate) {
                return ValidationResult.fail(
                    "Unit symbol: " +
                        self.getSymbol() +
                        " of unit: " +
                        self.getName() +
                        " of measure: " +
                        container.getName() +
                        " is not unique"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardUnitSymbolIsUniqueInMeasure(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        Unit self = (Unit) element;
        return (
            self.getSymbol() != null &&
            !self.getSymbol().isEmpty() &&
            self.eContainer() != null
        );
    }
}
