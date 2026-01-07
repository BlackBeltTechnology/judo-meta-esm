package hu.blackbelt.judo.meta.esm.validation;

import static org.junit.jupiter.api.Assertions.*;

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

import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationFactory;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.validation.extensions.*;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.*;

/**
 * Unit tests for extension method classes.
 *
 * <p>Tests the helper methods provided by extension classes that mirror
 * EOL operations for validation.</p>
 */
@DisplayName("Extension Methods Tests")
class ExtensionMethodsTest {

    private EsmModel esmModel;

    @BeforeEach
    void setUp() {
        esmModel = EsmModel.buildEsmModel()
            .uri(URI.createURI("urn:test-model"))
            .build();
    }

    @Nested
    @DisplayName("NamedElementExtensions Tests")
    class NamedElementExtensionsTests {

        private NamedElementExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new NamedElementExtensions();
        }

        @Test
        @DisplayName("getFQName should return fully qualified name")
        void getFQNameShouldReturnFullyQualifiedName() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            Package pkg = NamespaceFactory.eINSTANCE.createPackage();
            pkg.setName("testpackage");
            model.getElements().add(pkg);

            EntityType entity = StructureFactory.eINSTANCE.createEntityType();
            entity.setName("TestEntity");
            pkg.getElements().add(entity);

            esmModel.getResource().getContents().add(model);

            String fqName = extensions.getFQName(entity);

            assertEquals("TestModel::testpackage::TestEntity", fqName);
        }

        @Test
        @DisplayName(
            "hasContainer should return true when element has container"
        )
        void hasContainerShouldReturnTrueWhenElementHasContainer() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            EntityType entity = StructureFactory.eINSTANCE.createEntityType();
            entity.setName("TestEntity");
            model.getElements().add(entity);

            assertTrue(extensions.hasContainer(entity));
        }

        @Test
        @DisplayName(
            "hasContainer should return false when element has no container"
        )
        void hasContainerShouldReturnFalseWhenElementHasNoContainer() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            assertFalse(extensions.hasContainer(model));
        }

        @Test
        @DisplayName("getDepth should return correct depth")
        void getDepthShouldReturnCorrectDepth() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            Package pkg = NamespaceFactory.eINSTANCE.createPackage();
            pkg.setName("testpackage");
            model.getElements().add(pkg);

            EntityType entity = StructureFactory.eINSTANCE.createEntityType();
            entity.setName("TestEntity");
            pkg.getElements().add(entity);

            assertEquals(0, extensions.getDepth(model));
            assertEquals(1, extensions.getDepth(pkg));
            assertEquals(2, extensions.getDepth(entity));
        }
    }

    @Nested
    @DisplayName("EntityTypeExtensions Tests")
    class EntityTypeExtensionsTests {

        private EntityTypeExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new EntityTypeExtensions();
        }

        @Test
        @DisplayName("getAllSuperTypes should return all super types")
        void getAllSuperTypesShouldReturnAllSuperTypes() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            EntityType parent = StructureFactory.eINSTANCE.createEntityType();
            parent.setName("Parent");
            model.getElements().add(parent);

            EntityType child = StructureFactory.eINSTANCE.createEntityType();
            child.setName("Child");
            model.getElements().add(child);

            Generalization gen =
                StructureFactory.eINSTANCE.createGeneralization();
            gen.setTarget(parent);
            child.getGeneralizations().add(gen);

            esmModel.getResource().getContents().add(model);

            EList<hu.blackbelt.judo.meta.esm.structure.Class> superTypes =
                extensions.getAllSuperTypes(child);

            assertFalse(superTypes.isEmpty());
            assertTrue(superTypes.contains(parent));
        }

        @Test
        @DisplayName("hasMapping should return true when entity has mapping")
        void hasMappingShouldReturnTrueWhenEntityHasMapping() {
            EntityType entity = StructureFactory.eINSTANCE.createEntityType();
            entity.setName("TestEntity");
            entity.setMapping(StructureFactory.eINSTANCE.createMapping());

            assertTrue(extensions.hasMapping(entity));
        }

        @Test
        @DisplayName(
            "hasMapping should return false when entity has no mapping"
        )
        void hasMappingShouldReturnFalseWhenEntityHasNoMapping() {
            EntityType entity = StructureFactory.eINSTANCE.createEntityType();
            entity.setName("TestEntity");

            assertFalse(extensions.hasMapping(entity));
        }

        @Test
        @DisplayName("isAbstract should return correct value")
        void isAbstractShouldReturnCorrectValue() {
            EntityType abstractEntity =
                StructureFactory.eINSTANCE.createEntityType();
            abstractEntity.setName("AbstractEntity");
            abstractEntity.setAbstract(true);

            EntityType concreteEntity =
                StructureFactory.eINSTANCE.createEntityType();
            concreteEntity.setName("ConcreteEntity");
            concreteEntity.setAbstract(false);

            assertTrue(extensions.isAbstract(abstractEntity));
            assertFalse(extensions.isAbstract(concreteEntity));
        }
    }

    @Nested
    @DisplayName("TransferObjectTypeExtensions Tests")
    class TransferObjectTypeExtensionsTests {

        private TransferObjectTypeExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new TransferObjectTypeExtensions();
        }

        @Test
        @DisplayName("isMapped should return true when TO has mapping")
        void isMappedShouldReturnTrueWhenTOHasMapping() {
            TransferObjectType to =
                StructureFactory.eINSTANCE.createTransferObjectType();
            to.setName("TestTO");
            to.setMapping(StructureFactory.eINSTANCE.createMapping());

            assertTrue(extensions.isMapped(to));
        }

        @Test
        @DisplayName("isMapped should return false when TO has no mapping")
        void isMappedShouldReturnFalseWhenTOHasNoMapping() {
            TransferObjectType to =
                StructureFactory.eINSTANCE.createTransferObjectType();
            to.setName("TestTO");

            assertFalse(extensions.isMapped(to));
        }
    }

    @Nested
    @DisplayName("ClassExtensions Tests")
    class ClassExtensionsTests {

        private ClassExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new ClassExtensions();
        }

        @Test
        @DisplayName("getAllSuperTypes should work for EntityType")
        void getAllSuperTypesShouldWorkForEntityType() {
            Model model = NamespaceFactory.eINSTANCE.createModel();
            model.setName("TestModel");

            EntityType parent = StructureFactory.eINSTANCE.createEntityType();
            parent.setName("Parent");
            model.getElements().add(parent);

            EntityType child = StructureFactory.eINSTANCE.createEntityType();
            child.setName("Child");
            model.getElements().add(child);

            Generalization gen =
                StructureFactory.eINSTANCE.createGeneralization();
            gen.setTarget(parent);
            child.getGeneralizations().add(gen);

            esmModel.getResource().getContents().add(model);

            EList<hu.blackbelt.judo.meta.esm.structure.Class> superTypes =
                extensions.getAllSuperTypes(child);

            assertTrue(superTypes.contains(parent));
        }
    }

    @Nested
    @DisplayName("DataMemberExtensions Tests")
    class DataMemberExtensionsTests {

        private DataMemberExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new DataMemberExtensions();
        }

        @Test
        @DisplayName("isDerived should return true for derived members")
        void isDerivedShouldReturnTrueForDerivedMembers() {
            DataMember member = StructureFactory.eINSTANCE.createDataMember();
            member.setMemberType(MemberType.DERIVED);

            assertTrue(extensions.isDerived(member));
        }

        @Test
        @DisplayName("isDerived should return false for non-derived members")
        void isDerivedShouldReturnFalseForNonDerivedMembers() {
            DataMember member = StructureFactory.eINSTANCE.createDataMember();
            member.setMemberType(MemberType.STORED);

            assertFalse(extensions.isDerived(member));
        }

        @Test
        @DisplayName("isStored should return true for stored members")
        void isStoredShouldReturnTrueForStoredMembers() {
            DataMember member = StructureFactory.eINSTANCE.createDataMember();
            member.setMemberType(MemberType.STORED);

            assertTrue(extensions.isStored(member));
        }

        @Test
        @DisplayName("isMapped should return true for mapped members")
        void isMappedShouldReturnTrueForMappedMembers() {
            DataMember member = StructureFactory.eINSTANCE.createDataMember();
            member.setMemberType(MemberType.MAPPED);

            assertTrue(extensions.isMapped(member));
        }

        @Test
        @DisplayName("isTransient should return true for transient members")
        void isTransientShouldReturnTrueForTransientMembers() {
            DataMember member = StructureFactory.eINSTANCE.createDataMember();
            member.setMemberType(MemberType.TRANSIENT);

            assertTrue(extensions.isTransient(member));
        }

        @Test
        @DisplayName("isIdentifier should return correct value")
        void isIdentifierShouldReturnCorrectValue() {
            DataMember identifier =
                StructureFactory.eINSTANCE.createDataMember();
            identifier.setIdentifier(true);

            DataMember nonIdentifier =
                StructureFactory.eINSTANCE.createDataMember();
            nonIdentifier.setIdentifier(false);

            assertTrue(extensions.isIdentifier(identifier));
            assertFalse(extensions.isIdentifier(nonIdentifier));
        }
    }

    @Nested
    @DisplayName("RelationFeatureExtensions Tests")
    class RelationFeatureExtensionsTests {

        private RelationFeatureExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new RelationFeatureExtensions();
        }

        @Test
        @DisplayName(
            "isAggregation should return true for AGGREGATION relations"
        )
        void isAggregationShouldReturnTrueForAggregationRelations() {
            OneWayRelationMember relation =
                StructureFactory.eINSTANCE.createOneWayRelationMember();
            relation.setRelationKind(RelationKind.AGGREGATION);

            assertTrue(extensions.isAggregation(relation));
            assertFalse(extensions.isComposition(relation));
            assertFalse(extensions.isAssociation(relation));
        }

        @Test
        @DisplayName(
            "isComposition should return true for COMPOSITION relations"
        )
        void isCompositionShouldReturnTrueForCompositionRelations() {
            OneWayRelationMember relation =
                StructureFactory.eINSTANCE.createOneWayRelationMember();
            relation.setRelationKind(RelationKind.COMPOSITION);

            assertTrue(extensions.isComposition(relation));
            assertFalse(extensions.isAggregation(relation));
            assertFalse(extensions.isAssociation(relation));
        }

        @Test
        @DisplayName(
            "isAssociation should return true for ASSOCIATION relations"
        )
        void isAssociationShouldReturnTrueForAssociationRelations() {
            OneWayRelationMember relation =
                StructureFactory.eINSTANCE.createOneWayRelationMember();
            // ASSOCIATION is the default
            relation.setRelationKind(RelationKind.ASSOCIATION);

            assertTrue(extensions.isAssociation(relation));
            assertFalse(extensions.isAggregation(relation));
            assertFalse(extensions.isComposition(relation));
        }

        @Test
        @DisplayName("default relation kind should be ASSOCIATION")
        void defaultRelationKindShouldBeAssociation() {
            OneWayRelationMember relation =
                StructureFactory.eINSTANCE.createOneWayRelationMember();

            // Default is ASSOCIATION
            assertTrue(extensions.isAssociation(relation));
        }
    }

    @Nested
    @DisplayName("OperationExtensions Tests")
    class OperationExtensionsTests {

        private OperationExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new OperationExtensions();
        }

        @Test
        @DisplayName("isAbstract should return true for abstract operations")
        void isAbstractShouldReturnTrueForAbstractOperations() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setOperationType(OperationType.ABSTRACT);

            assertTrue(extensions.isAbstract(operation));
        }

        @Test
        @DisplayName("isInstance should return true for instance operations")
        void isInstanceShouldReturnTrueForInstanceOperations() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setOperationType(OperationType.INSTANCE);

            assertTrue(extensions.isInstance(operation));
        }

        @Test
        @DisplayName("isStatic should return true for static operations")
        void isStaticShouldReturnTrueForStaticOperations() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setOperationType(OperationType.STATIC);

            assertTrue(extensions.isStatic(operation));
        }

        @Test
        @DisplayName("isMapped should return true for mapped operations")
        void isMappedShouldReturnTrueForMappedOperations() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setOperationType(OperationType.MAPPED);

            assertTrue(extensions.isMapped(operation));
        }

        @Test
        @DisplayName("hasBinding should return true when binding is set")
        void hasBindingShouldReturnTrueWhenBindingIsSet() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setBinding("someBinding");

            assertTrue(extensions.hasBinding(operation));
        }

        @Test
        @DisplayName("hasBinding should return false when binding is empty")
        void hasBindingShouldReturnFalseWhenBindingIsEmpty() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setBinding("");

            assertFalse(extensions.hasBinding(operation));
        }

        @Test
        @DisplayName("hasBody should return true when body is set")
        void hasBodyShouldReturnTrueWhenBodyIsSet() {
            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setBody("someBody");

            assertTrue(extensions.hasBody(operation));
        }

        @Test
        @DisplayName("isGetterName should return true for getter pattern")
        void isGetterNameShouldReturnTrueForGetterPattern() {
            Operation getter = OperationFactory.eINSTANCE.createOperation();
            getter.setName("getName");

            Operation nonGetter = OperationFactory.eINSTANCE.createOperation();
            nonGetter.setName("doSomething");

            assertTrue(extensions.isGetterName(getter));
            assertFalse(extensions.isGetterName(nonGetter));
        }

        @Test
        @DisplayName("isSetterName should return true for setter pattern")
        void isSetterNameShouldReturnTrueForSetterPattern() {
            Operation setter = OperationFactory.eINSTANCE.createOperation();
            setter.setName("setName");

            Operation nonSetter = OperationFactory.eINSTANCE.createOperation();
            nonSetter.setName("doSomething");

            assertTrue(extensions.isSetterName(setter));
            assertFalse(extensions.isSetterName(nonSetter));
        }

        @Test
        @DisplayName(
            "isContainerEntityType should return true when container is EntityType"
        )
        void isContainerEntityTypeShouldReturnTrueWhenContainerIsEntityType() {
            EntityType entity = StructureFactory.eINSTANCE.createEntityType();
            entity.setName("TestEntity");

            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setName("testOperation");
            entity.getOperations().add(operation);

            assertTrue(extensions.isContainerEntityType(operation));
        }

        @Test
        @DisplayName(
            "isContainerTransferObjectType should return true when container is TransferObjectType"
        )
        void isContainerTransferObjectTypeShouldReturnTrueWhenContainerIsTransferObjectType() {
            TransferObjectType to =
                StructureFactory.eINSTANCE.createTransferObjectType();
            to.setName("TestTO");

            Operation operation = OperationFactory.eINSTANCE.createOperation();
            operation.setName("testOperation");
            to.getOperations().add(operation);

            assertTrue(extensions.isContainerTransferObjectType(operation));
        }
    }

    @Nested
    @DisplayName("ActorTypeExtensions Tests")
    class ActorTypeExtensionsTests {

        private ActorTypeExtensions extensions;

        @BeforeEach
        void setUp() {
            extensions = new ActorTypeExtensions();
        }

        @Test
        @DisplayName("isHuman should return true for human actors")
        void isHumanShouldReturnTrueForHumanActors() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setKind(ActorKind.HUMAN);

            assertTrue(extensions.isHuman(actor));
        }

        @Test
        @DisplayName("isSystem should return true for system actors")
        void isSystemShouldReturnTrueForSystemActors() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setKind(ActorKind.SYSTEM);

            assertTrue(extensions.isSystem(actor));
        }

        @Test
        @DisplayName("hasPrincipal should return true when principal is set")
        void hasPrincipalShouldReturnTrueWhenPrincipalIsSet() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            TransferObjectType principal =
                StructureFactory.eINSTANCE.createTransferObjectType();
            actor.setPrincipal(principal);

            assertTrue(extensions.hasPrincipal(actor));
        }

        @Test
        @DisplayName(
            "hasPrincipal should return false when principal is not set"
        )
        void hasPrincipalShouldReturnFalseWhenPrincipalIsNotSet() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();

            assertFalse(extensions.hasPrincipal(actor));
        }

        @Test
        @DisplayName("hasRealm should return true when realm is set")
        void hasRealmShouldReturnTrueWhenRealmIsSet() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setRealm("testRealm");

            assertTrue(extensions.hasRealm(actor));
        }

        @Test
        @DisplayName("hasRealm should return false when realm is empty")
        void hasRealmShouldReturnFalseWhenRealmIsEmpty() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setRealm("");

            assertFalse(extensions.hasRealm(actor));
        }

        @Test
        @DisplayName("isAnonymous should return true when realm is empty")
        void isAnonymousShouldReturnTrueWhenRealmIsEmpty() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setRealm("");

            assertTrue(extensions.isAnonymous(actor));
        }

        @Test
        @DisplayName("isAnonymous should return true when realm is null")
        void isAnonymousShouldReturnTrueWhenRealmIsNull() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setRealm(null);

            assertTrue(extensions.isAnonymous(actor));
        }

        @Test
        @DisplayName("isAnonymous should return false when realm is set")
        void isAnonymousShouldReturnFalseWhenRealmIsSet() {
            ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
            actor.setRealm("testRealm");

            assertFalse(extensions.isAnonymous(actor));
        }

        @Test
        @DisplayName("isManaged should return correct value")
        void isManagedShouldReturnCorrectValue() {
            ActorType managed = AccesspointFactory.eINSTANCE.createActorType();
            managed.setManaged(true);

            ActorType unmanaged =
                AccesspointFactory.eINSTANCE.createActorType();
            unmanaged.setManaged(false);

            assertTrue(extensions.isManaged(managed));
            assertFalse(extensions.isManaged(unmanaged));
        }
    }
}
