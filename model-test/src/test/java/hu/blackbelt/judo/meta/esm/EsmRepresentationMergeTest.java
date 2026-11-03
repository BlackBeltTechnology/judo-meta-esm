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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge;
import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge.ModelFiles;
import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge.Options;
import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge.Origin;
import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge.RepresentationConflict;
import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge.RepresentationDifference;
import hu.blackbelt.judo.meta.esm.runtime.EsmRepresentationMerge.RepresentationMergeReport;
import java.io.IOException;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests on copies of {@code northwind-model/representations.aird}: each scenario edits the copies
 * as text (as a designer save or a user/AI edit would) and merges them.
 */
class EsmRepresentationMergeTest {

    private static final Path NORTHWIND = Path.of("..", "northwind-model");
    private static final Path AIRD = NORTHWIND.resolve("representations.aird");
    private static final Path MODEL = NORTHWIND.resolve("model").resolve("northwind-esm.model");

    // Measure Diagram: node "Mass" (model _oNT8IB1REemwg4NgOjaKeA) and a second node.
    private static final String MASS_BOUNDS = "_S6E1Yj0iEeqIVaQvnDI9DA";
    private static final String OTHER_BOUNDS = "_S6LjEj0iEeqIVaQvnDI9DA";
    private static final String MASS_MODEL_ID = "_oNT8IB1REemwg4NgOjaKeA";
    // TransferObjectViewTree "InternationalOrderInfoView": an expanded item and its first child.
    private static final String TREE_ITEM = "_PlXqMBOIEeu7asgmbZkpRQ";
    private static final String CHILD_ITEM = "_R0hpYBOIEeu7asgmbZkpRQ";
    private static final String CHILD_STYLE = "_R0hpYROIEeu7asgmbZkpRQ";
    private static final String TREE_DESCRIPTOR = "_mLzT89fREeqyaPc5PkgjcQ";
    // Measure Diagram node of measure "Pressure": nothing else in the model references it or its content.
    private static final String PRESSURE_BOUNDS = "_S6UF8j0iEeqIVaQvnDI9DA";
    private static final String PRESSURE_MODEL_ID = "_4TREgB18Eemwg4NgOjaKeA";

    @TempDir
    Path dir;

    // --- reading, diff ------------------------------------------------------------------------

    @Test
    void northwindDiffedAgainstItselfHasNoDifference() throws Exception {
        Triple t = triple(UnaryOperator.identity(), UnaryOperator.identity());
        assertTrue(EsmRepresentationMerge.diff(t.base, t.mine).isEmpty());
    }

    @Test
    void movedBoxIsOneUserDifferenceAndFilesAreUnchanged() throws Exception {
        Triple t = triple(UnaryOperator.identity(), s -> setX(s, MASS_BOUNDS, 2700));
        byte[] older = Files.readAllBytes(t.base);
        byte[] newer = Files.readAllBytes(t.theirs);

        List<RepresentationDifference> differences = EsmRepresentationMerge.diff(t.base, t.theirs);

        assertEquals(1, differences.size(), differences.toString());
        RepresentationDifference difference = differences.get(0);
        assertEquals(Origin.USER, difference.origin());
        assertEquals("x", difference.feature());
        assertEquals(MASS_BOUNDS, difference.elementId());
        assertEquals("Measure Diagram", difference.representation());
        assertEquals(MASS_MODEL_ID, difference.modelElementId());
        assertArrayEquals(older, Files.readAllBytes(t.base));
        assertArrayEquals(newer, Files.readAllBytes(t.theirs));
    }

    @Test
    void tooltipOnlyChangeIsNoise() throws Exception {
        Triple t = triple(UnaryOperator.identity(),
            s -> s.replaceFirst("tooltipText=\"northwind::measures::Mass\"", "tooltipText=\"northwind::measures::MassX\""));
        List<RepresentationDifference> differences = EsmRepresentationMerge.diff(t.base, t.theirs);
        assertEquals(1, differences.size(), differences.toString());
        assertEquals(Origin.NOISE, differences.get(0).origin());
    }

    @Test
    void modelInitialisedTreeItemIsGenerated() throws Exception {
        Triple t = triple(UnaryOperator.identity(), s -> s.replace(
            "uid=\"" + CHILD_ITEM + "\" name=\"OrderDate", "uid=\"" + CHILD_ITEM + "\" name=\"OrderDate2"));
        List<RepresentationDifference> differences = EsmRepresentationMerge.diff(t.base, t.theirs);
        assertEquals(1, differences.size(), differences.toString());
        assertEquals(Origin.GENERATED, differences.get(0).origin());
        assertEquals("TransferObjectViewTree", differences.get(0).representation());
    }

    @Test
    void largeFileIsReadInSeconds() throws Exception {
        String content = read(AIRD);
        int bodyStart = content.indexOf('>', content.indexOf("<xmi:XMI")) + 1;
        int bodyEnd = content.lastIndexOf("</xmi:XMI>");
        String body = content.substring(bodyStart, bodyEnd);
        StringBuilder big = new StringBuilder(content.substring(0, bodyStart));
        for (int copy = 0; copy < 16; copy++) {
            // Unique ids per copy: uid="_x" -> uid="_c<copy>x", references follow the same rename.
            big.append(copy == 0 ? body : body.replaceAll("\"_", "\"_c" + copy).replaceAll(" _", " _c" + copy)
                .replaceAll("#_c" + copy, "#_"));
        }
        big.append(content.substring(bodyEnd));
        Path older = write("big-older.aird", big.toString());
        Path newer = write("big-newer.aird", big.toString());
        long objects = Pattern.compile("(uid|xmi:id)=\"").matcher(big).results().count();
        assertTrue(objects > 100_000, "objects: " + objects);

        long start = System.nanoTime();
        List<RepresentationDifference> differences = EsmRepresentationMerge.diff(older, newer);
        long seconds = (System.nanoTime() - start) / 1_000_000_000L;

        assertTrue(differences.isEmpty());
        assertTrue(seconds < 30, "read and diff took " + seconds + " s");
    }

    // --- merge --------------------------------------------------------------------------------

    @Test
    void mergeWithoutChangesWritesTheIdenticalFile() throws Exception {
        Triple t = triple(UnaryOperator.identity(), UnaryOperator.identity());
        RepresentationMergeReport report = merge(t, Options.defaults());
        assertEquals(0, report.merged());
        assertTrue(report.saved());
        assertArrayEquals(Files.readAllBytes(AIRD), Files.readAllBytes(t.mine));
    }

    @Test
    void cleanMergeIsSaved() throws Exception {
        Triple t = triple(s -> setX(s, MASS_BOUNDS, 2700), s -> setX(s, OTHER_BOUNDS, 1600));
        RepresentationMergeReport report = merge(t, Options.defaults());
        assertEquals(0, report.conflicts().size(), report.conflicts().toString());
        assertEquals(1, report.merged());
        assertEquals(1, report.mergedByOrigin().get(Origin.USER));
        assertEquals("2700", x(t.mine, MASS_BOUNDS));
        assertEquals("1600", x(t.mine, OTHER_BOUNDS));
    }

    @Test
    void openConflictKeepsMineAndSavesTheirsCleanChanges() throws Exception {
        Triple t = conflictTriple();
        RepresentationMergeReport report = merge(t, Options.defaults());
        assertEquals(1, report.open());
        RepresentationConflict conflict = report.conflicts().get(0);
        assertEquals(MASS_BOUNDS + ".x", conflict.key());
        assertEquals(Origin.USER, conflict.origin());
        assertEquals("2616", conflict.base());
        assertEquals("100", conflict.mine());
        assertEquals("200", conflict.theirs());
        assertEquals(MASS_MODEL_ID, conflict.modelElementId());
        assertNull(conflict.modelCause());
        assertFalse(conflict.resolvedTheirs());
        assertEquals("100", x(t.mine, MASS_BOUNDS));
        assertEquals("1600", x(t.mine, OTHER_BOUNDS));
    }

    @Test
    void dryRunWritesNothingAndReportsTheSameKey() throws Exception {
        Triple t = conflictTriple();
        byte[] before = Files.readAllBytes(t.mine);

        RepresentationMergeReport dry = merge(t, Options.defaults().dryRun(true));
        assertFalse(dry.saved());
        assertArrayEquals(before, Files.readAllBytes(t.mine));

        RepresentationMergeReport real = merge(t, Options.defaults());
        assertEquals(keys(dry), keys(real));
        assertEquals(Set.of(MASS_BOUNDS + ".x"), keys(real));
    }

    @Test
    void preferTheirsResolvesTheConflict() throws Exception {
        Triple t = conflictTriple();
        RepresentationMergeReport report = merge(t, Options.defaults().preferTheirs(true));
        assertEquals(0, report.open());
        assertTrue(report.conflicts().get(0).resolvedTheirs());
        assertEquals("200", x(t.mine, MASS_BOUNDS));
        assertEquals("1600", x(t.mine, OTHER_BOUNDS));
    }

    @Test
    void takeResolvesOnlyTheNamedConflict() throws Exception {
        Triple t = triple(s -> setX(setX(s, MASS_BOUNDS, 100), OTHER_BOUNDS, 101),
            s -> setX(setX(s, MASS_BOUNDS, 200), OTHER_BOUNDS, 201));
        RepresentationMergeReport first = merge(t, Options.defaults().dryRun(true));
        assertEquals(Set.of(MASS_BOUNDS + ".x", OTHER_BOUNDS + ".x"), keys(first));

        RepresentationMergeReport report = merge(t, Options.defaults().take(Set.of(MASS_BOUNDS + ".x")));
        assertEquals("200", x(t.mine, MASS_BOUNDS));
        assertEquals("101", x(t.mine, OTHER_BOUNDS));
        assertEquals(1, report.open());
        assertEquals(OTHER_BOUNDS + ".x", report.conflicts().stream()
            .filter(c -> !c.resolvedTheirs()).findFirst().orElseThrow().key());
    }

    @Test
    void changeIdBumpedOnBothSidesTakesTheLarger() throws Exception {
        Triple t = triple(s -> changeId(s, TREE_DESCRIPTOR, "1800000000001"),
            s -> changeId(s, TREE_DESCRIPTOR, "1800000000009"));
        RepresentationMergeReport report = merge(t, Options.defaults());
        assertTrue(report.conflicts().isEmpty(), report.conflicts().toString());
        assertTrue(read(t.mine).contains("uid=\"" + TREE_DESCRIPTOR + "\" name=\"InternationalOrderInfoView\" "
            + "repPath=\"#_mLyF0NfREeqyaPc5PkgjcQ\" changeId=\"1800000000009\""));
        assertEquals(1, report.mergedByOrigin().get(Origin.NOISE));
    }

    @Test
    void theirsRegeneratesMineCollapsesNoConflictOneItem() throws Exception {
        Triple t = triple(s -> s.replace("uid=\"" + TREE_ITEM + "\" name=\"InternationalOrderInfoView (H)   \u25b6   "
                + "northwind::services::InternationalOrderInfo\" expanded=\"true\"",
                "uid=\"" + TREE_ITEM + "\" name=\"InternationalOrderInfoView (H)   \u25b6   "
                + "northwind::services::InternationalOrderInfo\""),
            s -> s.replace(CHILD_ITEM, "_REGENtheirsAAAAAAAAAAAA").replace(CHILD_STYLE, "_REGENtheirsSTYLEAAAAAAA"));
        String mineBefore = read(t.mine);

        RepresentationMergeReport report = merge(t, Options.defaults());

        assertTrue(report.conflicts().isEmpty(), report.conflicts().toString());
        assertEquals(List.of("TransferObjectViewTree"), report.refreshRequired());
        String merged = read(t.mine);
        assertEquals(mineBefore, merged);
        assertEquals(1, count(merged, "uid=\"" + CHILD_ITEM + "\""));
        assertFalse(merged.contains("_REGEN"));
    }

    @Test
    void theirsRegeneratesMineExpandsKeepsExpanded() throws Exception {
        String childOpen = "uid=\"" + CHILD_ITEM + "\" name=\"OrderDate";
        Triple t = triple(s -> s.replaceFirst(Pattern.quote(childOpen) + "([^\"]*\")", Matcher.quoteReplacement(childOpen) + "$1 expanded=\"true\""),
            s -> s.replace(CHILD_ITEM, "_REGENtheirsAAAAAAAAAAAA").replace(CHILD_STYLE, "_REGENtheirsSTYLEAAAAAAA"));
        RepresentationMergeReport report = merge(t, Options.defaults());
        assertTrue(report.conflicts().isEmpty(), report.conflicts().toString());
        String merged = read(t.mine);
        assertEquals(1, count(merged, "uid=\"" + CHILD_ITEM + "\""));
        assertTrue(Pattern.compile(Pattern.quote(childOpen) + "[^\"]*\" expanded=\"true\"").matcher(merged).find());
    }

    @Test
    void bothRegenerateKeepsMinesItems() throws Exception {
        Triple t = triple(s -> s.replace(CHILD_ITEM, "_REGENmineAAAAAAAAAAAAAA"),
            s -> s.replace(CHILD_ITEM, "_REGENtheirsAAAAAAAAAAAA"));
        RepresentationMergeReport report = merge(t, Options.defaults());
        assertTrue(report.conflicts().isEmpty(), report.conflicts().toString());
        String merged = read(t.mine);
        assertEquals(1, count(merged, "_REGENmineAAAAAAAAAAAAAA"));
        assertFalse(merged.contains("_REGENtheirs"));
    }

    @Test
    void conflictKeptForMineIsNotPulledInByTheirsCleanChanges() throws Exception {
        // Both sides replace the same node style (new uids); theirs also changes its new style.
        // Theirs' change on the new style requires the conflicting replacement: it must not apply it.
        String style = "uid=\"_S4Kw4D0iEeqIVaQvnDI9DA\" showIcon=\"false\" borderSize=\"2\"";
        Triple t = triple(s -> s.replace(style, "uid=\"_STYLEmineAAAAAAAAAAAAA\" showIcon=\"false\" borderSize=\"3\""),
            s -> s.replace(style, "uid=\"_STYLEtheirsAAAAAAAAAAA\" showIcon=\"false\" borderSize=\"4\""));

        RepresentationMergeReport report = merge(t, Options.defaults());

        assertEquals(1, report.open(), report.conflicts().toString());
        String merged = read(t.mine);
        assertTrue(merged.contains("_STYLEmineAAAAAAAAAAAAA"));
        assertFalse(merged.contains("_STYLEtheirsAAAAAAAAAAA"));

        RepresentationMergeReport taken = merge(t, Options.defaults().take(keys(report)));
        assertEquals(0, taken.open());
        assertTrue(read(t.mine).contains("_STYLEtheirsAAAAAAAAAAA"));
    }

    @Test
    void oldFormatFileIsRejectedWithAHint() throws Exception {
        Triple t = triple(UnaryOperator.identity(), UnaryOperator.identity());
        // Sirius 6 stored the diagram name on the diagram itself (Sirius 7 has it on the descriptor).
        String old = read(t.theirs).replace("<diagram:DSemanticDiagram uid=\"_QBKukD0iEeqIVaQvnDI9DA\">",
            "<diagram:DSemanticDiagram uid=\"_QBKukD0iEeqIVaQvnDI9DA\" name=\"measures\">");
        assertFalse(old.equals(read(t.theirs)));
        Files.writeString(t.theirs, old, StandardCharsets.UTF_8);
        byte[] mine = Files.readAllBytes(t.mine);

        IOException error = org.junit.jupiter.api.Assertions.assertThrows(IOException.class, () -> merge(t, Options.defaults()));

        assertTrue(error.getMessage().contains("open and save it in the ESM designer"), error.getMessage());
        assertArrayEquals(mine, Files.readAllBytes(t.mine));
    }

    @Test
    void ambiguousGeneratedItemsAreNotAligned() throws Exception {
        // Mine shows the child's model element twice under the same parent and mapping: the key is
        // ambiguous, so theirs' regenerated item is not given one of mine's uids (plain merge).
        String childStart = "<ownedTreeItems xmi:type=\"tree:DTreeItem\" uid=\"" + CHILD_ITEM + "\"";
        Triple t = triple(s -> {
            int start = s.indexOf(childStart);
            int end = s.indexOf("</ownedTreeItems>", start) + "</ownedTreeItems>".length();
            String copy = s.substring(start, end).replace(CHILD_ITEM, "_DUPLICATEmineAAAAAAAAAA")
                .replace(CHILD_STYLE, "_DUPLICATEmineSTYLEAAAA");
            return s.substring(0, end) + "\n      " + copy + s.substring(end);
        }, s -> s.replace(CHILD_ITEM, "_REGENtheirsAAAAAAAAAAAA"));

        merge(t, Options.defaults());

        String merged = read(t.mine);
        assertEquals(1, count(merged, "uid=\"_REGENtheirsAAAAAAAAAAAA\""), "theirs' item kept its own uid");
    }

    @Test
    void mergeWritesOnlyMine() throws Exception {
        for (boolean conflicting : List.of(false, true)) {
            Triple t = conflicting ? conflictTriple()
                : triple(s -> setX(s, MASS_BOUNDS, 2700), s -> setX(s, OTHER_BOUNDS, 1600));
            Path modelBase = copy(MODEL, "base.model");
            Path modelMine = copy(MODEL, "mine.model");
            Path modelTheirs = copy(MODEL, "theirs.model");
            List<Path> others = List.of(t.base, t.theirs, modelBase, modelMine, modelTheirs);
            List<byte[]> before = new ArrayList<>();
            for (Path path : others) {
                before.add(Files.readAllBytes(path));
            }

            RepresentationMergeReport report = EsmRepresentationMerge.merge(t.base, t.mine, t.theirs,
                Options.defaults(), new ModelFiles(modelBase, modelMine, modelTheirs));

            for (int i = 0; i < others.size(); i++) {
                assertArrayEquals(before.get(i), Files.readAllBytes(others.get(i)), others.get(i).toString());
            }
            assertNoModelObjects(report);
        }
    }

    // --- repeatability ------------------------------------------------------------------------

    @Test
    void mergingACleanResultAgainChangesNothing() throws Exception {
        Triple t = triple(s -> setX(s, MASS_BOUNDS, 2700), s -> setX(s, OTHER_BOUNDS, 1600));
        merge(t, Options.defaults());
        byte[] result = Files.readAllBytes(t.mine);

        RepresentationMergeReport again = merge(t, Options.defaults());

        assertEquals(0, again.merged());
        assertTrue(again.conflicts().isEmpty());
        assertArrayEquals(result, Files.readAllBytes(t.mine));
    }

    @Test
    void openConflictIsReportedAgainAndCanBeTakenLater() throws Exception {
        Triple t = conflictTriple();
        RepresentationMergeReport first = merge(t, Options.defaults());
        RepresentationMergeReport second = merge(t, Options.defaults());
        assertEquals(keys(first), keys(second));
        assertEquals(1, second.open());

        RepresentationMergeReport third = merge(t, Options.defaults().take(keys(second)));
        assertEquals(0, third.open());
        assertEquals("200", x(t.mine, MASS_BOUNDS));
    }

    @Test
    void conflictFixedByEditingMineIsNotReportedAgain() throws Exception {
        Triple t = conflictTriple();
        assertEquals(1, merge(t, Options.defaults()).open());
        Files.writeString(t.mine, setX(read(t.mine), MASS_BOUNDS, 200), StandardCharsets.UTF_8);
        assertEquals(0, merge(t, Options.defaults()).open());
    }

    // --- model link ---------------------------------------------------------------------------

    @Test
    void nodeConflictCarriesTheModelConflictAsCause() throws Exception {
        Triple t = conflictTriple();
        String model = read(MODEL);
        Path modelBase = write("base.model", model);
        Path modelMine = write("mine.model", model.replace("name=\"Mass\"", "name=\"MassMine\""));
        Path modelTheirs = write("theirs.model", model.replace("name=\"Mass\"", "name=\"MassTheirs\""));

        RepresentationMergeReport report = EsmRepresentationMerge.merge(t.base, t.mine, t.theirs,
            Options.defaults(), new ModelFiles(modelBase, modelMine, modelTheirs));

        RepresentationConflict conflict = report.conflicts().get(0);
        assertEquals(MASS_MODEL_ID, conflict.modelElementId());
        assertTrue(conflict.modelCause() != null && conflict.modelCause().contains("CHANGE_CHANGE"), conflict.modelCause());
    }

    @Test
    void nodeOfADeletedEntityIsReportedAsDangling() throws Exception {
        Triple t = triple(s -> setX(s, PRESSURE_BOUNDS, 2700), UnaryOperator.identity());
        String model = read(MODEL);
        Path modelBase = write("base.model", model);
        Path modelMine = write("mine.model", model);
        Path modelTheirs = write("theirs.model", deleteElement(model, PRESSURE_MODEL_ID));

        RepresentationMergeReport report = EsmRepresentationMerge.merge(t.base, t.mine, t.theirs,
            Options.defaults(), new ModelFiles(modelBase, modelMine, modelTheirs));

        assertTrue(report.danglingLinks().stream().anyMatch(link -> PRESSURE_MODEL_ID.equals(link.modelElementId())
            && link.modelCause() != null), report.danglingLinks().toString());
    }

    @Test
    void linksMatchByIdWhatEverTheModelPath() throws Exception {
        Triple t = triple(UnaryOperator.identity(), UnaryOperator.identity());
        Path elsewhere = Files.createDirectories(dir.resolve("elsewhere"));
        Path model = Files.copy(MODEL, elsewhere.resolve("other-name.model"));
        RepresentationMergeReport report = EsmRepresentationMerge.merge(t.base, t.mine, t.theirs,
            Options.defaults(), new ModelFiles(model, model, model));
        assertTrue(report.danglingLinks().stream().noneMatch(link -> MASS_MODEL_ID.equals(link.modelElementId())),
            report.danglingLinks().toString());
    }

    // --- odesign consistency ------------------------------------------------------------------

    @Test
    void generatedRepresentationsMatchTheOdesign() throws Exception {
        String odesign = read(Path.of("..", "designer", "description", "esm.odesign"));
        Set<String> initialised = new TreeSet<>();
        Matcher matcher = Pattern.compile("<ownedRepresentations\\b([^>]*)>").matcher(odesign);
        while (matcher.find()) {
            String attributes = matcher.group(1);
            if (attributes.contains("initialisation=\"true\"")) {
                Matcher name = Pattern.compile("\\bname=\"([^\"]*)\"").matcher(attributes);
                assertTrue(name.find());
                initialised.add(name.group(1));
            }
        }
        assertEquals(initialised, new TreeSet<>(EsmRepresentationMerge.GENERATED_REPRESENTATIONS));
    }

    // --- helpers ------------------------------------------------------------------------------

    private record Triple(Path base, Path mine, Path theirs) {
    }

    private Triple triple(UnaryOperator<String> mineEdit, UnaryOperator<String> theirsEdit) throws IOException {
        String content = read(AIRD);
        Path sub = Files.createTempDirectory(dir, "t");
        return new Triple(
            Files.writeString(sub.resolve("base.aird"), content, StandardCharsets.UTF_8),
            Files.writeString(sub.resolve("mine.aird"), mineEdit.apply(content), StandardCharsets.UTF_8),
            Files.writeString(sub.resolve("theirs.aird"), theirsEdit.apply(content), StandardCharsets.UTF_8));
    }

    private Triple conflictTriple() throws IOException {
        return triple(s -> setX(s, MASS_BOUNDS, 100), s -> setX(setX(s, MASS_BOUNDS, 200), OTHER_BOUNDS, 1600));
    }

    private static RepresentationMergeReport merge(Triple t, Options options) throws IOException {
        return EsmRepresentationMerge.merge(t.base, t.mine, t.theirs, options);
    }

    private static String setX(String content, String boundsId, int x) {
        Matcher matcher = Pattern.compile("(xmi:id=\"" + boundsId + "\" x=\")[0-9-]+\"").matcher(content);
        assertTrue(matcher.find(), boundsId);
        return matcher.replaceFirst("$1" + x + "\"");
    }

    private static String x(Path file, String boundsId) throws IOException {
        Matcher matcher = Pattern.compile("xmi:id=\"" + boundsId + "\" x=\"([0-9-]+)\"").matcher(read(file));
        assertTrue(matcher.find(), boundsId);
        return matcher.group(1);
    }

    private static String changeId(String content, String descriptorUid, String value) {
        return content.replaceFirst("(uid=\"" + descriptorUid + "\"[^>]*changeId=\")[0-9]+\"", "$1" + value + "\"");
    }

    /** Removes the element with {@code id} (self-closing or with children) from a model file. */
    private static String deleteElement(String model, String id) {
        int idAt = model.indexOf("xmi:id=\"" + id + "\"");
        int start = model.lastIndexOf('<', idAt);
        String tag = model.substring(start + 1, model.indexOf(' ', start));
        int openEnd = model.indexOf('>', idAt);
        if (model.charAt(openEnd - 1) == '/') {
            return model.substring(0, start) + model.substring(openEnd + 1);
        }
        int close = model.indexOf("</" + tag + ">", openEnd);
        return model.substring(0, start) + model.substring(close + tag.length() + 3);
    }

    private static Set<String> keys(RepresentationMergeReport report) {
        Set<String> keys = new TreeSet<>();
        report.conflicts().forEach(conflict -> keys.add(conflict.key()));
        return keys;
    }

    private static int count(String text, String part) {
        int count = 0;
        for (int at = text.indexOf(part); at >= 0; at = text.indexOf(part, at + 1)) {
            count++;
        }
        return count;
    }

    private static void assertNoModelObjects(Object value) throws Exception {
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean
            || value instanceof Enum<?>) {
            return;
        }
        assertFalse(value instanceof org.eclipse.emf.ecore.EObject, value.getClass().getName());
        assertFalse(value instanceof org.eclipse.emf.ecore.resource.Resource, value.getClass().getName());
        if (value instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                assertNoModelObjects(item);
            }
        } else if (value instanceof java.util.Map<?, ?> map) {
            for (Object item : map.values()) {
                assertNoModelObjects(item);
            }
        } else if (value.getClass().isRecord()) {
            for (RecordComponent component : value.getClass().getRecordComponents()) {
                assertNoModelObjects(component.getAccessor().invoke(value));
            }
        }
    }

    private Path copy(Path source, String name) throws IOException {
        return Files.copy(source, Files.createTempDirectory(dir, "m").resolve(name));
    }

    private Path write(String name, String content) throws IOException {
        return Files.writeString(Files.createTempDirectory(dir, "w").resolve(name), content, StandardCharsets.UTF_8);
    }

    private static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }
}
