package hu.blackbelt.judo.meta.esm.runtime.extension;

import hu.blackbelt.judo.meta.esm.facade.BoundOperation;
import hu.blackbelt.judo.meta.esm.facade.TransferAttribute;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.facade.TransferRelation;
import org.eclipse.emf.common.util.UniqueEList;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Mixins are transfer objects that container attributes, references and operations of another transfer object(s).
 */
public class Mixin {

    /**
     * Container transfer object type.
     */
    private final TransferObjectType transferObjectType;

    /**
     * Included transfer object types.
     */
    private final List<TransferObjectType> includes = new UniqueEList<>();

    /**
     * Transfer object types that are including {@link #transferObjectType}.
     */
    private final List<TransferObjectType> dependencies = new UniqueEList<>();

    private final Map<String, TransferAttribute> allTransferAttributes = new ConcurrentHashMap<>();

    private final Map<String, TransferRelation> allTransferRelations = new ConcurrentHashMap<>();

    private final Map<String, BoundOperation> allTransferOperations = new ConcurrentHashMap<>();

    public Mixin(TransferObjectType transferObjectType) {
        this.transferObjectType = transferObjectType;
    }

    @Override
    public String toString() {
        return transferObjectType.getName() +
                " including [" + transferObjectType.getMixins().stream().map(m -> m.getName()).collect(Collectors.joining(",")) + "]" +
                " all of [" + includes.stream().map(i -> i.getName()).collect(Collectors.joining(",")) + "]" +
                " with dependencies [" + dependencies.stream().map(d -> d.getName()).collect(Collectors.joining(",")) + "]";
    }

    public TransferObjectType getTransferObjectType() {
        return this.transferObjectType;
    }

    public List<TransferObjectType> getIncludes() {
        return this.includes;
    }

    public List<TransferObjectType> getDependencies() {
        return this.dependencies;
    }

    public Map<String, TransferAttribute> getAllTransferAttributes() {
        return this.allTransferAttributes;
    }

    public Map<String, TransferRelation> getAllTransferRelations() {
        return this.allTransferRelations;
    }

    public Map<String, BoundOperation> getAllTransferOperations() {
        return this.allTransferOperations;
    }
}
