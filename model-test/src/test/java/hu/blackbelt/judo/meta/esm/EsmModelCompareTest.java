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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelCompare;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.Mapping;
import hu.blackbelt.judo.meta.esm.structure.StructureFactory;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.compare.Comparison;
import org.eclipse.emf.compare.DifferenceKind;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.Test;

class EsmModelCompareTest {

    @Test
    void unchangedModelsHaveNoDifferences() throws Exception {
        Versions versions = versions();

        Comparison comparison = EsmModelCompare.diff(
            versions.base.getResource(),
            versions.mine.getResource()
        );

        assertTrue(comparison.getDifferences().isEmpty());
        assertTrue(EsmModelCompare.summarize(comparison).isEmpty());
    }

    @Test
    void reorderIsDetectedAndSummarized() throws Exception {
        Versions versions = versions();
        EsmUtils.move(entity(versions.mine, "Order"), 0);

        Comparison comparison = EsmModelCompare.diff(
            versions.base.getResource(),
            versions.mine.getResource()
        );

        assertEquals(1, comparison.getDifferences().stream()
            .filter(diff -> diff.getKind() == DifferenceKind.MOVE)
            .count());
        assertEquals(List.of("reordered M::core::Order in elements"),
            EsmModelCompare.summarize(comparison));
    }

    @Test
    void deleteAndRelocateAreReportedAtTheirTopLevel() throws Exception {
        Versions versions = versions();
        pkg(versions.mine, "api").getElements().add(entity(versions.mine, "Rack"));
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Item"));

        List<String> summary = EsmModelCompare.summarize(EsmModelCompare.diff(
            versions.base.getResource(),
            versions.mine.getResource()
        ));

        assertTrue(summary.stream().anyMatch(line ->
            line.startsWith("deleted EntityType M::core::Item")), summary.toString());
        assertTrue(summary.contains("moved M::api::Rack to M::api"), summary.toString());
    }

    @Test
    void mappedTransferObjectIsFoldedIntoOneCreatedLine() throws Exception {
        Versions versions = versions();
        EsmUtils.createMappedTransferObject(pkg(versions.mine, "api"), entity(versions.mine, "Order"));

        List<String> summary = EsmModelCompare.summarize(EsmModelCompare.diff(
            versions.base.getResource(),
            versions.mine.getResource()
        ));

        assertEquals(1, summary.size(), summary.toString());
        assertTrue(summary.get(0).startsWith("created TransferObjectType M::api::"), summary.toString());
    }

    @Test
    void renameNamesTheEntityAndFeature() throws Exception {
        Versions versions = versions();
        entity(versions.mine, "Rack").setName("RackUnit");

        List<String> summary = EsmModelCompare.summarize(EsmModelCompare.diff(
            versions.base.getResource(),
            versions.mine.getResource()
        ));

        assertEquals(List.of("changed M::core::RackUnit.name"), summary);
    }

    @Test
    void parallelChangesMergeFromIndependentStatesAndReloadCleanly() throws Exception {
        Versions versions = versions();
        assertNotSame(versions.base.getResourceSet(), versions.mine.getResourceSet());
        assertNotSame(versions.mine.getResourceSet(), versions.theirs.getResourceSet());

        entity(versions.mine, "Rack").setName("RackUnit");
        Primitive stringType = (Primitive) pkg(versions.theirs, "types").getElements().stream()
            .filter(element -> "String".equals(element.getName()))
            .findFirst()
            .orElseThrow();
        EsmTestFixture.stored(entity(versions.theirs, "Item"), "note", stringType, false);

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource()
        );

        assertFalse(result.hasConflicts(), result.conflicts().toString());
        assertTrue(result.mergedChangeCount() > 0);
        assertEquals("RackUnit", entity(versions.mine, "RackUnit").getName());
        assertTrue(entity(versions.mine, "Item").getAttributes().stream()
            .anyMatch(attribute -> "note".equals(attribute.getName())));

        EsmModel reloaded = load(save(versions.mine), "urn:esm.merged.reload");
        assertEquals(0, unresolvedProxyCount(reloaded.getResource()));
        assertEquals("RackUnit", entity(reloaded, "RackUnit").getName());
    }

    @Test
    void cleanChangesInsideAConflictKeptForMineAreNotMerged() throws Exception {
        Versions versions = versions();
        // Both sides replace Rack's single contained mapping (a conflict). Theirs points its new
        // mapping at a new entity: that clean change requires the conflicting replacement, and
        // merging it must not pull theirs' mapping in over mine's.
        Mapping mine = StructureFactory.eINSTANCE.createMapping();
        entity(versions.mine, "Rack").setMapping(mine);
        String mineMappingId = versions.mine.getResource().getURIFragment(mine);
        Mapping theirs = StructureFactory.eINSTANCE.createMapping();
        entity(versions.theirs, "Rack").setMapping(theirs);
        theirs.setTarget(EsmTestFixture.entity(pkg(versions.theirs, "core"), "Shelf"));

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource()
        );

        assertEquals(1, result.conflicts().size(), result.conflicts().toString());
        Mapping merged = entity(versions.mine, "Rack").getMapping();
        assertEquals(mineMappingId, versions.mine.getResource().getURIFragment(merged));
        assertNull(merged.getTarget(), "theirs' change on its own mapping must not pull the conflict in");
        assertEquals("Shelf", entity(versions.mine, "Shelf").getName(), "the unrelated new entity is merged");
    }

    @Test
    void conflictingRenamesAreReportedAndNotApplied() throws Exception {
        Versions versions = versions();
        entity(versions.mine, "Rack").setName("RackUnit");
        entity(versions.theirs, "Rack").setName("Shelf");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource()
        );

        assertEquals(1, result.conflicts().size(), result.conflicts().toString());
        assertTrue(result.conflicts().get(0).contains(".name"), result.conflicts().toString());
        assertEquals("RackUnit", entity(versions.mine, "RackUnit").getName());
    }

    @Test
    void conflictingRenamesHaveStructuredDetails() throws Exception {
        Versions versions = versions();
        EntityType mineRack = entity(versions.mine, "Rack");
        mineRack.setName("RackUnit");
        entity(versions.theirs, "Rack").setName("Shelf");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource()
        );

        assertEquals(1, result.details().size(), result.details().toString());
        EsmModelCompare.MergeConflict conflict = result.details().get(0);
        assertEquals(EsmModelCompare.MergeConflictKind.CHANGE_CHANGE, conflict.kind());
        assertEquals("name", conflict.feature());
        assertEquals("Rack", conflict.baseValue());
        assertEquals("RackUnit", conflict.mineValue());
        assertEquals("Shelf", conflict.theirsValue());
        assertSame(mineRack, conflict.mineElement());
        assertEquals("Shelf", ((EntityType) conflict.theirsElement()).getName());
        assertFalse(conflict.applied());
        assertEquals(result.conflicts().get(0), conflict.summary());
    }

    @Test
    void deleteInMineVersusChangeInTheirsIsDeleteChange() throws Exception {
        Versions versions = versions();
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Item"));
        entity(versions.theirs, "Item").setName("Thing");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource()
        );

        assertEquals(1, result.details().size(), result.details().toString());
        EsmModelCompare.MergeConflict conflict = result.details().get(0);
        assertEquals(EsmModelCompare.MergeConflictKind.DELETE_CHANGE, conflict.kind());
        assertNull(conflict.mineElement());
        assertEquals("Thing", ((EntityType) conflict.theirsElement()).getName());
        assertEquals("Item", ((EntityType) conflict.baseElement()).getName());
        assertTrue(pkg(versions.mine, "core").getElements().stream()
            .noneMatch(element -> "Item".equals(element.getName()) || "Thing".equals(element.getName())));
    }

    @Test
    void changeInMineVersusDeleteInTheirsIsChangeDelete() throws Exception {
        Versions versions = versions();
        entity(versions.mine, "Item").setName("Thing");
        EsmUtils.deleteAndCleanUp(entity(versions.theirs, "Item"));

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource()
        );

        assertEquals(1, result.details().size(), result.details().toString());
        EsmModelCompare.MergeConflict conflict = result.details().get(0);
        assertEquals(EsmModelCompare.MergeConflictKind.CHANGE_DELETE, conflict.kind());
        assertNull(conflict.theirsElement());
        assertEquals("Thing", ((EntityType) conflict.mineElement()).getName());
        assertEquals("Thing", entity(versions.mine, "Thing").getName());
    }

    @Test
    void preferTheirsAppliesConflictingRename() throws Exception {
        Versions versions = versions();
        entity(versions.mine, "Rack").setName("RackUnit");
        entity(versions.theirs, "Rack").setName("Shelf");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource(),
            EsmModelCompare.Prefer.THEIRS
        );

        assertFalse(result.hasConflicts(), result.conflicts().toString());
        assertEquals(1, result.details().size());
        assertTrue(result.details().get(0).applied());
        assertEquals("Shelf", entity(versions.mine, "Shelf").getName());
    }

    @Test
    void preferTheirsRestoresElementDeletedInMine() throws Exception {
        Versions versions = versions();
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Item"));
        entity(versions.theirs, "Item").setName("Thing");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource(),
            EsmModelCompare.Prefer.THEIRS
        );

        assertFalse(result.hasConflicts(), result.conflicts().toString());
        assertEquals("Thing", entity(versions.mine, "Thing").getName());
        assertEquals(0, unresolvedProxyCount(versions.mine.getResource()));
    }

    @Test
    void preferTheirsDeletesElementChangedInMine() throws Exception {
        Versions versions = versions();
        entity(versions.mine, "Item").setName("Thing");
        EsmUtils.deleteAndCleanUp(entity(versions.theirs, "Item"));

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource(),
            EsmModelCompare.Prefer.THEIRS
        );

        assertFalse(result.hasConflicts(), result.conflicts().toString());
        assertTrue(pkg(versions.mine, "core").getElements().stream()
            .noneMatch(element -> "Item".equals(element.getName()) || "Thing".equals(element.getName())));
    }

    @Test
    void deletedAttributeVersusChangedFeatureIsDeleteChange() throws Exception {
        // EMF Compare treats "deleted vs. changed to the default value" as compatible; the merge
        // reports it, because the other side's edit would otherwise vanish silently.
        Versions versions = versionsWithAttribute();
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Rack").getAttributes().get(0));
        entity(versions.theirs, "Rack").getAttributes().get(0).setRequired(false);

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource());

        assertEquals(1, result.details().size(), "theirs' change on mine's deleted attribute must conflict: "
            + result.details() + " merged=" + result.mergedChangeCount());
        assertEquals(EsmModelCompare.MergeConflictKind.DELETE_CHANGE, result.details().get(0).kind());
    }

    @Test
    void changedAttributeVersusDeleteInTheirsIsChangeDeleteAndKeepsMine() throws Exception {
        Versions versions = versionsWithAttribute();
        entity(versions.mine, "Rack").getAttributes().get(0).setRequired(false);
        EsmUtils.deleteAndCleanUp(entity(versions.theirs, "Rack").getAttributes().get(0));

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource());

        assertEquals(1, result.details().size(), result.details().toString());
        assertEquals(EsmModelCompare.MergeConflictKind.CHANGE_DELETE, result.details().get(0).kind());
        assertEquals(1, entity(versions.mine, "Rack").getAttributes().size(), "mine keeps its changed attribute");
    }

    @Test
    void implicitDeleteChangeTakeTheirsRestoresTheElement() throws Exception {
        Versions versions = versionsWithAttribute();
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Rack").getAttributes().get(0));
        entity(versions.theirs, "Rack").getAttributes().get(0).setRequired(false);

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource(), EsmModelCompare.Prefer.THEIRS);

        assertFalse(result.hasConflicts());
        assertEquals(1, entity(versions.mine, "Rack").getAttributes().size());
        assertFalse(entity(versions.mine, "Rack").getAttributes().get(0).isRequired());
        assertEquals("String", entity(versions.mine, "Rack").getAttributes().get(0).getDataType().getName(),
            "own references the delete had unset are restored too");
        hu.blackbelt.judo.meta.esm.structure.DataMember restored =
            (hu.blackbelt.judo.meta.esm.structure.DataMember) entity(versions.mine, "Rack").getAttributes().get(0);
        assertSame(restored, restored.getBinding());
        EsmModelCompare.MergeResult again = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource());
        assertEquals(0, again.mergedChangeCount());
        assertFalse(again.hasConflicts(), again.conflicts().toString());
    }

    @Test
    void takeTheirsOnDeleteChangeAlsoRestoresReferencesMineCleanedUp() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        EntityType rack = EsmTestFixture.entity(fixture.core, "Rack");
        EsmTestFixture.mappedTo(fixture.api, "RackInfo", rack);
        byte[] state = save(fixture.esmModel);
        Versions versions = new Versions(load(state, "urn:esm.base"), load(state, "urn:esm.mine"), load(state, "urn:esm.theirs"));
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Rack"));
        assertNull(transferObject(versions.mine, "RackInfo").getMappedEntity(), "cleanup unset the mapping");
        entity(versions.theirs, "Rack").setName("Shelf");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource(), EsmModelCompare.Prefer.THEIRS);

        assertFalse(result.hasConflicts());
        assertSame(entity(versions.mine, "Shelf"), transferObject(versions.mine, "RackInfo").getMappedEntity());
        assertEquals(0, unresolvedProxyCount(versions.mine.getResource()));
    }

    @Test
    void bothSidesDeletingTheSameElementIsNoConflict() throws Exception {
        Versions versions = versionsWithAttribute();
        EsmModelCompare.MergeResult setup = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource());
        assertFalse(setup.hasConflicts());
        EsmUtils.deleteAndCleanUp(entity(versions.mine, "Rack"));
        EsmUtils.deleteAndCleanUp(entity(versions.theirs, "Rack"));

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource());

        assertTrue(result.details().isEmpty(), result.details().toString());
    }

    @Test
    void changesBothSidesAlreadyShareAreNotCounted() throws Exception {
        Versions versions = versions();
        entity(versions.theirs, "Rack").setName("Shelf");
        EsmModelCompare.merge(versions.base.getResource(), versions.mine.getResource(),
            versions.theirs.getResource());

        EsmModelCompare.MergeResult again = EsmModelCompare.merge(versions.base.getResource(),
            versions.mine.getResource(), versions.theirs.getResource());

        assertEquals(0, again.mergedChangeCount(), "re-merging an already merged copy changes nothing");
        assertFalse(again.hasConflicts());
    }

    @Test
    void selectedConflictsTakeTheirsOthersKeepMine() throws Exception {
        Versions versions = versions();
        entity(versions.mine, "Rack").setName("RackUnit");
        entity(versions.theirs, "Rack").setName("Shelf");
        entity(versions.mine, "Item").setName("MineItem");
        entity(versions.theirs, "Item").setName("TheirItem");

        EsmModelCompare.MergeResult result = EsmModelCompare.merge(
            versions.base.getResource(),
            versions.mine.getResource(),
            versions.theirs.getResource(),
            conflict -> "Rack".equals(conflict.baseValue())
        );

        assertEquals(2, result.details().size(), result.details().toString());
        assertEquals(1, result.conflicts().size(), result.conflicts().toString());
        assertEquals("Shelf", entity(versions.mine, "Shelf").getName());
        assertEquals("MineItem", entity(versions.mine, "MineItem").getName());
        assertTrue(result.details().stream()
            .anyMatch(c -> "Rack".equals(c.baseValue()) && c.applied()));
        assertTrue(result.details().stream()
            .anyMatch(c -> "Item".equals(c.baseValue()) && !c.applied()));
    }

    private static Versions versionsWithAttribute() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        EntityType rack = EsmTestFixture.entity(fixture.core, "Rack");
        EsmTestFixture.entity(fixture.core, "Item");
        Primitive string = (Primitive) fixture.types.getElements().stream()
            .filter(element -> "String".equals(element.getName())).findFirst().orElseThrow();
        EsmTestFixture.stored(rack, "label", string, true);
        byte[] state = save(fixture.esmModel);
        return new Versions(load(state, "urn:esm.base"), load(state, "urn:esm.mine"), load(state, "urn:esm.theirs"));
    }

    private static Versions versions() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        EsmTestFixture.entity(fixture.core, "Rack");
        EsmTestFixture.entity(fixture.core, "Item");
        byte[] state = save(fixture.esmModel);
        return new Versions(
            load(state, "urn:esm.base"),
            load(state, "urn:esm.mine"),
            load(state, "urn:esm.theirs")
        );
    }

    private static byte[] save(EsmModel model) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        model.getResource().save(output, Map.of());
        return output.toByteArray();
    }

    private static EsmModel load(byte[] state, String uri) throws Exception {
        return EsmModel.loadEsmModel(EsmModel.LoadArguments.esmLoadArgumentsBuilder()
            .uri(URI.createURI(uri))
            .inputStream(new ByteArrayInputStream(state))
            .validateModel(false));
    }

    private static Model root(EsmModel model) {
        return (Model) model.getResource().getContents().get(0);
    }

    private static Package pkg(EsmModel model, String name) {
        return (Package) root(model).getElements().stream()
            .filter(element -> name.equals(element.getName()))
            .findFirst()
            .orElseThrow();
    }

    private static EntityType entity(EsmModel model, String name) {
        return (EntityType) pkg(model, "core").getElements().stream()
            .filter(element -> name.equals(element.getName()))
            .findFirst()
            .orElseThrow();
    }

    private static hu.blackbelt.judo.meta.esm.structure.TransferObjectType transferObject(EsmModel model, String name) {
        return (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) pkg(model, "api").getElements().stream()
            .filter(element -> name.equals(element.getName()))
            .findFirst()
            .orElseThrow();
    }

    private static int unresolvedProxyCount(Resource resource) {
        List<EObject> objects = new ArrayList<>(resource.getContents());
        resource.getAllContents().forEachRemaining(objects::add);
        int count = 0;
        for (EObject object : objects) {
            for (EReference reference : object.eClass().getEAllReferences()) {
                if (reference.isContainment() || reference.isDerived() || reference.isTransient()) {
                    continue;
                }
                Object value = object.eGet(reference, false);
                if (value instanceof List<?> values) {
                    count += (int) values.stream()
                        .filter(EObject.class::isInstance)
                        .map(EObject.class::cast)
                        .filter(EObject::eIsProxy)
                        .count();
                } else if (value instanceof EObject referenced && referenced.eIsProxy()) {
                    count++;
                }
            }
        }
        return count;
    }

    private record Versions(EsmModel base, EsmModel mine, EsmModel theirs) {
    }
}
