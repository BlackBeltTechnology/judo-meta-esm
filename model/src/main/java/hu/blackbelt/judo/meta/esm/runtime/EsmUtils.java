package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model :: Eclipse plugin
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

import java.lang.Class;
import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import hu.blackbelt.eclipse.emf.genmodel.generator.helper.templates.ModelResourceSupport;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.impl.ActorTypeImpl;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.jdt.core.dom.InstanceofExpression;

import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.impl.PackageImpl;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.impl.EntityTypeImpl;
import hu.blackbelt.judo.meta.esm.structure.impl.TransferObjectTypeImpl;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.esm.ui.Widget;

public class EsmUtils {

    public static final String NAMESPACE_SEPARATOR = "::";
    public static final String OPERATION_SEPARATOR = ".";
    public static final String FEATURE_SEPARATOR = ".";

    private static final boolean GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS = true;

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
     * @param namespaceElement namespace element
     * @return fully qualified name of namespace element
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
     * Get the the root model element.
     *
     * @param element search model root for
     * @return root model element
     */
    public static Model getModel(EObject element) {
        EObject container = element;
        while (container != null) {
            if (container instanceof Model) {
                return (Model) container;
            }
            container = container.eContainer();
        }
        return null;
    }

    /**
     * Get the fully qualified name of a transfer operation.
     *
     * @param operation operation
     * @return fully qualified name of transfer operation
     */
    public static String getTransferOperationFQName(Operation operation) {
        return getNamespaceElementFQName((NamespaceElement) operation.eContainer()) + OPERATION_SEPARATOR + operation.getName();
    }

    /**
     * Get the fully qualified name of a one way relation member
     *
     * @param relation one way relation member
     * @return fully qualified name of one way relation member
     */
    public static String getOneWayRelationFQName(OneWayRelationMember relation) {
        return getNamespaceElementFQName((NamespaceElement) relation.eContainer()) + FEATURE_SEPARATOR + relation.getName();
    }

    /**
     * Get the fully qualified name of a two way relation member
     *
     * @param relation two way relation member
     * @return fully qualified name of a two way relation member
     */
    public static String getTwoWayRelationFQName(TwoWayRelationMember relation) {
        return getNamespaceElementFQName((NamespaceElement) relation.eContainer()) + FEATURE_SEPARATOR + relation.getName();
    }

    /**
     * Get the fully qualified name of a data member
     *
     * @param attribute data member
     * @return fully qualified name of data member
     */
    public static String getDataMemberFQName(DataMember attribute) {
        return getNamespaceElementFQName((NamespaceElement) attribute.eContainer()) + FEATURE_SEPARATOR + attribute.getName();
    }

    /**
     * Get the fully qualified name of an access
     *
     * @param access access
     * @return fully qualified name of an access
     */
    public static String getAccessFQName(Access access) {
        return getNamespaceElementFQName((NamespaceElement) access.eContainer()) + FEATURE_SEPARATOR + access.getName();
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
     * Get list of all data members of a given type, including inherited data members.
     *
     * @param type class
     * @return list of own and inherited data members
     */
    public static EList<DataMember> getAllDataMembers(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        EList<DataMember> dataMembers = new UniqueEList<>();
        dataMembers.addAll(type.getAttributes().stream()
                .filter(a -> a instanceof DataMember)
                .map(a -> (DataMember) a)
                .collect(Collectors.toSet()));
        dataMembers.addAll(getAllSuperTypes(type).stream()
                .flatMap(e -> e.getAttributes().stream())
                .filter(a -> a instanceof DataMember)
                .map(a -> (DataMember) a)
                .collect(Collectors.toSet()));
        return dataMembers;
    }

    /**
     * Get list of all relation features of a given type, including inherited relation features.
     *
     * @param type class
     * @return list of own and inherited relation features
     */
    public static EList<RelationFeature> getAllRelationFeatures(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        EList<RelationFeature> relationFeatures = new UniqueEList<>();
        relationFeatures.addAll(type.getRelations());
        relationFeatures.addAll(getAllSuperTypes(type).stream()
                .flatMap(e -> e.getRelations().stream())
                .collect(Collectors.toSet()));
        return relationFeatures;
    }

    /**
     * Get list of the names of all relation features and data members of a given type, including inherited features and members.
     *
     * @param type class
     * @return list of the names of own and inherited relation features and data members
     */
    public static List<String> getAllDataMemberAndRelationFeatureNames(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        return Stream.concat(getAllDataMembers(type).stream(), getAllRelationFeatures(type).stream()).map(m -> m.getName()).collect(Collectors.toList());
    }

    /**
     * Get list of all one way relation members of a given type, including inherited one way relation members.
     *
     * @param type class
     * @return list of own and inherited one way relation members
     */
    public static EList<OneWayRelationMember> getAllOneWayRelationMembers(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        EList<OneWayRelationMember> oneWayRelationMembers = new UniqueEList<>();
        oneWayRelationMembers.addAll(type.getRelations().stream()
                .filter(r -> r instanceof OneWayRelationMember)
                .map(r -> (OneWayRelationMember) r)
                .collect(Collectors.toSet()));

        oneWayRelationMembers.addAll(getAllSuperTypes(type).stream()
                .flatMap(e -> e.getRelations().stream())
                .filter(r -> r instanceof OneWayRelationMember)
                .map(r -> (OneWayRelationMember) r)
                .collect(Collectors.toSet()));
        return oneWayRelationMembers;
    }

    /**
     * Get the set of the names of relations and attributes which are required members of an Entity Type, but not bound to corresponding relations and attributes of the mapping Transfer Object Type
     *
     * @param transferObject transfer object type
     * @return empty set if the transferObject is unmapped, set of the names of the unbound but required relations and attributes of the mapped Entity Type
     */
    public static Set<String> getUnboundRequiredFeaturesOfMappingTarget(final TransferObjectType transferObject) {
        if (transferObject instanceof EntityType || !transferObject.isMapped()) return new HashSet<String>();

        Stream<String> rNames = getAllRelationFeatures(transferObject.getMapping().getTarget()).stream()
                .filter(r -> r.getLower() > 0 && isStored(r) && (r.getDefaultExpression() == null || r.getDefaultExpression().trim().isEmpty()))
                .map(r -> r.getName());
        Stream<String> aNames = getAllDataMembers(transferObject.getMapping().getTarget()).stream()
                .filter(a -> a.isRequired() && isStored(a) && (a.getDefaultExpression() == null || a.getDefaultExpression().trim().isEmpty()))
                .map(r -> r.getName());

        Set<OneWayRelationMember> boundRelations = getAllOneWayRelationMembers(transferObject).stream()
                .filter(r -> MemberType.MAPPED.equals(r.getMemberType()) &&
                        ((r.getBinding().isComposition() && r.isAggregation()) || !r.getBinding().isComposition())).collect(Collectors.toSet());
        Set<DataMember> boundAttributes = getAllDataMembers(transferObject).stream()
                .filter(a -> a.getMemberType() == MemberType.MAPPED).collect(Collectors.toSet());

        Set<String> names = Stream.concat(rNames, aNames).collect(Collectors.toSet());

        names.removeIf(n -> boundRelations.stream().anyMatch(r -> r.getBinding() != null && r.getBinding().getName().equalsIgnoreCase(n)) ||
                boundAttributes.stream().anyMatch(a -> a.getBinding() != null && a.getBinding().getName().equalsIgnoreCase(n)));
        return names;
    }

    public static boolean isTargetOfRequiredRelation(final TransferObjectType transferObjectType) {
        return getAllContents(transferObjectType, RelationFeature.class).anyMatch(r -> r.getTarget().equals(transferObjectType) && r.getLower() > 0);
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
     * Get set of all inherited named element names including operation names of a given type.
     *
     * @param type type
     * @return set of the names of inherited named elements excluding operation names
     */
    public static Set<String> getInheritedNamedElementNamesWithoutOperations(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        if (type instanceof EntityType)
            return Stream.of(getInheritedAttributeNames(type),
                    getInheritedRelationNames(type),
                    getInheritedSequenceNames((EntityType) type),
                    getInheritedConstraintNames((EntityType) type))
                    .flatMap(s -> s.stream())
                    .collect(Collectors.toSet());
        else return Stream.of(getInheritedAttributeNames(type),
                getInheritedRelationNames(type))
                .flatMap(s -> s.stream())
                .collect(Collectors.toSet());
    }

    /**
     * Get set of all inherited named element names including operation names of a given type.
     *
     * @param type type
     * @return set of the names of inherited named elements including operation names
     */
    public static Set<String> getInheritedNamedElementNamesWithOperations(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        if (type instanceof EntityType)
            return Stream.of(getInheritedAttributeNames(type),
                    getInheritedRelationNames(type),
                    getInheritedSequenceNames((EntityType) type),
                    getInheritedConstraintNames((EntityType) type),
                    getInheritedOperationNames(type))
                    .flatMap(s -> s.stream())
                    .collect(Collectors.toSet());
        else return Stream.of(getInheritedAttributeNames(type),
                getInheritedRelationNames(type),
                getInheritedOperationNames(type))
                .flatMap(s -> s.stream())
                .collect(Collectors.toSet());
    }

    /**
     * Get list of all inherited non abstract operations of a given type by name.
     *
     * @param type   class
     * @param opName the name of the operations to be found
     * @return list of non abstract operations with the name opName inherited by the type
     */
    public static EList<Operation> getInheritedNonAbstractOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String opName) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType) s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(opName) && (o.getOperationType().equals(OperationType.INSTANCE) || o.getOperationType().equals(OperationType.MAPPED))).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedNonAbstractOperationsByName(s.getTarget(), opName));
                });
        return operations;
    }

    /**
     * Get list of all inherited abstract operations of a given type by name.
     *
     * @param type   class
     * @param opName the name of the operations to be found
     * @return list of abstract operations with the name opName inherited by the type
     */
    public static EList<Operation> getInheritedAbstractOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String opName) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType) s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(opName) && o.getOperationType() == OperationType.ABSTRACT).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedAbstractOperationsByName(s.getTarget(), opName));
                });
        return operations;
    }

    /**
     * Get list of all inherited static operations of a given type by name.
     *
     * @param type   class
     * @param opName the name of the operations to be found
     * @return list of static operations with the name opName inherited by the type
     */
    public static EList<Operation> getInheritedStaticOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String opName) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType) s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(opName) && o.getOperationType() == OperationType.STATIC).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedStaticOperationsByName(s.getTarget(), opName));
                });
        return operations;
    }

    /**
     * Get list of all inherited non static operations of a given type by name.
     *
     * @param type   class
     * @param opName the name of the operations to be found
     * @return list of non static operations with the name opName inherited by the type
     */
    public static EList<Operation> getInheritedNonStaticOperationsByName(final hu.blackbelt.judo.meta.esm.structure.Class type, final String opName) {
        EList<Operation> operations = new UniqueEList<>();

        type.getGeneralizations().stream()
                .forEach(s -> {
                    final Optional<Operation> operation = ((TransferObjectType) s.getTarget()).getOperations().stream()
                            .filter(o -> o.getName().equalsIgnoreCase(opName) && o.getOperationType() != OperationType.STATIC).findAny();
                    if (operation.isPresent()) operations.add(operation.get());
                    else operations.addAll(getInheritedNonStaticOperationsByName(s.getTarget(), opName));
                });
        return operations;
    }

    /**
     * Get list of the names of abstract operations which have no implementation
     *
     * @param entityType entity type
     * @return list of the names of abstract operations that have no implementation
     */
    public static List<String> getAllAbstractOperationsWithoutImplementation(final EntityType entityType) {
        final List<String> nonAbstractOperations = getAllOperationsOfEntityType(entityType, false, true).stream().map(op -> op.getName()).collect(Collectors.toList());
        final List<String> abstractOperations = getAllOperationsOfEntityType(entityType, false, false).stream().map(op -> op.getName()).collect(Collectors.toList());
        return abstractOperations.stream().filter(op -> !nonAbstractOperations.contains(op)).collect(Collectors.toList());
    }

    /**
     * Get list of the names of operations that are inherited from multiple bases and have no implementation.
     *
     * @param transferObjectType transfer object type
     * @return list of the names of operations that are inherited from multiple bases and have no implementation
     */
    public static List<String> getAllMultipleInheritedOperationsWithoutImplementation(final TransferObjectType transferObjectType) {
        return getInheritedNonStaticOperationNames(transferObjectType).stream().filter(n -> getInheritedNonStaticOperationsByName(transferObjectType, n).size() > 1 &&
                !transferObjectType.getOperations().stream().filter(o -> o.getName().equals(n) && !o.getOperationType().equals(OperationType.STATIC)).findAny().isPresent()).collect(Collectors.toList());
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
     * Get list of all static/non static and implemented/not implemented operations of an entity type
     *
     * @param entityType         entity type
     * @param staticOperation    true if static operations are searched
     * @param withImplementation true if implemented operations are searched
     * @return list of all static/non static and implemented/not implemented operations of an entity type
     */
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

    /**
     * Get list of all static/non static and implemented/not implemented operations of a transfer object type
     *
     * @param transferObjectType transfer object type
     * @param staticOperation    true if static operations are searched
     * @param withImplementation true if implemented operations are searched
     * @return list of all static/non static and implemented/not implemented operations of an entity type
     */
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

    /**
     * Get list of all operations (including inherited operations) of a transfer object type
     *
     * @param transferObjectType transfer object type
     * @return list of all operations of an entity type
     */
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

    /**
     * Find a bound operation of an entity type by name
     *
     * @param entityType entity type
     * @param name       the name of the operation to be found
     * @return an operation named name if exists
     */
    public static Optional<Operation> getBoundOperationOfEntityTypeByName(final EntityType entityType, final String name) {
        return getAllOperationsOfEntityType(entityType, false, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    /**
     * Find a bound operation of an transfer object type by name
     *
     * @param transferObjectType transfer object type
     * @param name               the name of the operation to be found
     * @return an operation named name if exists
     */
    public static Optional<Operation> getBoundOperationOfTransferObjectTypeByName(final TransferObjectType transferObjectType, final String name) {
        return getAllOperationsOfTransferObjectType(transferObjectType, false, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    /**
     * Find a unbound operation of an transfer object type by name
     *
     * @param transferObjectType transfer object type
     * @param name               the name of the operation to be found
     * @return an operation named name if exists
     */
    public static Optional<Operation> getUnboundOperationOfTransferObjectTypeByName(final TransferObjectType transferObjectType, final String name) {
        return getAllOperationsOfTransferObjectType(transferObjectType, true, true).stream().filter(op -> Objects.equals(name, op.getName())).findAny();
    }

    /**
     * Find the binding of an operation
     *
     * @param transferObjectType transfer object type
     * @param transferOperation  the operation the binding of which is looked for
     * @return the binding of transferOperation if exists
     */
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

    /**
     * Check if the parameters of the operation match the parameters of its binding
     *
     * @param transferObjectType transfer object type
     * @param transferOperation  the operation the parameteres of which are compared with the parameters of the binding
     * @return true if the parameters match the binding of transferOperation, false otherwise
     */
    public static boolean bindingParametersAreCompatible(final TransferObjectType transferObjectType, final Operation transferOperation) {
        Optional<Operation> op = resolveBindingOfOperation(transferObjectType, transferOperation);
        if (!op.isPresent()) {
            return false;
        } else {
            return parametersAreCompatible(transferOperation, op.get());
        }
    }

    /**
     * Compares input, output and fault parameters of two operations.
     *
     * @param op1 operation, op2    operation
     * @return true if the input, output and fault types and cardinalities are the same for both operations
     */
    public static boolean parametersAreCompatible(final Operation op1, final Operation op2) {
        if (op1.getInput() != null) {
            if (op2.getInput() == null) return false;
            if (!op1.getInput().getTarget().equals(op2.getInput().getTarget())) return false;
            if (op1.getInput().getLower() != op2.getInput().getLower() ||
                    op1.getInput().getUpper() != op2.getInput().getUpper()) return false;
        } else if (op2.getInput() != null) return false;

        if (op1.getOutput() != null) {
            if (op2.getOutput() == null) return false;
            if (!op1.getOutput().getTarget().equals(op2.getOutput().getTarget())) return false;
            if (op1.getOutput().getLower() != op2.getOutput().getLower() ||
                    op1.getOutput().getUpper() != op2.getOutput().getUpper()) return false;
        } else if (op2.getOutput() != null) return false;

        if (op1.getFaults().size() != op2.getFaults().size()) return false;
        else if (op1.getFaults().isEmpty() && op2.getFaults().isEmpty()) return true;

        return op1.getFaults().stream()
                .allMatch(f -> op2.getFaults().stream()
                        .anyMatch(f2 -> f.getTarget().equals(f2.getTarget()) &&
                                f.getLower() == f2.getLower() &&
                                f.getUpper() == f2.getUpper()))
                &&
                op2.getFaults().stream()
                        .allMatch(f -> op1.getFaults().stream()
                                .anyMatch(f1 -> f.getTarget().equals(f1.getTarget()) &&
                                        f.getLower() == f1.getLower() &&
                                        f.getUpper() == f1.getUpper()));
    }

    /**
     * Get the set of all transfer object types that can be reached through one or more relations from an access point
     *
     * @param accessPoint transfer object type
     * @return empty set if the accessPoint is not an accessPoint, otherwise the set of transfer object types exposed by the accessPoint
     */
    public static Set<TransferObjectType> getAllExposedTransferObjectTypesFromAccessPoint(
            final TransferObjectType accessPoint) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptySet();
        } else {
            final Set<TransferObjectType> foundTransferObjectTypes = new HashSet<>();
            addTransferObjectTypesExposedByAccessPoint(accessPoint, foundTransferObjectTypes);
            return foundTransferObjectTypes;
        }
    }

    /**
     * Adds the transfer object types exposed by type to the set foundTransferObjectTypes.
     *
     * @param type                     transfer object type
     * @param foundTransferObjectTypes the set that collects the exposed transfer object types
     */
    private static void addTransferObjectTypesExposedByAccessPoint(final TransferObjectType type,
                                                      final Set<TransferObjectType> foundTransferObjectTypes) {
        final Set<TransferObjectType> newTransferObjectTypes =
                type.getAllRelations().stream()
                        .map(r -> (TransferObjectType) r.getTarget()).filter(t -> !foundTransferObjectTypes.contains(t))
                        .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);
        newTransferObjectTypes.forEach(t -> addTransferObjectTypesExposedByAccessPoint(t, foundTransferObjectTypes));
    }


    /**
     * Get the set of all transfer object types that can be reached through one or more relations or operations from a transfer object type
     *
     * @param transferObjectType transfer object type
     * @return a set that includes all transfer object types exposed by the given transfer object type
     */
    public static Set<TransferObjectType> getAllTransferObjectTypesExposedByTransferObjectType(final TransferObjectType transferObjectType) {
            final Set<TransferObjectType> foundTransferObjectTypes = new HashSet<>();
            addTransferObjectTypesExposedByTransferObjectType(transferObjectType, foundTransferObjectTypes);
            return foundTransferObjectTypes;
    }

    /**
     * Adds the transfer object types exposed by type to the set foundTransferObjectTypes.
     *
     * @param type                     transfer object type
     * @param foundTransferObjectTypes the set that collects the exposed transfer object types
     */
    private static void addTransferObjectTypesExposedByTransferObjectType(final TransferObjectType type,
                                                      final Set<TransferObjectType> foundTransferObjectTypes) {
        final Set<TransferObjectType> newTransferObjectTypes = type.getAllRelations().stream()
                        .filter(r -> !(!type.isMapped() && r.getRelationKind().equals(RelationKind.ASSOCIATION) && r.getMemberType().equals(MemberType.DERIVED)))
                        .map(r -> (TransferObjectType) r.getTarget())
                        .filter(t -> !foundTransferObjectTypes.contains(t))
                        .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        final Set<TransferObjectType> newTransferObjectTypesFromOperationsInput =
                type.getAllOperations().stream()
                        .filter(o -> o.getInput() != null)
                        .map(o -> (TransferObjectType) o.getInput().getTarget())
                        .filter(t -> !foundTransferObjectTypes.contains(t))
                        .collect(Collectors.toSet());
        newTransferObjectTypes.addAll(newTransferObjectTypesFromOperationsInput);
        foundTransferObjectTypes.addAll(newTransferObjectTypesFromOperationsInput);

        final Set<TransferObjectType> newTransferObjectTypesFromOperationsOutput =
                type.getAllOperations().stream()
                        .filter(o -> o.getOutput() != null)
                        .map(o -> (TransferObjectType) o.getOutput().getTarget())
                        .filter(t -> !foundTransferObjectTypes.contains(t))
                        .collect(Collectors.toSet());
        newTransferObjectTypes.addAll(newTransferObjectTypesFromOperationsOutput);
        foundTransferObjectTypes.addAll(newTransferObjectTypesFromOperationsOutput);

        newTransferObjectTypes.forEach(t -> addTransferObjectTypesExposedByTransferObjectType(t, foundTransferObjectTypes));
    }

    /**
     * Get the set of relation features that are exposed by an accessPoint
     *
     * @param accessPoint transfer object type
     * @return set of relation features exposed by an accessPoint
     */
    public static Set<RelationFeature> getAllExposedRelationsFromAccessPoint(final TransferObjectType accessPoint) {
        Set<TransferObjectType> types = getAllExposedTransferObjectTypesFromAccessPoint(accessPoint);
        Set<RelationFeature> relations = types.stream().flatMap(r -> r.getAllRelations().stream()).collect(Collectors.toSet());
        return relations;
    }

    /**
     * Get the set of transfer object types that are the descendants of a given transfer object type
     *
     * @param transferObjectType transfer object type
     * @return set of transfer object types that are the descendants of transferObjectType
     */
    public static Set<TransferObjectType> getAllDescendantsOfTransferObjectType(final TransferObjectType transferObjectType) {
        return getAllContents(transferObjectType, TransferObjectType.class)
                .filter(t -> getAllSuperTypes(t).contains(transferObjectType)).collect(Collectors.toSet());
    }

    /**
     * Check if a given transfer object type is used as an input type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is used as an input type
     */
    public static boolean isUiInputType(final TransferObjectType transferObjectType) {
        return isExposedByHumanActorKind(transferObjectType)?
            getAllContents(transferObjectType, Operation.class)
                .filter(o -> o.getInput() != null)
                .anyMatch(o -> o.getInput().getTarget().equals(transferObjectType)) : false;
    }

    /**
     * Check if a given transfer object type is used as an output type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is used as an output type
     */
    public static boolean isUiOutputType(final TransferObjectType transferObjectType) {
        return isExposedByHumanActorKind(transferObjectType) ?
            getAllContents(transferObjectType, Operation.class)
                .filter(o -> o.getOutput() != null)
                .anyMatch(o -> o.getOutput().getTarget().equals(transferObjectType)) : false;
    }

    /**
     * Check if a given transfer object type is exposed by a HUMAN actor type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is exposed by a HUMAN actor
     */
    public static boolean isExposedByHumanActorKind(final TransferObjectType transferObjectType) {
        return getAllActorTypesOfTransferObjectType(transferObjectType).stream().anyMatch(a -> a.getKind().equals(ActorKind.HUMAN));
    }

    /**
     * Check if a given transfer object type is exposed by a SYSTEM actor type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is exposed by a SYSTEM actor
     */
    public static boolean isExposedBySystemActorKind(final TransferObjectType transferObjectType) {
        return getAllActorTypesOfTransferObjectType(transferObjectType).stream().anyMatch(a -> a.getKind().equals(ActorKind.SYSTEM));
    }

    /**
     * Check if a relation feature's container or any of its sub classes is exposed by a SYSTEM actor type
     *
     * @param relationFeature relation feature
     * @return true if relation feature's container or any of its sub classes is exposed by a SYSTEM actor
     */
    public static boolean isExposedByHumanActorKind(final RelationFeature relationFeature) {
        return ((TransferObjectType)relationFeature.eContainer()).getSelfAndAllSubClasses().stream().anyMatch(t -> isExposedByHumanActorKind((TransferObjectType) t));
    }

    /**
     * Get the set of all transfer object types that can be reached from an actor type
     *
     * @param actorType actor type
     * @return set of all transfer object types that can be reached from an actor type
     */
    public static Set<TransferObjectType> getAllTransferObjectTypesExposedByActorType(final ActorType actorType) {
        Set<TransferObjectType> exposedTypes = new HashSet<>();
        if (actorType.getPrincipal() != null) {
            exposedTypes.add(actorType.getPrincipal());
            addTransferObjectTypesExposedByTransferObjectType(actorType.getPrincipal(), exposedTypes);
        }
        actorType.getAccesses().stream()
                .forEach(a -> {
                    exposedTypes.add((TransferObjectType) a.getTarget());
                    addTransferObjectTypesExposedByTransferObjectType((TransferObjectType) a.getTarget(), exposedTypes);
                });
        return exposedTypes;
    }

    /**
     * Get the set of all actor types that expose a given transfer object type
     *
     * @param transferObjectType transfer object type
     * @return set of all actor types that expose a given transfer object type
     */
    public static Set<ActorType> getAllActorTypesOfTransferObjectType(final TransferObjectType transferObjectType) {
        Set<ActorType> actorTypes = new HashSet<>();
        getAllContents(transferObjectType, ActorType.class)
                .forEach(a -> {
                    if (getAllTransferObjectTypesExposedByActorType(a).contains(transferObjectType)) {
                        actorTypes.add(a);
                    }
                });
        return actorTypes;
    }

    /**
     * Check if a given transfer object type is an input type itself or is aggregated (recursively) by an input parameter type.
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is aggregated (recursively) by an input parameter type
     */
    public static boolean isAggregatedByInputType(final TransferObjectType transferObjectType) {
        return getAllContents(transferObjectType, Operation.class)
                .anyMatch(o -> o.getInput() != null &&
                    (getAllAggregatedTypes((TransferObjectType) o.getInput().getTarget()).contains(transferObjectType) ||
                            o.getInput().getTarget().getSelfAndAllSuperClasses().contains(transferObjectType)));
    }

    /**
     * Get all transfer object types aggregated (recursively) by a given transfer object type.
     *
     * @param transferObjectType transfer object type
     * @return a set of transfer object types that are recursively aggregation by the given transfer object type
     */
    private static Set<TransferObjectType> getAllAggregatedTypes(TransferObjectType transferObjectType) {
        final Set<TransferObjectType> foundTransferObjectTypes = new HashSet<>();
        addAggregatedTypes(transferObjectType, foundTransferObjectTypes);
        return foundTransferObjectTypes;
    }

    /**
     * Add aggregated transfer object types of the given transfer object type to the given set.
     *
     * @param transferObjectType type
     * @param foundTransferObjectTypes set of transfer object types
     */
    private static void addAggregatedTypes(final TransferObjectType type,
            final Set<TransferObjectType> foundTransferObjectTypes) {
        final Set<TransferObjectType> newTransferObjectTypes = type.getAllRelations().stream()
                .filter(r -> r.isAggregation())
                .map(r -> (TransferObjectType) r.getTarget())
                .filter(t -> !foundTransferObjectTypes.contains(t))
                .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        newTransferObjectTypes
                .forEach(t -> addAggregatedTypes(t, foundTransferObjectTypes));
    }

    /**
     * Get all transfer object types by each relation of an access point.
     *
     * @param accessPoint transfer object type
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
                addTransferObjectTypesExposedByAccessPoint((TransferObjectType) r.getTarget(), foundTransferObjectTypes);
                foundTransferObjectTypes.addAll(getAllSuperTypes(r.getTarget()).stream()
                        .filter(r2 -> r2 instanceof TransferObjectType)
                        .map(r2 -> (TransferObjectType) r2)
                        .collect(Collectors.toList()));
                foundRelations.put(r, foundTransferObjectTypes);
            });
            return foundRelations;
        }
    }

    /**
     * Get all exposed relations by each relation of an access point.
     *
     * @param accessPoint transfer object type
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
     *
     * @param accessPoint        transfer object type
     * @param transferObjectType transfer object type
     * @return set of relations which are possible edges of a path towards the transferObject from the accessPoint
     */
    public static Set<RelationFeature> getExposedRelationsFromAccessPointToTransferObjectType(final TransferObjectType accessPoint,
                                                                                              final TransferObjectType transferObjectType) {
        return getAllTransferObjectTypesExposedByAccessPointRelations(accessPoint).entrySet().stream()
                .filter(e -> e.getValue().contains(transferObjectType))
                .map(e -> e.getKey()).collect(Collectors.toSet());
    }

    /**
     * Get the set of all transfer object types that can be reached through one or more relations or through operation outputs from an access point
     *
     * @param accessPoint transfer object type
     * @return empty set if the accessPoint is not an accessPoint, otherwise the set of transfer object types exposed by the accessPoint through relations and operation outputs
     */
    public static Set<TransferObjectType> getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes(
            final TransferObjectType accessPoint) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptySet();
        } else {
            final Set<TransferObjectType> foundTransferObjectTypes = new HashSet<>();
            addExposedTransferObjectTypesIncludingOutputTypes(accessPoint, foundTransferObjectTypes);
            return foundTransferObjectTypes;
        }
    }

    /**
     * Add all transfer object types (that can be reached through one or more relations or through operation outputs from a given transfer object type) to the set foundTransferObjectTypes
     *
     * @param type                     transfer object type
     * @param foundTransferObjectTypes the set that collects the exposed transfer object types
     */
    private static void addExposedTransferObjectTypesIncludingOutputTypes(final TransferObjectType type,
                                                                          final Set<TransferObjectType> foundTransferObjectTypes) {

        final Set<TransferObjectType> newTransferObjectTypes =
                type.getAllRelations().stream()
                        .map(r -> (TransferObjectType) r.getTarget()).filter(t -> !foundTransferObjectTypes.contains(t))
                        .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        final Set<TransferObjectType> newOutputs = getAllOperations(type).stream()
                .filter(o -> o.getOutput() != null)
                .map(o -> (TransferObjectType) o.getOutput().getTarget()).filter(t -> !foundTransferObjectTypes.contains(t))
                .collect(Collectors.toSet());

        newTransferObjectTypes.addAll(newOutputs);

        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        newTransferObjectTypes.forEach(t -> addExposedTransferObjectTypesIncludingOutputTypes(t, foundTransferObjectTypes));

    }

    /**
     * Get the set of operations that are exposed by an accessPoint
     *
     * @param accessPoint transfer object type
     * @return set of operations exposed by an accessPoint
     */
    public static Set<Operation> getAllExposedOperationsFromAccessPoint(
            final TransferObjectType accessPoint) {
        Set<TransferObjectType> types = getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes(accessPoint);
        Set<Operation> operations = types.stream().flatMap(t -> getAllOperations(t).stream()).collect(Collectors.toSet());
        return operations;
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
    @SuppressWarnings("unchecked")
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
     * Get the given target is contained in the given transfer object / entity relation
     *
     * @param relation
     * @return
     */
    public static boolean isContainment(RelationFeature relation) {
        boolean containment = false;
        if (relation instanceof OneWayRelationMember) {
            if (relation.eContainer() instanceof EntityType) {
                containment = relation.isComposition();
            } else if (relation.eContainer() instanceof TransferObjectType) {
                containment = relation.getMemberType() == MemberType.MAPPED
                        && relation.getBinding().isComposition()
                        && ((TransferObjectType) relation.getTarget()).getMapping() != null;
            }
        }
        return containment;
    }

    /**
     * Get the relation partner when the relation is two way relation
     * or the mapped relation is two way relation.
     *
     * @param relation
     * @return
     */
    public static RelationFeature resolvePartner(RelationFeature relation) {
        RelationFeature entityPartner = null;
        if (relation instanceof TwoWayRelationMember) {
            entityPartner = ((TwoWayRelationMember) relation).getPartner();
        } else if (relation.getMemberType() == MemberType.MAPPED
                && relation.getBinding() instanceof TwoWayRelationMember) {
            entityPartner = ((TwoWayRelationMember) relation.getBinding()).getPartner();
        }
        return entityPartner;
    }

    /**
     * Check whether a relation is stored or mapping a stored relation
     *
     * @param relation
     * @return true if the relation is stored or its binding is stored, false otherwise
     */
    public static boolean isStored(RelationFeature relation) {
        return MemberType.STORED.equals(relation.getMemberType()) ||
                (MemberType.MAPPED.equals(relation.getMemberType()) && relation.getBinding() != null && MemberType.STORED.equals(relation.getBinding().getMemberType()));
    }

    /**
     * Check whether an attribute is stored or mapping a stored attribute
     *
     * @param attribute
     * @return true if the attribute is stored or its binding is stored, false otherwise
     */
    public static boolean isStored(DataMember attribute) {
        return attribute.getMemberType().equals(MemberType.STORED) ||
                (attribute.getMemberType().equals(MemberType.MAPPED) && attribute.getBinding() != null && ((DataMember) attribute.getBinding()).getMemberType().equals(MemberType.STORED));
    }

    public static Optional<TabularReferenceField> getTabularOfRelation(RelationFeatureReference relation) {
        return getAllContents(relation, TabularReferenceField.class).filter(table -> table.getRelationFeature().getMember().equals(relation)).findAny();
    }

    public static boolean isListSupported(ReferenceTypedElement referenceTypedElement) {
        return ((referenceTypedElement instanceof Access) && (referenceTypedElement.eContainer() instanceof ActorType) ||
                (referenceTypedElement instanceof RelationFeature)
                        && (MemberType.STORED.equals(((RelationFeature) referenceTypedElement).getMemberType()) ||
                        MemberType.DERIVED.equals(((RelationFeature) referenceTypedElement).getMemberType()) ||
                        MemberType.MAPPED.equals(((RelationFeature) referenceTypedElement).getMemberType())
                                && (MemberType.STORED.equals((((RelationFeature) referenceTypedElement).getBinding()).getMemberType()) ||
                                MemberType.DERIVED.equals((((RelationFeature) referenceTypedElement).getBinding()).getMemberType())
                        ))
                        && (referenceTypedElement.eContainer() instanceof TransferObjectType)
                        && ((TransferObjectType) referenceTypedElement.eContainer()).getMapping() != null)
                && (referenceTypedElement.getTarget() instanceof TransferObjectType) &&
                ((TransferObjectType) referenceTypedElement.getTarget()).getMapping() != null;
    }

    public static boolean isExportSupported(ReferenceTypedElement referenceTypedElement) {
        return referenceTypedElement.isExportable() && isListSupported(referenceTypedElement);
    }

    public static boolean isComposition(ReferenceTypedElement referenceTypedElement) {
        return (referenceTypedElement instanceof RelationFeature relationFeature)
                && (MemberType.STORED.equals(relationFeature.getMemberType()) && relationFeature.isComposition() ||
                MemberType.MAPPED.equals(relationFeature.getMemberType())
                        && relationFeature.getBinding() != null
                        && MemberType.STORED.equals(relationFeature.getBinding().getMemberType())
                        && relationFeature.getBinding().isComposition());
    }

    public static boolean isCreateSupported(ReferenceTypedElement referenceTypedElement) {
        int lower = referenceTypedElement.getLower();
        int upper = referenceTypedElement.getUpper();
        return ((referenceTypedElement instanceof Access) && (referenceTypedElement.eContainer() instanceof ActorType) ||
                (referenceTypedElement instanceof RelationFeature)
                        && isStored((RelationFeature) referenceTypedElement)
                        && (referenceTypedElement.eContainer() instanceof TransferObjectType)
                        && ((TransferObjectType) referenceTypedElement.eContainer()).getMapping() != null)
                && (referenceTypedElement.getTarget() instanceof TransferObjectType)
                && (lower < upper || (lower == 1 && lower == upper && !isComposition(referenceTypedElement) ) || upper == -1)
                && ((TransferObjectType) referenceTypedElement.getTarget()).getMapping() != null
                && (!GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS || referenceTypedElement.isCreateAllowed())
                && !referenceTypedElement.getTarget().isAbstract();
    }

    public static boolean isValidateCreateSupported(ReferenceTypedElement referenceTypedElement) {
        return isCreateSupported(referenceTypedElement);
    }

    public static boolean isRefreshSupported(TransferObjectType transferObjectType) {
        return transferObjectType.getMapping() != null;
    }

    public static boolean isUpdateSupported(TransferObjectType transferObjectType) {
        return transferObjectType.getMapping() != null &&
                (!GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS || getAllContents(transferObjectType, ReferenceTypedElement.class)
                        .anyMatch(r -> r.getTarget().getSelfAndAllSuperClasses().contains(transferObjectType)
                                && r.isUpdateAllowed()
                                && ((r instanceof StaticNavigation || r instanceof Access || r instanceof RelationFeature) ||
                                (r instanceof Parameter) && getAllContents(transferObjectType, Operation.class).anyMatch(o -> r.equals(o.getOutput())))
                        ));
    }

    public static boolean isValidateUpdateSupported(TransferObjectType transferObjectType) {
        return isUpdateSupported(transferObjectType);
    }

    public static boolean isDeleteSupported(TransferObjectType transferObjectType) {
        return transferObjectType.getMapping() != null &&
                (!GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS ||
                        getAllContents(transferObjectType, ReferenceTypedElement.class)
                        .anyMatch(r -> r.getTarget().getSelfAndAllSuperClasses().contains(transferObjectType)
                                && r.isDeleteAllowed()
                                && ((r instanceof StaticNavigation || r instanceof Access || r instanceof RelationFeature)
                                && (r.getLower() < r.getUpper() || r.getUpper() == -1) ||
                                (r instanceof Parameter) && getAllContents(transferObjectType, Operation.class).anyMatch(o -> r.equals(o.getOutput())))
                        ));
    }

    public static boolean isGetUploadTokenSupported(DataMember dataFeature) {
        if (dataFeature.eContainer() instanceof TransferObjectType) {
            return dataFeature.getDataType() instanceof BinaryType &&
                    (isUpdateSupported((TransferObjectType) dataFeature.eContainer()) || getAllContents(dataFeature, ReferenceTypedElement.class)
                            .anyMatch(r -> r.getTarget().getSelfAndAllSuperClasses().contains(dataFeature.eContainer()) &&
                                    isCreateSupported(r)) ||
                            isAggregatedByInputType((TransferObjectType) dataFeature.eContainer()))
                    && (MemberType.STORED.equals(dataFeature.getMemberType()) ||
                    MemberType.MAPPED.equals(dataFeature.getMemberType())
                            && dataFeature.getBinding() instanceof DataMember
                            && MemberType.STORED.equals(((DataMember) dataFeature.getBinding()).getMemberType()) ||
                    MemberType.TRANSIENT.equals(dataFeature.getMemberType()));
        } else {
            throw new IllegalStateException("Unsupported attribute type");
        }
    }

    public static boolean isSetReferenceSupported(RelationFeature relationFeature) {
        if (relationFeature.eContainer() instanceof TransferObjectType) {
            final boolean result = isUpdateSupported((TransferObjectType) relationFeature.eContainer())
                    && (MemberType.STORED.equals(relationFeature.getMemberType())
                            && !relationFeature.isComposition()
                            && !(relationFeature instanceof TwoWayRelationMember && ((TwoWayRelationMember) relationFeature).getPartner() != null
                                    && ((TwoWayRelationMember) relationFeature).getPartner().getLower() == ((TwoWayRelationMember) relationFeature).getPartner().getUpper()) ||
                    MemberType.MAPPED.equals(relationFeature.getMemberType())
                            && relationFeature.getBinding() != null
                            && MemberType.STORED.equals(relationFeature.getBinding().getMemberType())
                            && !relationFeature.getBinding().isComposition()
                            && !(relationFeature.getBinding() instanceof TwoWayRelationMember && ((TwoWayRelationMember) relationFeature.getBinding()).getPartner() != null
                                    && ((TwoWayRelationMember) relationFeature.getBinding()).getPartner().getLower() == ((TwoWayRelationMember) relationFeature.getBinding()).getPartner().getUpper()));
            return result;
        } else {
            throw new IllegalStateException("Unsupported reference type");
        }
    }

    public static boolean isUnsetReferenceSupported(RelationFeature relationFeature) {
        return isSetReferenceSupported(relationFeature)
                && relationFeature.getLower() == 0
                && relationFeature.getUpper() == 1;
    }

    public static boolean isAddReferenceSupported(RelationFeature relationFeature) {
        return isSetReferenceSupported(relationFeature)
                && relationFeature.getUpper() != 1
                && (relationFeature.getLower() < relationFeature.getUpper() || relationFeature.getUpper() == -1);
    }

    public static boolean isRemoveReferenceSupported(RelationFeature relationFeature) {
        return isSetReferenceSupported(relationFeature)
                && relationFeature.getUpper() != 1
                && (relationFeature.getLower() < relationFeature.getUpper() || relationFeature.getUpper() == -1);
    }

    public static boolean isGetRangeSupported(RelationFeature relationFeature) {
        if (relationFeature.eContainer() instanceof TransferObjectType) {
            return (isUpdateSupported((TransferObjectType) relationFeature.eContainer()) ||
                    getAllContents(relationFeature, ReferenceTypedElement.class)
                            .anyMatch(r -> r.getTarget().getSelfAndAllSuperClasses().contains(relationFeature.eContainer()) &&
                                    isCreateSupported(r)) ||
                    isAggregatedByInputType((TransferObjectType) relationFeature.eContainer()))
                    && (relationFeature.getRangeType().equals(RangeType.DERIVED)
                    && relationFeature.getRangeExpression() != null && !relationFeature.getRangeExpression().trim().isEmpty() ||
                    relationFeature.getRangeType().equals(RangeType.ANY)
                            && isExposedByHumanActorKind(relationFeature))
                    && (MemberType.STORED.equals(relationFeature.getMemberType())
                    && !relationFeature.isComposition() ||
                    MemberType.MAPPED.equals(relationFeature.getMemberType())
                            && relationFeature.getBinding() != null
                            && MemberType.STORED.equals(relationFeature.getBinding().getMemberType())
                            && !relationFeature.getBinding().isComposition() ||
                    MemberType.TRANSIENT.equals(relationFeature.getMemberType()))
                    && relationFeature.getTarget().isMapped();
        } else {
            throw new IllegalStateException("Unsupported reference type");
        }
    }

    public static boolean isGetRangeSupported(Parameter parameter) {
        if (parameter.eContainer() instanceof Operation && parameter.eContainer().eContainer() instanceof TransferObjectType) {
            return ((Operation) parameter.eContainer()).getInput() != null
                && ((Operation) parameter.eContainer()).getInput().equals(parameter)
                && parameter.getTarget().isMapped()
                && (parameter.getRangeType().equals(RangeType.DERIVED)
                        && parameter.getRangeExpression() != null && !parameter.getRangeExpression().trim().isEmpty() ||
                        parameter.getRangeType().equals(RangeType.ANY)
                                && isExposedByHumanActorKind((TransferObjectType)parameter.eContainer().eContainer()));
        } else {
            throw new IllegalStateException("Unsupported parameter type");
        }
    }

    public static boolean isGetTemplateSupported(TransferObjectType transferObjectType) {
            return getAllContents(transferObjectType, ReferenceTypedElement.class).anyMatch(r -> isCreateSupported(r) && r.getTarget().equals(transferObjectType)) ||
                    getAllContents(transferObjectType, Operation.class).filter(o -> o.getInput() != null).anyMatch(o -> o.getInput().getTarget().equals(transferObjectType));
    }

    public static Set<Container> getAllInnerFrameContainers(final Container container) {
        final Set<Container> found = new HashSet<>();
        addInnerFrameContainers(container, found);
        return found;
    }

    private static void addInnerFrameContainers(Container container, Set<Container> found) {
        final Set<Container> newContainers = container.getComponents().stream()
                .filter(c -> c instanceof Container)
                .map(c -> (Container) c)
                .filter(c -> ((Container) c).isFrame())
                .collect(Collectors.toSet());
        found.addAll(newContainers);
        newContainers.forEach(c -> addInnerFrameContainers(c, found));
    }

    public static Set<DataField> getAllDataFieldsOfContainer(final Container container) {
        final Set<DataField> dataFields = new HashSet<>();
        addDataFieldsOfContainer(container, dataFields);
        return dataFields;
    }

    private static void addDataFieldsOfContainer(Container container, Set<DataField> dataFields) {
        container.getComponents().stream().forEach(c -> {
            if (c instanceof Container) {
                addDataFieldsOfContainer((Container) c, dataFields);
            } else if (c instanceof DataField) {
                dataFields.add((DataField)c);
            }
        });
    }

    public static Set<ReferenceField> getAllReferenceFieldsOfContainer(final Container container) {
        final Set<ReferenceField> referenceFields = new HashSet<>();
        addReferenceFieldsOfContainer(container, referenceFields);
        return referenceFields;
    }

    private static void addReferenceFieldsOfContainer(Container container, Set<ReferenceField> referenceFields) {
        container.getComponents().stream().forEach(c -> {
            if (c instanceof Container) {
                addReferenceFieldsOfContainer((Container) c, referenceFields);
            } else if (c instanceof ReferenceField) {
                referenceFields.add((ReferenceField) c);
            }
        });
    }

    public static Set<OperationForm> getAllOperationFormsOfContainer(final Container container) {
        final Set<OperationForm> operationForms = new HashSet<>();
        addOperationFormsOfContainer(container, operationForms);
        return operationForms;
    }

    private static void addOperationFormsOfContainer(Container container, Set<OperationForm> operationForms) {
        container.getComponents().stream().forEach(c -> {
            if (c instanceof Container) {
                addOperationFormsOfContainer((Container) c, operationForms);
            } else if (c instanceof ActionGroup) {
            	operationForms.addAll(((ActionGroup) c).getActions());
            } else if (c instanceof OperationForm) {
                operationForms.add((OperationForm) c);
            }
        });
    }

    public static Set<Widget> getAllWidgetsOfContainer(final VisualElement container) {
        final Set<Widget> widgets = new HashSet<>();
        if (container instanceof Container) {
            addWidgetsOfContainer((Container) container, widgets);
            return widgets;
        } else {
        	return new HashSet<>();
        }
    }

    private static void addWidgetsOfContainer(Container container, Set<Widget> widgets) {
        container.getComponents().stream().forEach(c -> {
            if (c instanceof Container) {
                addWidgetsOfContainer((Container) c, widgets);
            } else if (c instanceof ActionGroup) {
            	widgets.addAll(((ActionGroup) c).getActions());
            } else if (c instanceof Widget) {
            	widgets.add((Widget) c);
            }
        });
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
    
	private static List<String> elementTypeOrderList = List.of(
    		ActorTypeImpl.class.getName(), 
			PackageImpl.class.getName(), 
    		EntityTypeImpl.class.getName(),
    		TransferObjectTypeImpl.class.getName());
    
    
    private static Comparator<NamespaceElement> packageAndClassComparator = (o1, o2) -> {

    	Integer o1type = elementTypeOrderList.indexOf(o1.getClass().getName());
    	if (o1type == -1) {
    		o1type = Integer.MAX_VALUE;
    	}
    	Integer o2type = elementTypeOrderList.indexOf(o2.getClass().getName());
    	if (o2type == -1) {
    		o2type = Integer.MAX_VALUE;
    	}
    	
    	int type = o1type.compareTo(o2type);
    	if (type != 0) {
    		return type;
    	}    	
		return o1.getName().compareTo(o2.getName());
	};
    
    public static void sortModelElements(Namespace element) {
    	    	
    	ECollections.<NamespaceElement>sort((EList<NamespaceElement>) element.getElements(), packageAndClassComparator);  	
    	element.getElements()
    		.stream()
    		.filter(e -> e instanceof Namespace)
    		.map(e -> (Namespace) e)
    		.forEach(e -> sortModelElements(e));
    }    


    public static void fixTransferUi(TransferObjectType self) {
        TransferObjectView objectView = self.getView();
        if (objectView == null) {
        	objectView = UiFactory.eINSTANCE.createTransferObjectView();
            objectView.setLayout(Layout.VERTICAL);
            self.setView(objectView);
            objectView.setName((self.getName() == null ? "" : self.getName() + "_") + "View_Edit");
            objectView.setLabel((self.getName() == null ? "" : self.getName() + " ") + "View / Edit");        	
        } else {
            objectView.setName((self.getName() == null ? "" : self.getName() + "_") + "View_Edit");
            objectView.setLabel((self.getName() == null ? "" : self.getName() + " ") + "View / Edit");        	
        }

        TransferObjectForm objectForm = self.getForm();
        if (objectForm == null) {
        	objectForm = UiFactory.eINSTANCE.createTransferObjectForm();
		    objectForm.setLayout(Layout.VERTICAL);
		    self.setForm(objectForm);
		    objectForm.setName((self.getName() == null ? "" : self.getName() + "_") + "Form");
		    objectForm.setLabel((self.getName() == null ? "" : self.getName() + " ") + "Form");        	
        } else {
		    objectForm.setName((self.getName() == null ? "" : self.getName() + "_") + "Form");
		    objectForm.setLabel((self.getName() == null ? "" : self.getName() + " ") + "Form");        	
        }

        TransferObjectTable objectTable = self.getTable();
        if (objectTable == null) {        		
	    	objectTable = UiFactory.eINSTANCE.createTransferObjectTable();
	        self.setTable(objectTable);
	        objectTable.setName((self.getName() == null ? "" : self.getName() + "_") + "Table");
	        objectTable.setLabel((self.getName() == null ? "" : self.getName() + " ") + "Table");
        } else {
	        objectTable.setName((self.getName() == null ? "" : self.getName() + "_") + "Table");
	        objectTable.setLabel((self.getName() == null ? "" : self.getName() + " ") + "Table");        	
        }
    }

    public static void fixModel(Model model) {
    	model.eResource().getAllContents().forEachRemaining(e -> {
    		if (e instanceof TransferObjectType) {
        		fixTransferUi((TransferObjectType) e);    			
    		}
    	});
    }
    

    private static Comparator<MemberType> memberTypeComparator = (o1, o2) -> {
    	if (o1 == o2) {
    		return 0;
    	} else if (o1 == MemberType.DERIVED) {
    		return 1;
    	} else if (o2 == MemberType.DERIVED) {
    		return -1;
    	} else {
    		return 0;
    	}
    };

    private static Comparator<OperationType> operationTypeComparator = (o1, o2) -> {
        if (o1 == o2) {
            return 0;
        } else if (o1 == OperationType.STATIC) {
            return 1;
        } else if (o2 == OperationType.STATIC) {
            return -1;
        } else {
            return 0;
        }
    };

    private static Comparator<DataFeature> classDataFeatureComparator = (o1, o2) -> {
    	int member = memberTypeComparator.compare(o1.getMember().getMemberType(), o2.getMember().getMemberType());
    	if (member != 0) {
    		return member;
    	}
		return o1.getMember().getName().compareTo(o2.getMember().getName());    	
	};

    private static Comparator<RelationFeature> classRelatationFeatureComparator = (o1, o2) -> {
    	int member = memberTypeComparator.compare(o1.getMember().getMemberType(), o2.getMember().getMemberType());
    	if (member != 0) {
    		return member;
    	}
		return o1.getMember().getName().compareTo(o2.getMember().getName());    	
    };

    private static Comparator<Operation> transferOperationComparator = (o1, o2) -> {
        int member = operationTypeComparator.compare(o1.getMember().getOperationType(), o2.getMember().getOperationType());
        if (member != 0) {
            return member;
        }
        return o1.getMember().getName().compareTo(o2.getMember().getName());
    };

    public static void sortClassFeatures(hu.blackbelt.judo.meta.esm.structure.Class clazz) {    	    	
    	EList<DataFeature> attributes = clazz.getAttributes();
    	ECollections.sort(attributes, classDataFeatureComparator);
    	
    	EList<RelationFeature> relations = clazz.getRelations();
    	ECollections.sort(relations, classRelatationFeatureComparator);

        if (clazz instanceof TransferObjectType) {
            EList<Operation> operations = ((TransferObjectType) clazz).getOperations();
            ECollections.sort(operations, transferOperationComparator);
        }
    }    

}
