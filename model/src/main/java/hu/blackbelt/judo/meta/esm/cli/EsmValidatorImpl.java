package hu.blackbelt.judo.meta.esm.cli;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import hu.blackbelt.judo.cli.api.ModelValidator;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.validation.EsmValidator;

/**
 * ESM validator implementation.
 * <p>
 * Implements {@link ModelValidator} from model-cli-api for type-safe validation.
 * <p>
 * Designer constraints can be enabled/disabled globally via {@link #setGlobalDesignerConstraintsEnabled(boolean)}
 * or per-instance via {@link #setDesignerConstraintsEnabled(boolean)}.
 */
public class EsmValidatorImpl implements ModelValidator {

    /**
     * Global flag to enable/disable designer constraint validation.
     * This is used as the default for new instances and can be configured via CLI.
     * Defaults to false (disabled).
     */
    private static boolean globalDesignerConstraintsEnabled = false;

    /**
     * Instance flag to enable/disable designer constraint validation.
     * Defaults to the global setting.
     */
    private boolean designerConstraintsEnabled = globalDesignerConstraintsEnabled;

    /**
     * Sets the global default for designer constraint validation.
     * <p>
     * This affects newly created validator instances and can be used
     * to configure validation behavior from CLI or programmatically.
     *
     * @param enabled true to enable designer constraints globally, false to disable
     */
    public static void setGlobalDesignerConstraintsEnabled(boolean enabled) {
        globalDesignerConstraintsEnabled = enabled;
    }

    /**
     * Returns the global default for designer constraint validation.
     *
     * @return true if designer constraints are enabled globally
     */
    public static boolean isGlobalDesignerConstraintsEnabled() {
        return globalDesignerConstraintsEnabled;
    }

    /**
     * Returns the model type identifier.
     *
     * @return "esm"
     */
    public String getModelType() {
        return "esm";
    }

    /**
     * Returns whether designer constraint validation is enabled for this instance.
     *
     * @return true if designer constraints are validated, false otherwise
     */
    public boolean isDesignerConstraintsEnabled() {
        return designerConstraintsEnabled;
    }

    /**
     * Enables or disables designer constraint validation for this instance.
     * <p>
     * Designer constraints are rules enforced by the JUDO Designer UI that
     * ensure models are well-formed for runtime behavior. Disabling these
     * constraints allows validating models that may have been created
     * programmatically with non-standard configurations.
     *
     * @param enabled true to enable designer constraints, false to disable
     * @return this instance for method chaining
     */
    public EsmValidatorImpl setDesignerConstraintsEnabled(boolean enabled) {
        this.designerConstraintsEnabled = enabled;
        return this;
    }

    @Override
    public void validate(Logger logger, Object model) throws Exception {
        if (!(model instanceof EsmModel)) {
            throw new IllegalArgumentException(
                "Expected EsmModel but got: " + (model == null ? "null" : model.getClass().getName()));
        }
        EsmModel esmModel = (EsmModel) model;

        // Run designer constraints FIRST (before EsmValidator throws on errors)
        if (designerConstraintsEnabled) {
            validateDesignerConstraints(logger, esmModel);
        }

        // Then run standard ESM validation
        EsmValidator.validateEsm(logger, esmModel);
    }

    /**
     * Validates the ESM model directly (type-safe convenience method).
     * Uses the current {@link #isDesignerConstraintsEnabled()} setting.
     *
     * @param logger   the logger for validation messages
     * @param esmModel the ESM model to validate
     * @throws EsmModel.EsmValidationException if validation fails
     */
    public void validateModel(Logger logger, EsmModel esmModel) throws EsmModel.EsmValidationException {
        // Run designer constraints FIRST (before EsmValidator throws on errors)
        if (designerConstraintsEnabled) {
            validateDesignerConstraints(logger, esmModel);
        }
        EsmValidator.validateEsm(logger, esmModel);
    }

    /**
     * Validates the ESM model with explicit control over designer constraint validation.
     *
     * @param logger                     the logger for validation messages
     * @param esmModel                   the ESM model to validate
     * @param validateDesignerConstraints true to validate designer constraints, false to skip
     * @throws EsmModel.EsmValidationException if validation fails
     */
    public void validateModel(Logger logger, EsmModel esmModel, boolean validateDesignerConstraints)
            throws EsmModel.EsmValidationException {
        // Run designer constraints FIRST (before EsmValidator throws on errors)
        if (validateDesignerConstraints) {
            validateDesignerConstraints(logger, esmModel);
        }
        EsmValidator.validateEsm(logger, esmModel);
    }

    /**
     * Validates designer constraints that are not enforced by the model build
     * but are required for correct runtime behavior.
     * <p>
     * These constraints are enforced by the JUDO Designer UI but can be bypassed
     * when editing models via CLI or direct model editing. See DESIGNER_RULES.md
     * for full documentation of these constraints.
     *
     * @param logger   the logger for validation messages
     * @param esmModel the ESM model to validate
     * @throws EsmModel.EsmValidationException if any designer constraint is violated
     */
    private void validateDesignerConstraints(Logger logger, EsmModel esmModel)
            throws EsmModel.EsmValidationException {
        List<String> errors = new ArrayList<>();

        // Validate EntityType constraints
        EsmUtils.getAllContents(esmModel.getResourceSet(), EntityType.class)
            .forEach(entity -> validateEntityTypeConstraints(entity, errors));

        // Validate TransferObjectType constraints (excluding EntityTypes)
        EsmUtils.getAllContents(esmModel.getResourceSet(), TransferObjectType.class)
            .stream()
            .filter(to -> !(to instanceof EntityType))
            .forEach(to -> validateTransferObjectTypeConstraints(to, errors));

        // Validate TwoWayRelationMember constraints
        EsmUtils.getAllContents(esmModel.getResourceSet(), TwoWayRelationMember.class)
            .forEach(rel -> validateTwoWayRelationMemberConstraints(rel, errors));

        if (!errors.isEmpty()) {
            logger.info("DESIGNER CONSTRAINT VIOLATIONS: " + errors.size());
            for (String error : errors) {
                logger.info("  [ERROR] DesignerConstraint: " + error);
            }
            throw new EsmModel.EsmValidationException(esmModel);
        }
    }

    /**
     * Validates EntityType-specific designer constraints.
     * <p>
     * EntityType constraints:
     * <ul>
     *   <li>Relations: relationKind ∈ {ASSOCIATION, COMPOSITION} - never AGGREGATION</li>
     *   <li>Members: memberType ∈ {STORED, DERIVED} - never TRANSIENT or MAPPED</li>
     *   <li>Operations: operationType ∈ {INSTANCE, STATIC, ABSTRACT, INITIALIZER} - never MAPPED</li>
     * </ul>
     */
    private void validateEntityTypeConstraints(EntityType entity, List<String> errors) {
        String entityFqn = EsmUtils.getNamespaceElementFQName(entity);

        // Check relations: no AGGREGATION allowed
        entity.getRelations().forEach(rel -> {
            if (rel.getRelationKind() == RelationKind.AGGREGATION) {
                errors.add("EntityType relation " + entityFqn + "." + rel.getName() +
                    " cannot use AGGREGATION (only ASSOCIATION or COMPOSITION allowed)");
            }
        });

        // Check data members: only STORED or DERIVED allowed
        entity.getAttributes().stream()
            .filter(attr -> attr instanceof DataMember)
            .map(attr -> (DataMember) attr)
            .forEach(attr -> {
                MemberType memberType = attr.getMemberType();
                if (memberType != MemberType.STORED && memberType != MemberType.DERIVED) {
                    errors.add("EntityType attribute " + entityFqn + "." + attr.getName() +
                        " cannot use " + memberType + " (only STORED or DERIVED allowed)");
                }
            });

        // Check relation members: only STORED or DERIVED allowed
        entity.getRelations().stream()
            .filter(rel -> rel instanceof OneWayRelationMember)
            .map(rel -> (OneWayRelationMember) rel)
            .forEach(rel -> {
                MemberType memberType = rel.getMemberType();
                if (memberType != MemberType.STORED && memberType != MemberType.DERIVED) {
                    errors.add("EntityType relation " + entityFqn + "." + rel.getName() +
                        " cannot use " + memberType + " (only STORED or DERIVED allowed)");
                }
            });

        // Check operations: no MAPPED allowed
        entity.getOperations().forEach(op -> {
            if (op.getOperationType() == OperationType.MAPPED) {
                errors.add("EntityType operation " + entityFqn + "." + op.getName() +
                    " cannot use MAPPED (only INSTANCE, STATIC, ABSTRACT, or INITIALIZER allowed)");
            }
        });
    }

    /**
     * Validates TransferObjectType-specific designer constraints.
     * <p>
     * TransferObjectType constraints:
     * <ul>
     *   <li>Relations: relationKind ∈ {ASSOCIATION, AGGREGATION} - never COMPOSITION</li>
     *   <li>Members: memberType ∈ {MAPPED, DERIVED, TRANSIENT} - never STORED</li>
     *   <li>Operations: operationType ∈ {INSTANCE, MAPPED, STATIC, INITIALIZER} - never ABSTRACT</li>
     *   <li>Unmapped TO: only STATIC operations (no MAPPED or INSTANCE)</li>
     * </ul>
     */
    private void validateTransferObjectTypeConstraints(TransferObjectType to, List<String> errors) {
        String toFqn = EsmUtils.getNamespaceElementFQName(to);
        boolean isMapped = to.getMapping() != null;

        // Check relations: no COMPOSITION allowed
        to.getRelations().forEach(rel -> {
            if (rel.getRelationKind() == RelationKind.COMPOSITION) {
                errors.add("TransferObjectType relation " + toFqn + "." + rel.getName() +
                    " cannot use COMPOSITION (only ASSOCIATION or AGGREGATION allowed)");
            }
        });

        // Check data members: no STORED allowed
        to.getAttributes().stream()
            .filter(attr -> attr instanceof DataMember)
            .map(attr -> (DataMember) attr)
            .forEach(attr -> {
                if (attr.getMemberType() == MemberType.STORED) {
                    errors.add("TransferObjectType attribute " + toFqn + "." + attr.getName() +
                        " cannot use STORED (only MAPPED, DERIVED, or TRANSIENT allowed)");
                }
            });

        // Check relation members: no STORED allowed
        to.getRelations().stream()
            .filter(rel -> rel instanceof OneWayRelationMember)
            .map(rel -> (OneWayRelationMember) rel)
            .forEach(rel -> {
                if (rel.getMemberType() == MemberType.STORED) {
                    errors.add("TransferObjectType relation " + toFqn + "." + rel.getName() +
                        " cannot use STORED (only MAPPED, DERIVED, or TRANSIENT allowed)");
                }
            });

        // Check operations
        to.getOperations().forEach(op -> {
            // No ABSTRACT allowed on TransferObjectType
            if (op.getOperationType() == OperationType.ABSTRACT) {
                errors.add("TransferObjectType operation " + toFqn + "." + op.getName() +
                    " cannot use ABSTRACT (only INSTANCE, MAPPED, STATIC, or INITIALIZER allowed)");
            }

            // Unmapped TO: only STATIC operations allowed
            if (!isMapped) {
                OperationType opType = op.getOperationType();
                if (opType == OperationType.MAPPED || opType == OperationType.INSTANCE) {
                    errors.add("Unmapped TransferObjectType operation " + toFqn + "." + op.getName() +
                        " cannot use " + opType + " (only STATIC allowed for unmapped transfer objects)");
                }
            }
        });
    }

    /**
     * Validates TwoWayRelationMember-specific designer constraints.
     * <p>
     * TwoWayRelationMember can only be created on EntityType - never on TransferObjectType.
     */
    private void validateTwoWayRelationMemberConstraints(TwoWayRelationMember rel, List<String> errors) {
        if (rel.eContainer() != null && !(rel.eContainer() instanceof EntityType)) {
            String containerName = rel.eContainer() instanceof TransferObjectType
                ? EsmUtils.getNamespaceElementFQName((TransferObjectType) rel.eContainer())
                : "unknown";
            errors.add("TwoWayRelationMember " + containerName + "." + rel.getName() +
                " can only exist in EntityType, not in TransferObjectType");
        }
    }
}
