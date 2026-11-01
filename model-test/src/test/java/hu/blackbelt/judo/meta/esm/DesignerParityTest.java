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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.Creator;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.EditResult;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Test;

/**
 * The authoring API reproduces the Designer's own calls: page creation and renaming of transfer objects
 * ({@code Services.createEntity / createTransferObject / updateRepresentations}, {@code JudoDesignerResourceAdapter}),
 * the creators of its tools ({@code getCreators}), and no writes to fields computed by getter overrides.
 */
class DesignerParityTest {

    private static List<String> pageNames(TransferObjectType type) {
        return List.of(type.getView().getName(), type.getForm().getName(), type.getTable().getName());
    }

    private static String serialise(AuthoringFixture f) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        f.esmModel.getResource().save(out, null);
        return out.toString();
    }

    // ---------------------------------------------------------------- create(): Services.createEntity / createTransferObject

    @Test
    void createdEntityAndTransferObjectGetTheirPagesLikeTheDesigner() {
        AuthoringFixture f = new AuthoringFixture();
        EntityType entity = (EntityType) EsmUtils.create(f.p, StructurePackage.Literals.ENTITY_TYPE, null).orElseThrow();
        assertEquals(List.of("Entity_View_Edit", "Entity_Form", "Entity_Table"), pageNames(entity));
        TransferObjectType to = (TransferObjectType) EsmUtils.create(f.p, StructurePackage.Literals.TRANSFER_OBJECT_TYPE, null).orElseThrow();
        assertEquals(List.of("TransferObject_View_Edit", "TransferObject_Form", "TransferObject_Table"), pageNames(to));

        // the Designer's sequence: EsmUtils.createEntity, then updateRepresentations -> EsmUtils.fixTransferUi
        AuthoringFixture designer = new AuthoringFixture();
        EntityType designed = EsmUtils.createEntity(designer.p);
        EsmUtils.fixTransferUi(designed);
        assertEquals(pageNames(designed), pageNames(entity));
        assertEquals(designed.getView().getLabel(), entity.getView().getLabel());
    }

    // ---------------------------------------------------------------- setValue(name): JudoDesignerResourceAdapter

    @Test
    void renamingATransferObjectRenamesItsPagesLikeTheDesigner() {
        AuthoringFixture f = new AuthoringFixture();
        EntityType entity = (EntityType) EsmUtils.create(f.p, StructurePackage.Literals.ENTITY_TYPE, null).orElseThrow();
        EditResult result = EsmUtils.setValue(entity, "name", "Debate");
        assertTrue(result.applied(), result.toString());
        assertEquals(List.of("Debate_View_Edit", "Debate_Form", "Debate_Table"), pageNames(entity));
        assertEquals("Debate Form", entity.getForm().getLabel());
        assertTrue(result.changes().stream().anyMatch(c -> c.element() == entity.getForm() && "name".equals(c.feature())), result.toString());

        EsmUtils.setValue(f.root, "name", "RootTO");
        assertEquals(List.of("RootTO_View_Edit", "RootTO_Form", "RootTO_Table"), pageNames(f.root));
        assertTrue(org.eclipse.emf.ecore.util.EcoreUtil.isAncestor(f.root.getView(), f.titleField), "page content kept");
    }

    @Test
    void renamingOtherElementsDoesNotTouchPages() {
        AuthoringFixture f = new AuthoringFixture();
        List<String> before = pageNames(f.root);
        assertTrue(EsmUtils.setValue(f.title, "name", "heading").applied());
        assertEquals(before, pageNames(f.root));
    }

    // ---------------------------------------------------------------- getter overrides

    @Test
    void fieldsComputedByGetterOverridesAreNotEditable() throws Exception {
        AuthoringFixture f = new AuthoringFixture();
        DataColumn column = (DataColumn) f.rowsField.getColumns().stream().filter(DataColumn.class::isInstance).findFirst().orElseThrow();
        DataFilter filter = (DataFilter) f.rowsField.getFilters().stream().filter(DataFilter.class::isInstance).findFirst().orElseThrow();
        RelationColumn relationColumn = UiFactory.eINSTANCE.createRelationColumn();
        f.rowsField.getColumns().add(relationColumn);
        TwoWayRelationMember twoWay = EsmUtils.createTwoWayRelation(f.rootEntity, f.rowEntity);
        String before = serialise(f);

        for (EObject element : List.<EObject>of(column, filter, relationColumn)) {
            assertFalse(EsmUtils.isFeatureEditable(element, "name"), element.eClass().getName());
            EditResult result = EsmUtils.setValue(element, "name", "renamed");
            assertTrue(result.isRejected(), element.eClass().getName() + ": " + result);
        }
        assertFalse(EsmUtils.isFeatureEditable(twoWay, "memberType"));
        assertTrue(EsmUtils.setValue(twoWay, "memberType", hu.blackbelt.judo.meta.esm.structure.MemberType.DERIVED).isRejected());
        assertEquals(before, serialise(f));

        // fields with a manual name stay editable
        assertTrue(EsmUtils.isFeatureEditable(f.titleField, "name"));
    }

    // ---------------------------------------------------------------- getCreators

    @Test
    void creatorsNameQueriesBindingsAndDedicatedFunctions() {
        assertEquals(List.of("createAttribute", "createQuery", "createAttributeBinding"), functions(StructurePackage.Literals.DATA_MEMBER));
        assertEquals(List.of("createOneWayRelation", "createComplexQuery", "createRelationBinding"), functions(StructurePackage.Literals.ONE_WAY_RELATION_MEMBER));
        assertEquals(List.of("createTwoWayRelation"), functions(StructurePackage.Literals.TWO_WAY_RELATION_MEMBER));
        assertEquals(List.of("createOperation", "createOperationBinding"), functions(OperationPackage.Literals.OPERATION));
        assertEquals(List.of("createAccess"), functions(AccesspointPackage.Literals.ACCESS));
        assertEquals(List.of("addClaim"), functions(AccesspointPackage.Literals.CLAIM));
        assertEquals(List.of("addMenuItemOperation"), functions(UiPackage.Literals.MENU_ITEM_OPERATION));
        assertEquals(List.of(), functions(NamespacePackage.Literals.PACKAGE));
        assertEquals(List.of(), EsmUtils.getCreators(null));
    }

    /** Every listed creator is a public static EsmUtils function with exactly the listed parameter types. */
    @Test
    void creatorsExistWithTheirParameters() {
        for (EClass type : List.of(
            StructurePackage.Literals.DATA_MEMBER, StructurePackage.Literals.ONE_WAY_RELATION_MEMBER,
            StructurePackage.Literals.TWO_WAY_RELATION_MEMBER, OperationPackage.Literals.OPERATION,
            AccesspointPackage.Literals.ACCESS, AccesspointPackage.Literals.CLAIM, UiPackage.Literals.MENU_ITEM_OPERATION
        )) {
            for (Creator creator : EsmUtils.getCreators(type)) {
                List<String> types = creator.parameters().stream().map(p -> p.split(" ")[0]).toList();
                boolean found = Arrays.stream(EsmUtils.class.getMethods())
                    .filter(m -> m.getName().equals(creator.function()) && Modifier.isStatic(m.getModifiers()))
                    .map(Method::getParameterTypes)
                    .anyMatch(p -> Arrays.stream(p).map(java.lang.Class::getSimpleName).toList().equals(types));
                assertTrue(found, type.getName() + ": " + creator);
                assertTrue(type.getInstanceClass().isAssignableFrom(
                    Arrays.stream(EsmUtils.class.getMethods()).filter(m -> m.getName().equals(creator.function())).findFirst().orElseThrow().getReturnType()
                ), creator.function() + " returns " + type.getName());
                assertFalse(creator.designerCall().isBlank());
            }
        }
    }

    /** addClaim(actor, null, null) equals the Designer's Claims add operation (ActorType::RealmGroup::Claims). */
    @Test
    void addClaimEqualsTheDesignerClaimsTool() {
        AuthoringFixture f = new AuthoringFixture();
        ActorType actor = EsmUtils.createActor(f.p);
        EsmUtils.setPrincipal(actor, f.root);
        Claim claim = EsmUtils.addClaim(actor, null, null);
        assertEquals(ClaimType.UNDEFINED, claim.getClaimType());
        assertSame(actor.getPrincipal().getAllAttributes().get(0), claim.getAttribute());
        assertSame(actor, claim.eContainer());
    }

    /** addMenuItemOperation equals the Designer's createMenuOperationItem tool plus the operation set in the properties view. */
    @Test
    void addMenuItemOperationEqualsTheDesignerMenuTool() {
        AuthoringFixture f = new AuthoringFixture();
        ActorType actor = EsmUtils.createActor(f.p);
        MenuItemOperation item = EsmUtils.addMenuItemOperation(actor, f.rootStatic, null, null);
        assertTrue(actor.getMenuItems().contains(item));
        assertNotNull(item.getOperationForm(), "the tool creates the OperationForm child");
        assertSame(f.rootStatic, item.getTargetOperation());
        assertSame(f.root, item.getTargetTransferObjectType());
    }

    // ---------------------------------------------------------------- CLI handoff (8.4)

    /** 0038: annotations are labelled by name, as SelectAnnotationGroup::Select displays candidate.name. */
    @Test
    void annotationCandidatesAreLabelledByName() {
        AuthoringFixture f = new AuthoringFixture();
        hu.blackbelt.judo.meta.esm.namespace.Annotation dashboard = EsmUtils.addAnnotation(f.model);
        dashboard.setName("dashboard");
        List<String> labels = EsmUtils.getCandidateLabels(f.root, "appliedAnnotations");
        assertTrue(labels.contains("dashboard"), labels.toString());
        assertTrue(labels.stream().noneMatch(l -> l.contains("Impl@")), labels.toString());
        assertSame(dashboard, EsmUtils.findCandidateByLabel(f.root, "appliedAnnotations", "dashboard").orElseThrow());
    }

    /** Containment lists are filled by creating children; a fresh enumeration has no missing field. */
    @Test
    void containmentListsAreNotMissingRequiredFields() {
        AuthoringFixture f = new AuthoringFixture();
        assertEquals(List.of(), EsmUtils.getMissingRequiredFeatures(EsmUtils.createEnumerationType(f.p)));
    }

    /** setValue(relation, "target") equals the Designer adapter's set + purifyRelation. */
    @Test
    void retargetingARelationPurifiesItLikeTheDesigner() throws Exception {
        AuthoringFixture api = new AuthoringFixture();
        hu.blackbelt.judo.meta.esm.structure.RelationFeature relation = api.rootEntity.getRelations().get(0);
        assertTrue(EsmUtils.setValue(relation, "target", api.rootEntity).applied());
        String afterApi = serialise(api);
        EsmUtils.purifyRelation(relation);
        assertEquals(afterApi, serialise(api), "nothing left for the adapter's purifyRelation to do");
    }

    private static List<String> functions(EClass type) {
        return EsmUtils.getCreators(type).stream().map(Creator::function).toList();
    }
}
