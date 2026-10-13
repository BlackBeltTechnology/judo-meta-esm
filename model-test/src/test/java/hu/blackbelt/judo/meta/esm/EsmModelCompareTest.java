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
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModelCompare;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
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
