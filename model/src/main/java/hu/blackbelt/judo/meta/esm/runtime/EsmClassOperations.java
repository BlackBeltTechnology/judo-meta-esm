package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.eclipse.emf.ecore.util.EcoreUtil;

public class EsmClassOperations {

    private final EsmModelCache cache;
    private Class clazz;
    private ResourceSet resourceSet;

    private EsmClassOperations(final Resource resource) {
        if (resource != null) {
            ResourceSet resourceSet = resource.getResourceSet();
            this.resourceSet = resourceSet;
            if (resourceSet == null) {
                this.cache = new EsmModelCache();
            } else {
                this.cache = EsmModelCache.getCache(resourceSet);
            }
        } else {
            this.cache = new EsmModelCache();
        }
    }

    public EsmClassOperations(final Class clazz) {
        this(clazz.eResource());
        this.clazz = clazz;
    }

    private EList cachedValue(String key, Function<Class, EList> callBack) {
        // one map for read and store: a clear in between drops the value instead of keeping a stale one (JNG-6464)
        Map<Class, EList> classCache = cache.getClassCache(key);
        EList cachedValues = classCache.get(clazz);
        if (cachedValues == null) {
            UniqueEList<DataFeature> result = new UniqueEList<>();
            result.addAll(callBack.apply(clazz));
            classCache.put(clazz, result);
            return result;
        }
        return cachedValues;
    }

    @SuppressWarnings("unchecked")
    public EList<DataFeature> getAllAttributes() {
        return cachedValue("ClassAllAttributes", x -> {
            UniqueEList<DataFeature> result = new UniqueEList<>();
            result.addAll(clazz.getAttributes());
            result.addAll(clazz.getInheritedAttributes());
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<DataFeature> getInheritedAttributes() {
        return cachedValue("ClassInheritedAttributes", x -> {
            UniqueEList<DataFeature> result = new UniqueEList<>();
            for (Class cls : clazz.getSuperClasses()) {
                result.addAll(cls.getAllAttributes());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<Class> getSuperClasses() {
        return cachedValue("ClassSuperClasses", x -> {
            UniqueEList<Class> result = new UniqueEList<>();
            for (Generalization gen : clazz.getGeneralizations()) {
                result.add(gen.getTarget());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<DataFeatureReference> getAllAttributeReferences() {
        return cachedValue("ClassAllAttributeReferences", x -> {
            UniqueEList<DataFeatureReference> result = new org.eclipse.emf.common.util.UniqueEList<>();
            for (DataFeature attr : clazz.getAttributes()) {
                result.add(attr.getInherited());
            }
            result.addAll(clazz.getAllInheritedAttributeReferences());
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<DataFeatureReference> getAllInheritedAttributeReferences() {
        return cachedValue("ClassAllInheritedAttributeReferences", x -> {
            UniqueEList<DataFeatureReference> result = new UniqueEList<>();
            for (Class cls : clazz.getSuperClasses()) {
                result.addAll(cls.getAllAttributeReferences());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<RelationFeature> getAllRelations() {
        return cachedValue("ClassAllRelations", x -> {
            UniqueEList<RelationFeature> result = new UniqueEList<>();
            result.addAll(clazz.getRelations());
            result.addAll(clazz.getInheritedRelations());
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<RelationFeature> getInheritedRelations() {
        return cachedValue("ClassInheritedRelations", x -> {
            UniqueEList<RelationFeature> result = new UniqueEList<>();
            for (Class cls : clazz.getSuperClasses()) {
                result.addAll(cls.getAllRelations());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<RelationFeatureReference> getAllRelationReferences() {
        return cachedValue("ClassAllRelationReferences", x -> {
            UniqueEList<RelationFeatureReference> result = new UniqueEList<>();
            for (RelationFeature rel : clazz.getRelations()) {
                result.add(rel.getInherited());
            }
            result.addAll(clazz.getAllInheritedRelationReferences());
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<RelationFeatureReference> getAllInheritedRelationReferences() {
        return cachedValue("ClassAllInheritedRelationReferences", x -> {
            UniqueEList<RelationFeatureReference> result = new UniqueEList<>();
            for (Class cls : clazz.getSuperClasses()) {
                result.addAll(cls.getAllRelationReferences());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<Class> getAllSuperClasses() {
        return cachedValue("ClassAllSuperClasses", x -> {
            UniqueEList<Class> result = new UniqueEList<>();
            result.addAll(clazz.getSuperClasses());

            for (Class cls : clazz.getSuperClasses()) {
                result.addAll(cls.getAllSuperClasses());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<Class> getSelfAndAllSuperClasses() {
        return cachedValue("ClassSelfAndAllSuperClasses", x -> {
            UniqueEList<Class> result = new UniqueEList<>();
            result.add(clazz);
            result.addAll(clazz.getAllSuperClasses());
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<Class> getSubClasses() {
        return cachedValue("ClassSubClasses", x -> {
            UniqueEList<Class> result = new UniqueEList<Class>(
                EcoreUtil.UsageCrossReferencer.find(clazz, clazz.eResource())
                    .stream()
                    .filter(u -> u.getEObject() instanceof Generalization)
                    .map(u -> (Class) u.getEObject().eContainer())
                    .collect(java.util.stream.Collectors.toSet())
            );
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<Class> getAllSubClasses() {
        return cachedValue("ClassAllSubClasses", x -> {
            UniqueEList<Class> result = new UniqueEList<>();
            result.addAll(clazz.getSubClasses());

            for (Class cls : clazz.getSubClasses()) {
                result.addAll(cls.getAllSubClasses());
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public EList<Class> getSelfAndAllSubClasses() {
        return cachedValue("ClassSelfAndAllSubClasses", x -> {
            UniqueEList<Class> result = new UniqueEList<>();
            result.add(clazz);
            result.addAll(clazz.getAllSubClasses());
            return result;
        });
    }
}
