package hu.blackbelt.judo.meta.esm.cli;

import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.CliValidationException;
import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

/**
 * ESM validator implementation.
 * <p>
 * Implements {@link ModelValidator} from judo-cli-api for type-safe validation.
 * Uses Epsilon (EVL) validation.
 * <p>
 * Note: Zeta validation support was removed - see JNG-6354.
 */
public class EsmValidatorImpl implements ModelValidator {

    @Override
    public String getModelType() {
        return "esm";
    }

    @Override
    public void validate(Logger logger, Object model) throws CliValidationException {
        if (!(model instanceof EsmModel)) {
            throw new IllegalArgumentException(
                "Expected EsmModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        EsmModel esmModel = (EsmModel) model;

        try {
            EsmEpsilonValidator.validateEsm(logger, esmModel,
                EsmEpsilonValidator.calculateEsmValidationScriptURI());
        } catch (EsmModel.EsmValidationException e) {
            throw new CliValidationException("esm", e.getMessage(), e);
        } catch (Exception e) {
            throw new CliValidationException("esm",
                "EVL validation failed: " + e.getMessage(), e);
        }
    }
}
