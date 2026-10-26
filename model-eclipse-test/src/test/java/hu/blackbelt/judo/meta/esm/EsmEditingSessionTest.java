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
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */
package hu.blackbelt.judo.meta.esm;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.runtime.EsmEditingSession;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.junit.jupiter.api.Test;

class EsmEditingSessionTest {

    @Test
    void severalCallsAreOneExactlyUndoableStep() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        byte[] before = bytes(fixture.esmModel.getResource());
        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            session.execute("Prepare rack API", () -> {
                fixture.person.setName("Customer");
                EsmUtils.move(fixture.order, 0);
                EsmUtils.createMappedTransferObject(fixture.api, fixture.order);
            });
            byte[] after = bytes(fixture.esmModel.getResource());

            assertEquals(List.of("Prepare rack API"), session.getComments());
            assertTrue(session.canUndo());
            session.undo();
            assertArrayEquals(before, bytes(fixture.esmModel.getResource()));
            session.redo();
            assertArrayEquals(after, bytes(fixture.esmModel.getResource()));
        }
    }

    @Test
    void cascadeDeleteUndoAndRedoAreExact() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        EntityType brand = EsmTestFixture.entity(fixture.core, "Brand");
        OneWayRelationMember orderBrand = EsmUtils.createOneWayRelation(fixture.order, brand);
        TransferObjectType orderInfo = EsmTestFixture.mappedTo(fixture.api, "OrderInfo", fixture.order);
        EsmUtils.createRelationBinding(orderInfo, orderBrand);
        byte[] before = bytes(fixture.esmModel.getResource());

        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            session.execute("Remove obsolete Brand", () -> EsmUtils.deleteAndCleanUp(brand));
            byte[] after = bytes(fixture.esmModel.getResource());
            session.undo();
            assertArrayEquals(before, bytes(fixture.esmModel.getResource()));
            session.redo();
            assertArrayEquals(after, bytes(fixture.esmModel.getResource()));
        }
    }

    @Test
    void exceptionRollsBackAndIsRethrown() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        byte[] before = bytes(fixture.esmModel.getResource());
        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
                session.execute("Introduce invalid cycle", () -> {
                    fixture.person.setName("HalfChanged");
                    EsmUtils.addSuperType(fixture.person, fixture.employee);
                })
            );

            assertNotNull(thrown.getMessage());
            assertArrayEquals(before, bytes(fixture.esmModel.getResource()));
            assertFalse(session.canUndo());
            assertTrue(session.getComments().isEmpty());
        }
    }

    @Test
    void commentsFollowNestedStepsUndoAndNewExecution() {
        EsmTestFixture fixture = new EsmTestFixture();
        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            session.execute("Rename customer model", () -> {
                fixture.person.setName("Customer");
                session.execute("Rename employee model", () -> fixture.employee.setName("Worker"));
            });
            assertEquals(
                List.of("Rename customer model", "  - Rename employee model"),
                session.getComments()
            );

            session.execute("Rename order model", () -> fixture.order.setName("Purchase"));
            session.undo();
            session.execute("Rename order model differently", () -> fixture.order.setName("OrderRecord"));
            assertEquals(
                List.of(
                    "Rename customer model",
                    "  - Rename employee model",
                    "Rename order model differently"
                ),
                session.getComments()
            );
            assertFalse(session.canRedo());
        }
    }

    @Test
    void blankCommentIsRejectedBeforeWorkRuns() {
        EsmTestFixture fixture = new EsmTestFixture();
        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            assertThrows(IllegalArgumentException.class, () ->
                session.execute("  ", () -> fixture.person.setName("Changed"))
            );
            assertEquals("Person", fixture.person.getName());
        }
    }

    @Test
    void validationFailureRollsBackAndNamesConstraint() {
        EsmTestFixture fixture = new EsmTestFixture();
        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            session.setValidation(EsmEditingSession.Validation.FAIL);

            EsmEditingSession.ValidationException thrown = assertThrows(
                EsmEditingSession.ValidationException.class,
                () -> session.execute("Add invalid operation", () ->
                    EsmUtils.createOperation(fixture.personInfo, null)
                )
            );

            assertTrue(thrown.getMessage().contains("implementation"), thrown.getMessage());
            assertTrue(fixture.personInfo.getOperations().isEmpty());
            assertTrue(session.getComments().isEmpty());
        }
    }

    @Test
    void wrapsExistingEditingDomain() {
        EsmTestFixture fixture = new EsmTestFixture();
        TransactionalEditingDomain domain = TransactionalEditingDomain.Factory.INSTANCE
            .createEditingDomain(fixture.esmModel.getResourceSet());
        try (EsmEditingSession session = EsmEditingSession.of(domain)) {
            session.execute("Rename Person", () -> fixture.person.setName("Customer"));
            assertSame(domain, session.getEditingDomain());
            assertEquals("Rename Person", domain.getCommandStack().getUndoCommand().getLabel());
        } finally {
            domain.dispose();
        }
    }

    @Test
    void runIsUnrecordedAndFlushClearsHistory() {
        EsmTestFixture fixture = new EsmTestFixture();
        try (EsmEditingSession session = EsmEditingSession.create(fixture.esmModel)) {
            session.run(() -> fixture.person.setName("Customer"));
            assertEquals("Customer", fixture.person.getName());
            assertFalse(session.canUndo());
            assertTrue(session.getComments().isEmpty());

            session.execute("Rename order", () -> fixture.order.setName("Purchase"));
            assertTrue(session.canUndo());
            session.flush();
            assertFalse(session.canUndo());
            assertTrue(session.getComments().isEmpty());
        }
    }

    @Test
    void saveResetsCommentsAndDirtyState() throws Exception {
        Path file = Files.createTempDirectory("esm-editing-session-").resolve("save.model");
        EsmModel model = EsmModel.buildEsmModel().uri(URI.createFileURI(file.toString())).build();
        Model root = NamespaceFactory.eINSTANCE.createModel();
        root.setName("Before");
        model.addContent(root);
        try (EsmEditingSession session = EsmEditingSession.create(model)) {
            session.execute("Rename model", () -> root.setName("After"));
            assertTrue(session.isDirty());
            session.save();
            assertEquals(List.of(), session.getComments());
            assertFalse(session.isDirty());
            assertTrue(Files.size(file) > 0);
        }
    }

    private static byte[] bytes(Resource resource) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        resource.save(output, Map.of());
        return output.toByteArray();
    }
}
