package hu.blackbelt.judo.meta.esm.runtime;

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

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * JNG-6464: the maps of {@link EsmModelCache} under concurrent readers and concurrent {@link EsmModelCache#clear()}.
 * The rounds of the racing tests can be raised with {@code -DesmModelCacheRaceRounds=...}.
 */
class EsmModelCacheConcurrencyTest {

    private static final int ROUNDS = Integer.getInteger("esmModelCacheRaceRounds", 3000);
    private static final int THREADS = 4;

    private final ExecutorService executor = Executors.newFixedThreadPool(THREADS);

    @AfterEach
    void shutdown() {
        executor.shutdownNow();
    }

    /** All first readers of a key must share one map: an entry put into a replaced map is lost. */
    @Test
    void concurrentFirstReadersShareOneClassCache() throws Exception {
        int wrong = 0;
        for (int round = 0; round < ROUNDS; round++) {
            EsmModelCache cache = new EsmModelCache(model(0).resourceSet);
            List<Map<?, ?>> maps = race(() -> cache.getClassCache("key"));
            if (maps.stream().anyMatch(map -> map != maps.get(0))) {
                wrong++;
            }
        }
        assertEquals(0, wrong, "rounds with different class cache maps, of " + ROUNDS);
    }

    /** All first readers of a type must share one list (computed once). */
    @Test
    void concurrentFirstReadersShareOneContentList() throws Exception {
        TestModel model = model(20);
        int wrong = 0;
        for (int round = 0; round < ROUNDS; round++) {
            EsmModelCache cache = new EsmModelCache(model.resourceSet);
            List<EList<EntityType>> lists = race(() -> cache.getAllContentsForType(EntityType.class));
            if (lists.stream().anyMatch(list -> list != lists.get(0))) {
                wrong++;
            }
        }
        assertEquals(0, wrong, "rounds with different content lists, of " + ROUNDS);
    }

    /** A clear between the put and the get of a reader must not make the reader return null. */
    @Test
    void readerNeverSeesNullWhileAnotherThreadClears() throws Exception {
        EsmModelCache cache = new EsmModelCache(model(1).resourceSet);
        AtomicReference<Boolean> stop = new AtomicReference<>(false);
        Future<?> clearing = executor.submit(() -> {
            while (!stop.get()) {
                cache.clear();
            }
        });
        int nulls = 0;
        for (int i = 0; i < ROUNDS * 10; i++) {
            if (cache.getAllContentsForType(EntityType.class) == null) {
                nulls++;
            }
        }
        stop.set(true);
        clearing.get(10, TimeUnit.SECONDS);
        assertEquals(0, nulls, "null results, of " + ROUNDS * 10);
    }

    /**
     * A value computed from the model before a change must not get into the cache after the clear of that change. The
     * reader is stopped at the end of its model walk, so the order is always the same: walk, change + clear, store.
     */
    @Test
    void valueComputedBeforeAClearIsNotCachedAfterIt() throws Exception {
        CountDownLatch walked = new CountDownLatch(1);
        CountDownLatch cleared = new CountDownLatch(1);
        TestModel model = model(1, walked, cleared);
        EsmModelCache cache = EsmModelCache.getCache((ResourceSet) model.resourceSet);

        model.resourceSet.holdNextWalk = true;
        Future<EList<EntityType>> early = executor.submit(() -> cache.getAllContentsForType(EntityType.class));
        assertTrue(walked.await(10, TimeUnit.SECONDS), "the reader walked the model");
        model.root.getElements().add(newEntityTypeBuilder().withName("Late").build()); // clears through the adapter
        cleared.countDown();

        assertEquals(1, early.get(10, TimeUnit.SECONDS).size(), "the early reader sees the model before the change");
        assertEquals(2, cache.getAllContentsForType(EntityType.class).size(), "the change is visible after the clear");
    }

    /** EMF can call back during the walk (proxy resolution notifies adapters): reading the same type again must work. */
    @Test
    @Timeout(30)
    void readingTheSameTypeDuringTheWalkWorks() {
        TestModel model = model(3);
        EsmModelCache cache = new EsmModelCache(model.resourceSet);
        AtomicReference<EList<EntityType>> nested = new AtomicReference<>();
        model.resourceSet.onNextWalk = () -> nested.set(cache.getAllContentsForType(EntityType.class));

        EList<EntityType> outer = cache.getAllContentsForType(EntityType.class);
        assertEquals(3, outer.size());
        assertSame(outer, nested.get());
    }

    /** The map a reader got before a clear is detached by it: a late put cannot bring a stale value back. */
    @Test
    void latePutIntoAnOldClassCacheIsNotVisibleAfterClear() {
        EsmModelCache cache = new EsmModelCache(model(1).resourceSet);
        Map<hu.blackbelt.judo.meta.esm.structure.Class, EList> before = cache.getClassCache("key");
        cache.clear();
        before.put(newEntityTypeBuilder().withName("Stale").build(), new org.eclipse.emf.common.util.BasicEList<>());
        assertTrue(cache.getClassCache("key").isEmpty(), "class cache after clear");
        assertSame(cache.getClassCache("key"), cache.getClassCache("key"));
    }

    private <T> List<T> race(Callable<T> reader) throws InterruptedException, ExecutionException {
        CyclicBarrier start = new CyclicBarrier(THREADS);
        List<Future<T>> futures = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            futures.add(executor.submit(() -> {
                start.await(10, TimeUnit.SECONDS);
                return reader.call();
            }));
        }
        List<T> results = new ArrayList<>();
        for (Future<T> future : futures) {
            results.add(future.get());
        }
        return results;
    }

    private static TestModel model(int entities) {
        return model(entities, null, null);
    }

    private static TestModel model(int entities, CountDownLatch walked, CountDownLatch cleared) {
        TestModel model = new TestModel();
        model.resourceSet = new HoldingResourceSet(walked, cleared);
        EsmModelResourceSupport.registerEsmMetamodel(model.resourceSet);
        Resource resource = EsmModelResourceSupport.getEsmFactory().createResource(URI.createURI("esm:cache-test"));
        model.resourceSet.getResources().add(resource);
        model.root = newModelBuilder().withName("M").build();
        for (int i = 0; i < entities; i++) {
            model.root.getElements().add(newEntityTypeBuilder().withName("E" + i).build());
        }
        resource.getContents().add(model.root);
        return model;
    }

    private static final class TestModel {
        private HoldingResourceSet resourceSet;
        private Model root;
    }

    /** A resource set that can stop a reader at the end of its next walk over the contents. */
    private static final class HoldingResourceSet extends ResourceSetImpl {
        private final CountDownLatch walked;
        private final CountDownLatch cleared;
        private volatile boolean holdNextWalk;
        private volatile Runnable onNextWalk;

        private HoldingResourceSet(CountDownLatch walked, CountDownLatch cleared) {
            this.walked = walked;
            this.cleared = cleared;
        }

        @Override
        public TreeIterator<Notifier> getAllContents() {
            Runnable callback = onNextWalk;
            onNextWalk = null;
            if (callback != null) {
                callback.run();
            }
            TreeIterator<Notifier> contents = super.getAllContents();
            if (!holdNextWalk) {
                return contents;
            }
            holdNextWalk = false;
            return new TreeIterator<>() {
                @Override
                public boolean hasNext() {
                    boolean more = contents.hasNext();
                    if (!more && walked.getCount() > 0) {
                        walked.countDown();
                        try {
                            cleared.await(10, TimeUnit.SECONDS);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                    return more;
                }

                @Override
                public Notifier next() {
                    return contents.next();
                }

                @Override
                public void prune() {
                    contents.prune();
                }
            };
        }
    }
}
