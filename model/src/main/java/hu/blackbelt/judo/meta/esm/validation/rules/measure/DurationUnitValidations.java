package hu.blackbelt.judo.meta.esm.validation.rules.measure;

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

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.Rate;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.Optional;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for DurationUnit - ensures that conversion rates between
 * temporal units are mathematically correct.
 *
 * Translated from EVL file: validations/measure/durationUnit.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    DurationUnit.class
)
public class DurationUnitValidations {

    // Constraint names
    public static final String CONSTRAINT_MICROSECOND_RATE_IS_VALID =
        "MicrosecondRateIsValid";
    public static final String CONSTRAINT_MILLISECOND_RATE_IS_VALID =
        "MillisecondRateIsValid";
    public static final String CONSTRAINT_SECOND_RATE_IS_VALID =
        "SecondRateIsValid";
    public static final String CONSTRAINT_MINUTE_RATE_IS_VALID =
        "MinuteRateIsValid";
    public static final String CONSTRAINT_HOUR_RATE_IS_VALID =
        "HourRateIsValid";
    public static final String CONSTRAINT_DAY_RATE_IS_VALID = "DayRateIsValid";
    public static final String CONSTRAINT_WEEK_RATE_IS_VALID =
        "WeekRateIsValid";

    // Guard method names
    public static final String GUARD_IS_MICROSECOND = "isMicrosecond";
    public static final String GUARD_IS_MILLISECOND = "isMillisecond";
    public static final String GUARD_IS_SECOND = "isSecond";
    public static final String GUARD_IS_MINUTE = "isMinute";
    public static final String GUARD_IS_HOUR = "isHour";
    public static final String GUARD_IS_DAY = "isDay";
    public static final String GUARD_IS_WEEK = "isWeek";

    /**
     * Rate of microsecond unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - MicrosecondRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_MICROSECOND_RATE_IS_VALID,
        message = "Rate of microsecond ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_MICROSECOND)
    public ValidationRule microsecondRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // microsecond = 1000 nanoseconds
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );

            if (rateToNanosecond.isPresent()) {
                Rate rate = rateToNanosecond.get();
                double expected = rate.getDivisor() * 1000.0;
                if (Math.abs(rate.getDividend() - expected) > 0.0001) {
                    return ValidationResult.fail(
                        "Rate of microsecond (" +
                            self.getName() +
                            ") temporal measure unit is invalid"
                    );
                }
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Rate of millisecond unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - MillisecondRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_MILLISECOND_RATE_IS_VALID,
        message = "Rate of millisecond ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_MILLISECOND)
    public ValidationRule millisecondRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // millisecond = 1,000,000 nanoseconds = 1,000 microseconds
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );
            Optional<Rate> rateToMicrosecond = esmUtils.getRate(
                self,
                DurationType.MICROSECOND
            );

            if (
                !checkRate(rateToNanosecond, 1000000.0) ||
                !checkRate(rateToMicrosecond, 1000.0)
            ) {
                return ValidationResult.fail(
                    "Rate of millisecond (" +
                        self.getName() +
                        ") temporal measure unit is invalid"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Rate of second unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - SecondRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_SECOND_RATE_IS_VALID,
        message = "Rate of second ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_SECOND)
    public ValidationRule secondRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // second = 1,000,000,000 nanoseconds = 1,000,000 microseconds = 1,000 milliseconds
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );
            Optional<Rate> rateToMicrosecond = esmUtils.getRate(
                self,
                DurationType.MICROSECOND
            );
            Optional<Rate> rateToMillisecond = esmUtils.getRate(
                self,
                DurationType.MILLISECOND
            );

            if (
                !checkRate(rateToNanosecond, 1000000000.0) ||
                !checkRate(rateToMicrosecond, 1000000.0) ||
                !checkRate(rateToMillisecond, 1000.0)
            ) {
                return ValidationResult.fail(
                    "Rate of second (" +
                        self.getName() +
                        ") temporal measure unit is invalid"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Rate of minute unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - MinuteRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_MINUTE_RATE_IS_VALID,
        message = "Rate of minute ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_MINUTE)
    public ValidationRule minuteRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // minute = 60 seconds = 60,000 milliseconds = 60,000,000 microseconds = 60,000,000,000 nanoseconds
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );
            Optional<Rate> rateToMicrosecond = esmUtils.getRate(
                self,
                DurationType.MICROSECOND
            );
            Optional<Rate> rateToMillisecond = esmUtils.getRate(
                self,
                DurationType.MILLISECOND
            );
            Optional<Rate> rateToSecond = esmUtils.getRate(
                self,
                DurationType.SECOND
            );

            if (
                !checkRate(rateToNanosecond, 60000000000.0) ||
                !checkRate(rateToMicrosecond, 60000000.0) ||
                !checkRate(rateToMillisecond, 60000.0) ||
                !checkRate(rateToSecond, 60.0)
            ) {
                return ValidationResult.fail(
                    "Rate of minute (" +
                        self.getName() +
                        ") temporal measure unit is invalid"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Rate of hour unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - HourRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_HOUR_RATE_IS_VALID,
        message = "Rate of hour ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_HOUR)
    public ValidationRule hourRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // hour = 60 minutes = 3,600 seconds = 3,600,000 milliseconds = ...
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );
            Optional<Rate> rateToMicrosecond = esmUtils.getRate(
                self,
                DurationType.MICROSECOND
            );
            Optional<Rate> rateToMillisecond = esmUtils.getRate(
                self,
                DurationType.MILLISECOND
            );
            Optional<Rate> rateToSecond = esmUtils.getRate(
                self,
                DurationType.SECOND
            );
            Optional<Rate> rateToMinute = esmUtils.getRate(
                self,
                DurationType.MINUTE
            );

            if (
                !checkRate(rateToNanosecond, 360000000000.0) ||
                !checkRate(rateToMicrosecond, 360000000.0) ||
                !checkRate(rateToMillisecond, 3600000.0) ||
                !checkRate(rateToSecond, 3600.0) ||
                !checkRate(rateToMinute, 60.0)
            ) {
                return ValidationResult.fail(
                    "Rate of hour (" +
                        self.getName() +
                        ") temporal measure unit is invalid"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Rate of day unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - DayRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_DAY_RATE_IS_VALID,
        message = "Rate of day ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_DAY)
    public ValidationRule dayRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // day = 24 hours = 1,440 minutes = 86,400 seconds = ...
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );
            Optional<Rate> rateToMicrosecond = esmUtils.getRate(
                self,
                DurationType.MICROSECOND
            );
            Optional<Rate> rateToMillisecond = esmUtils.getRate(
                self,
                DurationType.MILLISECOND
            );
            Optional<Rate> rateToSecond = esmUtils.getRate(
                self,
                DurationType.SECOND
            );
            Optional<Rate> rateToMinute = esmUtils.getRate(
                self,
                DurationType.MINUTE
            );
            Optional<Rate> rateToHour = esmUtils.getRate(
                self,
                DurationType.HOUR
            );

            if (
                !checkRate(rateToNanosecond, 86400000000000.0) ||
                !checkRate(rateToMicrosecond, 86400000000.0) ||
                !checkRate(rateToMillisecond, 86400000.0) ||
                !checkRate(rateToSecond, 86400.0) ||
                !checkRate(rateToMinute, 1440.0) ||
                !checkRate(rateToHour, 24.0)
            ) {
                return ValidationResult.fail(
                    "Rate of day (" +
                        self.getName() +
                        ") temporal measure unit is invalid"
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * Rate of week unit to smaller temporal unit(s) must be valid.
     *
     * EVL source: validations/measure/durationUnit.evl - WeekRateIsValid
     */
    @Constraint(
        name = CONSTRAINT_WEEK_RATE_IS_VALID,
        message = "Rate of week ({element.name}) temporal measure unit is invalid"
    )
    @Guard(method = GUARD_IS_WEEK)
    public ValidationRule weekRateIsValid() {
        return (element, ctx) -> {
            DurationUnit self = (DurationUnit) element;
            EsmUtils esmUtils = ctx.getEsmUtils();

            // week = 7 days = 168 hours = 10,080 minutes = 604,800 seconds = ...
            Optional<Rate> rateToNanosecond = esmUtils.getRate(
                self,
                DurationType.NANOSECOND
            );
            Optional<Rate> rateToMicrosecond = esmUtils.getRate(
                self,
                DurationType.MICROSECOND
            );
            Optional<Rate> rateToMillisecond = esmUtils.getRate(
                self,
                DurationType.MILLISECOND
            );
            Optional<Rate> rateToSecond = esmUtils.getRate(
                self,
                DurationType.SECOND
            );
            Optional<Rate> rateToMinute = esmUtils.getRate(
                self,
                DurationType.MINUTE
            );
            Optional<Rate> rateToHour = esmUtils.getRate(
                self,
                DurationType.HOUR
            );
            Optional<Rate> rateToDay = esmUtils.getRate(self, DurationType.DAY);

            if (
                !checkRate(rateToNanosecond, 604800000000000.0) ||
                !checkRate(rateToMicrosecond, 604800000000.0) ||
                !checkRate(rateToMillisecond, 604800000.0) ||
                !checkRate(rateToSecond, 604800.0) ||
                !checkRate(rateToMinute, 10080.0) ||
                !checkRate(rateToHour, 168.0) ||
                !checkRate(rateToDay, 7.0)
            ) {
                return ValidationResult.fail(
                    "Rate of week (" +
                        self.getName() +
                        ") temporal measure unit is invalid"
                );
            }

            return ValidationResult.pass();
        };
    }

    // ========================================================================
    // Guard Methods
    // ========================================================================

    public boolean isMicrosecond(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return (
            ((DurationUnit) element).getUnitType() == DurationType.MICROSECOND
        );
    }

    public boolean isMillisecond(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return (
            ((DurationUnit) element).getUnitType() == DurationType.MILLISECOND
        );
    }

    public boolean isSecond(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ((DurationUnit) element).getUnitType() == DurationType.SECOND;
    }

    public boolean isMinute(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ((DurationUnit) element).getUnitType() == DurationType.MINUTE;
    }

    public boolean isHour(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ((DurationUnit) element).getUnitType() == DurationType.HOUR;
    }

    public boolean isDay(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ((DurationUnit) element).getUnitType() == DurationType.DAY;
    }

    public boolean isWeek(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        return ((DurationUnit) element).getUnitType() == DurationType.WEEK;
    }

    // ========================================================================
    // Helper Methods
    // ========================================================================

    /**
     * Check if the rate (dividend / divisor) matches the expected multiplier.
     */
    private boolean checkRate(Optional<Rate> rate, double expectedMultiplier) {
        if (rate.isEmpty()) {
            return true; // No rate defined, so it's valid
        }

        Rate r = rate.get();
        double expected = r.getDivisor() * expectedMultiplier;

        // Use small epsilon for floating point comparison
        return Math.abs(r.getDividend() - expected) < 0.0001;
    }
}
