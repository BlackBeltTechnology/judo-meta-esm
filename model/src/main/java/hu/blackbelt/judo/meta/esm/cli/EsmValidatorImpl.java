package hu.blackbelt.judo.meta.esm.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.CliValidationException;
import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.cli.api.ValidationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.validation.EsmValidator;

/**
 * ESM validator implementation.
 * <p>
 * Implements {@link ModelValidator} from judo-cli-api for type-safe validation.
 * Supports both Epsilon (EVL) and Zeta (Java) validation engines.
 */
public class EsmValidatorImpl implements ModelValidator {

    @Override
    public String getModelType() {
        return "esm";
    }

    @Override
    public Set<ValidationType> getSupportedTypes() {
        return Set.of(ValidationType.EPSILON, ValidationType.ZETA, ValidationType.BOTH);
    }

    @Override
    public void validate(Logger logger, Object model) throws CliValidationException {
        // Default to EPSILON validation
        validate(logger, model, ValidationType.EPSILON);
    }

    @Override
    public void validate(Logger logger, Object model, ValidationType type) throws CliValidationException {
        if (!(model instanceof EsmModel)) {
            throw new IllegalArgumentException(
                "Expected EsmModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        EsmModel esmModel = (EsmModel) model;

        List<CliValidationException> exceptions = new ArrayList<>();

        // Run EPSILON validation
        if (type == ValidationType.EPSILON || type == ValidationType.BOTH) {
            try {
                validateWithEpsilon(logger, esmModel);
            } catch (CliValidationException e) {
                exceptions.add(e);
            }
        }

        // Run ZETA validation
        if (type == ValidationType.ZETA || type == ValidationType.BOTH) {
            try {
                validateWithZeta(logger, esmModel);
            } catch (CliValidationException e) {
                exceptions.add(e);
            }
        }

        // If there were any exceptions, combine and throw
        if (!exceptions.isEmpty()) {
            if (exceptions.size() == 1) {
                throw exceptions.get(0);
            }
            // Combine all errors from multiple validators
            List<String> allErrors = new ArrayList<>();
            for (CliValidationException e : exceptions) {
                for (String error : e.getErrors()) {
                    String prefix = e.getValidationType() != null 
                        ? "[" + e.getValidationType().name() + "] " 
                        : "";
                    allErrors.add(prefix + error);
                }
            }
            throw new CliValidationException("esm", type, allErrors);
        }
    }

    private void validateWithEpsilon(Logger logger, EsmModel esmModel) throws CliValidationException {
        try {
            EsmEpsilonValidator.validateEsm(logger, esmModel, 
                EsmEpsilonValidator.calculateEsmValidationScriptURI());
        } catch (EsmModel.EsmValidationException e) {
            throw new CliValidationException("esm", ValidationType.EPSILON, e.getMessage(), e);
        } catch (Exception e) {
            throw new CliValidationException("esm", ValidationType.EPSILON, 
                "Epsilon validation failed: " + e.getMessage(), e);
        }
    }

    private void validateWithZeta(Logger logger, EsmModel esmModel) throws CliValidationException {
        try {
            EsmValidator.validateEsm(logger, esmModel);
        } catch (EsmModel.EsmValidationException e) {
            throw new CliValidationException("esm", ValidationType.ZETA, e.getMessage(), e);
        }
    }
}
