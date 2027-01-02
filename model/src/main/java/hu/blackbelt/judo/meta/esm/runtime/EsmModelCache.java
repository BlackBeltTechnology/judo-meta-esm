package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model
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

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EContentAdapter;

public class EsmModelCache {

    private static final class CacheContentAdapterForResourceSet
        extends EContentAdapter {

        final ResourceSet resourceSet;
        volatile EsmModelCache cache;

        public CacheContentAdapterForResourceSet(
            EsmModelCache cache,
            ResourceSet resourceSet
        ) {
            this.resourceSet = resourceSet;
            this.cache = cache;
        }

        public static void registerCacheContentAdapterForResource(
            EsmModelCache cache,
            ResourceSet resourceSet
        ) {
            // Idempotent (JNG-6461): one content adapter per ResourceSet, rebound to the
            // new cache. Never remove-then-add: that walks the model while others read it.
            if (cache == null || resourceSet == null) {
                return;
            }
            synchronized (resourceSet) {
                for (Adapter adapter : resourceSet.eAdapters()) {
                    if (adapter instanceof CacheContentAdapterForResourceSet) {
                        ((CacheContentAdapterForResourceSet) adapter).cache = cache;
                        return;
                    }
                }
                resourceSet
                    .eAdapters()
                    .add(new CacheContentAdapterForResourceSet(cache, resourceSet));
            }
        }

        public void notifyChanged(Notification notification) {
            super.notifyChanged(notification);

            final EObject notificationObject;

            // The notification instance
            if (notification.getNotifier() instanceof EObject) {
                notificationObject = (EObject) notification.getNotifier();

                if (notificationObject.eResource() == null) {
                    return;
                }

                if (!notificationObject.eResource().isLoaded()) {
                    return;
                }
            } else {
                return;
            }
            EsmModelCache current = cache;
            if (current != null) {
                current.clear();
            }
        }
    }

    private static final CacheLoader<ResourceSet, EsmModelCache> cacheLoader =
        new CacheLoader<>() {
            @Override
            public EsmModelCache load(ResourceSet resourceSet) {
                EsmModelCache cache = new EsmModelCache(resourceSet);
                CacheContentAdapterForResourceSet.registerCacheContentAdapterForResource(
                    cache,
                    resourceSet
                );
                return cache;
            }
        };

    private static final LoadingCache<
        ResourceSet,
        EsmModelCache
    > cacheProvider = CacheBuilder.newBuilder()
        .expireAfterAccess(
            Long.parseLong(System.getProperty("EsmModelCacheExpiration", "5")),
            TimeUnit.SECONDS
        )
        .build(cacheLoader);

    /** Test seam (TP-37): runs the cache content-adapter registration for {@code resourceSet}. */
    static void registerCacheContentAdapterForTest(
        EsmModelCache cache,
        ResourceSet resourceSet
    ) {
        CacheContentAdapterForResourceSet.registerCacheContentAdapterForResource(
            cache,
            resourceSet
        );
    }

    public static EsmModelCache getCache(ResourceSet resourceSet) {
        EsmModelCache cache = null;
        try {
            cache = cacheProvider.get(resourceSet);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
        return cache;
    }

    /**
     * Gets the cache for an EObject's ResourceSet.
     *
     * @param eObject any EObject in the model
     * @return the cache for the EObject's ResourceSet, or null if not in a ResourceSet
     */
    public static EsmModelCache getCache(EObject eObject) {
        if (
            eObject == null ||
            eObject.eResource() == null ||
            eObject.eResource().getResourceSet() == null
        ) {
            return null;
        }
        return getCache(eObject.eResource().getResourceSet());
    }

    /**
     * The cached values between two model changes. {@link #clear()} replaces the whole object, so a reader that is still
     * computing a value from the old model stores it into the old, unreachable generation (JNG-6464).
     */
    private static final class Generation {

        final Map<String, Map<Class, EList>> classCaches =
            new ConcurrentHashMap<>();
        final Map<String, EList> contentCaches = new ConcurrentHashMap<>();

        // Reverse index: TransferObjectType -> Set of ActorTypes that expose it
        volatile Map<
            TransferObjectType,
            Set<ActorType>
        > transferObjectToActorsIndex;

        // Per-element caches for expensive computations
        final Map<
            ActorType,
            Set<TransferObjectType>
        > actorToExposedTypesCache = new ConcurrentHashMap<>();
        final Map<
            TransferObjectType,
            Set<TransferObjectType>
        > accessPointToExposedTypesCache = new ConcurrentHashMap<>();
        final Map<
            TransferObjectType,
            Set<TransferObjectType>
        > transferObjectToExposedTypesCache = new ConcurrentHashMap<>();
        final Map<
            TransferObjectType,
            Set<RelationFeature>
        > accessPointToExposedRelationsCache = new ConcurrentHashMap<>();
        final Map<
            TransferObjectType,
            Set<Operation>
        > accessPointToExposedOperationsCache = new ConcurrentHashMap<>();
    }

    private final ResourceSet resourceSet;
    private volatile Generation generation = new Generation();

    public EsmModelCache() {
        this.resourceSet = null;
    }

    public EsmModelCache(ResourceSet resourceSet) {
        this.resourceSet = resourceSet;
    }

    public void clear() {
        generation = new Generation();
    }

    /**
     * The map belongs to the current state of the model: get it once per computation and store the computed value into
     * the same instance, a value stored after a {@link #clear()} is then dropped.
     */
    public Map<Class, EList> getClassCache(String key) {
        return generation.classCaches.computeIfAbsent(key, k ->
            new ConcurrentHashMap<>()
        );
    }

    /**
     * Gets all contents of a given type from the ResourceSet, with caching.
     *
     * @param clazz the type to filter by
     * @param <T> the type parameter
     * @return list of all instances of the given type, or empty list if no ResourceSet
     */
    @SuppressWarnings("unchecked")
    public <T> EList<T> getAllContentsForType(final java.lang.Class<T> clazz) {
        if (resourceSet == null) {
            return new UniqueEList<>();
        }
        String key = "AllContentsForType-" + clazz.getName();
        Map<String, EList> contentCaches = generation.contentCaches;
        EList<T> cached = contentCaches.get(key);
        if (cached == null) {
            // Not computeIfAbsent: the walk can notify adapters (proxy resolution), and these may read this cache again.
            final Iterable<Notifier> esmContents = resourceSet::getAllContents;
            EList<T> value = new BasicEList<>(
                new UniqueEList<T>(
                    StreamSupport.stream(esmContents.spliterator(), true)
                        .filter(e -> clazz.isAssignableFrom(e.getClass()))
                        .map(e -> (T) e)
                        .collect(Collectors.toList())
                )
            );
            cached = contentCaches.putIfAbsent(key, value);
            if (cached == null) {
                cached = value;
            }
        }
        return cached;
    }

    /**
     * Static convenience method to get all contents of a given type using an EObject's ResourceSet.
     *
     * @param eObject any EObject in the model (used to find the ResourceSet)
     * @param clazz the type to filter by
     * @param <T> the type parameter
     * @return list of all instances of the given type
     * @throws IllegalStateException if the EObject is not in a ResourceSet
     */
    @SuppressWarnings("unchecked")
    public static <T> EList<T> getAllContentsForType(
        final EObject eObject,
        final java.lang.Class<T> clazz
    ) {
        EsmModelCache cache = getCache(eObject);
        if (cache == null) {
            throw new IllegalStateException("EObject is not in a ResourceSet");
        }
        return cache.getAllContentsForType(clazz);
    }

    // ========================================
    // TransferObjectType -> ActorType reverse index
    // ========================================

    /**
     * Gets all ActorTypes that expose a given TransferObjectType.
     * Uses a cached reverse index for O(1) lookups after initial build.
     *
     * @param transferObjectType the transfer object type
     * @return set of actor types that expose this transfer object type
     */
    public Set<ActorType> getActorTypesForTransferObject(
        TransferObjectType transferObjectType
    ) {
        Map<TransferObjectType, Set<ActorType>> index =
            getTransferObjectToActorsIndex();
        Set<ActorType> actors = index.get(transferObjectType);
        return actors != null
            ? Collections.unmodifiableSet(actors)
            : Collections.emptySet();
    }

    /**
     * Static convenience method to get all ActorTypes for a TransferObjectType.
     *
     * @param transferObjectType the transfer object type
     * @return set of actor types that expose this transfer object type
     */
    public static Set<ActorType> getActorTypesForTransferObject(
        EObject eObject,
        TransferObjectType transferObjectType
    ) {
        EsmModelCache cache = getCache(eObject);
        if (cache == null) {
            return Collections.emptySet();
        }
        return cache.getActorTypesForTransferObject(transferObjectType);
    }

    /**
     * Gets or builds the TransferObjectType -> ActorTypes reverse index.
     * Thread-safe lazy initialization.
     */
    private Map<
        TransferObjectType,
        Set<ActorType>
    > getTransferObjectToActorsIndex() {
        Generation current = generation;
        Map<TransferObjectType, Set<ActorType>> index =
            current.transferObjectToActorsIndex;
        if (index == null) {
            synchronized (current) {
                index = current.transferObjectToActorsIndex;
                if (index == null) {
                    index = buildTransferObjectToActorsIndex();
                    current.transferObjectToActorsIndex = index;
                }
            }
        }
        return index;
    }

    /**
     * Builds the reverse index mapping TransferObjectType -> Set of ActorTypes.
     * Iterates all ActorTypes once and computes exposed types for each.
     */
    private Map<
        TransferObjectType,
        Set<ActorType>
    > buildTransferObjectToActorsIndex() {
        Map<TransferObjectType, Set<ActorType>> result = new HashMap<>();

        if (resourceSet == null) {
            return result;
        }

        // Get all ActorTypes once
        EList<ActorType> allActors = getAllContentsForType(ActorType.class);

        for (ActorType actor : allActors) {
            // Compute all TransferObjectTypes exposed by this actor
            Set<TransferObjectType> exposedTypes = computeExposedTypesForActor(
                actor
            );

            // Add reverse mapping for each exposed type
            for (TransferObjectType tot : exposedTypes) {
                result.computeIfAbsent(tot, k -> new HashSet<>()).add(actor);
            }
        }

        return result;
    }

    /**
     * Computes all TransferObjectTypes exposed by an ActorType.
     * This includes types reachable through principal, accesses, relations, and operations.
     */
    private Set<TransferObjectType> computeExposedTypesForActor(
        ActorType actorType
    ) {
        Set<TransferObjectType> exposedTypes = new HashSet<>();

        if (actorType.getPrincipal() != null) {
            exposedTypes.add(actorType.getPrincipal());
            addTransferObjectTypesExposedByTransferObjectType(
                actorType.getPrincipal(),
                exposedTypes
            );
        }

        actorType
            .getAccesses()
            .forEach(access -> {
                if (access.getTarget() instanceof TransferObjectType) {
                    TransferObjectType target =
                        (TransferObjectType) access.getTarget();
                    exposedTypes.add(target);
                    addTransferObjectTypesExposedByTransferObjectType(
                        target,
                        exposedTypes
                    );
                }
            });

        return exposedTypes;
    }

    /**
     * Recursively adds all TransferObjectTypes reachable from a given type through relations and operations.
     */
    private void addTransferObjectTypesExposedByTransferObjectType(
        TransferObjectType type,
        Set<TransferObjectType> foundTypes
    ) {
        // Add types from relations
        Set<TransferObjectType> newTypes = type
            .getAllRelations()
            .stream()
            .filter(r ->
                !(!type.isMapped() &&
                    r.getRelationKind().equals(RelationKind.ASSOCIATION) &&
                    r.getMemberType().equals(MemberType.DERIVED))
            )
            .filter(r -> r.getTarget() instanceof TransferObjectType)
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTypes.contains(t))
            .collect(Collectors.toSet());
        foundTypes.addAll(newTypes);

        // Add types from operation inputs
        Set<TransferObjectType> inputTypes = type
            .getAllOperations()
            .stream()
            .filter(
                o ->
                    o.getInput() != null &&
                    o.getInput().getTarget() instanceof TransferObjectType
            )
            .map(o -> (TransferObjectType) o.getInput().getTarget())
            .filter(t -> !foundTypes.contains(t))
            .collect(Collectors.toSet());
        newTypes.addAll(inputTypes);
        foundTypes.addAll(inputTypes);

        // Add types from operation outputs
        Set<TransferObjectType> outputTypes = type
            .getAllOperations()
            .stream()
            .filter(
                o ->
                    o.getOutput() != null &&
                    o.getOutput().getTarget() instanceof TransferObjectType
            )
            .map(o -> (TransferObjectType) o.getOutput().getTarget())
            .filter(t -> !foundTypes.contains(t))
            .collect(Collectors.toSet());
        newTypes.addAll(outputTypes);
        foundTypes.addAll(outputTypes);

        // Recurse for newly found types
        newTypes.forEach(t ->
            addTransferObjectTypesExposedByTransferObjectType(t, foundTypes)
        );
    }

    // ========================================
    // ActorType -> Exposed TransferObjectTypes cache
    // ========================================

    /**
     * Gets all TransferObjectTypes exposed by an ActorType, with caching.
     *
     * @param actorType the actor type
     * @return set of transfer object types exposed by the actor
     */
    public Set<TransferObjectType> getExposedTypesForActor(
        ActorType actorType
    ) {
        return generation.actorToExposedTypesCache.computeIfAbsent(
            actorType,
            this::computeExposedTypesForActor
        );
    }

    // ========================================
    // AccessPoint -> Exposed TransferObjectTypes cache
    // ========================================

    /**
     * Gets all TransferObjectTypes exposed from an access point (via relations only), with caching.
     *
     * @param accessPoint the access point (TransferObjectType with isAccesspoint=true)
     * @return set of transfer object types exposed by the access point
     */
    public Set<TransferObjectType> getExposedTypesFromAccessPoint(
        TransferObjectType accessPoint
    ) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptySet();
        }
        return generation.accessPointToExposedTypesCache.computeIfAbsent(
            accessPoint,
            this::computeExposedTypesFromAccessPoint
        );
    }

    private Set<TransferObjectType> computeExposedTypesFromAccessPoint(
        TransferObjectType accessPoint
    ) {
        Set<TransferObjectType> foundTypes = new HashSet<>();
        addTransferObjectTypesExposedByAccessPoint(accessPoint, foundTypes);
        return foundTypes;
    }

    /**
     * Recursively adds TransferObjectTypes exposed by an access point through relations.
     */
    private void addTransferObjectTypesExposedByAccessPoint(
        TransferObjectType type,
        Set<TransferObjectType> foundTypes
    ) {
        Set<TransferObjectType> newTypes = type
            .getAllRelations()
            .stream()
            .filter(r -> r.getTarget() instanceof TransferObjectType)
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTypes.contains(t))
            .collect(Collectors.toSet());
        foundTypes.addAll(newTypes);
        newTypes.forEach(t ->
            addTransferObjectTypesExposedByAccessPoint(t, foundTypes)
        );
    }

    // ========================================
    // TransferObjectType -> Exposed TransferObjectTypes cache
    // ========================================

    /**
     * Gets all TransferObjectTypes exposed by a TransferObjectType (via relations and operations), with caching.
     *
     * @param transferObjectType the transfer object type
     * @return set of transfer object types exposed by this type
     */
    public Set<TransferObjectType> getExposedTypesForTransferObject(
        TransferObjectType transferObjectType
    ) {
        return generation.transferObjectToExposedTypesCache.computeIfAbsent(
            transferObjectType,
            this::computeExposedTypesForTransferObject
        );
    }

    private Set<TransferObjectType> computeExposedTypesForTransferObject(
        TransferObjectType transferObjectType
    ) {
        Set<TransferObjectType> foundTypes = new HashSet<>();
        addTransferObjectTypesExposedByTransferObjectType(
            transferObjectType,
            foundTypes
        );
        return foundTypes;
    }

    // ========================================
    // AccessPoint -> Exposed RelationFeatures cache
    // ========================================

    /**
     * Gets all RelationFeatures exposed from an access point, with caching.
     *
     * @param accessPoint the access point
     * @return set of relation features exposed by the access point
     */
    public Set<RelationFeature> getExposedRelationsFromAccessPoint(
        TransferObjectType accessPoint
    ) {
        return generation.accessPointToExposedRelationsCache.computeIfAbsent(
            accessPoint,
            this::computeExposedRelationsFromAccessPoint
        );
    }

    private Set<RelationFeature> computeExposedRelationsFromAccessPoint(
        TransferObjectType accessPoint
    ) {
        Set<TransferObjectType> types = getExposedTypesFromAccessPoint(
            accessPoint
        );
        return types
            .stream()
            .flatMap(t -> t.getAllRelations().stream())
            .collect(Collectors.toSet());
    }

    // ========================================
    // AccessPoint -> Exposed Operations cache
    // ========================================

    /**
     * Gets all Operations exposed from an access point, with caching.
     *
     * @param accessPoint the access point
     * @return set of operations exposed by the access point
     */
    public Set<Operation> getExposedOperationsFromAccessPoint(
        TransferObjectType accessPoint
    ) {
        return generation.accessPointToExposedOperationsCache.computeIfAbsent(
            accessPoint,
            this::computeExposedOperationsFromAccessPoint
        );
    }

    private Set<Operation> computeExposedOperationsFromAccessPoint(
        TransferObjectType accessPoint
    ) {
        Set<TransferObjectType> types =
            getExposedTypesFromAccessPointIncludingOutputTypes(accessPoint);
        return types
            .stream()
            .flatMap(t -> t.getAllOperations().stream())
            .collect(Collectors.toSet());
    }

    /**
     * Gets all TransferObjectTypes exposed from an access point including operation output types.
     * This is used for computing exposed operations.
     */
    private Set<
        TransferObjectType
    > getExposedTypesFromAccessPointIncludingOutputTypes(
        TransferObjectType accessPoint
    ) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptySet();
        }
        Set<TransferObjectType> foundTypes = new HashSet<>();
        addExposedTypesIncludingOutputTypes(accessPoint, foundTypes);
        return foundTypes;
    }

    /**
     * Recursively adds TransferObjectTypes exposed through relations and operation outputs.
     */
    private void addExposedTypesIncludingOutputTypes(
        TransferObjectType type,
        Set<TransferObjectType> foundTypes
    ) {
        // Add types from relations
        Set<TransferObjectType> newTypes = type
            .getAllRelations()
            .stream()
            .filter(r -> r.getTarget() instanceof TransferObjectType)
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTypes.contains(t))
            .collect(Collectors.toSet());
        foundTypes.addAll(newTypes);

        // Add types from operation outputs
        Set<TransferObjectType> outputTypes = type
            .getAllOperations()
            .stream()
            .filter(
                o ->
                    o.getOutput() != null &&
                    o.getOutput().getTarget() instanceof TransferObjectType
            )
            .map(o -> (TransferObjectType) o.getOutput().getTarget())
            .filter(t -> !foundTypes.contains(t))
            .collect(Collectors.toSet());
        newTypes.addAll(outputTypes);
        foundTypes.addAll(outputTypes);

        // Recurse
        newTypes.forEach(t ->
            addExposedTypesIncludingOutputTypes(t, foundTypes)
        );
    }
}
