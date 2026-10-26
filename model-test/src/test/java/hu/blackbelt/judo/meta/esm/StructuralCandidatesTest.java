package hu.blackbelt.judo.meta.esm;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static org.junit.jupiter.api.Assertions.assertEquals;

import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Task 1.9: structural reference candidates. */
class StructuralCandidatesTest {

    @Test
    void superTypesExcludeSelfDescendantsAndOtherLayer() {
        EsmTestFixture f = new EsmTestFixture();

        assertEquals(List.of(f.order), EsmUtils.getSuperTypeCandidates(f.person));
        assertEquals(List.of(f.person, f.order), EsmUtils.getSuperTypeCandidates(f.employee));
        assertEquals(List.of(f.userInfo), EsmUtils.getSuperTypeCandidates(f.personInfo));
        assertEquals(Optional.of(List.of(f.order)), EsmUtils.getCandidates(f.person, "superTypes"));

        EsmUtils.addSuperType(f.personInfo, f.userInfo);
        assertEquals(List.of(), EsmUtils.getSuperTypeCandidates(f.userInfo));
    }

    @Test
    void mappedTransferObjectSupertypeRequiresCompatibleMapping() {
        AuthoringFixture f = new AuthoringFixture();

        // Root is mapped to RootEntity, Row to RowEntity: neither is a valid supertype of the other
        assertEquals(List.of(), EsmUtils.getSuperTypeCandidates(f.root));
        assertEquals(List.of(f.rootEntity), EsmUtils.getSuperTypeCandidates(f.rowEntity));
    }

    @Test
    void mappingParameterAndRelationTargets() {
        EsmTestFixture f = new EsmTestFixture();

        assertEquals(List.of(f.person, f.employee, f.order), EsmUtils.getMappingCandidates(f.personInfo));
        assertEquals(List.of(f.person), EsmUtils.getMappingCandidates(f.person));
        assertEquals(List.of(), EsmUtils.getParameterTargetCandidates(null, "input"));
        assertEquals(
            Optional.of(List.of(f.person, f.employee, f.order)),
            EsmUtils.getCandidates(f.orderCustomer, StructurePackage.Literals.CLASS_REFERENCE__TARGET)
        );
    }

    @Test
    void operationParameterTypes() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(List.of(f.root, f.row), EsmUtils.getParameterTargetCandidates(f.rowOp, "input"));
        assertEquals(List.of(), EsmUtils.getParameterTargetCandidates(f.rowOp, "nonsense"));
        assertEquals(
            Optional.of(List.of(f.root, f.row)),
            EsmUtils.getCandidates(f.rowOp, OperationPackage.Literals.PARAMETER_TYPES_INTERFACE__OUTPUT_TYPE)
        );
        // rows is a MAPPED relation bound to RootEntity.rows -> RowEntity: only TOs mapped to RowEntity (or a supertype)
        assertEquals(
            Optional.of(List.of(f.row)),
            EsmUtils.getCandidates(f.rows, StructurePackage.Literals.CLASS_REFERENCE__TARGET)
        );
        hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember free = EsmUtils.createOneWayRelation(f.root, f.row);
        assertEquals(
            Optional.of(List.of(f.root, f.row)),
            EsmUtils.getCandidates(free, StructurePackage.Literals.CLASS_REFERENCE__TARGET),
            "transient relation: any transfer object"
        );
    }

    @Test
    void accessTargetsAndPrincipal() {
        EsmTestFixture f = new EsmTestFixture();
        Access access = AccesspointFactory.eINSTANCE.createAccess();
        f.user.getAccesses().add(access);
        ActorType other = AccesspointFactory.eINSTANCE.createActorType();
        other.setName("Other");
        f.api.getElements().add(other);

        assertEquals(List.of(f.personInfo, f.userInfo), EsmUtils.getTargetCandidates(access, StructurePackage.Literals.CLASS_REFERENCE__TARGET));
        assertEquals(List.of(f.userInfo), EsmUtils.getTargetCandidates(f.user, AccesspointPackage.Literals.ACTOR_TYPE__PRINCIPAL));
        assertEquals(List.of(f.personInfo), EsmUtils.getTargetCandidates(other, AccesspointPackage.Literals.ACTOR_TYPE__PRINCIPAL));
    }

    @Test
    void unitsTitleConfirmationAndClaims() {
        EsmTestFixture e = new EsmTestFixture();
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(Optional.of(List.of(e.metre)), EsmUtils.getCandidates(e.lengthType, "storeUnit"));
        assertEquals(Optional.of(List.of(e.userInfoEmail)), EsmUtils.getCandidates(e.userEmailClaim, "attribute"));
        assertEquals(Optional.of(List.of(f.flag, f.title, f.count, f.due)), EsmUtils.getCandidates(f.root.getView(), "titleAttribute"));
        // page forms: page TO booleans. EVL ConfirmationConditionIsValid accepts root-type attributes only, so a
        // row action of an embedded table (row TO != page TO) offers none of the row TO's booleans
        assertEquals(Optional.of(List.of()), EsmUtils.getCandidates(f.rowActionForm, "confirmationCondition"));
        assertEquals(
            Optional.of(List.of(f.flag)),
            EsmUtils.getCandidates(EsmUtils.addOperationForm(f.root.getView(), f.rootStatic), "confirmationCondition")
        );
    }
}
