package hu.blackbelt.judo.meta.esm.runtime;

import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class EsmUtils {

    private static final Logger log = LoggerFactory.getLogger(EsmUtils.class);

    public static final String NAMESPACE_SEPARATOR = "::";
    public static final String OPERATION_SEPARATOR = ".";
    public static final String FEATURE_SEPARATOR = ".";

    public EsmUtils() {
        // Dummy constructor for eclipse. It has to be defined in plugin.xml to be able to access the class itself,
        // but the working instance is created by the esm-plugin-validator.evl
    }
    
    /**
     * Checks whether a given string is a regular expression
     *
     * @param regex regex
     * @return true if the given String is regex
     */
    public static boolean isRegex(String regex) throws PatternSyntaxException {
        Boolean isValid = true;
        try {
            Pattern.compile(regex);
        } catch (PatternSyntaxException e) {
            isValid = false;
        }
        return isValid;
    }

    /**
     * Get the fully qualified name of a namespace element.
     *
     * @param namespaceElement namespaceElement
     * @return fully qualified name
     */
    public static String getNamespaceElementFQName(NamespaceElement namespaceElement) {
        String fqName = namespaceElement.getName();
        EObject container = namespaceElement.eContainer();

        while (container instanceof Package) {
            fqName = ((Package) container).getName() + NAMESPACE_SEPARATOR + fqName;
            container = container.eContainer();
        }

        fqName = ((Model) container).getName() + NAMESPACE_SEPARATOR + fqName;

        return fqName;
    }

    public static String getTransferOperationFQName(Operation operation) {
        return getNamespaceElementFQName((NamespaceElement) operation.eContainer()) + OPERATION_SEPARATOR + operation.getName();
    }
    
    public static String getOneWayRelationFQName(OneWayRelationMember relation) {
    	return getNamespaceElementFQName((NamespaceElement) relation.eContainer()) + FEATURE_SEPARATOR + relation.getName();
    }
    
    public static String getDataMemberFQName(DataMember attribute) {
    	return getNamespaceElementFQName((NamespaceElement) attribute.eContainer()) + FEATURE_SEPARATOR + attribute.getName();
    }

    /**
     * Get list of all super types of a given type. The given
     * type is included in case of circular references.
     *
     * @param type class
     * @return list of super types
     */
    public static EList<hu.blackbelt.judo.meta.esm.structure.Class> getAllSuperTypes(
            final hu.blackbelt.judo.meta.esm.structure.Class type) {
        final EList<hu.blackbelt.judo.meta.esm.structure.Class> foundSuperTypes = new UniqueEList<>();
        addSuperTypes(type, foundSuperTypes);
        return foundSuperTypes;
    }

    /**
     * Add super types of a given type recursively to a list.
     *
     * @param type            class
     * @param foundSuperTypes list that super types added to
     */
    private static void addSuperTypes(final hu.blackbelt.judo.meta.esm.structure.Class type,
                                      final EList<hu.blackbelt.judo.meta.esm.structure.Class> foundSuperTypes) {
        final Set<hu.blackbelt.judo.meta.esm.structure.Class> newSuperTypes = type.getGeneralizations().stream()
                .map(g -> (TransferObjectType) g.getTarget()).filter(s -> !foundSuperTypes.contains(s))
                .collect(Collectors.toSet());
        foundSuperTypes.addAll(newSuperTypes);
        newSuperTypes.forEach(s -> addSuperTypes(s, foundSuperTypes));
    }
    
    public static EList<DataMember> getAllDataMembers(final hu.blackbelt.judo.meta.esm.structure.Class type) {
    	EList<DataMember> dataMembers = new UniqueEList<>();
    	dataMembers.addAll(type.getAttributes().stream()
    			.filter(a -> a instanceof DataMember )
    			.map(a -> (DataMember)a)
    			.collect(Collectors.toSet()));
    	dataMembers.addAll(getAllSuperTypes(type).stream()
                .flatMap(e -> e.getAttributes().stream())
    			.filter(a -> a instanceof DataMember )
    			.map(a -> (DataMember)a)
                .collect(Collectors.toSet()));
    	return dataMembers;
    }
    
    public static EList<RelationFeature> getAllRelationFeatures(final hu.blackbelt.judo.meta.esm.structure.Class type) {
    	EList<RelationFeature> relationFeatures = new UniqueEList<>();
    	relationFeatures.addAll(type.getRelations());
    	relationFeatures.addAll(getAllSuperTypes(type).stream()
                .flatMap(e -> e.getRelations().stream())
                .collect(Collectors.toSet()));
    	return relationFeatures;
    }

    public static List<String> getAllDataMemberAndRelationFeatureNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
    	return Stream.concat(getAllDataMembers(type).stream(),getAllRelationFeatures(type).stream()).map(m -> m.getName()).collect(Collectors.toList());
    }
    
    public static EList<OneWayRelationMember> getAllOneWayRelationMembers(final hu.blackbelt.judo.meta.esm.structure.Class type) {
    	EList<OneWayRelationMember> oneWayRelationMembers = new UniqueEList<>();
    	oneWayRelationMembers.addAll(type.getRelations().stream()
    			.filter(r -> r instanceof OneWayRelationMember)
    			.map(r -> (OneWayRelationMember)r)
    			.collect(Collectors.toSet()));
    	
    	oneWayRelationMembers.addAll(getAllSuperTypes(type).stream()
                .flatMap(e -> e.getRelations().stream())
                .filter(r -> r instanceof OneWayRelationMember)
    			.map(r -> (OneWayRelationMember)r)
                .collect(Collectors.toSet()));
    	return oneWayRelationMembers;
    }
    
    public static Set<String> getUnboundRequiredFeaturesOfMappingTarget(final TransferObjectType transferObject) {
    	if (transferObject instanceof EntityType || !transferObject.isMapped()) return new HashSet<String>();
    	
    	Stream<String> rNames = getAllRelationFeatures(transferObject.getMapping().getTarget()).stream()
    			.filter(r -> r.getLower() > 0)
    			.map(r -> r.getName());
    	Stream<String> aNames = getAllDataMembers(transferObject.getMapping().getTarget()).stream()
    			.filter(a -> a.isRequired())
    			.map(r -> r.getName());
    	
    	Set<OneWayRelationMember> boundRelations = getAllOneWayRelationMembers(transferObject).stream()
    			.filter(r -> r.getMemberType() == MemberType.MAPPED).collect(Collectors.toSet());
    	Set<DataMember> boundAttributes = getAllDataMembers(transferObject).stream()
    			.filter(a -> a.getMemberType() == MemberType.MAPPED).collect(Collectors.toSet());
    	
    	Set<String> names = Stream.concat(rNames, aNames).collect(Collectors.toSet());
    	
    	names.removeIf(n -> boundRelations.stream().anyMatch(r -> r.getBinding() != null && r.getBinding().getName().equalsIgnoreCase(n)) || 
    						boundAttributes.stream().anyMatch(a -> a.getBinding() != null && a.getBinding().getName().equalsIgnoreCase(n)));
    	return names;
    }

    /**
     * Get set of all inherited attribute names of a given type.
     *
     * @param type class
     * @return set of the names of inherited attributes
     */
    public static Set<String> getInheritedAttributeNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        return getAllSuperTypes(type).stream()
                .flatMap(e -> e.getAttributes().stream())
                .map(a -> a.getName())
                .collect(Collectors.toSet());
    }

    /**
     * Get set of all inherited relation names of a given type.
     *
     * @param type class
     * @return set of the names of inherited relations
     */
    public static Set<String> getInheritedRelationNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        return getAllSuperTypes(type).stream()
                .flatMap(e -> e.getRelations().stream())
                .map(r -> r.getName())
                .collect(Collectors.toSet());
    }
    
    /**
     * Get set of all inherited static operation names of a given type.
     *
     * @param type class
     * @return set of the names of inherited static operations
     */
    public static Set<String> getInheritedStaticOperationNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        return getAllSuperTypes(type).stream()
        		.flatMap(e -> ((TransferObjectType) e).getOperations().stream())
        		.filter(o -> o.getOperationType() == OperationType.STATIC)
                .map(r -> r.getName())
                .collect(Collectors.toSet());
    }
    
    /**
     * Get set of all inherited non static operation names of a given type.
     *
     * @param type class
     * @return set of the names of inherited non static operations
     */
    public static Set<String> getInheritedNonStaticOperationNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        return getAllSuperTypes(type).stream()
        		.flatMap(e -> ((TransferObjectType) e).getOperations().stream())
        		.filter(o -> o.getOperationType() != OperationType.STATIC)
                .map(n -> n.getName())
                .collect(Collectors.toSet());
    }
    
    /**
     * Get set of all inherited operation names of a given type.
     *
     * @param type class
     * @return set of the names of inherited operations
     */
    public static Set<String> getInheritedOperationNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        return getAllSuperTypes(type).stream()
        		.flatMap(e -> ((TransferObjectType) e).getOperations().stream())
                .map(n -> n.getName())
                .collect(Collectors.toSet());
    }

    /**
     * Get set of all inherited entity sequence names of a given entity type.
     *
     * @param type entity type
     * @return set of the names of inherited entity sequence
     */
    public static Set<String> getInheritedSequenceNames(final EntityType type) {
        return getAllSuperTypes(type).stream()
                .filter(s -> s instanceof EntityType)
                .flatMap(e -> ((EntityType) e).getSequences().stream())
                .map(n -> n.getName())
                .collect(Collectors.toSet());
    }

    /**
     * Get set of all inherited constraint names of a given entity type.
     *
     * @param type entity type
     * @return set of the names of inherited constraint
     */
    public static Set<String> getInheritedConstraintNames(final EntityType type) {
        return getAllSuperTypes(type).stream()
                .filter(s -> s instanceof EntityType)
                .flatMap(e -> ((EntityType) e).getConstraints().stream())
                .map(n -> n.getName())
                .collect(Collectors.toSet());
    }
    
    /**
     * Get set of all inherited named element names of a given type.
     *
     * @param type type
     * @return set of the names of inherited named elements excluding operation names
     */
    public static Set<String> getInheritedNamedElementNamesWithoutOperations(final hu.blackbelt.judo.meta.esm.structure.Class type) {
       if (type instanceof EntityType) 
    	    	return Stream.of(getInheritedAttributeNames(type),
                getInheritedRelationNames(type),
                getInheritedSequenceNames((EntityType)type),
                getInheritedConstraintNames((EntityType)type))
                .flatMap(s -> s.stream())
                .collect(Collectors.toSet());
       else return Stream.of(getInheritedAttributeNames(type),
               getInheritedRelationNames(type))
               .flatMap(s -> s.stream())
               .collect(Collectors.toSet());
    }
    
    /**
     * Get set of all inherited named element names of a given type.
     *
     * @param type type
     * @return set of the names of inherited named elements including operation names
     */
    public static Set<String> getInheritedNamedElementNamesWithOperations(final hu.blackbelt.judo.meta.esm.structure.Class type) {
       if (type instanceof EntityType) 
    	    	return Stream.of(getInheritedAttributeNames(type),
                getInheritedRelationNames(type),
                getInheritedSequenceNames((EntityType)type),
                getInheritedConstraintNames((EntityType)type),
                getInheritedOperationNames(type))
                .flatMap(s -> s.stream())
                .collect(Collectors.toSet());
       else return Stream.of(getInheritedAttributeNames(type),
               getInheritedRelationNames(type),
               getInheritedOperationNames(type))
               .flatMap(s -> s.stream())
               .collect(Collectors.toSet());
    }

    public static EList<Operation> getInheritedNonAbstractOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String name) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType)s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(name) && (o.getOperationType().equals(OperationType.INSTANCE) || o.getOperationType().equals(OperationType.MAPPED)) ).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedNonAbstractOperationsByName(s.getTarget(), name));
                });
        return operations;
    }
    
    public static EList<Operation> getInheritedAbstractOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String name) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType)s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(name) && o.getOperationType() == OperationType.ABSTRACT).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedAbstractOperationsByName(s.getTarget(), name));
                });
        return operations;
    }
    
    public static EList<Operation> getInheritedStaticOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String name) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType)s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(name) && o.getOperationType() == OperationType.STATIC).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedStaticOperationsByName(s.getTarget(), name));
                });
        return operations;
    }
    
    public static EList<Operation> getInheritedNonStaticOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String name) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType)s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(name) && o.getOperationType() != OperationType.STATIC).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedNonStaticOperationsByName(s.getTarget(), name));
                });
        return operations;
    }
    
    public static List<String> getAllAbstractOperationsWithoutImplementation(final EntityType entityType) {
    	final List<String> nonAbstractOperations = getAllOperationsOfEntityType(entityType,false,true).stream().map(op -> op.getName()).collect(Collectors.toList());
        final List<String> abstractOperations = getAllOperationsOfEntityType(entityType,false,false).stream().map(op -> op.getName()).collect(Collectors.toList());
        return abstractOperations.stream().filter(op -> !nonAbstractOperations.contains(op)).collect(Collectors.toList());
    }
    
    public static List<String> getAllMultipleInheritedOperationsWithoutImplementation(final TransferObjectType transferObjectType) {    	
    	return getInheritedNonStaticOperationNames(transferObjectType).stream().filter(n -> getInheritedNonStaticOperationsByName(transferObjectType,n).size() > 1 &&
    			!transferObjectType.getOperations().stream().filter(o -> o.getName().equals(n) && !o.getOperationType().equals(OperationType.STATIC)).findAny().isPresent() ).collect(Collectors.toList());
    }

    /**
     * Add term measures of a given measure recursively to a list.
     *
     * @param measure measure
     * @param terms   list that term measures added to
     */
    private static void addTermMeasures(final Measure measure, final EList<Measure> terms) {
        if (!measure.getTerms().isEmpty()) {
            terms.addAll(measure.getTerms().stream().filter(m -> getMeasure(m.getUnit()).isPresent())
                    .map(m -> getMeasure(m.getUnit()).get()).filter(m -> m.getTerms().isEmpty())
                    .collect(Collectors.toSet()));

            final Set<Measure> newDerivedTerms = measure.getTerms().stream()
                    .filter(m -> getMeasure(m.getUnit()).isPresent()).map(m -> getMeasure(m.getUnit()).get())
                    .filter(m -> !terms.contains(m)).filter(m -> !m.getTerms().isEmpty()).collect(Collectors.toSet());
            terms.addAll(newDerivedTerms);
            newDerivedTerms.forEach(s -> addTermMeasures(s, terms));
        }
    }

    public static EList<Operation> getAllOperationsOfEntityType(final EntityType entityType, final boolean staticOperation, final boolean withImplementation) {
        final EList<Operation> newOperations = ECollections.asEList(entityType.getOperations().stream()
                .filter(op -> staticOperation ? op.getOperationType() == OperationType.STATIC : op.getOperationType() != OperationType.STATIC)
                .collect(Collectors.toList()));
        final EList<EntityType> visited = new BasicEList<>();
        visited.add(entityType);
        return collectAllOperationsOfSuperEntityTypes(entityType, newOperations, staticOperation, withImplementation, visited);
    }

    private static EList<Operation> collectAllOperationsOfSuperEntityTypes(final EntityType entityType, final EList<Operation> operationsCollected, final boolean staticOperation, final boolean withImplementation, final EList<EntityType> visited) {
        final List<Operation> newOperations = entityType.getOperations().stream()
                .filter(op -> staticOperation ? op.getOperationType() == OperationType.STATIC : op.getOperationType() != OperationType.STATIC)
                .filter(op -> withImplementation ? op.getOperationType() != OperationType.ABSTRACT : true)
                .filter(op -> !operationsCollected.stream().anyMatch(oc -> Objects.equals(oc.getName(), op.getName())))
                .collect(Collectors.toList());

        operationsCollected.addAll(newOperations);

        entityType.getGeneralizations().stream()
                .map(c -> c.getTarget())
                .filter(c -> c instanceof EntityType).map(c -> (EntityType) c)
                .forEach(superEntityType -> {
                    if (!visited.contains(superEntityType)) {
                        visited.add(superEntityType);
                        collectAllOperationsOfSuperEntityTypes(superEntityType, operationsCollected, staticOperation, withImplementation, visited);
                    }
                });

        return operationsCollected;
    }

    public static EList<Operation> getAllOperationsOfTransferObjectType(final TransferObjectType transferObjectType, final boolean staticOperation, final boolean withImplementation) {
        final EList<Operation> newOperations = ECollections.asEList(transferObjectType.getOperations().stream()
                .filter(op -> staticOperation ? op.getOperationType() == OperationType.STATIC : op.getOperationType() != OperationType.STATIC)
                .collect(Collectors.toList()));
        final EList<TransferObjectType> visited = new BasicEList<>();
        visited.add(transferObjectType);
        return collectAllOperationsOfSuperTransferObjectTypes(transferObjectType, newOperations, staticOperation, withImplementation, visited);
    }

    private static EList<Operation> collectAllOperationsOfSuperTransferObjectTypes(final TransferObjectType transferObjectType, final EList<Operation> operationsCollected, final boolean staticOperation, final boolean withImplementation, final EList<TransferObjectType> visited) {
        final List<Operation> newOperations = transferObjectType.getOperations().stream()
                .filter(op -> staticOperation ? op.getOperationType() == OperationType.STATIC : op.getOperationType() != OperationType.STATIC)
                .filter(op -> !operationsCollected.stream().anyMatch(oc -> Objects.equals(oc.getName(), op.getName())))
                .collect(Collectors.toList());

        operationsCollected.addAll(newOperations);

        transferObjectType.getGeneralizations().stream()
                .map(c -> c.getTarget())
                .filter(c -> c instanceof TransferObjectType).map(c -> (TransferObjectType) c)
                .forEach(superTransferObjectType -> {
                    if (!visited.contains(superTransferObjectType)) {
                        visited.add(superTransferObjectType);
                        collectAllOperationsOfSuperTransferObjectTypes(superTransferObjectType, operationsCollected, staticOperation, withImplementation, visited);
                    }
                });

        return operationsCollected;
    }
    
    public static EList<Operation> getAllOperations(final TransferObjectType transferObjectType) {
        final EList<Operation> operationsCollected = new BasicEList<>();
        operationsCollected.addAll(transferObjectType.getOperations());
        final EList<TransferObjectType> visited = new BasicEList<>();
        visited.add(transferObjectType);
        return collectInheritedOperations(transferObjectType, operationsCollected, visited);
    }
    
    private static EList<Operation> collectInheritedOperations(final TransferObjectType transferObjectType, final EList<Operation> operationsCollected, final EList<TransferObjectType> visited) {
        final List<Operation> newOperations = transferObjectType.getOperations().stream()
                .filter(op -> !operationsCollected.stream().anyMatch(oc -> Objects.equals(oc.getName(), op.getName())))
                .collect(Collectors.toList());
        operationsCollected.addAll(newOperations);

        transferObjectType.getGeneralizations().stream()
                .map(c -> c.getTarget())
                .filter(c -> c instanceof TransferObjectType).map(c -> (TransferObjectType) c)
                .forEach(superTransferObjectType -> {
                    if (!visited.contains(superTransferObjectType)) {
                        visited.add(superTransferObjectType);
                        collectInheritedOperations(superTransferObjectType, operationsCollected, visited);
                    }
                });
        return operationsCollected;
    }

    public static Optional<Operation> getBoundOperationOfEntityTypeByName(final EntityType entityType, final String name) {
        return getAllOperationsOfEntityType(entityType, false, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    public static Optional<Operation> getBoundOperationOfTransferObjectTypeByName(final TransferObjectType transferObjectType, final String name) {
        return getAllOperationsOfTransferObjectType(transferObjectType, false, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    public static Optional<Operation> getUnboundOperationOfTransferObjectTypeByName(final TransferObjectType transferObjectType, final String name) {
        return getAllOperationsOfTransferObjectType(transferObjectType, true, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    public static Optional<Operation> resolveBindingOfOperation(final TransferObjectType transferObjectType, final Operation transferOperation) {
        if (transferOperation.getOperationType() != OperationType.MAPPED) {
            return Optional.empty();
        } else if (transferObjectType.getMapping() != null) {
            return getAllOperationsOfEntityType(((EntityType) transferObjectType.getMapping().getTarget()), false, false).stream()
                    .filter(op -> Objects.equals(op.getName(), transferOperation.getBinding()))
                    .findAny();
        } else {
            return Optional.empty();
        }
    }
    
    public static boolean bindingParametersAreCompatible(final TransferObjectType transferObjectType, final Operation transferOperation) {
    	Optional<Operation> op = resolveBindingOfOperation(transferObjectType,transferOperation);
    	if (!op.isPresent()) {
            return false;
        } else {
        	return parametersAreCompatible(transferOperation, op.get());
        }
    }
    
    /**
     * Compares input, output and fault parameters of two operations. 
     *
     * @param op1 	operation, op2	operation
     * @return true if the input, output and fault types and cardinalities are the same for both operations 
     */
    public static boolean parametersAreCompatible(final Operation op1, final Operation op2) {
    	if (op1.getInput() != null)
    	{ 
    		if (op2.getInput() == null) return false;
    		if (!op1.getInput().getTarget().equals(op2.getInput().getTarget())) return false;
    		if (op1.getInput().getLower() != op2.getInput().getLower() || 
        			op1.getInput().getUpper() != op2.getInput().getUpper() ) return false;
    	} else if (op2.getInput() != null) return false;
    	
    	if (op1.getOutput() != null)
    	{ 
    		if (op2.getOutput() == null) return false;
    		if (!op1.getOutput().getTarget().equals(op2.getOutput().getTarget())) return false;
    		if (op1.getOutput().getLower() != op2.getOutput().getLower() || 
    			op1.getOutput().getUpper() != op2.getOutput().getUpper() ) return false;
    	} else if (op2.getOutput() != null) return false;
    		
    	if (op1.getFaults().size() != op2.getFaults().size()) return false;
    	else if (op1.getFaults().isEmpty() && op2.getFaults().isEmpty()) return true;
    	
    	return op1.getFaults().stream()
    			.allMatch( f -> op2.getFaults().stream()
    								.anyMatch(f2 -> f.getTarget().equals(f2.getTarget()) &&
    												f.getLower() == f2.getLower() &&
    												f.getUpper() == f2.getUpper()))
    			&&
    			op2.getFaults().stream()
    			.allMatch( f -> op1.getFaults().stream()
    							.anyMatch(f1 -> f.getTarget().equals(f1.getTarget()) &&
    											f.getLower() == f1.getLower() &&
    											f.getUpper() == f1.getUpper())); 
    }
    
    public static Set<TransferObjectType> getAllExposedTransferObjectTypesFromAccessPoint(
            final TransferObjectType accessPoint) {
    	if (!accessPoint.isAccesspoint()) {
    		return Collections.emptySet();
    	} else {
    		final Set<TransferObjectType> foundTransferObjectTypes = new HashSet<>();
            addExposedTransferObjectTypes(accessPoint, foundTransferObjectTypes);
            return foundTransferObjectTypes;
    	}
    }

    private static void addExposedTransferObjectTypes(final TransferObjectType type,
                                      final Set<TransferObjectType> foundTransferObjectTypes) {
        final Set<TransferObjectType> newTransferObjectTypes =
        		type.getAllRelations().stream()
        		.map(r -> (TransferObjectType)r.getTarget()).filter(t -> !foundTransferObjectTypes.contains(t))
        		.collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);
        newTransferObjectTypes.forEach(t -> addExposedTransferObjectTypes(t, foundTransferObjectTypes));
    }

    public static Set<RelationFeature> getAllExposedRelationsFromAccessPoint(final TransferObjectType accessPoint) {
    	Set<TransferObjectType> types = getAllExposedTransferObjectTypesFromAccessPoint(accessPoint);
    	Set<RelationFeature> relations = types.stream().flatMap(r -> r.getAllRelations().stream()).collect(Collectors.toSet());
    	return relations;
    }
    
    public static Set<TransferObjectType> getAllDescendantsOfTransferObjectType(final TransferObjectType transferObjectType) {
    	return getAllContents(transferObjectType, TransferObjectType.class)
    			.filter(t -> getAllSuperTypes(t).contains(transferObjectType)).collect(Collectors.toSet());
    }

    /**
     * Get all transfer object types by each relation of an access point.
     * @param accessPoint TransferObjectType
     * @return a map with the access point's relations as keys which map to the set of transfer object types (as value)
     * available from the key relation feature (through one or more relations)
     */
    public static Map<RelationFeature, Set<TransferObjectType>> getAllTransferObjectTypesExposedByAccessPointRelations(
            final TransferObjectType accessPoint) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptyMap();
        } else {
            final Map<RelationFeature, Set<TransferObjectType>> foundRelations = new HashMap<>();
            accessPoint.getRelations().stream().forEach(r -> {
                final Set<TransferObjectType> foundTransferObjectTypes = new HashSet<>();
                foundTransferObjectTypes.add((TransferObjectType) r.getTarget());
                addExposedTransferObjectTypes((TransferObjectType) r.getTarget(), foundTransferObjectTypes);
                foundTransferObjectTypes.addAll(getAllSuperTypes(r.getTarget()).stream()
                        .filter(r2 -> r2 instanceof  TransferObjectType)
                        .map(r2 -> (TransferObjectType) r2)
                        .collect(Collectors.toList()));
                foundRelations.put(r, foundTransferObjectTypes);
            });
            return foundRelations;
        }
    }

    /**
     * Get all exposed relations by each relation of an access point.
     * @param accessPoint TransferObjectType
     * @return a map with the access point's relations as keys which map to the set of relation features (as value)
     * available from the key relation feature
     */
    public static Map<RelationFeature, Set<RelationFeature>> getAllRelationFeaturesExposedByAccessPointRelations(
        final TransferObjectType accessPoint) {
        return getAllTransferObjectTypesExposedByAccessPointRelations(accessPoint).entrySet().stream()
                .collect(Collectors.toMap(k -> k.getKey(),
                        v -> v.getValue().stream()
                                .flatMap(r -> r.getRelations().stream())
                                .filter(r -> r.isValidMapping() && r.getTarget().isMapped())
                                .collect(Collectors.toSet()), (v1, v2) -> v1));
    }

    /**
     * Get all accessPoint relation where the given transfer object is accessible.
     * @param accessPoint TransferObjectType
     * @param transferObjectType TransferObjectType
     * @return set of relations which are possible edges of a path towards the transferObject from the accessPoint
     */
    public static Set<RelationFeature> getAccessPointRelationsLeadingToTransferObjectType(final TransferObjectType accessPoint,
                                                                                          final TransferObjectType transferObjectType) {
        return getAllTransferObjectTypesExposedByAccessPointRelations(accessPoint).entrySet().stream()
                .filter(e -> e.getValue().contains(transferObjectType))
                .map(e -> e.getKey()).collect(Collectors.toSet());
    }


    /**
     * Get all term measures of a given measure.
     *
     * @param measure measure
     * @return terms that define measure
     */
    public static EList<Measure> getAllTermMeasures(final Measure measure) {
        final EList<Measure> termMeasures = new UniqueEList<>();
        if (!measure.getTerms().isEmpty()) {
            addTermMeasures(measure, termMeasures);
        }
        return termMeasures;
    }

    /**
     * Get measure of a given unit.
     *
     * @param unit unit
     * @return measure of the unit
     */
    public static Optional<Measure> getMeasure(final Unit unit) {
        return getAllContents(unit, Measure.class).filter(m -> m.getUnits().contains(unit)).findAny();
    }

    /**
     * Get rate of duration unit to duration type.
     * <p>
     * Dividend and divisor returned separately so some problem related to rounding
     * is eliminated. In example: second = 1 / 3600 hour.
     *
     * @param durationUnit duration unit
     * @param durationType duration type
     * @return rate of duration unit to duration type
     */
    public static Optional<Rate> getRate(final DurationUnit durationUnit, final DurationType durationType) {
        return getAllContents(durationUnit, DurationUnit.class).filter(u -> u.getUnitType() == durationType)
                .map(u -> new Rate(durationUnit.getRateDividend() * u.getRateDivisor(),
                        u.getRateDividend() * durationUnit.getRateDivisor()))
                .findAny();
    }

    /**
     * Get all contents with a type from resource set of a given EObject.
     *
     * @param eObject EObject in the resource set
     * @param clazz   type class for filtering
     * @param <T>     type for filtering
     * @return stream of contents
     */
    public static <T> Stream<T> getAllContents(final EObject eObject, final Class<T> clazz) {
        if (eObject.eResource() == null) {
            throw new IllegalStateException("No object added to resource - " + eObject.eClass().toString());
        }
        final ResourceSet resourceSet = eObject.eResource().getResourceSet();
        if (resourceSet == null) {
            throw new IllegalStateException("No resource in resourceset");
        }
        final Iterable<Notifier> esmContents = resourceSet::getAllContents;
        return StreamSupport.stream(esmContents.spliterator(), true).filter(e -> clazz.isAssignableFrom(e.getClass()))
                .map(e -> (T) e);
    }
    
    /**
     * Rate of two doubles. Used to check consistency of duration units.
     */
    public static class Rate {

        private final double dividend;
        private final double divisor;

        public Rate(final double dividend, final double divisor) {
            this.dividend = dividend;
            this.divisor = divisor;
        }

        public double getDividend() {
            return dividend;
        }

        public double getDivisor() {
            return divisor;
        }

        @Override
        public String toString() {
            return dividend + "/" + divisor;
        }
    }
}
