package hu.blackbelt.judo.meta.esm;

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

import static org.junit.jupiter.api.Assertions.fail;

import hu.blackbelt.epsilon.runtime.execution.impl.LogLevel;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureFactory;
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.StructureFactory;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TypeFactory;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import java.util.Collections;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;

/**
 * Shared fixture for the EsmUtils extension tests (change {@code extend-esm-utils}).
 * <p>
 * Builds a small model that passes EVL without errors:
 * <pre>
 * M
 * +-- types:    String, Integer, Color { RED=1, GREEN=2 }
 * +-- core:     Person (email [identifier], name), Employee extends Person (salary),
 * |             Order (number [identifier], customer -> Person)
 * +-- api:      PersonInfo (mapped Person: name, pages, DataField name in view)
 * |             UserInfo   (mapped Person: email)
 * |             User actor (principal UserInfo, EMAIL claim on email)
 * +-- measures: Length (unit metre), LengthType (store unit metre)
 * </pre>
 * {@link #addSecondResource()} adds a second resource to the same ResourceSet.
 */
public class EsmTestFixture {

    public final EsmModel esmModel;
    public final Model model;
    public Package types, core, api, measures;
    public StringType stringType;
    public NumericType integerType;
    public EnumerationType color;
    public EntityType person, employee, order;
    public DataMember personEmail, personName, employeeSalary, orderNumber;
    public OneWayRelationMember orderCustomer;
    public TransferObjectType personInfo, userInfo;
    public DataMember personInfoName, userInfoEmail;
    public DataField personInfoNameField;
    public ActorType user;
    public Claim userEmailClaim;
    public Measure length;
    public Unit metre;
    public MeasuredType lengthType;

    public EsmTestFixture() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI("urn:esm.fixture")).build();
        model = NamespaceFactory.eINSTANCE.createModel();
        model.setName("M");
        esmModel.addContent(model);
        build();
    }

    private void build() {
        types = pkg(model, "types");
        stringType = TypeFactory.eINSTANCE.createStringType();
        stringType.setName("String");
        stringType.setMaxLength(255);
        integerType = TypeFactory.eINSTANCE.createNumericType();
        integerType.setName("Integer");
        integerType.setPrecision(9);
        integerType.setScale(0);
        color = TypeFactory.eINSTANCE.createEnumerationType();
        color.setName("Color");
        color.getMembers().add(member("RED", 1));
        color.getMembers().add(member("GREEN", 2));
        types.getElements().add(stringType);
        types.getElements().add(integerType);
        types.getElements().add(color);

        core = pkg(model, "core");
        person = entity(core, "Person");
        personEmail = stored(person, "email", stringType, true);
        personName = stored(person, "name", stringType, false);
        employee = entity(core, "Employee");
        employee.addGeneralization(person);
        employeeSalary = stored(employee, "salary", integerType, false);
        order = entity(core, "Order");
        orderNumber = stored(order, "number", stringType, true);
        orderCustomer = StructureFactory.eINSTANCE.createOneWayRelationMember();
        orderCustomer.setName("customer");
        orderCustomer.setLower(0);
        orderCustomer.setUpper(1);
        orderCustomer.setTarget(person);
        orderCustomer.setBinding(orderCustomer);
        orderCustomer.setInherited(StructureFactory.eINSTANCE.createInheritedRelationFeatureReference());
        order.getRelations().add(orderCustomer);

        api = pkg(model, "api");
        personInfo = mappedTo(api, "PersonInfo", person);
        personInfoName = mapped(personInfo, "name", personName);
        EsmUtils.fixTransferUi(personInfo);
        personInfoNameField = EsmUtils.addDataField(personInfo.getView(), personInfoName);
        userInfo = mappedTo(api, "UserInfo", person);
        userInfoEmail = mapped(userInfo, "email", personEmail);
        user = AccesspointFactory.eINSTANCE.createActorType();
        user.setName("User");
        user.setKind(ActorKind.HUMAN);
        api.getElements().add(user);
        user.setPrincipal(userInfo);
        userEmailClaim = AccesspointFactory.eINSTANCE.createClaim();
        userEmailClaim.setClaimType(ClaimType.EMAIL);
        userEmailClaim.setAttribute(userInfoEmail);
        user.getClaims().add(userEmailClaim);

        measures = pkg(model, "measures");
        length = MeasureFactory.eINSTANCE.createMeasure();
        length.setName("Length");
        length.setSymbol("len");
        metre = MeasureFactory.eINSTANCE.createUnit();
        metre.setName("metre");
        metre.setSymbol("m");
        length.getUnits().add(metre);
        measures.getElements().add(length);
        lengthType = MeasureFactory.eINSTANCE.createMeasuredType();
        lengthType.setName("LengthType");
        lengthType.setPrecision(9);
        lengthType.setScale(2);
        lengthType.setStoreUnit(metre);
        measures.getElements().add(lengthType);
    }

    /** Adds a second resource with model {@code Other} and package {@code ext} to the same ResourceSet. */
    public Package addSecondResource() {
        Resource second = esmModel.getResourceSet().createResource(URI.createURI("urn:esm.fixture.second"));
        Model other = NamespaceFactory.eINSTANCE.createModel();
        other.setName("Other");
        second.getContents().add(other);
        return pkg(other, "ext");
    }

    // --- builders -------------------------------------------------------------------------

    public static Package pkg(hu.blackbelt.judo.meta.esm.namespace.Namespace parent, String name) {
        Package p = NamespaceFactory.eINSTANCE.createPackage();
        p.setName(name);
        parent.getElements().add(p);
        return p;
    }

    public static EnumerationMember member(String name, int ordinal) {
        EnumerationMember m = TypeFactory.eINSTANCE.createEnumerationMember();
        m.setName(name);
        m.setOrdinal(ordinal);
        return m;
    }

    public static EntityType entity(Package pkg, String name) {
        EntityType e = StructureFactory.eINSTANCE.createEntityType();
        e.setName(name);
        Mapping self = StructureFactory.eINSTANCE.createMapping();
        self.setTarget(e);
        e.setMapping(self);
        pkg.getElements().add(e);
        return e;
    }

    public static DataMember stored(EntityType owner, String name, Primitive type, boolean identifier) {
        DataMember a = StructureFactory.eINSTANCE.createDataMember();
        a.setName(name);
        a.setDataType(type);
        a.setRequired(identifier);
        a.setIdentifier(identifier);
        a.setMemberType(MemberType.STORED);
        a.setBinding(a);
        a.setInherited(StructureFactory.eINSTANCE.createInheritedDataFeatureReference());
        owner.getAttributes().add(a);
        return a;
    }

    public static TransferObjectType mappedTo(Package pkg, String name, EntityType target) {
        TransferObjectType t = StructureFactory.eINSTANCE.createTransferObjectType();
        t.setName(name);
        pkg.getElements().add(t);
        t.setMappedEntity(target);
        return t;
    }

    public static DataMember mapped(TransferObjectType owner, String name, DataMember binding) {
        DataMember a = StructureFactory.eINSTANCE.createDataMember();
        a.setName(name);
        a.setDataType(binding.getDataType());
        a.setRequired(binding.isRequired());
        a.setMemberType(MemberType.MAPPED);
        a.setBinding(binding);
        a.setInherited(StructureFactory.eINSTANCE.createInheritedDataFeatureReference());
        owner.getAttributes().add(a);
        return a;
    }

    // --- validation -----------------------------------------------------------------------

    /** Runs the full ESM EVL suite on the main resource and fails on any error (warnings are ignored). */
    public void assertNoEvlErrors() {
        assertNoEvlErrors(esmModel);
    }

    /** Runs the full ESM EVL suite on the model's main resource and fails on any error. */
    public static void assertNoEvlErrors(EsmModel esmModel) {
        StringBuilderLogger buffer = new StringBuilderLogger(LogLevel.ERROR);
        try {
            EsmEpsilonValidator.validateEsm(
                buffer,
                esmModel,
                EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                Collections.emptyList(),
                null
            );
        } catch (EsmModel.EsmValidationException e) {
            fail("EVL reported errors:\n" + buffer.getBuffer());
        } catch (Exception e) {
            fail("EVL could not run: " + e + "\n" + buffer.getBuffer(), e);
        }
    }
}
