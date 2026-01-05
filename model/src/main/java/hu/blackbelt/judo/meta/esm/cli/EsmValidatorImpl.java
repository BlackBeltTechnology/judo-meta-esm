package hu.blackbelt.judo.meta.esm.cli;

import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.validation.EsmValidator;

/**
 * ESM validator implementation.
 * <p>
 * Implements {@link ModelValidator} from judo-cli-api for type-safe validation.
 */
public class EsmValidatorImpl implements ModelValidator {

    /**
     * Returns the model type identifier.
     *
     * @return "esm"
     */
    public String getModelType() {
        return "esm";
    }

    @Override
    public void validate(Logger logger, Object model) throws Exception {
        if (!(model instanceof EsmModel)) {
            throw new IllegalArgumentException(
                "Expected EsmModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        EsmModel esmModel = (EsmModel) model;
        EsmValidator.validateEsm(logger, esmModel);
    }

    /**
     * Validates the ESM model directly (type-safe convenience method).
     *
     * @param logger   the logger for validation messages
     * @param esmModel the ESM model to validate
     * @throws EsmModel.EsmValidationException if validation fails
     */
    public void validateModel(Logger logger, EsmModel esmModel) throws EsmModel.EsmValidationException {
        EsmValidator.validateEsm(logger, esmModel);
    }
}
