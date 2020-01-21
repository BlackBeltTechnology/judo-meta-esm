package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationModifier;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class EsmUtils {

    private static final Logger log = LoggerFactory.getLogger(EsmUtils.class);

    public static final String NAMESPACE_SEPARATOR = "::";
    public static final String OPERATION_SEPARATOR = ".";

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
                .filter(op -> staticOperation ? op.getModifier() == OperationModifier.STATIC : op.getModifier() != OperationModifier.STATIC)
                .collect(Collectors.toList()));
        final EList<EntityType> visited = new BasicEList<>();
        visited.add(entityType);
        return collectAllOperationsOfSuperEntityTypes(entityType, newOperations, staticOperation, withImplementation, visited);
    }

    private static EList<Operation> collectAllOperationsOfSuperEntityTypes(final EntityType entityType, final EList<Operation> operationsCollected, final boolean staticOperation, final boolean withImplementation, final EList<EntityType> visited) {
        final List<Operation> newOperations = entityType.getOperations().stream()
                .filter(op -> staticOperation ? op.getModifier() == OperationModifier.STATIC : op.getModifier() != OperationModifier.STATIC)
                .filter(op -> withImplementation ? op.getModifier() != OperationModifier.ABSTRACT : true)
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
                .filter(op -> staticOperation ? op.getModifier() == OperationModifier.STATIC : op.getModifier() != OperationModifier.STATIC)
                .collect(Collectors.toList()));
        final EList<TransferObjectType> visited = new BasicEList<>();
        visited.add(transferObjectType);
        return collectAllOperationsOfSuperTransferObjectTypes(transferObjectType, newOperations, staticOperation, withImplementation, visited);
    }

    private static EList<Operation> collectAllOperationsOfSuperTransferObjectTypes(final TransferObjectType transferObjectType, final EList<Operation> operationsCollected, final boolean staticOperation, final boolean withImplementation, final EList<TransferObjectType> visited) {
        final List<Operation> newOperations = transferObjectType.getOperations().stream()
                .filter(op -> staticOperation ? op.getModifier() == OperationModifier.STATIC : op.getModifier() != OperationModifier.STATIC)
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

    public static Optional<Operation> getBoundOperationOfEntityTypeByName(final EntityType entityType, final String name) {
        return getAllOperationsOfEntityType(entityType, false, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    public static Optional<Operation> getBoundOperationOfTransferObjectTypeByName(final TransferObjectType transferObjectType, final String name) {
        return getAllOperationsOfTransferObjectType(transferObjectType, false, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    public static Optional<Operation> getUnoundOperationOfTransferObjectTypeByName(final TransferObjectType transferObjectType, final String name) {
        return getAllOperationsOfTransferObjectType(transferObjectType, true, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    public static Optional<Operation> resolveBindingOfOperation(final TransferObjectType transferObjectType, final Operation transferOperation) {
        if (!transferOperation.isBound()) {
            return Optional.empty();
        }

        if (transferOperation.getModifier() == OperationModifier.STATIC) {
            return getAllContents(transferObjectType, Operation.class)
                    .filter(op -> Objects.equals(getTransferOperationFQName(op), transferOperation.getBinding()))
                    .findAny();
        } else if (transferObjectType.getMapping() != null) {
            return getAllOperationsOfEntityType(((EntityType) transferObjectType.getMapping().getTarget()), false, false).stream()
                    .filter(op -> Objects.equals(op.getName(), transferOperation.getBinding()))
                    .findAny();
        } else {
            return Optional.empty();
        }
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
