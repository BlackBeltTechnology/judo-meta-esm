package hu.blackbelt.judo.meta.esm;

/*-
 * #%L
 * Judo :: Esm :: Model
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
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

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.validation.EsmValidator;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.epsilon.evl.execute.UnsatisfiedConstraint;
import org.eclipse.epsilon.common.util.UriUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Opt-in EVL-vs-Zeta parity check over a corpus of real ESM model files: runs the EVL script and the production
 * {@link EsmValidator} rule set on every model and compares the error / warning constraint-name sets.
 * Enable with {@code -Desm.parity.dirs=<dir>[,<dir>...]} ({@code -Desm.parity.verbose=true} lists every model); writes {@code target/esm-parity-report.md}; fails only when
 * an error set diverges (that is what changes caller behaviour). See change: split-etl-artifacts.
 */
@Slf4j
@EnabledIfSystemProperty(named = "esm.parity.dirs", matches = ".+")
public class EsmCorpusParityTest {

    private static final Pattern ACTUAL = Pattern.compile("^\\s*Actual (errors|warnings): \\[(.*)]\\s*$");

    static final class Result {
        final Set<String> errors = new TreeSet<>();
        final Set<String> warnings = new TreeSet<>();
        String failure;
    }

    @Test
    void evlAndZetaAgreeOnCorpus() throws Exception {
        List<Path> models = new ArrayList<>();
        for (String dir : System.getProperty("esm.parity.dirs").split(",")) {
            try (Stream<Path> s = Files.walk(Paths.get(dir.trim()))) {
                s.filter(p -> p.getFileName().toString().endsWith(".model"))
                        .filter(p -> p.getFileName().toString().toLowerCase().contains("esm"))
                        .forEach(models::add);
            }
        }
        Collections.sort(models);

        StringBuilder report = new StringBuilder("# ESM EVL vs Zeta parity\n\n")
                .append("| model | EVL errors | Zeta errors | EVL warnings | Zeta warnings | verdict |\n|---|---|---|---|---|---|\n");
        int errorDiverge = 0, warningDiverge = 0, skipped = 0, same = 0;
        Map<String, Integer> diffCounts = new TreeMap<>();

        for (Path p : models) {
            EsmModel esmModel;
            try {
                esmModel = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                        .uri(URI.createFileURI(p.toAbsolutePath().toString()))
                        .file(p.toFile())
                        .validateModel(false));
            } catch (Exception e) {
                skipped++;
                report.append("| ").append(p).append(" | | | | | SKIP load: ").append(oneLine(e)).append(" |\n");
                continue;
            }
            Result evl = runEvl(esmModel);
            Result zeta = runZeta(esmModel);
            if (evl.failure != null || zeta.failure != null) {
                errorDiverge++;
                report.append("| ").append(p).append(" | | | | | CRASH evl=").append(evl.failure)
                        .append(" zeta=").append(zeta.failure).append(" |\n");
                continue;
            }
            boolean errSame = evl.errors.equals(zeta.errors);
            boolean warnSame = evl.warnings.equals(zeta.warnings);
            if (!errSame) {
                errorDiverge++;
            } else if (!warnSame) {
                warningDiverge++;
            } else {
                same++;
            }
            if (!errSame || !warnSame || Boolean.getBoolean("esm.parity.verbose")) {
                diff(evl.errors, zeta.errors, "E", diffCounts);
                diff(evl.warnings, zeta.warnings, "W", diffCounts);
                report.append("| ").append(p).append(" | ").append(evl.errors).append(" | ").append(zeta.errors)
                        .append(" | ").append(evl.warnings).append(" | ").append(zeta.warnings).append(" | ")
                        .append(!errSame ? "ERROR-DIFF" : !warnSame ? "WARN-DIFF" : "SAME").append(" |\n");
            }
        }

        report.append("\n## Summary\n\nmodels=").append(models.size()).append(" same=").append(same)
                .append(" warningOnlyDiff=").append(warningDiverge).append(" errorDiff=").append(errorDiverge)
                .append(" skipped=").append(skipped).append("\n\n## Constraint diff counts (only in EVL: -, only in Zeta: +)\n\n");
        diffCounts.forEach((k, v) -> report.append("- ").append(k).append(": ").append(v).append('\n'));

        File out = new File("target/esm-parity-report.md");
        Files.write(out.toPath(), report.toString().getBytes(StandardCharsets.UTF_8));
        log.info("ESM parity: models={} same={} warningOnlyDiff={} errorDiff={} skipped={} -> {}",
                models.size(), same, warningDiverge, errorDiverge, skipped, out.getAbsolutePath());
        assertTrue(errorDiverge == 0, "EVL and Zeta error sets diverge on " + errorDiverge + " model(s), see " + out);
    }

    private static void diff(Set<String> evl, Set<String> zeta, String kind, Map<String, Integer> counts) {
        evl.stream().filter(c -> !zeta.contains(c)).forEach(c -> counts.merge(kind + " -" + c, 1, Integer::sum));
        zeta.stream().filter(c -> !evl.contains(c)).forEach(c -> counts.merge(kind + " +" + c, 1, Integer::sum));
    }

    private static String oneLine(Throwable t) {
        return (t.getClass().getSimpleName() + ": " + t.getMessage()).replace('\n', ' ').replace('|', '/');
    }

    private Result runEvl(EsmModel esmModel) {
        Result r = new Result();
        try (BufferedSlf4jLogger bufferedLogger = new BufferedSlf4jLogger(log)) {
            ExecutionContext ctx = executionContextBuilder()
                    .log(bufferedLogger)
                    .resourceSet(esmModel.getResourceSet())
                    .metaModels(emptyList())
                    .modelContexts(asList(wrappedEmfModelContextBuilder()
                            .log(bufferedLogger).name("ESM").resource(esmModel.getResource())
                            .validateModel(false).useCache(false).build()))
                    .injectContexts(singletonMap("esmUtils", new EsmUtils()))
                    .build();
            try {
                ctx.load();
                ctx.executeProgram(evlExecutionContextBuilder()
                        .source(UriUtil.resolve("esm.evl", EsmEpsilonValidator.calculateEsmValidationScriptURI()))
                        .expectedErrors(emptyList()).expectedWarnings(emptyList()).parallel(false).build());
            } catch (EvlScriptExecutionException ex) {
                if (ex.getUnsatisfiedErrors() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedErrors()) {
                        r.errors.add(uc.getConstraint().getName());
                    }
                }
                if (ex.getUnsatisfiedWarnings() != null) {
                    for (UnsatisfiedConstraint uc : ex.getUnsatisfiedWarnings()) {
                        r.warnings.add(uc.getConstraint().getName());
                    }
                }
            } finally {
                ctx.commit();
                try {
                    ctx.close();
                } catch (Exception ignored) {
                    // ignore
                }
            }
        } catch (Exception e) {
            r.failure = oneLine(e);
        }
        return r;
    }

    /** Production rule set: {@link EsmValidator} with empty expectations logs "Actual errors/warnings: [names]". */
    private Result runZeta(EsmModel esmModel) {
        Result r = new Result();
        Logger capturing = (Logger) Proxy.newProxyInstance(Logger.class.getClassLoader(), new Class<?>[]{Logger.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.startsWith("is")) {
                        return Boolean.TRUE;
                    }
                    if (name.equals("getName")) {
                        return "esm-parity";
                    }
                    if (args != null && args.length > 0 && args[0] instanceof String) {
                        Matcher m = ACTUAL.matcher((String) args[0]);
                        if (m.matches() && !m.group(2).trim().isEmpty()) {
                            Set<String> target = m.group(1).equals("errors") ? r.errors : r.warnings;
                            Arrays.stream(m.group(2).split(",")).map(String::trim).forEach(target::add);
                        }
                    }
                    return null;
                });
        try {
            EsmValidator.validateEsm(capturing, esmModel, emptyList(), emptyList(), false);
        } catch (EsmModel.EsmValidationException expected) {
            // mismatch against empty expectations -> sets already captured
        } catch (Exception e) {
            r.failure = oneLine(e);
        }
        return r;
    }
}
