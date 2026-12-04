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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.Test;

/**
 * TP-37 (JNG-6461, design D11): registering the {@link EsmModelCache} content adapter twice on one
 * ResourceSet must be idempotent — the adapter installed by the first registration stays on every
 * ESM object; it is never removed and re-added (that walk races concurrent readers).
 */
class EsmModelCacheAdapterIdempotencyTest {

    private static final String ADAPTER_CLASS = "CacheContentAdapterForResourceSet";

    @Test
    void registeringCacheTwiceKeepsSameAdapterInstanceOnEveryEsmObject() throws Exception {
        ResourceSet resourceSet = NorthwindEsmModel.fullDemo().getResourceSet();

        EsmModelCache.registerCacheContentAdapterForTest(new EsmModelCache(resourceSet), resourceSet);
        Map<Notifier, Adapter> afterFirst = cacheAdapters(resourceSet);
        assertFalse(afterFirst.isEmpty(), "first registration installs the cache adapter");

        EsmModelCache.registerCacheContentAdapterForTest(new EsmModelCache(resourceSet), resourceSet);
        Map<Notifier, Adapter> afterSecond = cacheAdapters(resourceSet);

        assertEquals(afterFirst.size(), afterSecond.size(), "same set of adapted notifiers");
        afterFirst.forEach((notifier, adapter) ->
            assertSame(adapter, afterSecond.get(notifier), "same adapter instance on " + notifier));
    }

    @Test
    void registeringNullCacheIsNoOpAndNotificationsDoNotThrow() throws Exception {
        ResourceSet resourceSet = NorthwindEsmModel.fullDemo().getResourceSet();
        EsmModelCache.registerCacheContentAdapterForTest(new EsmModelCache(resourceSet), resourceSet);
        Map<Notifier, Adapter> before = cacheAdapters(resourceSet);

        assertDoesNotThrow(() -> EsmModelCache.registerCacheContentAdapterForTest(null, resourceSet));
        assertDoesNotThrow(() -> EsmModelCache.registerCacheContentAdapterForTest(null, null));
        Map<Notifier, Adapter> after = cacheAdapters(resourceSet);
        assertEquals(before.size(), after.size());
        before.forEach((notifier, adapter) -> assertSame(adapter, after.get(notifier)));

        // A model change still dispatches through the (bound) adapter without error.
        Model model = (Model) resourceSet.getResources().get(0).getContents().get(0);
        assertDoesNotThrow(() -> model.setName(model.getName() + "X"));
    }

    @Test
    void nullCacheOnFreshResourceSetInstallsNothing() throws Exception {
        ResourceSet resourceSet = NorthwindEsmModel.fullDemo().getResourceSet();
        Map<Notifier, Adapter> before = cacheAdapters(resourceSet);

        assertDoesNotThrow(() -> EsmModelCache.registerCacheContentAdapterForTest(null, resourceSet));

        assertEquals(before.size(), cacheAdapters(resourceSet).size(), "null cache installs no adapter");
        Model model = (Model) resourceSet.getResources().get(0).getContents().get(0);
        assertDoesNotThrow(() -> model.setName(model.getName() + "X"));
    }

    /** Exactly one cache adapter per adapted notifier (ResourceSet, resources, every ESM object). */
    private static Map<Notifier, Adapter> cacheAdapters(ResourceSet resourceSet) {
        Map<Notifier, Adapter> result = new IdentityHashMap<>();
        List<Notifier> notifiers = new ArrayList<>();
        notifiers.add(resourceSet);
        TreeIterator<Notifier> it = resourceSet.getAllContents();
        it.forEachRemaining(notifiers::add);
        for (Notifier notifier : notifiers) {
            List<Adapter> adapters = notifier.eAdapters().stream()
                .filter(a -> ADAPTER_CLASS.equals(a.getClass().getSimpleName()))
                .collect(Collectors.toList());
            assertFalse(adapters.size() > 1, "more than one cache adapter on " + notifier);
            if (!adapters.isEmpty()) {
                result.put(notifier, adapters.get(0));
            }
        }
        return result;
    }
}
