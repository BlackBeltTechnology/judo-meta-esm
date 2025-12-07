package hu.blackbelt.judo.meta.esm.validation.rules.accesspoint;

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.validation.annotation.Constraint;
import hu.blackbelt.judo.meta.esm.validation.annotation.Critique;
import hu.blackbelt.judo.meta.esm.validation.annotation.Guard;
import hu.blackbelt.judo.meta.esm.validation.annotation.Satisfies;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationResult;
import hu.blackbelt.judo.meta.esm.validation.core.ValidationRule;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;

/**
 * Validation rules for ActorType.
 *
 * Source EVL file:
 * - validations/accesspoint/actorType.evl
 */
@hu.blackbelt.judo.meta.esm.validation.annotation.ValidationContext(
    ActorType.class
)
public class ActorTypeValidations {

    // Constraint names
    public static final String CONSTRAINT_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER =
        "AtLeastOneClaimAttributeIsIdentifier";
    public static final String CONSTRAINT_CLAIM_ATTRIBUTES_ARE_MEMBERS_OF_PRINCIPAL =
        "ClaimAttributesAreMembersOfPrincipal";
    public static final String CONSTRAINT_REALM_IS_DEFINED_IF_NOT_ANONYMOUS =
        "RealmIsDefinedIfNotAnonymous";
    public static final String CONSTRAINT_MANAGED_ACTORS_USERNAME_OR_EMAIL_CLAIM_IS_SPECIFIED =
        "ManagedActorsUsernameOrEmailClaimIsSpecified";
    public static final String CONSTRAINT_ONLY_ONE_EMAIL_CLAIM_IS_DEFINED =
        "OnlyOneEmailClaimIsDefined";
    public static final String CONSTRAINT_ONLY_ONE_USERNAME_CLAIM_IS_DEFINED =
        "OnlyOneUsernameClaimIsDefined";
    public static final String CONSTRAINT_ALL_CLAIMS_ARE_REFERENCING_DIFFERENT_ATTRIBUTES =
        "AllClaimsAreReferencingDifferentAttributes";
    public static final String CONSTRAINT_CLAIM_OF_MAPPED_ACTOR_IS_NOT_TRANSIENT =
        "ClaimOfMappedActorIsNotTransient";
    public static final String CONSTRAINT_CLAIM_OF_MAPPED_ACTOR_IS_VALID_MAPPED =
        "ClaimOfMappedActorIsValidMapped";
    public static final String CONSTRAINT_CLAIM_OF_MAPPED_ACTOR_IS_VALID_STORED =
        "ClaimOfMappedActorIsValidStored";

    // Critique names
    public static final String CRITIQUE_PRINCIPAL_HAS_NO_RELATIONS_AND_OPERATIONS =
        "PrincipalHasNoRelationsAndOperations";

    // Guard method names
    public static final String GUARD_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER =
        "guardAtLeastOneClaimAttributeIsIdentifier";
    public static final String GUARD_CLAIM_ATTRIBUTES_ARE_MEMBERS_OF_PRINCIPAL =
        "guardClaimAttributesAreMembersOfPrincipal";
    public static final String GUARD_REALM_IS_DEFINED_IF_NOT_ANONYMOUS =
        "guardRealmIsDefinedIfNotAnonymous";
    public static final String GUARD_MANAGED_ACTORS_USERNAME_OR_EMAIL_CLAIM_IS_SPECIFIED =
        "guardManagedActorsUsernameOrEmailClaimIsSpecified";
    public static final String GUARD_CLAIM_OF_MAPPED_ACTOR =
        "guardClaimOfMappedActor";
    public static final String GUARD_PRINCIPAL_HAS_NO_RELATIONS_AND_OPERATIONS =
        "guardPrincipalHasNoRelationsAndOperations";

    /**
     * EVL: AtLeastOneClaimAttributeIsIdentifier (constraint)
     */
    @Constraint(
        name = CONSTRAINT_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER,
        message = "At least one claim must reference an identifier"
    )
    @Guard(method = GUARD_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER)
    public ValidationRule atLeastOneClaimAttributeIsIdentifier() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            boolean principalIsMapped =
                self.getPrincipal() != null && self.getPrincipal().isMapped();

            if (principalIsMapped && self.getIdentifierClaim() == null) {
                return ValidationResult.fail(
                    "At least one claim of actor type: " +
                        self.getName() +
                        " must reference an identifier"
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardAtLeastOneClaimAttributeIsIdentifier(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActorType self = (ActorType) element;
        return self.getPrincipal() != null;
    }

    /**
     * EVL: ClaimAttributesAreMembersOfPrincipal (constraint)
     */
    @Constraint(
        name = CONSTRAINT_CLAIM_ATTRIBUTES_ARE_MEMBERS_OF_PRINCIPAL,
        message = "Claim attributes must be members of the principal"
    )
    @Guard(method = GUARD_CLAIM_ATTRIBUTES_ARE_MEMBERS_OF_PRINCIPAL)
    public ValidationRule claimAttributesAreMembersOfPrincipal() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            boolean principalDefined = self.getPrincipal() != null;

            // Use Stream to check if all claims have their attributes in the principal
            boolean allClaimsValid =
                principalDefined &&
                self
                    .getClaims()
                    .stream()
                    .allMatch(claim ->
                        EsmUtils.getAllDataMembers(
                            self.getPrincipal()
                        ).contains(claim.getAttribute())
                    );

            if (!allClaimsValid) {
                return ValidationResult.fail(
                    "Attributes referenced by claims must be members of the principal of actor type: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardClaimAttributesAreMembersOfPrincipal(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActorType self = (ActorType) element;
        return self.getClaims() != null && !self.getClaims().isEmpty();
    }

    /**
     * EVL: RealmIsDefinedIfNotAnonymous (constraint)
     */
    @Constraint(
        name = CONSTRAINT_REALM_IS_DEFINED_IF_NOT_ANONYMOUS,
        message = "Realm must be defined for non anonymous actor type"
    )
    @Guard(method = GUARD_REALM_IS_DEFINED_IF_NOT_ANONYMOUS)
    public ValidationRule realmIsDefinedIfNotAnonymous() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            boolean realmDefined =
                self.getRealm() != null && !self.getRealm().trim().isEmpty();

            if (!realmDefined) {
                return ValidationResult.fail(
                    "Realm must be defined for non anonymous actor type: " +
                        self.getName()
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardRealmIsDefinedIfNotAnonymous(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActorType self = (ActorType) element;
        return !self.isEffectiveAnonymous();
    }

    /**
     * EVL: ManagedActorsUsernameOrEmailClaimIsSpecified (constraint)
     */
    @Constraint(
        name = CONSTRAINT_MANAGED_ACTORS_USERNAME_OR_EMAIL_CLAIM_IS_SPECIFIED,
        message = "Managed actor must have USERNAME or EMAIL claim"
    )
    @Guard(method = GUARD_MANAGED_ACTORS_USERNAME_OR_EMAIL_CLAIM_IS_SPECIFIED)
    public ValidationRule managedActorsUsernameOrEmailClaimIsSpecified() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            boolean hasUsernameOrEmail = self
                .getClaims()
                .stream()
                .anyMatch(
                    c ->
                        c.getClaimType() == ClaimType.USERNAME ||
                        c.getClaimType() == ClaimType.EMAIL
                );

            if (!hasUsernameOrEmail) {
                return ValidationResult.fail(
                    "Managed actor: " +
                        self.getName() +
                        " must have a USERNAME or an EMAIL claim specified."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardManagedActorsUsernameOrEmailClaimIsSpecified(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActorType self = (ActorType) element;
        return self.isEffectiveManaged();
    }

    /**
     * EVL: OnlyOneEmailClaimIsDefined (constraint)
     */
    @Constraint(
        name = CONSTRAINT_ONLY_ONE_EMAIL_CLAIM_IS_DEFINED,
        message = "Only one EMAIL claim can be defined"
    )
    public ValidationRule onlyOneEmailClaimIsDefined() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            List<Claim> emailClaims = self
                .getClaims()
                .stream()
                .filter(c -> c.getClaimType() == ClaimType.EMAIL)
                .collect(Collectors.toList());

            if (emailClaims.size() > 1) {
                String claimNames = emailClaims
                    .stream()
                    .map(c -> {
                        String containerName = c
                                    .getAttribute()
                                    .eContainer() instanceof
                                hu.blackbelt.judo.meta.esm.namespace.NamedElement
                            ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) c
                                      .getAttribute()
                                      .eContainer()).getName()
                            : "unknown";
                        return containerName + "." + c.getAttribute().getName();
                    })
                    .collect(Collectors.joining(", "));

                return ValidationResult.fail(
                    "Only one EMAIL claim can be defined, but actor type " +
                        self.getName() +
                        " has more than one: " +
                        claimNames
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: OnlyOneUsernameClaimIsDefined (constraint)
     */
    @Constraint(
        name = CONSTRAINT_ONLY_ONE_USERNAME_CLAIM_IS_DEFINED,
        message = "Only one USERNAME claim can be defined"
    )
    public ValidationRule onlyOneUsernameClaimIsDefined() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            List<Claim> usernameClaims = self
                .getClaims()
                .stream()
                .filter(c -> c.getClaimType() == ClaimType.USERNAME)
                .collect(Collectors.toList());

            if (usernameClaims.size() > 1) {
                String claimNames = usernameClaims
                    .stream()
                    .map(c -> {
                        String containerName = c
                                    .getAttribute()
                                    .eContainer() instanceof
                                hu.blackbelt.judo.meta.esm.namespace.NamedElement
                            ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) c
                                      .getAttribute()
                                      .eContainer()).getName()
                            : "unknown";
                        return containerName + "." + c.getAttribute().getName();
                    })
                    .collect(Collectors.joining(", "));

                return ValidationResult.fail(
                    "Only one USERNAME claim can be defined, but actor type " +
                        self.getName() +
                        " has more than one: " +
                        claimNames
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: AllClaimsAreReferencingDifferentAttributes (constraint)
     */
    @Constraint(
        name = CONSTRAINT_ALL_CLAIMS_ARE_REFERENCING_DIFFERENT_ATTRIBUTES,
        message = "EMAIL and UNDEFINED claims must reference different attributes"
    )
    public ValidationRule allClaimsAreReferencingDifferentAttributes() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            List<Claim> nonUsernameClaims = self
                .getClaims()
                .stream()
                .filter(c -> c.getClaimType() != ClaimType.USERNAME)
                .collect(Collectors.toList());

            // Check for duplicate attributes using Stream - find claims that share the same attribute
            boolean hasDuplicates = nonUsernameClaims
                .stream()
                .anyMatch(claim ->
                    nonUsernameClaims
                        .stream()
                        .anyMatch(
                            c ->
                                c != claim &&
                                c.getAttribute() == claim.getAttribute()
                        )
                );

            if (hasDuplicates) {
                // Collect duplicate attribute names
                String duplicateNames = nonUsernameClaims
                    .stream()
                    .filter(c ->
                        nonUsernameClaims
                            .stream()
                            .anyMatch(
                                c2 ->
                                    c2 != c &&
                                    c2.getAttribute() == c.getAttribute()
                            )
                    )
                    .map(c -> {
                        String containerName = c
                                    .getAttribute()
                                    .eContainer() instanceof
                                hu.blackbelt.judo.meta.esm.namespace.NamedElement
                            ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) c
                                      .getAttribute()
                                      .eContainer()).getName()
                            : "unknown";
                        return containerName + "." + c.getAttribute().getName();
                    })
                    .distinct()
                    .collect(Collectors.joining(", "));

                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.namespace.NamedElement
                    ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                    : "unknown";

                return ValidationResult.fail(
                    "EMAIL and UNDEFINED claims of actor type: " +
                        containerName +
                        " must reference different attributes, but the following attributes are referenced by more than one claims: " +
                        duplicateNames
                );
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: ClaimOfMappedActorIsNotTransient (constraint)
     */
    @Constraint(
        name = CONSTRAINT_CLAIM_OF_MAPPED_ACTOR_IS_NOT_TRANSIENT,
        message = "Claim attribute of mapped actor cannot be transient"
    )
    @Guard(method = GUARD_CLAIM_OF_MAPPED_ACTOR)
    @Satisfies(
        constraints = CONSTRAINT_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER
    )
    public ValidationRule claimOfMappedActorIsNotTransient() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;
            Claim identifierClaim = self.getIdentifierClaim();

            if (
                identifierClaim.getAttribute().getMemberType() ==
                MemberType.TRANSIENT
            ) {
                String containerName = self.eContainer() instanceof
                        hu.blackbelt.judo.meta.esm.namespace.NamedElement
                    ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                    : "unknown";
                return ValidationResult.fail(
                    "Claim attribute: " +
                        identifierClaim.getAttribute().getName() +
                        " of mapped actor: " +
                        containerName +
                        " cannot be transient."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardClaimOfMappedActor(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActorType self = (ActorType) element;
        return (
            self.getPrincipal() != null &&
            self.getPrincipal().isMapped() &&
            self.getIdentifierClaim() != null
        );
    }

    /**
     * EVL: ClaimOfMappedActorIsValidMapped (constraint)
     */
    @Constraint(
        name = CONSTRAINT_CLAIM_OF_MAPPED_ACTOR_IS_VALID_MAPPED,
        message = "Claim attribute must be mapped to identifier or derived"
    )
    @Guard(method = GUARD_CLAIM_OF_MAPPED_ACTOR)
    @Satisfies(
        constraints = CONSTRAINT_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER
    )
    public ValidationRule claimOfMappedActorIsValidMapped() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;
            Claim identifierClaim = self.getIdentifierClaim();

            if (
                identifierClaim.getAttribute().getMemberType() ==
                MemberType.MAPPED
            ) {
                if (
                    identifierClaim.getAttribute().getBinding() != null &&
                    identifierClaim.getAttribute().getBinding() instanceof
                        hu.blackbelt.judo.meta.esm.structure.DataMember &&
                    ((hu.blackbelt.judo.meta.esm.structure.DataMember) identifierClaim
                            .getAttribute()
                            .getBinding()).getMemberType() ==
                    MemberType.STORED
                ) {
                    if (
                        !identifierClaim
                            .getAttribute()
                            .getBinding()
                            .isIdentifier()
                    ) {
                        String containerName = self.eContainer() instanceof
                                hu.blackbelt.judo.meta.esm.namespace.NamedElement
                            ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                            : "unknown";
                        return ValidationResult.fail(
                            "Claim attribute: " +
                                identifierClaim.getAttribute().getName() +
                                " of mapped actor: " +
                                containerName +
                                " must be mapped to identifier or derived."
                        );
                    }
                }
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: ClaimOfMappedActorIsValidStored (constraint)
     */
    @Constraint(
        name = CONSTRAINT_CLAIM_OF_MAPPED_ACTOR_IS_VALID_STORED,
        message = "Claim attribute must be identifier or derived"
    )
    @Guard(method = GUARD_CLAIM_OF_MAPPED_ACTOR)
    @Satisfies(
        constraints = CONSTRAINT_AT_LEAST_ONE_CLAIM_ATTRIBUTE_IS_IDENTIFIER
    )
    public ValidationRule claimOfMappedActorIsValidStored() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;
            Claim identifierClaim = self.getIdentifierClaim();

            if (
                identifierClaim.getAttribute().getMemberType() ==
                MemberType.STORED
            ) {
                if (!identifierClaim.getAttribute().isIdentifier()) {
                    String containerName = self.eContainer() instanceof
                            hu.blackbelt.judo.meta.esm.namespace.NamedElement
                        ? ((hu.blackbelt.judo.meta.esm.namespace.NamedElement) self.eContainer()).getName()
                        : "unknown";
                    return ValidationResult.fail(
                        "Claim attribute: " +
                            identifierClaim.getAttribute().getName() +
                            " of mapped actor: " +
                            containerName +
                            " must be identifier or derived."
                    );
                }
            }

            return ValidationResult.pass();
        };
    }

    /**
     * EVL: PrincipalHasNoRelationsAndOperations (critique)
     */
    @Critique(
        name = CRITIQUE_PRINCIPAL_HAS_NO_RELATIONS_AND_OPERATIONS,
        message = "Principal should not have relations and operations"
    )
    @Guard(method = GUARD_PRINCIPAL_HAS_NO_RELATIONS_AND_OPERATIONS)
    public ValidationRule principalHasNoRelationsAndOperations() {
        return (element, ctx) -> {
            ActorType self = (ActorType) element;

            boolean hasRelations = !EsmUtils.getAllRelationFeatures(
                self.getPrincipal()
            ).isEmpty();
            boolean hasOperations = !EsmUtils.getAllOperations(
                self.getPrincipal()
            ).isEmpty();

            if (hasRelations || hasOperations) {
                return ValidationResult.fail(
                    "Principal of actor " +
                        self.getName() +
                        " should not have relations and operations."
                );
            }

            return ValidationResult.pass();
        };
    }

    public boolean guardPrincipalHasNoRelationsAndOperations(
        EObject element,
        hu.blackbelt.judo.meta.esm.validation.core.ValidationContext ctx
    ) {
        ActorType self = (ActorType) element;
        return self.getPrincipal() != null;
    }
}
