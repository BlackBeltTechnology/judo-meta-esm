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

import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EContentAdapter;

import hu.blackbelt.judo.meta.esm.structure.Class;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class EsmModelCache {
    private static final class CacheContentAdapterForResourceSet extends EContentAdapter {
    	final ResourceSet resourceSet;
    	EsmModelCache cache;

    	public CacheContentAdapterForResourceSet(EsmModelCache cache, ResourceSet resourceSet) {
    		this.resourceSet = resourceSet;
    		this.cache = cache;
    	}

    	public static void registerCacheContentAdapterForResource(EsmModelCache cache, ResourceSet resourceSet) {
    		Adapter adapterToRemove = null;
            for (Adapter adapter : resourceSet.eAdapters()) {
                if (adapter instanceof CacheContentAdapterForResourceSet) {
                    adapterToRemove = adapter;
                }
            }
            if (adapterToRemove != null) {
            	resourceSet.eAdapters().remove(adapterToRemove);
            }
        	resourceSet.eAdapters().add(new CacheContentAdapterForResourceSet(cache, resourceSet));
    	}
    	public void notifyChanged(Notification notification) {
    		super.notifyChanged(notification);
    		
            final EObject notificationObject;

            // The notification instance
            if (notification.getNotifier() instanceof EObject) {
                notificationObject = (EObject)notification.getNotifier();

                if (notificationObject.eResource() == null) {
                    return;
                }

                if (!notificationObject.eResource().isLoaded()) {
                    return;
                }
            } else {
                return;
            }
            cache.clear();
    	};
    };            

	
    private final static CacheLoader<ResourceSet, EsmModelCache> cacheLoader = new CacheLoader<>() {
        @Override
        public EsmModelCache load(ResourceSet resourceSet) {
        	EsmModelCache cache = new EsmModelCache();
        	CacheContentAdapterForResourceSet.registerCacheContentAdapterForResource(cache, resourceSet);
            return cache;
        }
    };

    private final static LoadingCache<ResourceSet, EsmModelCache> cacheProvider = CacheBuilder
            .newBuilder()
            .expireAfterAccess(Long.parseLong(System.getProperty("EsmModelCacheExpiration", "5")), TimeUnit.SECONDS)
            .build(cacheLoader);

    public static EsmModelCache getCache(ResourceSet resourceSet) {
    	EsmModelCache cache = null;
        try {
            cache = cacheProvider.get(resourceSet);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
        return cache;
    }

    private Map<String, Map<Class, EList>> classCaches = new ConcurrentHashMap<String, Map<Class, EList>>();

    
    public void clear() {
    	classCaches.values().forEach(v -> v.clear());
    }
    
    public Map<Class, EList> getClassCache(String key) {
    	if (!classCaches.containsKey(key)) {
    		Map<Class, EList> elem = new ConcurrentHashMap<>();
    		classCaches.put(key, elem);
    	}
    	return classCaches.get(key);
    }
}
