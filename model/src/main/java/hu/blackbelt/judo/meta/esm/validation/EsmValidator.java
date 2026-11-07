package hu.blackbelt.judo.meta.esm.validation;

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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.validation.core.*;
import java.util.*;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;

/**
 * Entry point for Java-based ESM model validation.
 *
 * <p>This validator provides a native Java alternative to EVL (Epsilon Validation Language)
 * validation with better IDE integration, debugging support, and performance.</p>
 *
 * <p>Example usage:</p>
 * <pre>
 * {@code
 * EsmValidator.validateEsm(log, esmModel);
 * }
 * </pre>
 */
public class EsmValidator {

    /**
     * Validate ESM model using Java validation rules.
     *
     * @param log the logger
     * @param esmModel the model to validate
     * @throws EsmModel.EsmValidationException if validation fails
     */
    public static void validateEsm(Logger log, EsmModel esmModel)
        throws EsmModel.EsmValidationException {
        validateEsm(log, esmModel, null, null, false);
    }

    /**
     * Validate ESM model with expected errors and warnings (for testing).
     *
     * @param log the logger
     * @param esmModel the model to validate
     * @param expectedErrors expected error constraint names
     * @param expectedWarnings expected warning constraint names
     * @throws EsmModel.EsmValidationException if validation fails
     */
    public static void validateEsm(
        Logger log,
        EsmModel esmModel,
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) throws EsmModel.EsmValidationException {
        validateEsm(log, esmModel, expectedErrors, expectedWarnings, false);
    }

    /**
     * Validate ESM model with all options.
     *
     * @param log the logger
     * @param esmModel the model to validate
     * @param expectedErrors expected error constraint names
     * @param expectedWarnings expected warning constraint names
     * @param parallel use parallel execution
     * @throws EsmModel.EsmValidationException if validation fails
     */
    public static void validateEsm(
        Logger log,
        EsmModel esmModel,
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings,
        boolean parallel
    ) throws EsmModel.EsmValidationException {
        log.info("Starting Java-based ESM validation...");

        // Create validation infrastructure
        ValidationRegistry registry = new ValidationRegistry();
        ExtensionMethodRegistry extensionRegistry =
            new ExtensionMethodRegistry();

        // Register extension methods
        try {
            extensionRegistry.register(
                hu.blackbelt.judo.meta.esm.validation.extensions
                    .NamedElementExtensions.class
            );
            log.debug("Registered extension methods");
        } catch (Exception e) {
            log.error("Failed to register extension methods", e);
            throw e;
        }

        // TODO: Register additional extension method classes as they are implemented
        // extensionRegistry.register(EntityTypeExtensions.class);
        // etc.

        // Create validation context
        ValidationContext context = new ValidationContext(
            new EsmUtils(),
            esmModel.getResourceSet(),
            extensionRegistry
        );

        // Register validation rule classes
        // Register namespace validations (proof-of-concept)
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.namespace
                    .NamedElementValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.namespace
                    .ModelValidations.class
            );
            log.debug("Registered namespace validation rules");
        } catch (Exception e) {
            log.error("Failed to register namespace validations", e);
            throw e;
        }

        // Register structure validations
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .EntityTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .GeneralizationValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .ClassValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .DataMemberValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .RelationFeatureValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .OneWayRelationMemberValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .TwoWayRelationMemberValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .TransferObjectTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .StaticDataValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .DataFeatureValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .QueryFeatureValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .StaticNavigationValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .ReferenceTypedElementValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .SequenceValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.structure
                    .ConstraintValidations.class
            );
            log.debug("Registered structure validation rules");
        } catch (Exception e) {
            log.error("Failed to register structure validations", e);
            throw e;
        }

        // Register type validations
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .CardinalityValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .EnumerationTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .EnumerationMemberValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .NumericTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .StringTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .TimestampTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.type
                    .TimeTypeValidations.class
            );
            log.debug("Registered type validation rules");
        } catch (Exception e) {
            log.error("Failed to register type validations", e);
            throw e;
        }

        // Register measure validations
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.measure
                    .MeasureValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.measure
                    .UnitValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.measure
                    .MeasuredTypeValidations.class
            );
            // EVL parity: DurationUnit rate constraints (were implemented but never registered)
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.measure
                    .DurationUnitValidations.class
            );
            log.debug("Registered measure validation rules");
        } catch (Exception e) {
            log.error("Failed to register measure validations", e);
            throw e;
        }

        // Register operation validations
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.operation
                    .OperationValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.operation
                    .ParameterValidations.class
            );
            log.debug("Registered operation validation rules");
        } catch (Exception e) {
            log.error("Failed to register operation validations", e);
            throw e;
        }

        // Register access point validations
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.accesspoint
                    .ActorTypeValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.accesspoint
                    .AccessValidations.class
            );
            // EVL parity: ClaimAttributeMustBeDefined (was implemented but never registered)
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.accesspoint
                    .ClaimValidations.class
            );
            log.debug("Registered access point validation rules");
        } catch (Exception e) {
            log.error("Failed to register access point validations", e);
            throw e;
        }

        // Register UI validations
        try {
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .WidgetValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .DataColumnValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .TabularReferenceFieldValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .ReferenceFieldValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .TransferObjectViewValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .ComponentValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .MenuItemValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .ActionButtonValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .ActionGroupValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .TransferObjectTableValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .OperationFormValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .ContainerValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .GroupValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .IconValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .TableOperationValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .DataFieldValidations.class
            );
            // EVL parity: relation column + menu item access/operation rules (were implemented but never registered)
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .RelationColumnValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .MenuItemAccessValidations.class
            );
            registry.register(
                hu.blackbelt.judo.meta.esm.validation.rules.ui
                    .MenuItemOperationValidations.class
            );
            log.debug("Registered UI validation rules");
        } catch (Exception e) {
            log.error("Failed to register UI validations", e);
            throw e;
        }

        // TODO: Register other validation categories as they are implemented
        // etc.

        // Set the registry on the context for satisfies() evaluation
        context.setValidationRegistry(registry);

        // Create executor
        ValidationExecutor executor = new ValidationExecutor(
            registry,
            context,
            parallel
        );

        try {
            // Collect all elements to validate using EsmUtils
            // Get the Model element first to use as anchor for getAllContents
            Model model = EsmUtils.getAllContents(
                esmModel
                    .getResourceSet()
                    .getResources()
                    .get(0)
                    .getContents()
                    .get(0),
                Model.class
            )
                .findFirst()
                .orElse(null);

            List<EObject> allElements;
            if (model != null) {
                allElements = EsmUtils.getAllContents(
                    model,
                    EObject.class
                ).collect(Collectors.toList());
                // Add the model itself since getAllContents doesn't include the root
                allElements.add(0, model);
            } else {
                // Fallback to manual iteration if no Model found
                allElements = new ArrayList<>();
                esmModel
                    .getResourceSet()
                    .getResources()
                    .forEach(resource -> {
                        Iterator<EObject> it = resource.getAllContents();
                        while (it.hasNext()) {
                            allElements.add(it.next());
                        }
                    });
            }

            log.info("Validating " + allElements.size() + " elements...");

            // Execute validation
            List<ValidationResult> failures = executor.validate(allElements);

            // Separate errors and warnings
            List<ValidationResult> errors = failures
                .stream()
                .filter(r -> r.getSeverity() == Severity.ERROR)
                .collect(Collectors.toList());

            List<ValidationResult> warnings = failures
                .stream()
                .filter(r -> r.getSeverity() == Severity.WARNING)
                .collect(Collectors.toList());

            log.info(
                "Validation complete: " +
                    errors.size() +
                    " errors, " +
                    warnings.size() +
                    " warnings"
            );

            // Check against expected results and determine if there are unexpected issues
            boolean hasUnexpected = false;
            if (expectedErrors != null || expectedWarnings != null) {
                hasUnexpected = checkExpectedResults(
                    log,
                    errors,
                    warnings,
                    expectedErrors,
                    expectedWarnings
                );
            }

            // Throw exception if there are unexpected failures or errors when none expected
            if (!errors.isEmpty()) {
                logFailures(log, errors, "ERRORS");
                if (expectedErrors == null || hasUnexpected) {
                    throw new EsmModel.EsmValidationException(esmModel);
                }
            }

            if (!warnings.isEmpty()) {
                logFailures(log, warnings, "WARNINGS");
            }
        } finally {
            executor.shutdown();
        }
    }

    private static boolean checkExpectedResults(
        Logger log,
        List<ValidationResult> errors,
        List<ValidationResult> warnings,
        Collection<String> expectedErrors,
        Collection<String> expectedWarnings
    ) {
        Set<String> actualErrors = errors
            .stream()
            .map(ValidationResult::getConstraintName)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Set<String> actualWarnings = warnings
            .stream()
            .map(ValidationResult::getConstraintName)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        Set<String> expectedErrorSet = expectedErrors != null
            ? new HashSet<>(expectedErrors)
            : Collections.emptySet();
        Set<String> expectedWarningSet = expectedWarnings != null
            ? new HashSet<>(expectedWarnings)
            : Collections.emptySet();

        // Find unexpected and missing errors
        Set<String> unexpectedErrors = new HashSet<>(actualErrors);
        unexpectedErrors.removeAll(expectedErrorSet);

        Set<String> missingErrors = new HashSet<>(expectedErrorSet);
        missingErrors.removeAll(actualErrors);

        // Only check warnings if expectedWarnings was explicitly provided (not null)
        // null means "we don't care about warnings"
        Set<String> unexpectedWarnings = Collections.emptySet();
        Set<String> missingWarnings = Collections.emptySet();
        if (expectedWarnings != null) {
            unexpectedWarnings = new HashSet<>(actualWarnings);
            unexpectedWarnings.removeAll(expectedWarningSet);
            missingWarnings = new HashSet<>(expectedWarningSet);
            missingWarnings.removeAll(actualWarnings);
        }

        boolean hasUnexpected =
            !unexpectedErrors.isEmpty() ||
            !missingErrors.isEmpty() ||
            !unexpectedWarnings.isEmpty() ||
            !missingWarnings.isEmpty();

        if (hasUnexpected) {
            log.error("Validation result mismatch:");
            log.error("  Actual errors: " + actualErrors);
            log.error("  Expected errors: " + expectedErrorSet);
            log.error("  Actual warnings: " + actualWarnings);
            log.error("  Expected warnings: " + expectedWarningSet);
            if (!unexpectedErrors.isEmpty()) {
                log.error("  Unexpected errors: " + unexpectedErrors);
            }
            if (!missingErrors.isEmpty()) {
                log.error("  Missing errors: " + missingErrors);
            }
            if (!unexpectedWarnings.isEmpty()) {
                log.error("  Unexpected warnings: " + unexpectedWarnings);
            }
            if (!missingWarnings.isEmpty()) {
                log.error("  Missing warnings: " + missingWarnings);
            }
        }

        return hasUnexpected;
    }

    private static void logFailures(
        Logger log,
        List<ValidationResult> failures,
        String label
    ) {
        log.info(label + ": " + failures.size());
        for (ValidationResult failure : failures) {
            log.info(
                "  [" +
                    failure.getSeverity() +
                    "] " +
                    failure.getConstraintName() +
                    ": " +
                    failure.getMessage()
            );
        }
    }
}
