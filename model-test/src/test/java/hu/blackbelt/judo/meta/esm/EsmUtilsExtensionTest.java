/*-
 * #%L
 * Judo :: Esm :: Model :: Test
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
package hu.blackbelt.judo.meta.esm;

import static org.junit.jupiter.api.Assertions.*;

import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.*;
import java.util.List;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.junit.jupiter.api.Test;

/** Tests of the model editing helpers added to EsmUtils by change extend-esm-utils. */
class EsmUtilsExtensionTest {

    private static String id(EObject o) {
        return ((XMLResource) o.eResource()).getID(o);
    }

    // ---------------------------------------------------------------- referrers, delete, move

    @Test
    void findReferrersAcrossResourcesWithoutInternalReferences() {
        EsmTestFixture f = new EsmTestFixture();
        Package ext = f.addSecondResource();
        TransferObjectType remote = EsmTestFixture.mappedTo(ext, "Remote", f.person);

        List<EObject> referrers = EsmUtils.findReferrers(f.person).stream().map(s -> s.getEObject()).toList();

        assertTrue(referrers.contains(remote.getMapping()));
        assertTrue(referrers.contains(f.personInfo.getMapping()));
        assertTrue(EsmUtils.findReferrers(f.person).stream().noneMatch(s -> org.eclipse.emf.ecore.util.EcoreUtil.isAncestor(f.person, s.getEObject())));
    }

    @Test
    void deleteRemovesReferencesInOtherResources() {
        EsmTestFixture f = new EsmTestFixture();
        Package ext = f.addSecondResource();
        TransferObjectType remote = EsmTestFixture.mappedTo(ext, "Remote", f.person);
        DataMember remoteEmail = EsmTestFixture.mapped(remote, "email", f.personEmail);

        EsmUtils.delete(f.personEmail);

        assertNull(f.personEmail.eContainer());
        assertTrue(EsmUtils.findReferrers(f.personEmail).isEmpty());
        assertNotSame(f.personEmail, remoteEmail.getBinding());
    }

    @Test
    void deleteUnitLeavesNoDanglingStoreUnit() {
        EsmTestFixture f = new EsmTestFixture();

        EsmUtils.delete(f.metre);

        assertNull(f.lengthType.getStoreUnit());
    }

    @Test
    void deleteTwoWayRelationRemovesPartner() {
        EsmTestFixture f = new EsmTestFixture();
        TwoWayRelationMember orders = EsmUtils.createTwoWayRelation(f.person, f.order);
        TwoWayRelationMember partner = orders.getPartner();

        EsmUtils.delete(orders);

        assertNull(partner.eContainer());
    }

    @Test
    void deleteUnreferencedPackageKeepsModelValid() {
        EsmTestFixture f = new EsmTestFixture();
        Package empty = EsmUtils.createPackage(f.model);

        EsmUtils.delete(empty);

        assertFalse(f.model.getElements().contains(empty));
        f.assertNoEvlErrors();
    }

    @Test
    void moveKeepsIdentity() {
        EsmTestFixture f = new EsmTestFixture();
        String before = id(f.order);

        EsmUtils.move(f.order, 0);

        assertSame(f.order, f.core.getElements().get(0));
        assertEquals(before, id(f.order));
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.move(f.order, 99));
    }

    @Test
    void relocateAcrossResourcesKeepsId() {
        EsmTestFixture f = new EsmTestFixture();
        Package ext = f.addSecondResource();
        String before = id(f.order);

        EsmUtils.relocate(f.order, ext, NamespacePackage.eINSTANCE.getNamespace_Elements(), 0);

        assertSame(ext, f.order.eContainer());
        assertEquals(before, id(f.order));
    }

    @Test
    void relocateRejectsCycleAndWrongFeature() {
        EsmTestFixture f = new EsmTestFixture();
        Package sub = EsmTestFixture.pkg(f.core, "sub");

        assertThrows(IllegalArgumentException.class,
            () -> EsmUtils.relocate(f.core, sub, NamespacePackage.eINSTANCE.getNamespace_Elements(), -1));
        assertThrows(IllegalArgumentException.class,
            () -> EsmUtils.relocate(f.order, f.person, StructurePackage.eINSTANCE.getClass_Attributes(), -1));
        assertSame(f.model, f.core.eContainer());
    }

    // ---------------------------------------------------------------- inheritance

    @Test
    void addSuperTypeChecks() {
        EsmTestFixture f = new EsmTestFixture();

        assertThrows(IllegalArgumentException.class, () -> EsmUtils.addSuperType(f.person, f.employee), "cycle");
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.addSuperType(f.employee, f.person), "duplicate");
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.addSuperType(f.personInfo, f.person), "kind");

        TransferObjectType unmapped = EsmUtils.createTransferObject(f.api);
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.addSuperType(unmapped, f.personInfo), "mapping");

        TransferObjectType employeeInfo = EsmTestFixture.mappedTo(f.api, "EmployeeInfo", f.employee);
        Generalization generalization = EsmUtils.addSuperType(employeeInfo, f.personInfo);
        assertSame(f.personInfo, generalization.getTarget());
    }

    @Test
    void removeSuperTypePurifiesTransferObject() {
        EsmTestFixture f = new EsmTestFixture();
        TransferObjectType employeeInfo = EsmTestFixture.mappedTo(f.api, "EmployeeInfo", f.employee);
        EsmUtils.addSuperType(employeeInfo, f.personInfo);

        assertTrue(EsmUtils.removeSuperType(employeeInfo, f.personInfo));
        assertFalse(EsmUtils.removeSuperType(employeeInfo, f.personInfo));
        assertTrue(employeeInfo.getGeneralizations().isEmpty());
        f.assertNoEvlErrors();
    }

    // ---------------------------------------------------------------- principal, mapping, parameters

    @Test
    void setPrincipalRules() {
        EsmTestFixture f = new EsmTestFixture();
        ActorType other = AccesspointFactory.eINSTANCE.createActorType();
        f.api.getElements().add(other);
        other.setName("Other");

        assertThrows(IllegalArgumentException.class, () -> EsmUtils.setPrincipal(other, f.userInfo));
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.setPrincipal(f.user, f.personInfo));

        EsmUtils.setPrincipal(f.user, null);
        assertNull(f.user.getPrincipal());
        assertTrue(f.user.getClaims().isEmpty());
    }

    @Test
    void mappingSetAndRemove() {
        EsmTestFixture f = new EsmTestFixture();
        TransferObjectType to = EsmUtils.createTransferObject(f.api);

        Mapping mapping = EsmUtils.setMapping(to, f.person);
        assertSame(f.person, mapping.getTarget());

        assertTrue(EsmUtils.removeMapping(to));
        assertFalse(EsmUtils.removeMapping(to));
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.setMapping(f.employee, f.person));
    }

    @Test
    void operationParameters() {
        EsmTestFixture f = new EsmTestFixture();
        Operation operation = EsmUtils.createOperation(f.personInfo, null);

        Parameter input = EsmUtils.setInput(operation, f.userInfo);
        Parameter output = EsmUtils.setOutput(operation, f.personInfo);
        Parameter fault = EsmUtils.addFault(operation, f.userInfo);
        Parameter fault2 = EsmUtils.addFault(operation, f.personInfo);

        assertEquals("input", input.getName());
        assertEquals("output", output.getName());
        assertEquals(List.of("fault", "fault_2"), List.of(fault.getName(), fault2.getName()));
        assertEquals(1, fault.getLower());
        assertEquals(1, fault.getUpper());
        assertTrue(EsmUtils.removeFault(operation, f.userInfo));
        assertFalse(EsmUtils.removeFault(operation, f.userInfo));
        assertNull(EsmUtils.setInput(operation, null));
    }

    // ---------------------------------------------------------------- creators

    @Test
    void namespaceAndTypeCreators() {
        EsmTestFixture f = new EsmTestFixture();

        Package p1 = EsmUtils.createPackage(f.model);
        Package p2 = EsmUtils.createPackage(f.model);
        EnumerationType enumeration = EsmUtils.createEnumerationType(f.types);
        EnumerationMember m1 = EsmUtils.addEnumerationMember(enumeration);
        EnumerationMember m2 = EsmUtils.addEnumerationMember(enumeration);
        NumericType numeric = (NumericType) EsmUtils.createPrimitiveType(f.types, TypePackage.eINSTANCE.getNumericType());

        assertEquals(List.of("package", "package_2"), List.of(p1.getName(), p2.getName()));
        assertEquals(List.of(1, 2), List.of(m1.getOrdinal(), m2.getOrdinal()));
        assertEquals("LITERAL_1", m1.getName());
        assertEquals(9, numeric.getPrecision());
        assertEquals(0, numeric.getScale());
        assertThrows(IllegalArgumentException.class,
            () -> EsmUtils.createPrimitiveType(f.types, StructurePackage.eINSTANCE.getEntityType()));
    }

    @Test
    void measureCreators() {
        EsmTestFixture f = new EsmTestFixture();

        Unit unit = EsmUtils.addUnit(f.length);
        MeasuredType measured = EsmUtils.createMeasuredType(f.measures, unit);

        assertEquals(1.0, unit.getRateDividend());
        assertEquals(1.0, unit.getRateDivisor());
        assertSame(unit, measured.getStoreUnit());
        assertEquals(1, EsmUtils.addMeasureDefinitionTerm(f.length, unit).getExponent());
    }

    @Test
    void mappedTransferObjectHasBindingsAndPages() {
        EsmTestFixture f = new EsmTestFixture();

        TransferObjectType to = EsmUtils.createMappedTransferObject(f.api, f.person);

        assertSame(f.person, to.getMapping().getTarget());
        assertEquals(f.person.getAllAttributes().size(), to.getAttributes().size());
        assertNotNull(to.getView());
        f.assertNoEvlErrors();
    }

    @Test
    void claimMustBeOnPrincipal() {
        EsmTestFixture f = new EsmTestFixture();

        Claim claim = EsmUtils.addClaim(f.user, null, null);

        assertEquals(ClaimType.UNDEFINED, claim.getClaimType());
        assertTrue(f.userInfo.getAllAttributes().contains(claim.getAttribute()));
        assertThrows(IllegalArgumentException.class, () -> EsmUtils.addClaim(f.user, ClaimType.EMAIL, f.personInfoName));
    }

    @Test
    void menuItems() {
        EsmTestFixture f = new EsmTestFixture();
        Operation operation = EsmUtils.createOperation(f.userInfo, null);
        operation.setCustomImplementation(true);

        MenuItemGroup group = EsmUtils.addMenuItemGroup(f.user, null);
        MenuItemOperation item = EsmUtils.addMenuItemOperation(f.user, operation, null, group);

        assertSame(group, item.getMenuGroup());
        assertSame(f.userInfo, item.getTargetTransferObjectType());
        assertNotNull(item.getOperationForm());
    }

    // ---------------------------------------------------------------- widgets

    @Test
    void widgetDefaultsAndPageWideUniqueNames() {
        EsmTestFixture f = new EsmTestFixture();
        TransferObjectView view = f.personInfo.getView();

        Group group = EsmUtils.addGroup(view);
        TextField text = EsmUtils.addTextField(view);
        TextField nested = EsmUtils.addTextField(group);
        Icon icon = EsmUtils.addIcon(view);
        ActionGroup actionGroup = EsmUtils.addActionGroup(view);
        ActionButton button = EsmUtils.addActionButton(actionGroup);
        Group tab = EsmUtils.addTab(EsmUtils.addTabBar(view));

        assertEquals(List.of("text", "text_2"), List.of(text.getName(), nested.getName()));
        assertEquals(text.getName(), text.getLabel());
        assertEquals("texture", icon.getIconName());
        assertEquals("chevron-down", actionGroup.getIconName());
        assertSame(actionGroup, button.eContainer());
        assertEquals("Group_2", tab.getLabel());
    }

    @Test
    void splitContainerMovesComponentsIntoFirstGroup() {
        EsmTestFixture f = new EsmTestFixture();
        TransferObjectView view = f.personInfo.getView();
        List<Component> before = List.copyOf(view.getComponents());

        List<Group> groups = EsmUtils.splitContainer(view, Layout.VERTICAL);

        assertEquals(List.of("Top", "Bottom"), groups.stream().map(Group::getName).toList());
        assertEquals(Layout.VERTICAL, view.getLayout());
        assertEquals(groups, view.getComponents());
        assertEquals(before, groups.get(0).getComponents());
        assertEquals(Stretch.BOTH, groups.get(1).getStretch());
    }
}
