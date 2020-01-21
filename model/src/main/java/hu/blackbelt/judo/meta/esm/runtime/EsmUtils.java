package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class EsmUtils {

    private static final Logger log = LoggerFactory.getLogger(EsmUtils.class);

    private boolean failOnError;

    private EsmModelResourceSupport esmModelResourceSupport;

    public static final String NAMESPACE_SEPARATOR = "::";

    public EsmUtils() {
        // Dummy constructor for eclipse. It has to be defined in plugin.xml to be able to access the class itself,
        // but the working instance is created by the esm-plugin-validator.evl
    }

    public EsmUtils(final ResourceSet resourceSet) {
        this(resourceSet, false);
    }

    public EsmUtils(final ResourceSet resourceSet, final boolean failOnError) {
        this.failOnError = failOnError;

        this.esmModelResourceSupport = EsmModelResourceSupport.esmModelResourceSupportBuilder().resourceSet(resourceSet)
                .build();

    }

    public void setFailOnError(final boolean failOnError) {
        this.failOnError = failOnError;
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
     * Get set of all inherited named element (except operations) names of a given type.
     *
     * @param type entity type
     * @return set of the names of inherited named elements
     */
    public static Set<String> getInheritedNamedElementNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        if (type instanceof EntityType) {
            return Stream.of(getInheritedAttributeNames(type),
                    getInheritedRelationNames(type),
                    getInheritedConstraintNames((EntityType) type),
                    getInheritedSequenceNames((EntityType) type))
                    .flatMap(s -> s.stream())
                    .collect(Collectors.toSet());
        } else {
            return Stream.of(getInheritedAttributeNames(type),
                    getInheritedRelationNames(type))
                    .flatMap(s -> s.stream())
                    .collect(Collectors.toSet());
        }
    }

    /**
     * Get unique list of all inherited operation names of a given transfer object type.
     *
     * @param transferObjectType transfer object type
     * @return unique list of the names of inherited operations
     */
    public static EList<String> getInheritedOperationNames(final TransferObjectType transferObjectType) {
        EList<String> operationNames = new UniqueEList<>();
        Set<String> operationNamesSet = getAllSuperTypes(transferObjectType).stream()
                .filter(to -> to instanceof TransferObjectType)
                .map(to -> (TransferObjectType) to)
                .filter(to -> to.getMapping() != null)
                .flatMap(mto -> mto.getOperations().stream())
                .map(o -> o.getName())
                .collect(Collectors.toSet());
        operationNames.addAll(operationNamesSet);
        return operationNames;
    }

    /**
     * Get unique list of all operation names (inherited and not inherited) of a given mapped transfer object type.
     *
     * @param transferObjectType transfer object type
     * @return unique list of the names of all operations
     */
    public static EList<String> getAllOperationNames(final TransferObjectType transferObjectType) {
        EList<String> operationNames = new UniqueEList<>();

        Set<String> operationNamesSet = transferObjectType.getOperations().stream()
                .map(o -> o.getName())
                .collect(Collectors.toSet());

        operationNamesSet.addAll(getInheritedOperationNames(transferObjectType));
        operationNames.addAll(operationNamesSet);
        return operationNames;
    }

    /**
     * Get list of all implementations of a given inherited operation.
     *
     * @param transferObjectType transfer object type
     * @param name
     * @return list of the implementations of a given inherited operation
     */
    public static EList<String> getInheritedOperationImplementationsByName(final TransferObjectType transferObjectType, final String name) {
        EList<String> implementations = new BasicEList<>();

        transferObjectType.getGeneralizations().stream().map(g -> g.getTarget())
                .filter(to -> to instanceof TransferObjectType)
                .map(to -> (TransferObjectType) to)
                .filter(to -> to.getMapping() != null && to.getMapping().getTarget() instanceof EntityType)
                .forEach(s -> {
                    final Optional<Operation> boundOperation = ((EntityType) s.getMapping().getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(name) && o.getBody() != null && o.getBody().trim().length() > 0).findAny();
                    if (boundOperation.isPresent()) {
                        implementations.add(boundOperation.get().getBody());
                    } else {
                        implementations.addAll(getInheritedOperationImplementationsByName(s, name));
                    }
                });
        return implementations;
    }

    /**
     * Get the implementation of a given inherited operation.
     *
     * @param transferObjectType transfer object type
     * @param name
     * @return OperationBody implementation of a given inherited operation
     */
    public static String getInheritedOperationImplementationByName(final TransferObjectType transferObjectType, final String name) {
        EList<String> implementations = getInheritedOperationImplementationsByName(transferObjectType, name);
        if (implementations.size() > 1) {
            throw new IllegalStateException("Multiple implementation found and not overriden by transfer object type");
        } else if (implementations.isEmpty()) {
            return null;
        } else {
            return implementations.get(0);
        }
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
