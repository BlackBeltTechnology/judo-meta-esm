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
package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointFactory;
import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.accesspoint.impl.ActorTypeImpl;
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.measure.MeasureFactory;
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.impl.PackageImpl;
import hu.blackbelt.judo.meta.esm.operation.InheritedOperationReference;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationFactory;
import hu.blackbelt.judo.meta.esm.operation.OperationReference;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.StructureFactory;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.impl.EntityTypeImpl;
import hu.blackbelt.judo.meta.esm.structure.impl.TransferObjectTypeImpl;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.type.TypeFactory;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.AbstractColumnReference;
import hu.blackbelt.judo.meta.esm.ui.AbstractFilterReference;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Filter;
import hu.blackbelt.judo.meta.esm.ui.FilterOperationType;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.PerformableAction;
import hu.blackbelt.judo.meta.esm.ui.Placeholder;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.Stepper;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.UiFactory;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.esm.ui.Widget;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.Class;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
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
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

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
    public static String getNamespaceElementFQName(
        NamespaceElement namespaceElement
    ) {
        String fqName = namespaceElement.getName();
        EObject container = namespaceElement.eContainer();

        while (container instanceof Package) {
            fqName =
                ((Package) container).getName() + NAMESPACE_SEPARATOR + fqName;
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
        return (
            getNamespaceElementFQName(
                (NamespaceElement) operation.eContainer()
            ) +
            OPERATION_SEPARATOR +
            operation.getName()
        );
    }

    /**
     * Get the fully qualified name of a one way relation member
     *
     * @param relation one way relation member
     * @return fully qualified name of one way relation member
     */
    public static String getOneWayRelationFQName(
        OneWayRelationMember relation
    ) {
        return (
            getNamespaceElementFQName(
                (NamespaceElement) relation.eContainer()
            ) +
            FEATURE_SEPARATOR +
            relation.getName()
        );
    }

    /**
     * Get the fully qualified name of a two way relation member
     *
     * @param relation two way relation member
     * @return fully qualified name of a two way relation member
     */
    public static String getTwoWayRelationFQName(
        TwoWayRelationMember relation
    ) {
        return (
            getNamespaceElementFQName(
                (NamespaceElement) relation.eContainer()
            ) +
            FEATURE_SEPARATOR +
            relation.getName()
        );
    }

    /**
     * Get the fully qualified name of a data member
     *
     * @param attribute data member
     * @return fully qualified name of data member
     */
    public static String getDataMemberFQName(DataMember attribute) {
        return (
            getNamespaceElementFQName(
                (NamespaceElement) attribute.eContainer()
            ) +
            FEATURE_SEPARATOR +
            attribute.getName()
        );
    }

    /**
     * Get the fully qualified name of an access
     *
     * @param access access
     * @return fully qualified name of an access
     */
    public static String getAccessFQName(Access access) {
        return (
            getNamespaceElementFQName((NamespaceElement) access.eContainer()) +
            FEATURE_SEPARATOR +
            access.getName()
        );
    }

    /**
     * Get list of all super types of a given type. The given
     * type is included in case of circular references.
     *
     * @param type class
     * @return list of super types
     */
    public static EList<
        hu.blackbelt.judo.meta.esm.structure.Class
    > getAllSuperTypes(final hu.blackbelt.judo.meta.esm.structure.Class type) {
        final EList<
            hu.blackbelt.judo.meta.esm.structure.Class
        > foundSuperTypes = new UniqueEList<>();
        addSuperTypes(type, foundSuperTypes);
        return foundSuperTypes;
    }

    /**
     * Add super types of a given type recursively to a list.
     *
     * @param type            class
     * @param foundSuperTypes list that super types added to
     */
    private static void addSuperTypes(
        final hu.blackbelt.judo.meta.esm.structure.Class type,
        final EList<hu.blackbelt.judo.meta.esm.structure.Class> foundSuperTypes
    ) {
        final Set<hu.blackbelt.judo.meta.esm.structure.Class> newSuperTypes =
            type
                .getGeneralizations()
                .stream()
                .map(g -> (TransferObjectType) g.getTarget())
                .filter(s -> !foundSuperTypes.contains(s))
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
    public static EList<DataMember> getAllDataMembers(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        EList<DataMember> dataMembers = new UniqueEList<>();
        dataMembers.addAll(
            type
                .getAttributes()
                .stream()
                .filter(a -> a instanceof DataMember)
                .map(a -> (DataMember) a)
                .collect(Collectors.toSet())
        );
        dataMembers.addAll(
            getAllSuperTypes(type)
                .stream()
                .flatMap(e -> e.getAttributes().stream())
                .filter(a -> a instanceof DataMember)
                .map(a -> (DataMember) a)
                .collect(Collectors.toSet())
        );
        return dataMembers;
    }

    /**
     * Get list of all relation features of a given type, including inherited relation features.
     *
     * @param type class
     * @return list of own and inherited relation features
     */
    public static EList<RelationFeature> getAllRelationFeatures(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        EList<RelationFeature> relationFeatures = new UniqueEList<>();
        relationFeatures.addAll(type.getRelations());
        relationFeatures.addAll(
            getAllSuperTypes(type)
                .stream()
                .flatMap(e -> e.getRelations().stream())
                .collect(Collectors.toSet())
        );
        return relationFeatures;
    }

    /**
     * Get list of the names of all relation features and data members of a given type, including inherited features and members.
     *
     * @param type class
     * @return list of the names of own and inherited relation features and data members
     */
    public static List<String> getAllDataMemberAndRelationFeatureNames(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        return Stream.concat(
            getAllDataMembers(type).stream(),
            getAllRelationFeatures(type).stream()
        )
            .map(m -> m.getName())
            .collect(Collectors.toList());
    }

    /**
     * Get list of all one way relation members of a given type, including inherited one way relation members.
     *
     * @param type class
     * @return list of own and inherited one way relation members
     */
    public static EList<OneWayRelationMember> getAllOneWayRelationMembers(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        EList<OneWayRelationMember> oneWayRelationMembers = new UniqueEList<>();
        oneWayRelationMembers.addAll(
            type
                .getRelations()
                .stream()
                .filter(r -> r instanceof OneWayRelationMember)
                .map(r -> (OneWayRelationMember) r)
                .collect(Collectors.toSet())
        );

        oneWayRelationMembers.addAll(
            getAllSuperTypes(type)
                .stream()
                .flatMap(e -> e.getRelations().stream())
                .filter(r -> r instanceof OneWayRelationMember)
                .map(r -> (OneWayRelationMember) r)
                .collect(Collectors.toSet())
        );
        return oneWayRelationMembers;
    }

    /**
     * Get the set of the names of relations and attributes which are required members of an Entity Type, but not bound to corresponding relations and attributes of the mapping Transfer Object Type
     *
     * @param transferObject transfer object type
     * @return empty set if the transferObject is unmapped, set of the names of the unbound but required relations and attributes of the mapped Entity Type
     */
    public static Set<String> getUnboundRequiredFeaturesOfMappingTarget(
        final TransferObjectType transferObject
    ) {
        if (
            transferObject instanceof EntityType || !transferObject.isMapped()
        ) return new HashSet<String>();

        Stream<String> rNames = getAllRelationFeatures(
            transferObject.getMapping().getTarget()
        )
            .stream()
            .filter(
                r ->
                    r.getLower() > 0 &&
                    isStored(r) &&
                    (r.getDefaultExpression() == null ||
                        r.getDefaultExpression().trim().isEmpty())
            )
            .map(r -> r.getName());
        Stream<String> aNames = getAllDataMembers(
            transferObject.getMapping().getTarget()
        )
            .stream()
            .filter(
                a ->
                    a.isRequired() &&
                    isStored(a) &&
                    (a.getDefaultExpression() == null ||
                        a.getDefaultExpression().trim().isEmpty())
            )
            .map(r -> r.getName());

        Set<OneWayRelationMember> boundRelations = getAllOneWayRelationMembers(
            transferObject
        )
            .stream()
            .filter(
                r ->
                    MemberType.MAPPED.equals(r.getMemberType()) &&
                    ((r.getBinding().isComposition() && r.isAggregation()) ||
                        !r.getBinding().isComposition())
            )
            .collect(Collectors.toSet());
        Set<DataMember> boundAttributes = getAllDataMembers(transferObject)
            .stream()
            .filter(a -> a.getMemberType() == MemberType.MAPPED)
            .collect(Collectors.toSet());

        Set<String> names = Stream.concat(rNames, aNames).collect(
            Collectors.toSet()
        );

        names.removeIf(
            n ->
                boundRelations
                    .stream()
                    .anyMatch(
                        r ->
                            r.getBinding() != null &&
                            r.getBinding().getName().equalsIgnoreCase(n)
                    ) ||
                boundAttributes
                    .stream()
                    .anyMatch(
                        a ->
                            a.getBinding() != null &&
                            a.getBinding().getName().equalsIgnoreCase(n)
                    )
        );
        return names;
    }

    public static boolean isTargetOfRequiredRelation(
        final TransferObjectType transferObjectType
    ) {
        return getAllContents(
            transferObjectType,
            RelationFeature.class
        ).anyMatch(
            r -> r.getTarget().equals(transferObjectType) && r.getLower() > 0
        );
    }

    /**
     * Get set of all inherited attribute names of a given type.
     *
     * @param type class
     * @return set of the names of inherited attributes
     */
    public static Set<String> getInheritedAttributeNames(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        return getAllSuperTypes(type)
            .stream()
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
    public static Set<String> getInheritedRelationNames(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        return getAllSuperTypes(type)
            .stream()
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
    public static Set<String> getInheritedStaticOperationNames(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        return getAllSuperTypes(type)
            .stream()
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
    public static Set<String> getInheritedNonStaticOperationNames(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        return getAllSuperTypes(type)
            .stream()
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
    public static Set<String> getInheritedOperationNames(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        return getAllSuperTypes(type)
            .stream()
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
        return getAllSuperTypes(type)
            .stream()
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
    public static Set<String> getInheritedConstraintNames(
        final EntityType type
    ) {
        return getAllSuperTypes(type)
            .stream()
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
    public static Set<String> getInheritedNamedElementNamesWithoutOperations(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        if (type instanceof EntityType) return Stream.of(
            getInheritedAttributeNames(type),
            getInheritedRelationNames(type),
            getInheritedSequenceNames((EntityType) type),
            getInheritedConstraintNames((EntityType) type)
        )
            .flatMap(s -> s.stream())
            .collect(Collectors.toSet());
        else return Stream.of(
            getInheritedAttributeNames(type),
            getInheritedRelationNames(type)
        )
            .flatMap(s -> s.stream())
            .collect(Collectors.toSet());
    }

    /**
     * Get set of all inherited named element names including operation names of a given type.
     *
     * @param type type
     * @return set of the names of inherited named elements including operation names
     */
    public static Set<String> getInheritedNamedElementNamesWithOperations(
        final hu.blackbelt.judo.meta.esm.structure.Class type
    ) {
        if (type instanceof EntityType) return Stream.of(
            getInheritedAttributeNames(type),
            getInheritedRelationNames(type),
            getInheritedSequenceNames((EntityType) type),
            getInheritedConstraintNames((EntityType) type),
            getInheritedOperationNames(type)
        )
            .flatMap(s -> s.stream())
            .collect(Collectors.toSet());
        else return Stream.of(
            getInheritedAttributeNames(type),
            getInheritedRelationNames(type),
            getInheritedOperationNames(type)
        )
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
    public static EList<Operation> getInheritedNonAbstractOperationsByName(
        final hu.blackbelt.judo.meta.esm.structure.Class type,
        final String opName
    ) {
        EList<Operation> operations = new UniqueEList<>();

        type
            .getGeneralizations()
            .stream()
            .forEach(s -> {
                final Optional<Operation> operation = (
                    (TransferObjectType) s.getTarget()
                ).getOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getName().equalsIgnoreCase(opName) &&
                            (o
                                    .getOperationType()
                                    .equals(OperationType.INSTANCE) ||
                                o
                                    .getOperationType()
                                    .equals(OperationType.MAPPED))
                    )
                    .findAny();
                if (operation.isPresent()) operations.add(operation.get());
                else operations.addAll(
                    getInheritedNonAbstractOperationsByName(
                        s.getTarget(),
                        opName
                    )
                );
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
    public static EList<Operation> getInheritedAbstractOperationsByName(
        final hu.blackbelt.judo.meta.esm.structure.Class type,
        final String opName
    ) {
        EList<Operation> operations = new UniqueEList<>();

        type
            .getGeneralizations()
            .stream()
            .forEach(s -> {
                final Optional<Operation> operation = (
                    (TransferObjectType) s.getTarget()
                ).getOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getName().equalsIgnoreCase(opName) &&
                            o.getOperationType() == OperationType.ABSTRACT
                    )
                    .findAny();
                if (operation.isPresent()) operations.add(operation.get());
                else operations.addAll(
                    getInheritedAbstractOperationsByName(s.getTarget(), opName)
                );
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
    public static EList<Operation> getInheritedStaticOperationsByName(
        final hu.blackbelt.judo.meta.esm.structure.Class type,
        final String opName
    ) {
        EList<Operation> operations = new UniqueEList<>();

        type
            .getGeneralizations()
            .stream()
            .forEach(s -> {
                final Optional<Operation> operation = (
                    (TransferObjectType) s.getTarget()
                ).getOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getName().equalsIgnoreCase(opName) &&
                            o.getOperationType() == OperationType.STATIC
                    )
                    .findAny();
                if (operation.isPresent()) operations.add(operation.get());
                else operations.addAll(
                    getInheritedStaticOperationsByName(s.getTarget(), opName)
                );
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
    public static EList<Operation> getInheritedNonStaticOperationsByName(
        final hu.blackbelt.judo.meta.esm.structure.Class type,
        final String opName
    ) {
        EList<Operation> operations = new UniqueEList<>();

        type
            .getGeneralizations()
            .stream()
            .forEach(s -> {
                final Optional<Operation> operation = (
                    (TransferObjectType) s.getTarget()
                ).getOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getName().equalsIgnoreCase(opName) &&
                            o.getOperationType() != OperationType.STATIC
                    )
                    .findAny();
                if (operation.isPresent()) operations.add(operation.get());
                else operations.addAll(
                    getInheritedNonStaticOperationsByName(s.getTarget(), opName)
                );
            });
        return operations;
    }

    /**
     * Get list of the names of abstract operations which have no implementation
     *
     * @param entityType entity type
     * @return list of the names of abstract operations that have no implementation
     */
    public static List<String> getAllAbstractOperationsWithoutImplementation(
        final EntityType entityType
    ) {
        final List<String> nonAbstractOperations = getAllOperationsOfEntityType(
            entityType,
            false,
            true
        )
            .stream()
            .map(op -> op.getName())
            .collect(Collectors.toList());
        final List<String> abstractOperations = getAllOperationsOfEntityType(
            entityType,
            false,
            false
        )
            .stream()
            .map(op -> op.getName())
            .collect(Collectors.toList());
        return abstractOperations
            .stream()
            .filter(op -> !nonAbstractOperations.contains(op))
            .collect(Collectors.toList());
    }

    /**
     * Get list of the names of operations that are inherited from multiple bases and have no implementation.
     *
     * @param transferObjectType transfer object type
     * @return list of the names of operations that are inherited from multiple bases and have no implementation
     */
    public static List<
        String
    > getAllMultipleInheritedOperationsWithoutImplementation(
        final TransferObjectType transferObjectType
    ) {
        return getInheritedNonStaticOperationNames(transferObjectType)
            .stream()
            .filter(
                n ->
                    getInheritedNonStaticOperationsByName(
                            transferObjectType,
                            n
                        ).size() >
                        1 &&
                    !transferObjectType
                        .getOperations()
                        .stream()
                        .filter(
                            o ->
                                o.getName().equals(n) &&
                                !o
                                    .getOperationType()
                                    .equals(OperationType.STATIC)
                        )
                        .findAny()
                        .isPresent()
            )
            .collect(Collectors.toList());
    }

    /**
     * Add term measures of a given measure recursively to a list.
     *
     * @param measure measure
     * @param terms   list that term measures added to
     */
    private static void addTermMeasures(
        final Measure measure,
        final EList<Measure> terms
    ) {
        if (!measure.getTerms().isEmpty()) {
            terms.addAll(
                measure
                    .getTerms()
                    .stream()
                    .filter(m -> getMeasure(m.getUnit()).isPresent())
                    .map(m -> getMeasure(m.getUnit()).get())
                    .filter(m -> m.getTerms().isEmpty())
                    .collect(Collectors.toSet())
            );

            final Set<Measure> newDerivedTerms = measure
                .getTerms()
                .stream()
                .filter(m -> getMeasure(m.getUnit()).isPresent())
                .map(m -> getMeasure(m.getUnit()).get())
                .filter(m -> !terms.contains(m))
                .filter(m -> !m.getTerms().isEmpty())
                .collect(Collectors.toSet());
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
    public static EList<Operation> getAllOperationsOfEntityType(
        final EntityType entityType,
        final boolean staticOperation,
        final boolean withImplementation
    ) {
        final EList<Operation> newOperations = ECollections.asEList(
            entityType
                .getOperations()
                .stream()
                .filter(op ->
                    staticOperation
                        ? op.getOperationType() == OperationType.STATIC
                        : op.getOperationType() != OperationType.STATIC
                )
                .collect(Collectors.toList())
        );
        final EList<EntityType> visited = new BasicEList<>();
        visited.add(entityType);
        return collectAllOperationsOfSuperEntityTypes(
            entityType,
            newOperations,
            staticOperation,
            withImplementation,
            visited
        );
    }

    private static EList<Operation> collectAllOperationsOfSuperEntityTypes(
        final EntityType entityType,
        final EList<Operation> operationsCollected,
        final boolean staticOperation,
        final boolean withImplementation,
        final EList<EntityType> visited
    ) {
        final List<Operation> newOperations = entityType
            .getOperations()
            .stream()
            .filter(op ->
                staticOperation
                    ? op.getOperationType() == OperationType.STATIC
                    : op.getOperationType() != OperationType.STATIC
            )
            .filter(op ->
                withImplementation
                    ? op.getOperationType() != OperationType.ABSTRACT
                    : true
            )
            .filter(op ->
                !operationsCollected
                    .stream()
                    .anyMatch(oc -> Objects.equals(oc.getName(), op.getName()))
            )
            .collect(Collectors.toList());

        operationsCollected.addAll(newOperations);

        entityType
            .getGeneralizations()
            .stream()
            .map(c -> c.getTarget())
            .filter(c -> c instanceof EntityType)
            .map(c -> (EntityType) c)
            .forEach(superEntityType -> {
                if (!visited.contains(superEntityType)) {
                    visited.add(superEntityType);
                    collectAllOperationsOfSuperEntityTypes(
                        superEntityType,
                        operationsCollected,
                        staticOperation,
                        withImplementation,
                        visited
                    );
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
    public static EList<Operation> getAllOperationsOfTransferObjectType(
        final TransferObjectType transferObjectType,
        final boolean staticOperation,
        final boolean withImplementation
    ) {
        final EList<Operation> newOperations = ECollections.asEList(
            transferObjectType
                .getOperations()
                .stream()
                .filter(op ->
                    staticOperation
                        ? op.getOperationType() == OperationType.STATIC
                        : op.getOperationType() != OperationType.STATIC
                )
                .collect(Collectors.toList())
        );
        final EList<TransferObjectType> visited = new BasicEList<>();
        visited.add(transferObjectType);
        return collectAllOperationsOfSuperTransferObjectTypes(
            transferObjectType,
            newOperations,
            staticOperation,
            withImplementation,
            visited
        );
    }

    private static EList<
        Operation
    > collectAllOperationsOfSuperTransferObjectTypes(
        final TransferObjectType transferObjectType,
        final EList<Operation> operationsCollected,
        final boolean staticOperation,
        final boolean withImplementation,
        final EList<TransferObjectType> visited
    ) {
        final List<Operation> newOperations = transferObjectType
            .getOperations()
            .stream()
            .filter(op ->
                staticOperation
                    ? op.getOperationType() == OperationType.STATIC
                    : op.getOperationType() != OperationType.STATIC
            )
            .filter(op ->
                !operationsCollected
                    .stream()
                    .anyMatch(oc -> Objects.equals(oc.getName(), op.getName()))
            )
            .collect(Collectors.toList());

        operationsCollected.addAll(newOperations);

        transferObjectType
            .getGeneralizations()
            .stream()
            .map(c -> c.getTarget())
            .filter(c -> c instanceof TransferObjectType)
            .map(c -> (TransferObjectType) c)
            .forEach(superTransferObjectType -> {
                if (!visited.contains(superTransferObjectType)) {
                    visited.add(superTransferObjectType);
                    collectAllOperationsOfSuperTransferObjectTypes(
                        superTransferObjectType,
                        operationsCollected,
                        staticOperation,
                        withImplementation,
                        visited
                    );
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
    public static EList<Operation> getAllOperations(
        final TransferObjectType transferObjectType
    ) {
        final EList<Operation> operationsCollected = new BasicEList<>();
        operationsCollected.addAll(transferObjectType.getOperations());
        final EList<TransferObjectType> visited = new BasicEList<>();
        visited.add(transferObjectType);
        return collectInheritedOperations(
            transferObjectType,
            operationsCollected,
            visited
        );
    }

    private static EList<Operation> collectInheritedOperations(
        final TransferObjectType transferObjectType,
        final EList<Operation> operationsCollected,
        final EList<TransferObjectType> visited
    ) {
        final List<Operation> newOperations = transferObjectType
            .getOperations()
            .stream()
            .filter(op ->
                !operationsCollected
                    .stream()
                    .anyMatch(oc -> Objects.equals(oc.getName(), op.getName()))
            )
            .collect(Collectors.toList());
        operationsCollected.addAll(newOperations);

        transferObjectType
            .getGeneralizations()
            .stream()
            .map(c -> c.getTarget())
            .filter(c -> c instanceof TransferObjectType)
            .map(c -> (TransferObjectType) c)
            .forEach(superTransferObjectType -> {
                if (!visited.contains(superTransferObjectType)) {
                    visited.add(superTransferObjectType);
                    collectInheritedOperations(
                        superTransferObjectType,
                        operationsCollected,
                        visited
                    );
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
    public static Optional<Operation> getBoundOperationOfEntityTypeByName(
        final EntityType entityType,
        final String name
    ) {
        return getAllOperationsOfEntityType(entityType, false, true)
            .stream()
            .filter(op -> Objects.equals(name, op.getName()))
            .findAny();
    }

    /**
     * Find a bound operation of an transfer object type by name
     *
     * @param transferObjectType transfer object type
     * @param name               the name of the operation to be found
     * @return an operation named name if exists
     */
    public static Optional<
        Operation
    > getBoundOperationOfTransferObjectTypeByName(
        final TransferObjectType transferObjectType,
        final String name
    ) {
        return getAllOperationsOfTransferObjectType(
            transferObjectType,
            false,
            true
        )
            .stream()
            .filter(op -> Objects.equals(name, op.getName()))
            .findAny();
    }

    /**
     * Find a unbound operation of an transfer object type by name
     *
     * @param transferObjectType transfer object type
     * @param name               the name of the operation to be found
     * @return an operation named name if exists
     */
    public static Optional<
        Operation
    > getUnboundOperationOfTransferObjectTypeByName(
        final TransferObjectType transferObjectType,
        final String name
    ) {
        return getAllOperationsOfTransferObjectType(
            transferObjectType,
            true,
            true
        )
            .stream()
            .filter(op -> Objects.equals(name, op.getName()))
            .findAny();
    }

    /**
     * Find the binding of an operation
     *
     * @param transferObjectType transfer object type
     * @param transferOperation  the operation the binding of which is looked for
     * @return the binding of transferOperation if exists
     */
    public static Optional<Operation> resolveBindingOfOperation(
        final TransferObjectType transferObjectType,
        final Operation transferOperation
    ) {
        if (transferOperation.getOperationType() != OperationType.MAPPED) {
            return Optional.empty();
        } else if (transferObjectType.getMapping() != null) {
            return getAllOperationsOfEntityType(
                ((EntityType) transferObjectType.getMapping().getTarget()),
                false,
                false
            )
                .stream()
                .filter(op ->
                    Objects.equals(op.getName(), transferOperation.getBinding())
                )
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
    public static boolean bindingParametersAreCompatible(
        final TransferObjectType transferObjectType,
        final Operation transferOperation
    ) {
        Optional<Operation> op = resolveBindingOfOperation(
            transferObjectType,
            transferOperation
        );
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
    public static boolean parametersAreCompatible(
        final Operation op1,
        final Operation op2
    ) {
        if (op1.getInput() != null) {
            if (op2.getInput() == null) return false;
            if (
                !op1.getInput().getTarget().equals(op2.getInput().getTarget())
            ) return false;
            if (
                op1.getInput().getLower() != op2.getInput().getLower() ||
                op1.getInput().getUpper() != op2.getInput().getUpper()
            ) return false;
        } else if (op2.getInput() != null) return false;

        if (op1.getOutput() != null) {
            if (op2.getOutput() == null) return false;
            if (
                !op1.getOutput().getTarget().equals(op2.getOutput().getTarget())
            ) return false;
            if (
                op1.getOutput().getLower() != op2.getOutput().getLower() ||
                op1.getOutput().getUpper() != op2.getOutput().getUpper()
            ) return false;
        } else if (op2.getOutput() != null) return false;

        if (op1.getFaults().size() != op2.getFaults().size()) return false;
        else if (
            op1.getFaults().isEmpty() && op2.getFaults().isEmpty()
        ) return true;

        return (
            op1
                .getFaults()
                .stream()
                .allMatch(f ->
                    op2
                        .getFaults()
                        .stream()
                        .anyMatch(
                            f2 ->
                                f.getTarget().equals(f2.getTarget()) &&
                                f.getLower() == f2.getLower() &&
                                f.getUpper() == f2.getUpper()
                        )
                ) &&
            op2
                .getFaults()
                .stream()
                .allMatch(f ->
                    op1
                        .getFaults()
                        .stream()
                        .anyMatch(
                            f1 ->
                                f.getTarget().equals(f1.getTarget()) &&
                                f.getLower() == f1.getLower() &&
                                f.getUpper() == f1.getUpper()
                        )
                )
        );
    }

    /**
     * Get the set of all transfer object types that can be reached through one or more relations from an access point.
     * Uses cached computation for O(1) lookups after initial build.
     *
     * @param accessPoint transfer object type
     * @return empty set if the accessPoint is not an accessPoint, otherwise the set of transfer object types exposed by the accessPoint
     */
    public static Set<
        TransferObjectType
    > getAllExposedTransferObjectTypesFromAccessPoint(
        final TransferObjectType accessPoint
    ) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptySet();
        }
        EsmModelCache cache = EsmModelCache.getCache(accessPoint);
        if (cache != null) {
            return cache.getExposedTypesFromAccessPoint(accessPoint);
        }
        // Fallback to uncached implementation if not in a ResourceSet
        final Set<TransferObjectType> foundTransferObjectTypes =
            new HashSet<>();
        addTransferObjectTypesExposedByAccessPoint(
            accessPoint,
            foundTransferObjectTypes
        );
        return foundTransferObjectTypes;
    }

    /**
     * Adds the transfer object types exposed by type to the set foundTransferObjectTypes.
     *
     * @param type                     transfer object type
     * @param foundTransferObjectTypes the set that collects the exposed transfer object types
     */
    private static void addTransferObjectTypesExposedByAccessPoint(
        final TransferObjectType type,
        final Set<TransferObjectType> foundTransferObjectTypes
    ) {
        final Set<TransferObjectType> newTransferObjectTypes = type
            .getAllRelations()
            .stream()
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);
        newTransferObjectTypes.forEach(t ->
            addTransferObjectTypesExposedByAccessPoint(
                t,
                foundTransferObjectTypes
            )
        );
    }

    /**
     * Get the set of all transfer object types that can be reached through one or more relations or operations from a transfer object type.
     * Uses cached computation for O(1) lookups after initial build.
     *
     * @param transferObjectType transfer object type
     * @return a set that includes all transfer object types exposed by the given transfer object type
     */
    public static Set<
        TransferObjectType
    > getAllTransferObjectTypesExposedByTransferObjectType(
        final TransferObjectType transferObjectType
    ) {
        EsmModelCache cache = EsmModelCache.getCache(transferObjectType);
        if (cache != null) {
            return cache.getExposedTypesForTransferObject(transferObjectType);
        }
        // Fallback to uncached implementation if not in a ResourceSet
        final Set<TransferObjectType> foundTransferObjectTypes =
            new HashSet<>();
        addTransferObjectTypesExposedByTransferObjectType(
            transferObjectType,
            foundTransferObjectTypes
        );
        return foundTransferObjectTypes;
    }

    /**
     * Adds the transfer object types exposed by type to the set foundTransferObjectTypes.
     *
     * @param type                     transfer object type
     * @param foundTransferObjectTypes the set that collects the exposed transfer object types
     */
    private static void addTransferObjectTypesExposedByTransferObjectType(
        final TransferObjectType type,
        final Set<TransferObjectType> foundTransferObjectTypes
    ) {
        final Set<TransferObjectType> newTransferObjectTypes = type
            .getAllRelations()
            .stream()
            .filter(r ->
                !(!type.isMapped() &&
                    r.getRelationKind().equals(RelationKind.ASSOCIATION) &&
                    r.getMemberType().equals(MemberType.DERIVED))
            )
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        final Set<
            TransferObjectType
        > newTransferObjectTypesFromOperationsInput = type
            .getAllOperations()
            .stream()
            .filter(o -> o.getInput() != null)
            .map(o -> (TransferObjectType) o.getInput().getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());
        newTransferObjectTypes.addAll(
            newTransferObjectTypesFromOperationsInput
        );
        foundTransferObjectTypes.addAll(
            newTransferObjectTypesFromOperationsInput
        );

        final Set<
            TransferObjectType
        > newTransferObjectTypesFromOperationsOutput = type
            .getAllOperations()
            .stream()
            .filter(o -> o.getOutput() != null)
            .map(o -> (TransferObjectType) o.getOutput().getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());
        newTransferObjectTypes.addAll(
            newTransferObjectTypesFromOperationsOutput
        );
        foundTransferObjectTypes.addAll(
            newTransferObjectTypesFromOperationsOutput
        );

        newTransferObjectTypes.forEach(t ->
            addTransferObjectTypesExposedByTransferObjectType(
                t,
                foundTransferObjectTypes
            )
        );
    }

    /**
     * Get the set of relation features that are exposed by an accessPoint.
     * Uses cached computation for O(1) lookups after initial build.
     *
     * @param accessPoint transfer object type
     * @return set of relation features exposed by an accessPoint
     */
    public static Set<RelationFeature> getAllExposedRelationsFromAccessPoint(
        final TransferObjectType accessPoint
    ) {
        EsmModelCache cache = EsmModelCache.getCache(accessPoint);
        if (cache != null) {
            return cache.getExposedRelationsFromAccessPoint(accessPoint);
        }
        // Fallback to uncached implementation if not in a ResourceSet
        Set<TransferObjectType> types =
            getAllExposedTransferObjectTypesFromAccessPoint(accessPoint);
        Set<RelationFeature> relations = types
            .stream()
            .flatMap(r -> r.getAllRelations().stream())
            .collect(Collectors.toSet());
        return relations;
    }

    /**
     * Get the set of transfer object types that are the descendants of a given transfer object type
     *
     * @param transferObjectType transfer object type
     * @return set of transfer object types that are the descendants of transferObjectType
     */
    public static Set<TransferObjectType> getAllDescendantsOfTransferObjectType(
        final TransferObjectType transferObjectType
    ) {
        return getAllContents(transferObjectType, TransferObjectType.class)
            .filter(t -> getAllSuperTypes(t).contains(transferObjectType))
            .collect(Collectors.toSet());
    }

    /**
     * Check if a given transfer object type is used as an input type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is used as an input type
     */
    public static boolean isUiInputType(
        final TransferObjectType transferObjectType
    ) {
        return isExposedByHumanActorKind(transferObjectType)
            ? getAllContents(transferObjectType, Operation.class)
                  .filter(o -> o.getInput() != null)
                  .anyMatch(o ->
                      o.getInput().getTarget().equals(transferObjectType)
                  )
            : false;
    }

    /**
     * Check if a given transfer object type is used as an output type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is used as an output type
     */
    public static boolean isUiOutputType(
        final TransferObjectType transferObjectType
    ) {
        return isExposedByHumanActorKind(transferObjectType)
            ? getAllContents(transferObjectType, Operation.class)
                  .filter(o -> o.getOutput() != null)
                  .anyMatch(o ->
                      o.getOutput().getTarget().equals(transferObjectType)
                  )
            : false;
    }

    /**
     * Check if a given transfer object type is exposed by a HUMAN actor type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is exposed by a HUMAN actor
     */
    public static boolean isExposedByHumanActorKind(
        final TransferObjectType transferObjectType
    ) {
        return getAllActorTypesOfTransferObjectType(transferObjectType)
            .stream()
            .anyMatch(a -> a.getKind().equals(ActorKind.HUMAN));
    }

    /**
     * Check if a given transfer object type is exposed by a SYSTEM actor type
     *
     * @param transferObjectType transfer object type
     * @return true if transferObjectType is exposed by a SYSTEM actor
     */
    public static boolean isExposedBySystemActorKind(
        final TransferObjectType transferObjectType
    ) {
        return getAllActorTypesOfTransferObjectType(transferObjectType)
            .stream()
            .anyMatch(a -> a.getKind().equals(ActorKind.SYSTEM));
    }

    /**
     * Check if a relation feature's container or any of its sub classes is exposed by a SYSTEM actor type
     *
     * @param relationFeature relation feature
     * @return true if relation feature's container or any of its sub classes is exposed by a SYSTEM actor
     */
    public static boolean isExposedByHumanActorKind(
        final RelationFeature relationFeature
    ) {
        return (
            (TransferObjectType) relationFeature.eContainer()
        ).getSelfAndAllSubClasses()
            .stream()
            .anyMatch(t -> isExposedByHumanActorKind((TransferObjectType) t));
    }

    /**
     * Get the set of all transfer object types that can be reached from an actor type.
     * Uses cached computation for O(1) lookups after initial build.
     *
     * @param actorType actor type
     * @return set of all transfer object types that can be reached from an actor type
     */
    public static Set<
        TransferObjectType
    > getAllTransferObjectTypesExposedByActorType(final ActorType actorType) {
        EsmModelCache cache = EsmModelCache.getCache(actorType);
        if (cache != null) {
            return cache.getExposedTypesForActor(actorType);
        }
        // Fallback to uncached implementation if not in a ResourceSet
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
            .stream()
            .forEach(a -> {
                exposedTypes.add((TransferObjectType) a.getTarget());
                addTransferObjectTypesExposedByTransferObjectType(
                    (TransferObjectType) a.getTarget(),
                    exposedTypes
                );
            });
        return exposedTypes;
    }

    /**
     * Get the set of all actor types that expose a given transfer object type.
     * Uses cached reverse index for O(1) lookups after initial build.
     *
     * @param transferObjectType transfer object type
     * @return set of all actor types that expose a given transfer object type
     */
    public static Set<ActorType> getAllActorTypesOfTransferObjectType(
        final TransferObjectType transferObjectType
    ) {
        EsmModelCache cache = EsmModelCache.getCache(transferObjectType);
        if (cache != null) {
            return cache.getActorTypesForTransferObject(transferObjectType);
        }
        // Fallback to uncached implementation if not in a ResourceSet
        Set<ActorType> actorTypes = new HashSet<>();
        getAllContents(transferObjectType, ActorType.class).forEach(a -> {
            if (
                getAllTransferObjectTypesExposedByActorType(a).contains(
                    transferObjectType
                )
            ) {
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
    public static boolean isAggregatedByInputType(
        final TransferObjectType transferObjectType
    ) {
        return getAllContents(transferObjectType, Operation.class).anyMatch(
            o ->
                o.getInput() != null &&
                (getAllAggregatedTypes(
                        (TransferObjectType) o.getInput().getTarget()
                    ).contains(transferObjectType) ||
                    o
                        .getInput()
                        .getTarget()
                        .getSelfAndAllSuperClasses()
                        .contains(transferObjectType))
        );
    }

    /**
     * Get all transfer object types aggregated (recursively) by a given transfer object type.
     *
     * @param transferObjectType transfer object type
     * @return a set of transfer object types that are recursively aggregation by the given transfer object type
     */
    private static Set<TransferObjectType> getAllAggregatedTypes(
        TransferObjectType transferObjectType
    ) {
        final Set<TransferObjectType> foundTransferObjectTypes =
            new HashSet<>();
        addAggregatedTypes(transferObjectType, foundTransferObjectTypes);
        return foundTransferObjectTypes;
    }

    /**
     * Add aggregated transfer object types of the given transfer object type to the given set.
     *
     * @param type type
     * @param foundTransferObjectTypes set of transfer object types
     */
    private static void addAggregatedTypes(
        final TransferObjectType type,
        final Set<TransferObjectType> foundTransferObjectTypes
    ) {
        final Set<TransferObjectType> newTransferObjectTypes = type
            .getAllRelations()
            .stream()
            .filter(r -> r.isAggregation())
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        newTransferObjectTypes.forEach(t ->
            addAggregatedTypes(t, foundTransferObjectTypes)
        );
    }

    /**
     * Get all transfer object types by each relation of an access point.
     *
     * @param accessPoint transfer object type
     * @return a map with the access point's relations as keys which map to the set of transfer object types (as value)
     * available from the key relation feature (through one or more relations)
     */
    public static Map<
        RelationFeature,
        Set<TransferObjectType>
    > getAllTransferObjectTypesExposedByAccessPointRelations(
        final TransferObjectType accessPoint
    ) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptyMap();
        } else {
            final Map<RelationFeature, Set<TransferObjectType>> foundRelations =
                new HashMap<>();
            accessPoint
                .getRelations()
                .stream()
                .forEach(r -> {
                    final Set<TransferObjectType> foundTransferObjectTypes =
                        new HashSet<>();
                    foundTransferObjectTypes.add(
                        (TransferObjectType) r.getTarget()
                    );
                    addTransferObjectTypesExposedByAccessPoint(
                        (TransferObjectType) r.getTarget(),
                        foundTransferObjectTypes
                    );
                    foundTransferObjectTypes.addAll(
                        getAllSuperTypes(r.getTarget())
                            .stream()
                            .filter(r2 -> r2 instanceof TransferObjectType)
                            .map(r2 -> (TransferObjectType) r2)
                            .collect(Collectors.toList())
                    );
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
    public static Map<
        RelationFeature,
        Set<RelationFeature>
    > getAllRelationFeaturesExposedByAccessPointRelations(
        final TransferObjectType accessPoint
    ) {
        return getAllTransferObjectTypesExposedByAccessPointRelations(
            accessPoint
        )
            .entrySet()
            .stream()
            .collect(
                Collectors.toMap(
                    k -> k.getKey(),
                    v ->
                        v
                            .getValue()
                            .stream()
                            .flatMap(r -> r.getRelations().stream())
                            .filter(
                                r ->
                                    r.isValidMapping() &&
                                    r.getTarget().isMapped()
                            )
                            .collect(Collectors.toSet()),
                    (v1, v2) -> v1
                )
            );
    }

    /**
     * Get all accessPoint relation where the given transfer object is accessible.
     *
     * @param accessPoint        transfer object type
     * @param transferObjectType transfer object type
     * @return set of relations which are possible edges of a path towards the transferObject from the accessPoint
     */
    public static Set<
        RelationFeature
    > getExposedRelationsFromAccessPointToTransferObjectType(
        final TransferObjectType accessPoint,
        final TransferObjectType transferObjectType
    ) {
        return getAllTransferObjectTypesExposedByAccessPointRelations(
            accessPoint
        )
            .entrySet()
            .stream()
            .filter(e -> e.getValue().contains(transferObjectType))
            .map(e -> e.getKey())
            .collect(Collectors.toSet());
    }

    /**
     * Get the set of all transfer object types that can be reached through one or more relations or through operation outputs from an access point
     *
     * @param accessPoint transfer object type
     * @return empty set if the accessPoint is not an accessPoint, otherwise the set of transfer object types exposed by the accessPoint through relations and operation outputs
     */
    public static Set<
        TransferObjectType
    > getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes(
        final TransferObjectType accessPoint
    ) {
        if (!accessPoint.isAccesspoint()) {
            return Collections.emptySet();
        } else {
            final Set<TransferObjectType> foundTransferObjectTypes =
                new HashSet<>();
            addExposedTransferObjectTypesIncludingOutputTypes(
                accessPoint,
                foundTransferObjectTypes
            );
            return foundTransferObjectTypes;
        }
    }

    /**
     * Add all transfer object types (that can be reached through one or more relations or through operation outputs from a given transfer object type) to the set foundTransferObjectTypes
     *
     * @param type                     transfer object type
     * @param foundTransferObjectTypes the set that collects the exposed transfer object types
     */
    private static void addExposedTransferObjectTypesIncludingOutputTypes(
        final TransferObjectType type,
        final Set<TransferObjectType> foundTransferObjectTypes
    ) {
        final Set<TransferObjectType> newTransferObjectTypes = type
            .getAllRelations()
            .stream()
            .map(r -> (TransferObjectType) r.getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());
        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        final Set<TransferObjectType> newOutputs = getAllOperations(type)
            .stream()
            .filter(o -> o.getOutput() != null)
            .map(o -> (TransferObjectType) o.getOutput().getTarget())
            .filter(t -> !foundTransferObjectTypes.contains(t))
            .collect(Collectors.toSet());

        newTransferObjectTypes.addAll(newOutputs);

        foundTransferObjectTypes.addAll(newTransferObjectTypes);

        newTransferObjectTypes.forEach(t ->
            addExposedTransferObjectTypesIncludingOutputTypes(
                t,
                foundTransferObjectTypes
            )
        );
    }

    /**
     * Get the set of operations that are exposed by an accessPoint.
     * Uses cached computation for O(1) lookups after initial build.
     *
     * @param accessPoint transfer object type
     * @return set of operations exposed by an accessPoint
     */
    public static Set<Operation> getAllExposedOperationsFromAccessPoint(
        final TransferObjectType accessPoint
    ) {
        EsmModelCache cache = EsmModelCache.getCache(accessPoint);
        if (cache != null) {
            return cache.getExposedOperationsFromAccessPoint(accessPoint);
        }
        // Fallback to uncached implementation if not in a ResourceSet
        Set<TransferObjectType> types =
            getAllExposedTransferObjectTypesFromAccessPointIncludingOutputTypes(
                accessPoint
            );
        Set<Operation> operations = types
            .stream()
            .flatMap(t -> getAllOperations(t).stream())
            .collect(Collectors.toSet());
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
        return getAllContents(unit, Measure.class)
            .filter(m -> m.getUnits().contains(unit))
            .findAny();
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
    public static Optional<Rate> getRate(
        final DurationUnit durationUnit,
        final DurationType durationType
    ) {
        return getAllContents(durationUnit, DurationUnit.class)
            .filter(u -> u.getUnitType() == durationType)
            .map(u ->
                new Rate(
                    durationUnit.getRateDividend() * u.getRateDivisor(),
                    u.getRateDividend() * durationUnit.getRateDivisor()
                )
            )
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
    public static <T> Stream<T> getAllContents(
        final EObject eObject,
        final Class<T> clazz
    ) {
        if (eObject.eResource() == null) {
            throw new IllegalStateException(
                "No object added to resource - " + eObject.eClass().toString()
            );
        }
        final ResourceSet resourceSet = eObject.eResource().getResourceSet();
        if (resourceSet == null) {
            throw new IllegalStateException("No resource in resourceset");
        }
        return EsmModelCache.getAllContentsForType(eObject, clazz).stream();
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
                containment =
                    relation.getMemberType() == MemberType.MAPPED &&
                    relation.getBinding().isComposition() &&
                    ((TransferObjectType) relation.getTarget()).getMapping() !=
                    null;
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
        } else if (
            relation.getMemberType() == MemberType.MAPPED &&
            relation.getBinding() instanceof TwoWayRelationMember
        ) {
            entityPartner = (
                (TwoWayRelationMember) relation.getBinding()
            ).getPartner();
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
        return (
            MemberType.STORED.equals(relation.getMemberType()) ||
            (MemberType.MAPPED.equals(relation.getMemberType()) &&
                relation.getBinding() != null &&
                MemberType.STORED.equals(relation.getBinding().getMemberType()))
        );
    }

    /**
     * Check whether an attribute is stored or mapping a stored attribute
     *
     * @param attribute
     * @return true if the attribute is stored or its binding is stored, false otherwise
     */
    public static boolean isStored(DataMember attribute) {
        return (
            attribute.getMemberType().equals(MemberType.STORED) ||
            (attribute.getMemberType().equals(MemberType.MAPPED) &&
                attribute.getBinding() != null &&
                ((DataMember) attribute.getBinding()).getMemberType().equals(
                    MemberType.STORED
                ))
        );
    }

    public static Optional<TabularReferenceField> getTabularOfRelation(
        RelationFeatureReference relation
    ) {
        return getAllContents(relation, TabularReferenceField.class)
            .filter(table ->
                table.getRelationFeature().getMember().equals(relation)
            )
            .findAny();
    }

    public static boolean isListSupported(
        ReferenceTypedElement referenceTypedElement
    ) {
        return (
            (((referenceTypedElement instanceof Access) &&
                    (referenceTypedElement.eContainer() instanceof
                            ActorType)) ||
                ((referenceTypedElement instanceof RelationFeature) &&
                    (MemberType.STORED.equals(
                            (
                                (RelationFeature) referenceTypedElement
                            ).getMemberType()
                        ) ||
                        MemberType.DERIVED.equals(
                            (
                                (RelationFeature) referenceTypedElement
                            ).getMemberType()
                        ) ||
                        (MemberType.MAPPED.equals(
                                (
                                    (RelationFeature) referenceTypedElement
                                ).getMemberType()
                            ) &&
                            (MemberType.STORED.equals(
                                    (
                                        (
                                            (RelationFeature) referenceTypedElement
                                        ).getBinding()
                                    ).getMemberType()
                                ) ||
                                MemberType.DERIVED.equals(
                                    (
                                        (
                                            (RelationFeature) referenceTypedElement
                                        ).getBinding()
                                    ).getMemberType()
                                )))) &&
                    (referenceTypedElement.eContainer() instanceof
                            TransferObjectType) &&
                    (
                        (TransferObjectType) referenceTypedElement.eContainer()
                    ).getMapping() !=
                    null)) &&
            (referenceTypedElement.getTarget() instanceof TransferObjectType) &&
            (
                (TransferObjectType) referenceTypedElement.getTarget()
            ).getMapping() !=
            null
        );
    }

    public static boolean isExportSupported(
        ReferenceTypedElement referenceTypedElement
    ) {
        return (
            referenceTypedElement.isExportable() &&
            isListSupported(referenceTypedElement)
        );
    }

    public static boolean isComposition(
        ReferenceTypedElement referenceTypedElement
    ) {
        return (
            (referenceTypedElement instanceof
                    RelationFeature relationFeature) &&
            ((MemberType.STORED.equals(relationFeature.getMemberType()) &&
                    relationFeature.isComposition()) ||
                (MemberType.MAPPED.equals(relationFeature.getMemberType()) &&
                    relationFeature.getBinding() != null &&
                    MemberType.STORED.equals(
                        relationFeature.getBinding().getMemberType()
                    ) &&
                    relationFeature.getBinding().isComposition()))
        );
    }

    public static boolean isCreateSupported(
        ReferenceTypedElement referenceTypedElement
    ) {
        int lower = referenceTypedElement.getLower();
        int upper = referenceTypedElement.getUpper();
        return (
            (((referenceTypedElement instanceof Access) &&
                    (referenceTypedElement.eContainer() instanceof
                            ActorType)) ||
                ((referenceTypedElement instanceof RelationFeature) &&
                    isStored((RelationFeature) referenceTypedElement) &&
                    (referenceTypedElement.eContainer() instanceof
                            TransferObjectType) &&
                    (
                        (TransferObjectType) referenceTypedElement.eContainer()
                    ).getMapping() !=
                    null)) &&
            (referenceTypedElement.getTarget() instanceof TransferObjectType) &&
            (lower < upper ||
                (lower == 1 &&
                    lower == upper &&
                    !isComposition(referenceTypedElement)) ||
                upper == -1) &&
            (
                (TransferObjectType) referenceTypedElement.getTarget()
            ).getMapping() !=
            null &&
            (!GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS ||
                referenceTypedElement.isCreateAllowed()) &&
            !referenceTypedElement.getTarget().isAbstract()
        );
    }

    public static boolean isValidateCreateSupported(
        ReferenceTypedElement referenceTypedElement
    ) {
        return isCreateSupported(referenceTypedElement);
    }

    public static boolean isRefreshSupported(
        TransferObjectType transferObjectType
    ) {
        return transferObjectType.getMapping() != null;
    }

    public static boolean isUpdateSupported(
        TransferObjectType transferObjectType
    ) {
        return (
            transferObjectType.getMapping() != null &&
            (!GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS ||
                getAllContents(
                    transferObjectType,
                    ReferenceTypedElement.class
                ).anyMatch(
                    r ->
                        r
                            .getTarget()
                            .getSelfAndAllSuperClasses()
                            .contains(transferObjectType) &&
                        r.isUpdateAllowed() &&
                        ((r instanceof StaticNavigation ||
                                r instanceof Access ||
                                r instanceof RelationFeature) ||
                            ((r instanceof Parameter) &&
                                getAllContents(
                                    transferObjectType,
                                    Operation.class
                                ).anyMatch(o -> r.equals(o.getOutput()))))
                ))
        );
    }

    public static boolean isValidateUpdateSupported(
        TransferObjectType transferObjectType
    ) {
        return isUpdateSupported(transferObjectType);
    }

    public static boolean isDeleteSupported(
        TransferObjectType transferObjectType
    ) {
        return (
            transferObjectType.getMapping() != null &&
            (!GENERATE_CRUD_OPERATIONS_BASED_ON_FLAGS ||
                getAllContents(
                    transferObjectType,
                    ReferenceTypedElement.class
                ).anyMatch(
                    r ->
                        r
                            .getTarget()
                            .getSelfAndAllSuperClasses()
                            .contains(transferObjectType) &&
                        r.isDeleteAllowed() &&
                        (((r instanceof StaticNavigation ||
                                    r instanceof Access ||
                                    r instanceof RelationFeature) &&
                                (r.getLower() < r.getUpper() ||
                                    r.getUpper() == -1)) ||
                            ((r instanceof Parameter) &&
                                getAllContents(
                                    transferObjectType,
                                    Operation.class
                                ).anyMatch(o -> r.equals(o.getOutput()))))
                ))
        );
    }

    public static boolean isGetUploadTokenSupported(DataMember dataFeature) {
        if (dataFeature.eContainer() instanceof TransferObjectType) {
            return (
                dataFeature.getDataType() instanceof BinaryType &&
                (isUpdateSupported(
                        (TransferObjectType) dataFeature.eContainer()
                    ) ||
                    getAllContents(
                        dataFeature,
                        ReferenceTypedElement.class
                    ).anyMatch(
                        r ->
                            r
                                .getTarget()
                                .getSelfAndAllSuperClasses()
                                .contains(dataFeature.eContainer()) &&
                            isCreateSupported(r)
                    ) ||
                    isAggregatedByInputType(
                        (TransferObjectType) dataFeature.eContainer()
                    )) &&
                (MemberType.STORED.equals(dataFeature.getMemberType()) ||
                    (MemberType.MAPPED.equals(dataFeature.getMemberType()) &&
                        dataFeature.getBinding() instanceof DataMember &&
                        MemberType.STORED.equals(
                            (
                                (DataMember) dataFeature.getBinding()
                            ).getMemberType()
                        )) ||
                    MemberType.TRANSIENT.equals(dataFeature.getMemberType()))
            );
        } else {
            throw new IllegalStateException("Unsupported attribute type");
        }
    }

    public static boolean isSetReferenceSupported(
        RelationFeature relationFeature
    ) {
        if (relationFeature.eContainer() instanceof TransferObjectType) {
            final boolean result =
                isUpdateSupported(
                    (TransferObjectType) relationFeature.eContainer()
                ) &&
                ((MemberType.STORED.equals(relationFeature.getMemberType()) &&
                        !relationFeature.isComposition() &&
                        !(relationFeature instanceof TwoWayRelationMember &&
                            (
                                (TwoWayRelationMember) relationFeature
                            ).getPartner() !=
                            null &&
                            (
                                (TwoWayRelationMember) relationFeature
                            ).getPartner().getLower() ==
                            (
                                (TwoWayRelationMember) relationFeature
                            ).getPartner().getUpper())) ||
                    (MemberType.MAPPED.equals(
                            relationFeature.getMemberType()
                        ) &&
                        relationFeature.getBinding() != null &&
                        MemberType.STORED.equals(
                            relationFeature.getBinding().getMemberType()
                        ) &&
                        !relationFeature.getBinding().isComposition() &&
                        !(relationFeature.getBinding() instanceof
                                TwoWayRelationMember &&
                            (
                                (TwoWayRelationMember) relationFeature.getBinding()
                            ).getPartner() !=
                            null &&
                            (
                                (TwoWayRelationMember) relationFeature.getBinding()
                            ).getPartner().getLower() ==
                            (
                                (TwoWayRelationMember) relationFeature.getBinding()
                            ).getPartner().getUpper())));
            return result;
        } else {
            throw new IllegalStateException("Unsupported reference type");
        }
    }

    public static boolean isUnsetReferenceSupported(
        RelationFeature relationFeature
    ) {
        return (
            isSetReferenceSupported(relationFeature) &&
            relationFeature.getLower() == 0 &&
            relationFeature.getUpper() == 1
        );
    }

    public static boolean isAddReferenceSupported(
        RelationFeature relationFeature
    ) {
        return (
            isSetReferenceSupported(relationFeature) &&
            relationFeature.getUpper() != 1 &&
            (relationFeature.getLower() < relationFeature.getUpper() ||
                relationFeature.getUpper() == -1)
        );
    }

    public static boolean isRemoveReferenceSupported(
        RelationFeature relationFeature
    ) {
        return (
            isSetReferenceSupported(relationFeature) &&
            relationFeature.getUpper() != 1 &&
            (relationFeature.getLower() < relationFeature.getUpper() ||
                relationFeature.getUpper() == -1)
        );
    }

    public static boolean isGetRangeSupported(RelationFeature relationFeature) {
        if (relationFeature.eContainer() instanceof TransferObjectType) {
            return (
                (isUpdateSupported(
                        (TransferObjectType) relationFeature.eContainer()
                    ) ||
                    getAllContents(
                        relationFeature,
                        ReferenceTypedElement.class
                    ).anyMatch(
                        r ->
                            r
                                .getTarget()
                                .getSelfAndAllSuperClasses()
                                .contains(relationFeature.eContainer()) &&
                            isCreateSupported(r)
                    ) ||
                    isAggregatedByInputType(
                        (TransferObjectType) relationFeature.eContainer()
                    )) &&
                ((relationFeature.getRangeType().equals(RangeType.DERIVED) &&
                        relationFeature.getRangeExpression() != null &&
                        !relationFeature
                            .getRangeExpression()
                            .trim()
                            .isEmpty()) ||
                    (relationFeature.getRangeType().equals(RangeType.ANY) &&
                        isExposedByHumanActorKind(relationFeature))) &&
                ((MemberType.STORED.equals(relationFeature.getMemberType()) &&
                        !relationFeature.isComposition()) ||
                    (MemberType.MAPPED.equals(
                            relationFeature.getMemberType()
                        ) &&
                        relationFeature.getBinding() != null &&
                        MemberType.STORED.equals(
                            relationFeature.getBinding().getMemberType()
                        ) &&
                        !relationFeature.getBinding().isComposition()) ||
                    MemberType.TRANSIENT.equals(
                        relationFeature.getMemberType()
                    )) &&
                relationFeature.getTarget().isMapped()
            );
        } else {
            throw new IllegalStateException("Unsupported reference type");
        }
    }

    public static boolean isGetRangeSupported(Parameter parameter) {
        if (
            parameter.eContainer() instanceof Operation &&
            parameter.eContainer().eContainer() instanceof TransferObjectType
        ) {
            return (
                ((Operation) parameter.eContainer()).getInput() != null &&
                ((Operation) parameter.eContainer()).getInput().equals(
                    parameter
                ) &&
                parameter.getTarget().isMapped() &&
                ((parameter.getRangeType().equals(RangeType.DERIVED) &&
                        parameter.getRangeExpression() != null &&
                        !parameter.getRangeExpression().trim().isEmpty()) ||
                    (parameter.getRangeType().equals(RangeType.ANY) &&
                        isExposedByHumanActorKind(
                            (TransferObjectType) parameter
                                .eContainer()
                                .eContainer()
                        )))
            );
        } else {
            throw new IllegalStateException("Unsupported parameter type");
        }
    }

    public static boolean isGetTemplateSupported(
        TransferObjectType transferObjectType
    ) {
        return (
            getAllContents(
                transferObjectType,
                ReferenceTypedElement.class
            ).anyMatch(
                r ->
                    isCreateSupported(r) &&
                    r.getTarget().equals(transferObjectType)
            ) ||
            getAllContents(transferObjectType, Operation.class)
                .filter(o -> o.getInput() != null)
                .anyMatch(o ->
                    o.getInput().getTarget().equals(transferObjectType)
                )
        );
    }

    public static Set<Container> getAllInnerFrameContainers(
        final Container container
    ) {
        final Set<Container> found = new HashSet<>();
        addInnerFrameContainers(container, found);
        return found;
    }

    private static void addInnerFrameContainers(
        Container container,
        Set<Container> found
    ) {
        final Set<Container> newContainers = container
            .getComponents()
            .stream()
            .filter(c -> c instanceof Container)
            .map(c -> (Container) c)
            .filter(c -> ((Container) c).isFrame())
            .collect(Collectors.toSet());
        found.addAll(newContainers);
        newContainers.forEach(c -> addInnerFrameContainers(c, found));
    }

    public static Set<DataField> getAllDataFieldsOfContainer(
        final Container container
    ) {
        final Set<DataField> dataFields = new HashSet<>();
        addDataFieldsOfContainer(container, dataFields);
        return dataFields;
    }

    private static void addDataFieldsOfContainer(
        Container container,
        Set<DataField> dataFields
    ) {
        container
            .getComponents()
            .stream()
            .forEach(c -> {
                if (c instanceof Container) {
                    addDataFieldsOfContainer((Container) c, dataFields);
                } else if (c instanceof DataField) {
                    dataFields.add((DataField) c);
                }
            });
    }

    public static Set<ReferenceField> getAllReferenceFieldsOfContainer(
        final Container container
    ) {
        final Set<ReferenceField> referenceFields = new HashSet<>();
        addReferenceFieldsOfContainer(container, referenceFields);
        return referenceFields;
    }

    private static void addReferenceFieldsOfContainer(
        Container container,
        Set<ReferenceField> referenceFields
    ) {
        container
            .getComponents()
            .stream()
            .forEach(c -> {
                if (c instanceof Container) {
                    addReferenceFieldsOfContainer(
                        (Container) c,
                        referenceFields
                    );
                } else if (c instanceof ReferenceField) {
                    referenceFields.add((ReferenceField) c);
                }
            });
    }

    public static Set<OperationForm> getAllOperationFormsOfContainer(
        final Container container
    ) {
        final Set<OperationForm> operationForms = new HashSet<>();
        addOperationFormsOfContainer(container, operationForms);
        return operationForms;
    }

    private static void addOperationFormsOfContainer(
        Container container,
        Set<OperationForm> operationForms
    ) {
        container
            .getComponents()
            .stream()
            .forEach(c -> {
                if (c instanceof Container) {
                    addOperationFormsOfContainer((Container) c, operationForms);
                } else if (c instanceof ActionGroup) {
                    ((ActionGroup) c).getActions()
                        .stream()
                        .filter(a -> a instanceof OperationForm)
                        .map(a -> (OperationForm) a)
                        .forEach(operationForms::add);
                } else if (c instanceof OperationForm) {
                    operationForms.add((OperationForm) c);
                }
            });
    }

    public static Set<Widget> getAllWidgetsOfContainer(
        final VisualElement container
    ) {
        final Set<Widget> widgets = new HashSet<>();
        if (container instanceof Container) {
            addWidgetsOfContainer((Container) container, widgets);
            return widgets;
        } else {
            return new HashSet<>();
        }
    }

    private static void addWidgetsOfContainer(
        Container container,
        Set<Widget> widgets
    ) {
        container
            .getComponents()
            .stream()
            .forEach(c -> {
                if (c instanceof Container) {
                    addWidgetsOfContainer((Container) c, widgets);
                } else if (c instanceof ActionGroup) {
                    ((ActionGroup) c).getActions()
                        .stream()
                        .filter(a -> a instanceof Widget)
                        .map(a -> (Widget) a)
                        .forEach(widgets::add);
                } else if (c instanceof Widget) {
                    widgets.add((Widget) c);
                }
            });
    }

    public static Set<ActionGroup> getAllActionGroupsOfContainer(
        final VisualElement container
    ) {
        final Set<ActionGroup> actionGroups = new HashSet<>();
        if (container instanceof Container) {
            addActionGroupsOfContainer((Container) container, actionGroups);
        }
        return actionGroups;
    }

    private static void addActionGroupsOfContainer(
        Container container,
        Set<ActionGroup> actionGroups
    ) {
        container
            .getComponents()
            .stream()
            .forEach(c -> {
                if (c instanceof Container) {
                    addActionGroupsOfContainer((Container) c, actionGroups);
                } else if (c instanceof ActionGroup) {
                    actionGroups.add((ActionGroup) c);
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
        TransferObjectTypeImpl.class.getName()
    );

    private static Comparator<NamespaceElement> packageAndClassComparator = (
        o1,
        o2
    ) -> {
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
        ECollections.<NamespaceElement>sort(
            (EList<NamespaceElement>) element.getElements(),
            packageAndClassComparator
        );
        element
            .getElements()
            .stream()
            .filter(e -> e instanceof Namespace)
            .map(e -> (Namespace) e)
            .forEach(e -> sortModelElements(e));
    }

    public static TransferObjectView addView(TransferObjectType self) {
        TransferObjectView objectView = self.getView();
        if (objectView != null) {
            return objectView;
        }
        objectView = UiFactory.eINSTANCE.createTransferObjectView();
        objectView.setLayout(Layout.VERTICAL);
        self.setView(objectView);
        objectView.setName(
            (self.getName() == null ? "" : self.getName() + "_") +
                "View_Edit"
        );
        objectView.setLabel(
            (self.getName() == null ? "" : self.getName() + " ") +
                "View / Edit"
        );
        return objectView;
    }

    public static TransferObjectForm addForm(TransferObjectType self) {
        TransferObjectForm objectForm = self.getForm();
        if (objectForm != null) {
            return objectForm;
        }
        objectForm = UiFactory.eINSTANCE.createTransferObjectForm();
        objectForm.setLayout(Layout.VERTICAL);
        self.setForm(objectForm);
        objectForm.setName(
            (self.getName() == null ? "" : self.getName() + "_") + "Form"
        );
        objectForm.setLabel(
            (self.getName() == null ? "" : self.getName() + " ") + "Form"
        );
        return objectForm;
    }

    public static TransferObjectTable addTable(TransferObjectType self) {
        TransferObjectTable objectTable = self.getTable();
        if (objectTable != null) {
            return objectTable;
        }
        objectTable = UiFactory.eINSTANCE.createTransferObjectTable();
        self.setTable(objectTable);
        objectTable.setName(
            (self.getName() == null ? "" : self.getName() + "_") + "Table"
        );
        objectTable.setLabel(
            (self.getName() == null ? "" : self.getName() + " ") + "Table"
        );
        return objectTable;
    }

    public static void addAllPages(TransferObjectType self) {
        addView(self);
        addForm(self);
        addTable(self);
    }

    public static void fixTransferUi(TransferObjectType self) {
        TransferObjectView objectView = addView(self);
        objectView.setName(
            (self.getName() == null ? "" : self.getName() + "_") +
                "View_Edit"
        );
        objectView.setLabel(
            (self.getName() == null ? "" : self.getName() + " ") +
                "View / Edit"
        );

        TransferObjectForm objectForm = addForm(self);
        objectForm.setName(
            (self.getName() == null ? "" : self.getName() + "_") + "Form"
        );
        objectForm.setLabel(
            (self.getName() == null ? "" : self.getName() + " ") + "Form"
        );

        TransferObjectTable objectTable = addTable(self);
        objectTable.setName(
            (self.getName() == null ? "" : self.getName() + "_") + "Table"
        );
        objectTable.setLabel(
            (self.getName() == null ? "" : self.getName() + " ") + "Table"
        );
    }

    public static boolean isEmptyPage(TransferObjectView view) {
        return view.getComponents().isEmpty();
    }

    public static boolean isEmptyPage(TransferObjectForm form) {
        return form.getComponents().isEmpty();
    }

    public static boolean isEmptyPage(TransferObjectTable table) {
        return table.getColumns().isEmpty();
    }

    public static void removeEmptyPages(TransferObjectType self) {
        if (self.getView() != null && isEmptyPage(self.getView())) {
            self.setView(null);
        }
        if (self.getForm() != null && isEmptyPage(self.getForm())) {
            self.setForm(null);
        }
        if (self.getTable() != null && isEmptyPage(self.getTable())) {
            self.setTable(null);
        }
    }

    public static void removeEmptyPages(Package pkg) {
        pkg.getElements().stream()
            .filter(e -> e instanceof TransferObjectType)
            .map(e -> (TransferObjectType) e)
            .forEach(EsmUtils::removeEmptyPages);
    }

    public static void removeEmptyPages(Model model) {
        model.eResource()
            .getAllContents()
            .forEachRemaining(e -> {
                if (e instanceof TransferObjectType) {
                    removeEmptyPages((TransferObjectType) e);
                }
            });
    }

    public static void fixModel(Model model) {
        model
            .eResource()
            .getAllContents()
            .forEachRemaining(e -> {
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

    private static Comparator<OperationType> operationTypeComparator = (
        o1,
        o2
    ) -> {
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

    private static Comparator<DataFeature> classDataFeatureComparator = (
        o1,
        o2
    ) -> {
        int member = memberTypeComparator.compare(
            o1.getMember().getMemberType(),
            o2.getMember().getMemberType()
        );
        if (member != 0) {
            return member;
        }
        return o1.getMember().getName().compareTo(o2.getMember().getName());
    };

    private static Comparator<
        RelationFeature
    > classRelatationFeatureComparator = (o1, o2) -> {
        int member = memberTypeComparator.compare(
            o1.getMember().getMemberType(),
            o2.getMember().getMemberType()
        );
        if (member != 0) {
            return member;
        }
        return o1.getMember().getName().compareTo(o2.getMember().getName());
    };

    private static Comparator<Operation> transferOperationComparator = (
        o1,
        o2
    ) -> {
        int member = operationTypeComparator.compare(
            o1.getMember().getOperationType(),
            o2.getMember().getOperationType()
        );
        if (member != 0) {
            return member;
        }
        return o1.getMember().getName().compareTo(o2.getMember().getName());
    };

    public static void sortClassFeatures(
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        EList<DataFeature> attributes = clazz.getAttributes();
        ECollections.sort(attributes, classDataFeatureComparator);

        EList<RelationFeature> relations = clazz.getRelations();
        ECollections.sort(relations, classRelatationFeatureComparator);

        if (clazz instanceof TransferObjectType) {
            EList<Operation> operations = (
                (TransferObjectType) clazz
            ).getOperations();
            ECollections.sort(operations, transferOperationComparator);
        }
    }

    // ========================================
    // Model Query Methods (migrated from Services.java)
    // ========================================

    /**
     * Gets annotations applicable to a given element based on its class hierarchy.
     *
     * @param element the element to get applicable annotations for
     * @return list of applicable annotations
     */
    public static EList<Annotation> getApplicableAnnotations(EObject element) {
        UniqueEList<Annotation> result = new UniqueEList<>();
        Model model = getModel(element);
        if (model == null) {
            return result;
        }

        for (Annotation annotation : model.getAnnotations()) {
            if (
                annotation.getClassName().equals("") ||
                element
                    .eClass()
                    .getInstanceClass()
                    .getName()
                    .equals(annotation.getClassName()) ||
                element
                    .eClass()
                    .getEAllSuperTypes()
                    .stream()
                    .anyMatch(c ->
                        c
                            .getInstanceClass()
                            .getName()
                            .equals(annotation.getClassName())
                    )
            ) {
                result.add(annotation);
            }
        }

        return result;
    }

    /**
     * Gets all instances of a given type in the model.
     *
     * @param element any element in the model (used to find the root)
     * @param classifier the type to find instances of
     * @return list of all instances
     */
    public static UniqueEList<EObject> getAllInstancesOf(
        EObject element,
        EClassifier classifier
    ) {
        UniqueEList<EObject> result = new UniqueEList<EObject>();
        Model model = getModel(element);
        if (model == null) {
            return result;
        }

        if (classifier.isInstance(model)) {
            result.add(model);
        }

        java.util.Iterator<EObject> iter = model.eAllContents();
        while (iter.hasNext()) {
            EObject eobj = iter.next();

            if (classifier.isInstance(eobj)) {
                result.add(eobj);
            }
        }

        return result;
    }

    /**
     * Gets all EClass types that are subclasses of NamedElement from the ESM metamodel.
     *
     * @param element any element (used to access metamodel)
     * @return list of named meta classes
     */
    public static EList<EClass> getNamedMetaClasses(EObject element) {
        UniqueEList<EClass> result = new UniqueEList<>();

        java.util.Iterator<EObject> iter =
            hu.blackbelt.judo.meta.esm.EsmPackage.eINSTANCE.eAllContents();

        while (iter.hasNext()) {
            EObject e = iter.next();

            if (e instanceof EClass) {
                EClass clazz = (EClass) e;
                if (
                    clazz
                        .getEAllSuperTypes()
                        .stream()
                        .anyMatch(c -> c.getName().equals("NamedElement"))
                ) {
                    result.add(clazz);
                }
            }
        }

        return result;
    }

    /**
     * Returns a unique name starting with the metaclass name (first letter lowercase).
     *
     * @param element the named element
     * @return unique name
     */
    public static String getUniqueName(NamedElement element) {
        String namePrefix =
            element.eClass().getName().substring(0, 1).toLowerCase() +
            element.eClass().getName().substring(1);
        return element.getUniqueName(namePrefix);
    }

    /**
     * Returns a unique name starting with the target name (first letter lowercase).
     *
     * @param element the reference typed element
     * @return unique name
     */
    public static String getUniqueName(ReferenceTypedElement element) {
        if (element.getTarget() == null) {
            return getUniqueName((NamedElement) element);
        }
        String namePrefix =
            element.getTarget().getName().substring(0, 1).toLowerCase() +
            element.getTarget().getName().substring(1);
        return element.getUniqueName(namePrefix);
    }

    /**
     * Returns a unique name starting with the metaclass name.
     *
     * @param clazz the class
     * @return unique name
     */
    public static String getUniqueName(
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        String namePrefix = clazz.eClass().getName();
        return clazz.getUniqueName(namePrefix);
    }

    /**
     * Returns true if the name is unique in its container (case insensitive).
     *
     * @param element the named element
     * @return true if unique
     */
    public static boolean isUniqueName(NamedElement element) {
        if (element.eContainer() == null) {
            return true;
        }

        return (
            element
                .eContainer()
                .eContents()
                .stream()
                .filter(
                    eobj ->
                        eobj instanceof NamedElement &&
                        element
                            .getName()
                            .equalsIgnoreCase(((NamedElement) eobj).getName())
                )
                .count() ==
            1
        );
    }

    /**
     * Returns true if the name is unique in a class (case insensitive).
     *
     * @param element the named element
     * @param clazz the class to check uniqueness in
     * @return true if unique
     */
    public static boolean isUniqueNameInClass(
        NamedElement element,
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        UniqueEList<EObject> elements = new UniqueEList<>();

        elements.addAll(clazz.getAllAttributes());
        elements.addAll(clazz.getAllRelations());

        if (clazz instanceof TransferObjectType) {
            elements.addAll(((TransferObjectType) clazz).getAllOperations());
        }

        return (
            elements
                .stream()
                .filter(
                    eobj ->
                        eobj instanceof NamedElement &&
                        element
                            .getName()
                            .equalsIgnoreCase(((NamedElement) eobj).getName())
                )
                .count() ==
            1
        );
    }

    /**
     * Gets the next available ordinal for an enumeration member.
     *
     * @param member the enumeration member
     * @return the next ordinal
     */
    public static int getNextOrdinal(
        hu.blackbelt.judo.meta.esm.type.EnumerationMember member
    ) {
        int i = 0;
        java.util.Optional<EObject> collidingEObject;

        do {
            i += 1;
            int candidate = i;

            collidingEObject = member
                .eContainer()
                .eContents()
                .stream()
                .filter(
                    m ->
                        (
                            (hu.blackbelt.judo.meta.esm.type.EnumerationMember) m
                        ).getOrdinal() ==
                        candidate
                )
                .findAny();
        } while (collidingEObject.isPresent());

        return i;
    }

    /**
     * Returns true if there is at least one PrimitiveTypedElement referring to the Primitive.
     *
     * @param primitive the primitive to check
     * @return true if referred
     */
    public static boolean isReferred(Primitive primitive) {
        Model model = getModel(primitive);
        if (model == null) {
            return false;
        }

        java.util.Iterator<EObject> iter = model.eAllContents();
        while (iter.hasNext()) {
            EObject eobj = iter.next();
            if (eobj instanceof PrimitiveTypedElement) {
                PrimitiveTypedElement reference = (PrimitiveTypedElement) eobj;
                if (
                    reference.getDataType() != null &&
                    reference.getDataType().equals(primitive)
                ) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Returns true if there is at least one MeasuredType referring to the Unit.
     *
     * @param unit the unit to check
     * @return true if referred
     */
    public static boolean isReferred(Unit unit) {
        Model model = getModel(unit);
        if (model == null) {
            return false;
        }

        java.util.Iterator<EObject> iter = model.eAllContents();
        while (iter.hasNext()) {
            EObject eobj = iter.next();
            if (eobj instanceof MeasuredType) {
                MeasuredType reference = (MeasuredType) eobj;
                if (
                    reference.getStoreUnit() != null &&
                    reference.getStoreUnit().equals(unit)
                ) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Returns true if there is at least one MeasuredType referring to one of the Units of the Measure.
     *
     * @param measure the measure to check
     * @return true if referred
     */
    public static boolean isReferred(Measure measure) {
        for (Unit unit : measure.getUnits()) {
            if (isReferred(unit)) {
                return true;
            }
        }
        return false;
    }

    // ========================================
    // Model Manipulation Methods (migrated from Services.java)
    // ========================================

    /**
     * Creates an Access for an ActorType to a TransferObjectType.
     *
     * @param actor the actor type
     * @param target the target transfer object type
     * @return the created Access
     */
    public static Access createAccess(
        ActorType actor,
        TransferObjectType target
    ) {
        Access access = AccesspointFactory.eINSTANCE.createAccess();
        actor.getAccesses().add(access);

        access.setTarget(target);
        access.setLower(0);
        access.setUpper(-1);

        access.setCreateable(false);
        access.setDeleteable(false);
        access.setUpdateable(false);

        access.setName(
            access.getUniqueName(
                target.getName().substring(0, 1).toLowerCase() +
                    target.getName().substring(1)
            )
        );

        MenuItemAccess miAccess = UiFactory.eINSTANCE.createMenuItemAccess();
        miAccess.setAccess(access);
        actor.getMenuItems().add(miAccess);
        miAccess.setName(miAccess.getUniqueName("Menu"));
        miAccess.setLabel(miAccess.getEffectiveLabel());

        return access;
    }

    /**
     * Deletes an Access and its related MenuItemAccess.
     *
     * @param access the access to delete
     * @return true if deleted
     */
    public static boolean deleteAccess(Access access) {
        ActorType actor = (ActorType) access.eContainer();

        java.util.Iterator<MenuItem> iter = actor.getMenuItems().iterator();

        while (iter.hasNext()) {
            MenuItem menuItem = iter.next();

            if (menuItem instanceof MenuItemAccess) {
                MenuItemAccess menuItemAccess = (MenuItemAccess) menuItem;

                if (
                    menuItemAccess.getAccess() == null ||
                    menuItemAccess.getAccess().equals(access)
                ) {
                    iter.remove();
                    org.eclipse.emf.ecore.util.EcoreUtil.remove(menuItem);
                }
            }
        }

        org.eclipse.emf.ecore.util.EcoreUtil.remove(access);

        return true;
    }

    /**
     * Creates an ActorType in a Namespace.
     *
     * @param namespace the namespace
     * @return the created ActorType
     */
    public static ActorType createActor(Namespace namespace) {
        ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
        namespace.getElements().add(actor);
        actor.setName(actor.getUniqueName("Actor"));
        return actor;
    }

    /**
     * Creates an EntityType in a Namespace with default settings.
     *
     * @param namespace the namespace
     * @return the created EntityType
     */
    public static EntityType createEntity(Namespace namespace) {
        EntityType entity = StructureFactory.eINSTANCE.createEntityType();
        namespace.getElements().add(entity);
        entity.setName(entity.getUniqueName("Entity"));

        entity.setCreateable(false);
        entity.setUpdateable(false);
        entity.setDeleteable(false);

        Mapping mapping = StructureFactory.eINSTANCE.createMapping();
        mapping.setTarget(entity);
        entity.setMapping(mapping);

        return entity;
    }

    /**
     * Creates a TransferObjectType in a Namespace.
     *
     * @param namespace the namespace
     * @return the created TransferObjectType
     */
    public static TransferObjectType createTransferObject(Namespace namespace) {
        TransferObjectType trobj =
            StructureFactory.eINSTANCE.createTransferObjectType();
        namespace.getElements().add(trobj);
        trobj.setName(trobj.getUniqueName("TransferObject"));
        return trobj;
    }

    /**
     * Creates a DataMember (attribute) for a TransferObjectType.
     *
     * @param owner the transfer object type
     * @return the created DataMember or null if no default primitive found
     */
    public static DataMember createAttribute(TransferObjectType owner) {
        Model model = getModel(owner);
        Primitive defaultPrimitive = model.getDefaultPrimitive();

        if (defaultPrimitive == null) {
            defaultPrimitive = getAllInstancesOf(
                owner,
                hu.blackbelt.judo.meta.esm.type.TypePackage.eINSTANCE.getPrimitive()
            )
                .stream()
                .map(c -> (Primitive) c)
                .sorted(java.util.Comparator.comparing(Primitive::getFQName))
                .findFirst()
                .orElse(null);
        }

        if (defaultPrimitive == null) return null;

        DataMember attr = StructureFactory.eINSTANCE.createDataMember();
        owner.getAttributes().add(attr);

        attr.setName(attr.getUniqueName("attribute"));
        attr.setDataType(defaultPrimitive);

        attr.setDefaultExpression("");
        attr.setGetterExpression("");

        if (owner instanceof EntityType) {
            attr.setBinding(attr);
        } else {
            attr.setMemberType(MemberType.TRANSIENT);
        }

        attr.setInherited(
            StructureFactory.eINSTANCE.createInheritedDataFeatureReference()
        );

        return attr;
    }

    /**
     * Creates a query DataMember for a TransferObjectType.
     *
     * @param owner the transfer object type
     * @return the created query DataMember
     */
    public static DataMember createQuery(TransferObjectType owner) {
        DataMember attr = createAttribute(owner);
        if (attr == null) return null;

        attr.setName(attr.getUniqueName("query"));
        attr.setMemberType(MemberType.DERIVED);
        attr.setIsQuery(true);
        owner.getQueries().add(attr);

        return attr;
    }

    /**
     * Creates a OneWayRelationMember between two classes.
     *
     * @param source the source class
     * @param target the target class
     * @return the created OneWayRelationMember
     */
    public static OneWayRelationMember createOneWayRelation(
        hu.blackbelt.judo.meta.esm.structure.Class source,
        hu.blackbelt.judo.meta.esm.structure.Class target
    ) {
        OneWayRelationMember rel =
            StructureFactory.eINSTANCE.createOneWayRelationMember();
        rel.setTarget(target);
        source.getRelations().add(rel);

        rel.setName(getUniqueName(rel));
        rel.setDefaultExpression("");
        rel.setGetterExpression("");
        rel.setRangeExpression("");
        rel.setCreateable(false);
        rel.setUpdateable(false);
        rel.setDeleteable(false);

        if (source instanceof EntityType) {
            rel.setBinding(rel);
        } else {
            rel.setMemberType(MemberType.TRANSIENT);
            rel.setRelationKind(RelationKind.AGGREGATION);
        }

        rel.setInherited(
            StructureFactory.eINSTANCE.createInheritedRelationFeatureReference()
        );

        return rel;
    }

    /**
     * Creates a complex query (relation-based) for a TransferObjectType.
     *
     * @param owner the transfer object type
     * @return the created query relation
     */
    public static OneWayRelationMember createComplexQuery(
        TransferObjectType owner
    ) {
        OneWayRelationMember rel = createOneWayRelation(owner, owner);

        rel.setName(rel.getUniqueName("query"));
        rel.setMemberType(MemberType.DERIVED);
        rel.setRelationKind(RelationKind.ASSOCIATION);
        rel.setIsQuery(true);

        owner.getQueries().add(rel);

        return rel;
    }

    /**
     * Creates a TwoWayRelationMember pair between two classes.
     *
     * @param source the source class
     * @param target the target class
     * @return the created primary TwoWayRelationMember
     */
    public static TwoWayRelationMember createTwoWayRelation(
        hu.blackbelt.judo.meta.esm.structure.Class source,
        hu.blackbelt.judo.meta.esm.structure.Class target
    ) {
        TwoWayRelationMember rel =
            StructureFactory.eINSTANCE.createTwoWayRelationMember();
        rel.setTarget(target);
        rel.setPrimary(true);
        source.getRelations().add(rel);

        rel.setName(getUniqueName(rel));
        rel.setDefaultExpression("");
        rel.setRangeExpression("");
        rel.setInherited(
            StructureFactory.eINSTANCE.createInheritedRelationFeatureReference()
        );
        rel.setCreateable(false);
        rel.setUpdateable(false);
        rel.setDeleteable(false);

        TwoWayRelationMember relBack =
            StructureFactory.eINSTANCE.createTwoWayRelationMember();
        relBack.setTarget(source);
        target.getRelations().add(relBack);

        relBack.setName(getUniqueName(relBack));
        relBack.setDefaultExpression("");
        relBack.setRangeExpression("");
        relBack.setInherited(
            StructureFactory.eINSTANCE.createInheritedRelationFeatureReference()
        );
        relBack.setUpper(1);
        relBack.setCreateable(false);
        relBack.setUpdateable(false);
        relBack.setDeleteable(false);

        rel.setPartner(relBack);
        relBack.setPartner(rel);

        return rel;
    }

    /**
     * Creates an Operation for a TransferObjectType.
     *
     * @param owner the transfer object type
     * @param outputTarget the output target class (null for action)
     * @return the created Operation
     */
    public static Operation createOperation(
        TransferObjectType owner,
        hu.blackbelt.judo.meta.esm.structure.Class outputTarget
    ) {
        Operation op = OperationFactory.eINSTANCE.createOperation();
        owner.getOperations().add(op);

        if (outputTarget == null) {
            op.setName(op.getUniqueName("action"));
        } else {
            op.setName(op.getUniqueName("function"));

            Parameter output = OperationFactory.eINSTANCE.createParameter();
            op.setOutput(output);
            output.setName("output");
            output.setTarget(outputTarget);
            output.setLower(1);
            output.setUpper(1);
        }

        op.setBinding("");
        op.setBody("");
        op.setCustomImplementation(false);

        if (!(owner instanceof EntityType)) {
            op.setOperationType(OperationType.STATIC);
        }

        op.setInherited(
            OperationFactory.eINSTANCE.createInheritedOperationReference()
        );

        return op;
    }

    /**
     * Moves a NamespaceElement to a different Namespace.
     *
     * @param element the element to move
     * @param target the target namespace
     * @return true if moved
     */
    public static boolean setNamespace(
        NamespaceElement element,
        Namespace target
    ) {
        Namespace source = (Namespace) element.eContainer();
        source.getElements().remove(element);
        target.getElements().add(element);
        return true;
    }

    // ========================================
    // Delete Methods
    // ========================================

    /**
     * Deletes an Operation and removes all OperationForm references to it.
     *
     * @param operation the operation to delete
     * @return true if deleted
     */
    public static boolean deleteOperation(Operation operation) {
        UniqueEList<EObject> eObjects = getAllInstancesOf(
            operation,
            UiPackage.eINSTANCE.getOperationForm()
        );
        EcoreUtil.remove(operation);

        eObjects
            .stream()
            .map(obj -> (OperationForm) obj)
            .filter(form -> form.getOperationReference() == null)
            .forEach(form -> EcoreUtil.remove(form));

        return true;
    }

    /**
     * Deletes a DataFeature (attribute) and removes all references to it.
     *
     * @param dataFeature the data feature to delete
     * @return true if deleted
     */
    public static boolean deleteAttribute(DataFeature dataFeature) {
        Collection<EStructuralFeature.Setting> usages =
            EcoreUtil.UsageCrossReferencer.find(
                dataFeature,
                dataFeature.eResource()
            );
        usages.addAll(
            EcoreUtil.UsageCrossReferencer.find(
                dataFeature.getInherited(),
                dataFeature.eResource()
            )
        );

        for (EStructuralFeature.Setting use : usages) {
            if (
                use.getEObject() instanceof DataField ||
                use.getEObject() instanceof DataColumn ||
                use.getEObject() instanceof DataFilter ||
                use.getEObject() instanceof Claim
            ) {
                EcoreUtil.remove(use.getEObject());
            }
        }

        EcoreUtil.remove(dataFeature);

        return true;
    }

    /**
     * Deletes a RelationFeature and its partner (if TwoWayRelationMember).
     *
     * @param relationFeature the relation to delete
     * @return true if deleted
     */
    public static boolean deleteRelation(RelationFeature relationFeature) {
        Collection<EStructuralFeature.Setting> usages =
            EcoreUtil.UsageCrossReferencer.find(
                relationFeature,
                relationFeature.eResource()
            );
        usages.addAll(
            EcoreUtil.UsageCrossReferencer.find(
                relationFeature.getInherited(),
                relationFeature.eResource()
            )
        );

        if (relationFeature instanceof TwoWayRelationMember) {
            usages.addAll(
                EcoreUtil.UsageCrossReferencer.find(
                    ((TwoWayRelationMember) relationFeature).getPartner(),
                    relationFeature.eResource()
                )
            );
            usages.addAll(
                EcoreUtil.UsageCrossReferencer.find(
                    (
                        (TwoWayRelationMember) relationFeature
                    ).getPartner().getInherited(),
                    relationFeature.eResource()
                )
            );
        }

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof ReferenceField) {
                EcoreUtil.remove(use.getEObject());
            }
        }

        if (relationFeature instanceof TwoWayRelationMember) {
            EcoreUtil.remove(
                ((TwoWayRelationMember) relationFeature).getPartner()
            );
        }

        EcoreUtil.remove(relationFeature);

        return true;
    }

    /**
     * Deletes a Unit and all MeasureDefinitionTerms that reference it.
     *
     * @param unit the unit to delete
     * @return true if deleted
     */
    public static boolean deleteUnit(Unit unit) {
        EList<EObject> terms = getAllInstancesOf(
            unit,
            hu.blackbelt.judo.meta.esm.measure.MeasurePackage.eINSTANCE.getMeasureDefinitionTerm()
        );
        Iterator<EObject> iter = terms.iterator();

        while (iter.hasNext()) {
            MeasureDefinitionTerm term = (MeasureDefinitionTerm) iter.next();

            if (term.getUnit() != null && term.getUnit().isIdentical(unit)) {
                EcoreUtil.remove(term);
            }
        }

        EcoreUtil.remove(unit);

        return true;
    }

    /**
     * Deletes a Measure and all its Units.
     *
     * @param measure the measure to delete
     * @return true if deleted
     */
    public static boolean deleteMeasure(Measure measure) {
        UniqueEList<Unit> units = new UniqueEList<>();
        units.addAll(measure.getUnits());
        Iterator<Unit> iter = units.iterator();

        while (iter.hasNext()) {
            deleteUnit(iter.next());
        }

        EcoreUtil.remove(measure);

        return true;
    }

    // ========================================
    // Fix/Purify Methods
    // ========================================

    /**
     * Fixes attribute properties based on owner mapping state.
     *
     * @param dataMember the data member to fix
     * @return the fixed data member
     */
    public static DataMember fixAttributeProperties(DataMember dataMember) {
        TransferObjectType owner = (TransferObjectType) dataMember.eContainer();

        if (
            dataMember.getMemberType() == MemberType.MAPPED && !owner.isMapped()
        ) {
            dataMember.setMemberType(MemberType.TRANSIENT);
            dataMember.setBinding(null);
        }

        if (
            dataMember.getMemberType() == MemberType.MAPPED &&
            dataMember.getBinding() != null
        ) {
            if (
                !owner
                    .getMapping()
                    .getTarget()
                    .getAllAttributes()
                    .contains(dataMember.getBinding())
            ) {
                dataMember.setBinding(null);
            }
        }

        if (dataMember.isIsQuery()) {
            if (owner.getQueries().contains(dataMember)) {
                owner.getQueries().remove(dataMember);
            }
        }
        return dataMember;
    }

    /**
     * Purifies an attribute by fixing properties and updating UI references.
     *
     * @param dataFeature the data feature to purify
     * @return the purified data feature
     */
    public static DataFeature purifyAttribute(DataFeature dataFeature) {
        fixAttributeProperties((DataMember) dataFeature);

        Collection<EStructuralFeature.Setting> usages =
            EcoreUtil.UsageCrossReferencer.find(
                dataFeature,
                dataFeature.eResource()
            );
        usages.addAll(
            EcoreUtil.UsageCrossReferencer.find(
                dataFeature.getInherited(),
                dataFeature.eResource()
            )
        );

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof DataMember) {
                DataMember dm = (DataMember) use.getEObject();
                if (
                    dm.getBinding() != null &&
                    dm.getBinding().isIdentical(dataFeature)
                ) {
                    fixAttributeProperties((DataMember) use.getEObject());
                }
            }

            if (use.getEObject() instanceof DataField) {
                DataField dataField = (DataField) use.getEObject();
                hu.blackbelt.judo.meta.esm.structure.Class owner =
                    (hu.blackbelt.judo.meta.esm.structure.Class) dataField
                        .getRoot()
                        .eContainer();

                if (!(owner.getAllAttributes().contains(dataFeature))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (owner.getAttributes().contains(dataFeature)) {
                        dataField.setDataFeature(dataFeature);
                    } else {
                        dataField.setDataFeature(dataFeature.getInherited());
                    }
                }
            }

            if (use.getEObject() instanceof DataColumn) {
                DataColumn dataColumn = (DataColumn) use.getEObject();
                hu.blackbelt.judo.meta.esm.structure.Class owner = (
                    (Tabular) dataColumn.eContainer()
                ).getColumnsOwner();

                if (!(owner.getAllAttributes().contains(dataFeature))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (
                        dataColumn.eContainer() instanceof
                            TransferObjectTable &&
                        owner.getAttributes().contains(dataFeature)
                    ) {
                        dataColumn.setDataFeature(dataFeature);
                    } else {
                        dataColumn.setDataFeature(dataFeature.getInherited());
                    }
                }
            }

            if (use.getEObject() instanceof DataFilter) {
                DataFilter dataFilter = (DataFilter) use.getEObject();
                hu.blackbelt.judo.meta.esm.structure.Class owner = (
                    (Tabular) dataFilter.eContainer()
                ).getFiltersOwner();

                if (!(owner.getAllAttributes().contains(dataFeature))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (
                        dataFilter.eContainer() instanceof
                            TransferObjectTable &&
                        owner.getAttributes().contains(dataFeature)
                    ) {
                        dataFilter.setDataFeature(dataFeature);
                    } else {
                        dataFilter.setDataFeature(dataFeature.getInherited());
                    }
                }
            }
        }

        return dataFeature;
    }

    /**
     * Fixes relation properties based on source/target mapping state.
     *
     * @param relationFeature the relation feature to fix
     * @return the fixed relation feature
     */
    public static RelationFeature fixRelationProperties(
        RelationFeature relationFeature
    ) {
        if (
            !(relationFeature instanceof OneWayRelationMember)
        ) return relationFeature;

        OneWayRelationMember relation = (OneWayRelationMember) relationFeature;
        TransferObjectType source =
            (TransferObjectType) relationFeature.eContainer();
        TransferObjectType target =
            (TransferObjectType) relationFeature.getTarget();

        if (target == null) return relationFeature;

        if (!source.isMapped()) {
            relation.setRelationKind(RelationKind.AGGREGATION);
        }

        if (!target.isMapped()) {
            relation.setMemberType(MemberType.TRANSIENT);
            relation.setRelationKind(RelationKind.AGGREGATION);
            relation.setBinding(null);
        }

        if (
            !source.isMapped() && relation.getMemberType() == MemberType.MAPPED
        ) {
            relation.setMemberType(MemberType.TRANSIENT);
            relation.setRelationKind(RelationKind.AGGREGATION);
            relation.setBinding(null);
        }

        if (
            relation.getMemberType() == MemberType.MAPPED &&
            relation.getBinding() != null
        ) {
            if (
                !source
                    .getMapping()
                    .getTarget()
                    .getAllRelations()
                    .contains(relation.getBinding())
            ) {
                relation.setBinding(null);
            }
        }

        if (relation.getMemberType() == MemberType.TRANSIENT) {
            relation.setCreateable(false);
            relation.setUpdateable(false);
            relation.setDeleteable(false);
        }

        if (relationFeature.isIsQuery()) {
            if (source.getQueries().contains(relationFeature)) {
                source.getQueries().remove(relationFeature);
            }
        }
        return relationFeature;
    }

    /**
     * Purifies a relation by fixing properties and updating UI references.
     *
     * @param relationFeature the relation feature to purify
     * @return the purified relation feature
     */
    public static RelationFeature purifyRelation(
        RelationFeature relationFeature
    ) {
        fixRelationProperties(relationFeature);

        Collection<EStructuralFeature.Setting> usages =
            EcoreUtil.UsageCrossReferencer.find(
                relationFeature,
                relationFeature.eResource()
            );
        usages.addAll(
            EcoreUtil.UsageCrossReferencer.find(
                relationFeature.getInherited(),
                relationFeature.eResource()
            )
        );

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof OneWayRelationMember) {
                OneWayRelationMember oneWayRelationMember =
                    (OneWayRelationMember) use.getEObject();
                if (
                    oneWayRelationMember.getBinding() != null &&
                    oneWayRelationMember
                        .getBinding()
                        .isIdentical(relationFeature)
                ) {
                    fixRelationProperties((RelationFeature) use.getEObject());
                }
            }

            if (use.getEObject() instanceof TabularReferenceField) {
                TabularReferenceField referenceField =
                    (TabularReferenceField) use.getEObject();
                hu.blackbelt.judo.meta.esm.structure.Class columnsOwner =
                    referenceField.getColumnsOwner();

                hu.blackbelt.judo.meta.esm.structure.Class owner =
                    (hu.blackbelt.judo.meta.esm.structure.Class) referenceField
                        .getRoot()
                        .eContainer();

                if (!(owner.getAllRelations().contains(relationFeature))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (owner.getRelations().contains(relationFeature)) {
                        referenceField.setRelationFeature(relationFeature);
                    } else {
                        referenceField.setRelationFeature(
                            relationFeature.getInherited()
                        );
                    }

                    UniqueEList<EObject> toRemove = new UniqueEList<>();
                    for (Column column : referenceField.getColumns()) {
                        DataColumn dataColumn = (DataColumn) column;

                        if (
                            columnsOwner != null &&
                            !(columnsOwner
                                    .getAllAttributes()
                                    .contains(
                                        dataColumn.getDataFeature().getMember()
                                    ))
                        ) {
                            toRemove.add(column);
                        }
                    }

                    for (Filter filter : referenceField.getFilters()) {
                        DataFilter dataFilter = (DataFilter) filter;

                        if (
                            columnsOwner != null &&
                            !(columnsOwner
                                    .getAllAttributes()
                                    .contains(
                                        dataFilter.getDataFeature().getMember()
                                    ))
                        ) {
                            toRemove.add(filter);
                        }
                    }

                    for (EObject eobj : toRemove) {
                        EcoreUtil.remove(eobj);
                    }
                }
            }
        }

        return relationFeature;
    }

    /**
     * Purifies a TransferObjectType by fixing CRUD flags and purifying all features.
     *
     * @param transferObject the transfer object to purify
     * @return the purified transfer object
     */
    public static TransferObjectType purifyTransferObject(
        TransferObjectType transferObject
    ) {
        if (!transferObject.isMapped()) {
            transferObject.setCreateable(false);
            transferObject.setUpdateable(false);
            transferObject.setDeleteable(false);
        }

        for (DataFeature attr : transferObject.getAllAttributes()) {
            purifyAttribute(attr);
        }

        for (RelationFeature relation : transferObject.getAllRelations()) {
            purifyRelation(relation);
        }

        return transferObject;
    }

    // ========================================
    // UI Factory Methods (Phase 5 Batch 5.1)
    // ========================================

    /**
     * Gets the default icon name for a given DataType.
     *
     * @param dataType the DataType to get icon for
     * @return the icon name or null if no matching type
     */
    public static String getIconNameForDataType(DataType dataType) {
        if (dataType instanceof StringType) {
            return "format-size";
        } else if (dataType instanceof NumericType) {
            return "numeric";
        } else if (dataType instanceof TimestampType) {
            return "calendar-clock";
        } else if (dataType instanceof TimeType) {
            return "clock-digital";
        } else if (dataType instanceof DateType) {
            return "calendar-blank";
        } else if (dataType instanceof PasswordType) {
            return "form-textbox-password";
        } else if (dataType instanceof BooleanType) {
            return "toggle-switch";
        } else if (dataType instanceof EnumerationType) {
            return "format-list-numbered";
        } else if (dataType instanceof BinaryType) {
            return "file-document-outline";
        }
        return null;
    }

    /**
     * Gets the default filter operation type for a given DataType.
     *
     * @param dataType the DataType to get filter operation for
     * @return the filter operation type or null if no matching type
     */
    public static FilterOperationType getDefaultFilterOperationForDataType(
        DataType dataType
    ) {
        if (dataType instanceof StringType) {
            return FilterOperationType.LIKE;
        } else if (
            dataType instanceof NumericType ||
            dataType instanceof TimestampType ||
            dataType instanceof TimeType ||
            dataType instanceof DateType ||
            dataType instanceof PasswordType ||
            dataType instanceof BooleanType ||
            dataType instanceof EnumerationType ||
            dataType instanceof BinaryType
        ) {
            return FilterOperationType.EQUAL;
        }
        return null;
    }

    /**
     * Sets the default icon on a DataField based on its data type.
     *
     * @param dataField the data field
     * @return the data field with icon set
     */
    public static DataField setDefaultIcon(DataField dataField) {
        String iconName = getIconNameForDataType(
            dataField.getDataFeature().getMember().getDataType()
        );
        if (iconName != null) {
            dataField.setIconName(iconName);
        }
        return dataField;
    }

    /**
     * Sets the default icon on a DataColumn based on its data type.
     *
     * @param dataColumn the data column
     * @return the data column with icon set
     */
    public static DataColumn setDefaultIcon(DataColumn dataColumn) {
        String iconName = getIconNameForDataType(
            dataColumn.getDataFeature().getMember().getDataType()
        );
        if (iconName != null) {
            dataColumn.setIconName(iconName);
        }
        return dataColumn;
    }

    /**
     * Sets the default icon on a DataFilter based on its data type.
     *
     * @param dataFilter the data filter
     * @return the data filter with icon set
     */
    public static DataFilter setDefaultIcon(DataFilter dataFilter) {
        String iconName = getIconNameForDataType(
            dataFilter.getDataFeature().getMember().getDataType()
        );
        if (iconName != null) {
            dataFilter.setIconName(iconName);
        }
        return dataFilter;
    }

    /**
     * Sets the default filter operation type on a DataFilter based on its data type.
     *
     * @param dataFilter the data filter
     * @return the data filter with default operation set
     */
    public static DataFilter setDefaultFilterOperationType(
        DataFilter dataFilter
    ) {
        FilterOperationType operationType =
            getDefaultFilterOperationForDataType(
                dataFilter.getDataFeature().getMember().getDataType()
            );
        if (operationType != null) {
            dataFilter.setDefaultOperation(operationType);
        }
        return dataFilter;
    }

    /**
     * Adds a DataField to a Container for a given data feature.
     *
     * @param container the container to add to
     * @param attrRef the data feature reference
     * @return the created DataField
     */
    public static DataField addDataField(
        Container container,
        DataFeatureReference attrRef
    ) {
        TransferObjectType trObj = (TransferObjectType) container
            .getRoot()
            .eContainer();
        DataField dataField = UiFactory.eINSTANCE.createDataField();

        container.getComponents().add(dataField);

        if (trObj.getAttributes().contains(attrRef.getMember())) {
            dataField.setDataFeature(attrRef.getMember());
        } else {
            dataField.setDataFeature(attrRef.getMember().getInherited());
        }

        setDefaultIcon(dataField);
        dataField.setLabel(dataField.getEffectiveLabel());

        return dataField;
    }

    /**
     * Adds a DataColumn to a Tabular for a given data feature.
     *
     * @param tabular the tabular to add to
     * @param attrRef the data feature reference
     * @return the created DataColumn
     */
    public static DataColumn addDataColumn(
        Tabular tabular,
        DataFeatureReference attrRef
    ) {
        DataColumn dataColumn = UiFactory.eINSTANCE.createDataColumn();
        tabular.getColumns().add(dataColumn);

        dataColumn.setDataFeature(attrRef.getMember());

        setDefaultIcon(dataColumn);
        dataColumn.setLabel(dataColumn.getEffectiveLabel());

        return dataColumn;
    }

    /**
     * Adds a RelationColumn to a Tabular for a given relation feature.
     *
     * @param tabular the tabular to add to
     * @param relRef the relation feature reference
     * @return the created RelationColumn
     */
    public static RelationColumn addRelationColumn(
        Tabular tabular,
        RelationFeatureReference relRef
    ) {
        RelationColumn relationColumn = UiFactory.eINSTANCE.createRelationColumn();
        tabular.getColumns().add(relationColumn);

        relationColumn.setRelationFeature(relRef.getMember());

        relationColumn.setLabel(relationColumn.getEffectiveLabel());

        return relationColumn;
    }

    /**
     * Adds a DataFilter to a Tabular for a given data feature.
     *
     * @param tabular the tabular to add to
     * @param attrRef the data feature reference
     * @return the created DataFilter
     */
    public static DataFilter addDataFilter(
        Tabular tabular,
        DataFeatureReference attrRef
    ) {
        DataFilter dataFilter = UiFactory.eINSTANCE.createDataFilter();
        tabular.getFilters().add(dataFilter);

        dataFilter.setDataFeature(attrRef.getMember());

        setDefaultFilterOperationType(dataFilter);
        setDefaultIcon(dataFilter);
        dataFilter.setLabel(dataFilter.getEffectiveLabel());

        return dataFilter;
    }

    /**
     * Adds a TabularReferenceField to a Container for a given relation feature.
     *
     * @param container the container to add to
     * @param relRef the relation feature reference
     * @return the created TabularReferenceField
     */
    public static TabularReferenceField addTabularReferenceField(
        Container container,
        RelationFeatureReference relRef
    ) {
        TransferObjectType trObj = (TransferObjectType) container
            .getRoot()
            .eContainer();
        TabularReferenceField tabularReferenceField =
            UiFactory.eINSTANCE.createTabularReferenceField();

        container.getComponents().add(tabularReferenceField);

        if (trObj.getRelations().contains(relRef.getMember())) {
            tabularReferenceField.setRelationFeature(relRef.getMember());
        } else {
            tabularReferenceField.setRelationFeature(
                relRef.getMember().getInherited()
            );
        }

        tabularReferenceField.setIconName("table_rows");
        tabularReferenceField.setLabel(
            tabularReferenceField.getEffectiveLabel()
        );
        tabularReferenceField.setCol(12);
        tabularReferenceField.setRepresentationComponent(
            relRef.getMember().isAssociation() ? "button" : "table"
        );

        if (
            relRef.getMember().getUpper() != 1 &&
            relRef.getMember().isAggregation()
        ) {
            tabularReferenceField.setRow(4);
        }

        for (DataFeature attr : relRef
            .getMember()
            .getTarget()
            .getAllAttributes()) {
            addDataColumn(tabularReferenceField, attr);
            addDataFilter(tabularReferenceField, attr);
        }

        return tabularReferenceField;
    }

    /**
     * Adds an OperationForm to a Container.
     *
     * @param container the container to add to
     * @param opRef the operation reference
     * @return the created OperationForm
     */
    public static OperationForm addOperationForm(
        Container container,
        OperationReference opRef
    ) {
        OperationForm opForm = UiFactory.eINSTANCE.createOperationForm();

        container.getComponents().add(opForm);
        opForm.setOperation(opRef.getMember().getName());

        opForm.setIconName("chevron_right");
        opForm.setLabel(opForm.getEffectiveLabel());

        return opForm;
    }

    /**
     * Adds an OperationForm to an ActionGroup.
     *
     * @param actionGroup the action group to add to
     * @param opRef the operation reference
     * @return the created OperationForm
     */
    public static OperationForm addOperationFormToActionGroup(
        ActionGroup actionGroup,
        OperationReference opRef
    ) {
        OperationForm opForm = UiFactory.eINSTANCE.createOperationForm();

        actionGroup.getActions().add(opForm);
        opForm.setOperation(opRef.getMember().getName());
        opForm.setIconName("chevron_right");
        opForm.setLabel(opForm.getEffectiveLabel());

        return opForm;
    }

    /**
     * Creates a TableOperation from an OperationReference.
     *
     * @param opRef the operation reference
     * @param isBulk whether this is a bulk operation
     * @return the created TableOperation
     */
    public static TableOperation operationToTableOperation(
        OperationReference opRef,
        boolean isBulk
    ) {
        TableOperation tabOp = UiFactory.eINSTANCE.createTableOperation();
        tabOp.setIsBulk(isBulk);
        tabOp.setOperation(opRef.getMember());

        OperationForm opForm = UiFactory.eINSTANCE.createOperationForm();
        opForm.setOperation(opRef.getMember().getName());
        opForm.setName(opRef.getMember().getName() + (isBulk ? "Bulk" : ""));

        opForm.setIconName("chevron_right");
        opForm.setLabel(opForm.getEffectiveLabel());

        tabOp.setName(
            opRef.getMember().getName() +
                "TableOperation" +
                (isBulk ? "Bulk" : "")
        );
        tabOp.setLabel(
            opRef.getMember().getDisplayLabel() + (isBulk ? " (BULK)" : "")
        );

        tabOp.setOperationForm(opForm);

        return tabOp;
    }

    /**
     * Adds a TableOperation to the table actions of a Tabular.
     *
     * @param tabular the tabular
     * @param opRef the operation reference
     * @param isBulk whether this is a bulk operation
     * @return the created TableOperation
     */
    public static TableOperation addOperationFormToTableActions(
        Tabular tabular,
        OperationReference opRef,
        boolean isBulk
    ) {
        TableOperation tableOp = operationToTableOperation(opRef, isBulk);
        tabular.getTableOperations().add(tableOp);
        return tableOp;
    }

    /**
     * Adds a TableOperation to the row actions of a Tabular.
     *
     * @param tabular the tabular
     * @param opRef the operation reference
     * @return the created TableOperation
     */
    public static TableOperation addOperationFormToTableRowActions(
        Tabular tabular,
        OperationReference opRef
    ) {
        TableOperation tableOp = operationToTableOperation(opRef, false);
        tabular.getRowOperations().add(tableOp);
        return tableOp;
    }

    /**
     * Copies columns from the target's TransferObjectTable to a TabularReferenceField.
     *
     * @param tabular the tabular to copy to
     * @return true
     */
    public static boolean copyColumns(Tabular tabular) {
        if (tabular instanceof TabularReferenceField) {
            TabularReferenceField tabularReferenceField =
                (TabularReferenceField) tabular;

            List<String> existingColumns = tabularReferenceField
                .getColumns()
                .stream()
                .map(c -> c.getName())
                .toList();

            TransferObjectType transferObjectType =
                (TransferObjectType) tabularReferenceField
                    .getRelationFeature()
                    .getMember()
                    .getTarget();
            if (transferObjectType.getTable() != null) {
                List<Column> columns = transferObjectType
                    .getTable()
                    .getColumns()
                    .stream()
                    .filter(c -> !existingColumns.contains(c.getName()))
                    .toList();

                for (Column col : columns) {
                    tabularReferenceField.getColumns().add(EcoreUtil.copy(col));
                }
            }
        }

        return true;
    }

    /**
     * Copies filters from the target's TransferObjectTable to a TabularReferenceField.
     *
     * @param tabular the tabular to copy to
     * @return true
     */
    public static boolean copyFilters(Tabular tabular) {
        if (tabular instanceof TabularReferenceField) {
            TabularReferenceField tabularReferenceField =
                (TabularReferenceField) tabular;

            List<String> existingFilters = tabularReferenceField
                .getFilters()
                .stream()
                .map(c -> c.getName())
                .toList();

            TransferObjectType transferObjectType =
                (TransferObjectType) tabularReferenceField
                    .getRelationFeature()
                    .getMember()
                    .getTarget();
            if (transferObjectType.getTable() != null) {
                List<Filter> filters = transferObjectType
                    .getTable()
                    .getFilters()
                    .stream()
                    .filter(c -> !existingFilters.contains(c.getName()))
                    .toList();

                for (Filter filter : filters) {
                    tabularReferenceField
                        .getFilters()
                        .add(EcoreUtil.copy(filter));
                }
            }
        }

        return true;
    }

    // ========================================
    // Phase 5 Batch 5.4: Copy/Fix UI Reference Methods
    // ========================================

    /**
     * Copies containers from a source container to destination containers.
     *
     * @param containers list of destination containers
     * @param toCopy the source container to copy from
     * @return list of modified containers
     */
    @SuppressWarnings("unchecked")
    public static List<EObject> copyContainers(
        List<EObject> containers,
        Container toCopy
    ) {
        List<EObject> toIterate = new UniqueEList<>(containers);
        List<EObject> ret = new UniqueEList<>();
        for (EObject iter : toIterate) {
            if (iter instanceof Container) {
                ret.add(copyContainer((Container) iter, toCopy));
            }
        }
        return ret;
    }

    /**
     * Copies components from a source container to the destination container.
     *
     * @param self the destination container
     * @param toCopy the source container to copy from
     * @return the modified destination container
     */
    public static Container copyContainer(Container self, Container toCopy) {
        TransferObjectType target = (TransferObjectType) self
            .getRoot()
            .eContainer();

        if (
            (toCopy instanceof TransferObjectView) ||
            (toCopy instanceof TransferObjectForm)
        ) {
            for (Component comp : toCopy.getComponents()) {
                Component newComponent = EcoreUtil.copy(comp);
                fixReferences(newComponent, target);
                self.getComponents().add(newComponent);
            }
        } else if (toCopy instanceof Group) {
            Component newComponent = EcoreUtil.copy((Group) toCopy);
            fixReferences(newComponent, target);
            self.getComponents().add(newComponent);
        }
        return self;
    }

    /**
     * Gets the DataFeatureReference for a given type matching a data feature by name.
     *
     * @param type the transfer object type
     * @param dataFeatureLookingFor the data feature to find
     * @return the matching DataFeatureReference or null
     */
    public static DataFeatureReference getDataFeatureReferenceForType(
        TransferObjectType type,
        DataFeature dataFeatureLookingFor
    ) {
        DataFeatureReference ret = null;
        DataFeature dataFeature = type
            .getAllAttributes()
            .stream()
            .filter(a -> a.getName().equals(dataFeatureLookingFor.getName()))
            .findFirst()
            .orElse(null);
        if (dataFeature != null) {
            if (type.getAttributes().contains(dataFeature)) {
                ret = dataFeature;
            } else {
                ret = dataFeature.getInherited();
            }
        }
        return ret;
    }

    /**
     * Gets the RelationFeatureReference for a given type matching a relation feature by name.
     *
     * @param type the transfer object type
     * @param relationFeatureLookingFor the relation feature to find
     * @return the matching RelationFeatureReference or null
     */
    public static RelationFeatureReference getRelationFeatureReferenceForType(
        TransferObjectType type,
        RelationFeature relationFeatureLookingFor
    ) {
        RelationFeatureReference ret = null;
        RelationFeature relationFeature = type
            .getAllRelations()
            .stream()
            .filter(a ->
                a.getName().equals(relationFeatureLookingFor.getName())
            )
            .findFirst()
            .orElse(null);
        if (relationFeature != null) {
            if (type.getRelations().contains(relationFeature)) {
                ret = relationFeature;
            } else {
                ret = relationFeature.getInherited();
            }
        }
        return ret;
    }

    /**
     * Fixes tabular columns to reference the correct data features for a given type.
     *
     * @param tabular the tabular to fix
     * @param type the transfer object type
     * @return the fixed tabular
     */
    public static Tabular fixTabularColumns(
        Tabular tabular,
        TransferObjectType type
    ) {
        List<Column> columnsToRemove = new ArrayList<>();
        for (Column column : tabular.getColumns()) {
            DataColumn dataColumn = (DataColumn) column;
            DataFeatureReference dataFeatureReference =
                getDataFeatureReferenceForType(
                    type,
                    dataColumn.getDataFeature().getMember()
                );
            if (dataFeatureReference == null) {
                columnsToRemove.add(dataColumn);
            } else {
                dataColumn.setDataFeature(dataFeatureReference);
            }
        }
        EcoreUtil.removeAll(columnsToRemove);
        return tabular;
    }

    /**
     * Fixes tabular filters to reference the correct data features for a given type.
     *
     * @param tabular the tabular to fix
     * @param type the transfer object type
     * @return the fixed tabular
     */
    public static Tabular fixTabularFilters(
        Tabular tabular,
        TransferObjectType type
    ) {
        List<Filter> filtersToRemove = new ArrayList<>();
        for (Filter filter : tabular.getFilters()) {
            DataFilter dataFilter = (DataFilter) filter;
            DataFeatureReference dataFeatureReference =
                getDataFeatureReferenceForType(
                    type,
                    dataFilter.getDataFeature().getMember()
                );
            if (dataFeatureReference == null) {
                filtersToRemove.add(dataFilter);
            } else {
                dataFilter.setDataFeature(dataFeatureReference);
            }
        }
        EcoreUtil.removeAll(filtersToRemove);
        return tabular;
    }

    /**
     * Recursively fixes component references to match a target TransferObjectType.
     *
     * @param component the component to fix
     * @param type the target transfer object type
     */
    public static void fixReferences(
        Component component,
        TransferObjectType type
    ) {
        if (component.getHiddenBy() != null) {
            component.setHiddenBy(
                type
                    .getAllAttributes()
                    .stream()
                    .filter(a ->
                        a.getName().equals(component.getHiddenBy().getName())
                    )
                    .findFirst()
                    .orElse(null)
            );
        }
        if (component.getEnabledBy() != null) {
            component.setEnabledBy(
                type
                    .getAllAttributes()
                    .stream()
                    .filter(a ->
                        a.getName().equals(component.getEnabledBy().getName())
                    )
                    .findFirst()
                    .orElse(null)
            );
        }

        if (component instanceof SwitchView) {
            for (Group tab : ((SwitchView) component).getTabs()) {
                fixReferences(tab, type);
            }
        }
        if (component instanceof DataField) {
            DataField dataField = (DataField) component;
            DataFeatureReference dataFeatureReference =
                getDataFeatureReferenceForType(
                    type,
                    dataField.getDataFeature().getMember()
                );
            dataField.setDataFeature(dataFeatureReference);
        }
        if (component instanceof ReferenceField) {
            ReferenceField referenceField = (ReferenceField) component;
            RelationFeatureReference relationFeatureReference =
                getRelationFeatureReferenceForType(
                    type,
                    referenceField.getRelationFeature().getMember()
                );
            referenceField.setRelationFeature(relationFeatureReference);
        }
        if (component instanceof ActionGroup) {
            ActionGroup actionGroup = (ActionGroup) component;
            for (PerformableAction action : actionGroup.getActions()) {
                if (action instanceof Component) {
                    fixReferences((Component) action, type);
                }
            }
        }
        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component comp : container.getComponents()) {
                fixReferences(comp, type);
            }
        }
        if (component instanceof TabularReferenceField) {
            TabularReferenceField tabular = (TabularReferenceField) component;
            fixTabularColumns(
                tabular,
                (TransferObjectType) tabular
                    .getRelationFeature()
                    .getMember()
                    .getTarget()
            );
            fixTabularFilters(
                tabular,
                (TransferObjectType) tabular
                    .getRelationFeature()
                    .getMember()
                    .getTarget()
            );
        }
    }

    // ========================================
    // Phase 5 Batch 5.2: Binding Methods
    // ========================================

    /**
     * Checks if there's already an attribute binding for a given data feature.
     *
     * @param transferObject the transfer object type
     * @param dataFeature the data feature to check
     * @return true if binding exists
     */
    public static boolean hasAttributeBinding(
        TransferObjectType transferObject,
        DataFeature dataFeature
    ) {
        for (DataFeature attr : transferObject.getAllAttributes()) {
            DataMember dataMember = (DataMember) attr;
            if (
                dataMember.getMemberType() == MemberType.MAPPED &&
                dataMember.getBinding() != null &&
                dataMember.getBinding().isIdentical(dataFeature)
            ) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates an attribute binding for a given data feature.
     *
     * @param transferObject the transfer object type
     * @param dataFeature the data feature to bind
     * @return the created DataMember
     */
    public static DataMember createAttributeBinding(
        TransferObjectType transferObject,
        DataFeature dataFeature
    ) {
        DataMember attr = createAttribute(transferObject);

        attr.setName(dataFeature.getName());
        attr.setDataType(dataFeature.getDataType());
        attr.setRequired(dataFeature.isRequired());
        attr.setMemberType(MemberType.MAPPED);
        attr.setBinding(dataFeature);
        attr.setGetterExpression("");
        attr.setDefaultExpression("");

        return attr;
    }

    /**
     * Checks if there's already a relation binding for a given relation feature.
     *
     * @param transferObject the transfer object type
     * @param relationFeature the relation feature to check
     * @return true if binding exists
     */
    public static boolean hasRelationBinding(
        TransferObjectType transferObject,
        RelationFeature relationFeature
    ) {
        for (RelationFeature rel : transferObject.getAllRelations()) {
            OneWayRelationMember relation = (OneWayRelationMember) rel;
            if (
                relation.getMemberType() == MemberType.MAPPED &&
                relation.getBinding() != null &&
                relation.getBinding().isIdentical(relationFeature)
            ) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates a relation binding for a given relation feature.
     *
     * @param transferObject the transfer object type
     * @param relationFeature the relation feature to bind
     * @return the created OneWayRelationMember
     */
    public static OneWayRelationMember createRelationBinding(
        TransferObjectType transferObject,
        RelationFeature relationFeature
    ) {
        OneWayRelationMember rel = createOneWayRelation(
            transferObject,
            relationFeature.getTarget()
        );

        rel.setName(relationFeature.getName());
        rel.setLower(relationFeature.getLower());
        rel.setUpper(relationFeature.getUpper());
        rel.setMemberType(MemberType.MAPPED);
        rel.setBinding(relationFeature);
        rel.setGetterExpression("");
        rel.setDefaultExpression("");
        rel.setRangeExpression("");

        transferObject.getRelations().add(rel);

        return rel;
    }

    /**
     * Checks if there's already an operation binding for a given operation.
     *
     * @param transferObject the transfer object type
     * @param operation the operation to check
     * @return true if binding exists
     */
    public static boolean hasOperationBinding(
        TransferObjectType transferObject,
        Operation operation
    ) {
        for (Operation op : transferObject.getOperations()) {
            if (
                op.getOperationType() == OperationType.MAPPED &&
                op.getBinding() != null &&
                op.getBinding().equals(operation.getName())
            ) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates an operation binding for a given operation.
     *
     * @param transferObject the transfer object type
     * @param operation the operation to bind
     * @return the created Operation
     */
    public static Operation createOperationBinding(
        TransferObjectType transferObject,
        Operation operation
    ) {
        Operation op = createOperation(transferObject, null);

        op.setName(operation.getName());
        op.setOperationType(OperationType.MAPPED);
        op.setBody("");
        op.setBinding(operation.getName());

        if (operation.getInput() != null) {
            Parameter param = OperationFactory.eINSTANCE.createParameter();

            param.setName("input");
            param.setTarget(operation.getInput().getTarget());
            param.setLower(operation.getInput().getLower());
            param.setUpper(operation.getInput().getUpper());

            op.setInput(param);
        }

        if (operation.getOutput() != null) {
            Parameter param = OperationFactory.eINSTANCE.createParameter();

            param.setName("output");
            param.setTarget(operation.getOutput().getTarget());
            param.setLower(operation.getOutput().getLower());
            param.setUpper(operation.getOutput().getUpper());

            op.setOutput(param);
        }

        if (operation.getFaults() != null) {
            for (Parameter p : operation.getFaults()) {
                Parameter param = OperationFactory.eINSTANCE.createParameter();

                param.setName(p.getName());
                param.setTarget(p.getTarget());
                param.setLower(p.getLower());
                param.setUpper(p.getUpper());
                op.getFaults().add(param);
            }
        }

        transferObject.getOperations().add(op);

        return op;
    }

    // ========================================
    // Phase 5 Batch 5.3: Query/Selection Methods
    // ========================================

    /**
     * Gets missing elements from the view representation.
     *
     * @param transferObject the transfer object type
     * @return list of named elements not in the view
     */
    public static List<NamedElement> getMissingElementsFromView(
        TransferObjectType transferObject
    ) {
        EList<NamedElement> result = new UniqueEList<>();
        for (DataFeature attr : transferObject.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (!transferObject.getView().includesFeature(attr)) {
                    result.add(attr);
                }
            }
        }
        for (RelationFeature rel : transferObject.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (!transferObject.getView().includesFeature(rel)) {
                    result.add(rel);
                }
            }
        }
        for (Operation op : transferObject.getAllOperations()) {
            if (!transferObject.getView().includesFeature(op)) {
                result.add(op);
            }
        }
        return result;
    }

    /**
     * Gets missing elements from the form representation.
     *
     * @param transferObject the transfer object type
     * @return list of named elements not in the form
     */
    public static List<NamedElement> getMissingElementsFromForm(
        TransferObjectType transferObject
    ) {
        EList<NamedElement> result = new UniqueEList<>();
        for (DataFeature attr : transferObject.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (!transferObject.getForm().includesFeature(attr)) {
                    result.add(attr);
                }
            }
        }
        for (RelationFeature rel : transferObject.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (!transferObject.getForm().includesFeature(rel)) {
                    result.add(rel);
                }
            }
        }
        for (Operation op : transferObject.getAllOperations()) {
            if (!transferObject.getForm().includesFeature(op)) {
                result.add(op);
            }
        }
        return result;
    }

    /**
     * Adds features to all representations (view, form, table).
     *
     * @param transferObject the transfer object type
     * @return true if successful
     */
    public static boolean addFeaturesToRepresentations(
        TransferObjectType transferObject
    ) {
        for (DataFeature attr : transferObject.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (!transferObject.getView().includesFeature(attr)) {
                    addDataField(transferObject.getView(), attr);
                }

                if (!transferObject.getForm().includesFeature(attr)) {
                    addDataField(transferObject.getForm(), attr);
                }

                if (!transferObject.getTable().includesFeature(attr)) {
                    addDataColumn(transferObject.getTable(), attr);
                }

                if (!transferObject.getTable().includesFeature(attr)) {
                    addDataFilter(transferObject.getTable(), attr);
                }
            }
        }

        for (RelationFeature rel : transferObject.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (!transferObject.getView().includesFeature(rel)) {
                    addTabularReferenceField(transferObject.getView(), rel);
                }

                if (!transferObject.getForm().includesFeature(rel)) {
                    addTabularReferenceField(transferObject.getForm(), rel);
                }
            }
        }

        for (Operation op : transferObject.getAllOperations()) {
            if (!transferObject.getView().includesFeature(op)) {
                addOperationForm(transferObject.getView(), op);
            }
        }

        return true;
    }

    /**
     * Gets non-query attributes from a transfer object type.
     *
     * @param transferObject the transfer object type
     * @return list of data features that are not queries
     */
    public static List<DataFeature> getTransferObjectTypeAttributes(
        TransferObjectType transferObject
    ) {
        UniqueEList<DataFeature> ret = new UniqueEList<DataFeature>();
        for (DataFeature attr : transferObject.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                ret.add(attr);
            }
        }
        return ret;
    }

    /**
     * Gets selectable attributes for a tabular element.
     *
     * @param tabular the tabular element
     * @return list of selectable data features
     */
    public static List<DataFeature> getTabularSelectableAttributes(
        Tabular tabular
    ) {
        TransferObjectType transfer =
            (TransferObjectType) tabular.getColumnsOwner();
        return getTransferObjectTypeAttributes(transfer);
    }

    /**
     * Gets selectable attributes for a transfer object view.
     *
     * @param view the transfer object view
     * @return list of selectable data features
     */
    public static List<DataFeature> getTransferObjectViewSelectableAttributes(
        TransferObjectView view
    ) {
        TransferObjectType transfer = (TransferObjectType) view.eContainer();
        return getTransferObjectTypeAttributes(transfer);
    }

    /**
     * Gets the caption for a filter operation type.
     *
     * @param filterOperationType the filter operation type
     * @return the literal string or empty string if null
     */
    public static String getFilterOperationTypeCaption(
        FilterOperationType filterOperationType
    ) {
        if (filterOperationType == null) {
            return "";
        } else {
            return filterOperationType.getLiteral();
        }
    }

    /**
     * Gets available filter operation candidates for a data filter.
     *
     * @param filter the data filter
     * @return collection of valid filter operation types
     */
    public static Collection<FilterOperationType> getFilterOperationCandidates(
        DataFilter filter
    ) {
        DataMember dataMember = filter.getDataFeature().getMember();

        if (dataMember.getDataType() instanceof StringType) {
            return List.of(
                FilterOperationType.EQUAL,
                FilterOperationType.NOT_EQUAL,
                FilterOperationType.LIKE,
                FilterOperationType.GREATER,
                FilterOperationType.GREATER_OR_EQUAL,
                FilterOperationType.LESS,
                FilterOperationType.LESS_OR_EQUAL,
                FilterOperationType.IS_EMPTY,
                FilterOperationType.IS_NOT_EMPTY
            );
        } else if (
            dataMember.getDataType() instanceof NumericType ||
            dataMember.getDataType() instanceof TimestampType ||
            dataMember.getDataType() instanceof TimeType ||
            dataMember.getDataType() instanceof DateType
        ) {
            return List.of(
                FilterOperationType.EQUAL,
                FilterOperationType.NOT_EQUAL,
                FilterOperationType.GREATER,
                FilterOperationType.GREATER_OR_EQUAL,
                FilterOperationType.LESS,
                FilterOperationType.LESS_OR_EQUAL,
                FilterOperationType.IS_EMPTY,
                FilterOperationType.IS_NOT_EMPTY
            );
        } else if (dataMember.getDataType() instanceof PasswordType) {
            return List.of(
                FilterOperationType.IS_EMPTY,
                FilterOperationType.IS_NOT_EMPTY
            );
        } else if (dataMember.getDataType() instanceof BooleanType) {
            return List.of(
                FilterOperationType.EQUAL,
                FilterOperationType.IS_EMPTY,
                FilterOperationType.IS_NOT_EMPTY
            );
        } else if (dataMember.getDataType() instanceof EnumerationType) {
            return List.of(
                FilterOperationType.EQUAL,
                FilterOperationType.NOT_EQUAL,
                FilterOperationType.IS_EMPTY,
                FilterOperationType.IS_NOT_EMPTY
            );
        } else if (dataMember.getDataType() instanceof BinaryType) {
            return List.of();
        }
        return List.of();
    }

    /**
     * Gets compatible transfer objects for mapping.
     *
     * @param transferObject the transfer object type
     * @return list of compatible transfer object types
     */
    public static UniqueEList<TransferObjectType> getCompatibleTransferObjects(
        TransferObjectType transferObject
    ) {
        EList<TransferObjectType> result = new UniqueEList<>();

        result.add(transferObject);

        if (transferObject.isMapped()) {
            for (hu.blackbelt.judo.meta.esm.structure.Class cls : transferObject
                .getMapping()
                .getTarget()
                .getSelfAndAllSubClasses()) {
                EntityType entity = (EntityType) cls;

                result.add(entity);

                Collection<EStructuralFeature.Setting> usages =
                    EcoreUtil.UsageCrossReferencer.find(
                        transferObject,
                        transferObject.eResource()
                    );

                for (EStructuralFeature.Setting use : usages) {
                    if (use.getEObject() instanceof TransferObjectType) {
                        TransferObjectType obj =
                            (TransferObjectType) use.getEObject();

                        if (
                            obj.isMapped() &&
                            obj.getMapping().getTarget().isIdentical(entity)
                        ) {
                            result.add(obj);
                        }
                    }
                }
            }
        }

        return (UniqueEList<TransferObjectType>) result;
    }

    /**
     * Gets transfer objects accessible from an actor type.
     *
     * @param actorType the actor type
     * @return list of accessible transfer object types
     */
    public static UniqueEList<TransferObjectType> getAccessibleTransferObjects(
        ActorType actorType
    ) {
        UniqueEList<TransferObjectType> objects = new UniqueEList<>();

        if (actorType.getPrincipal() != null) {
            objects.add(actorType.getPrincipal());
            getAccessibleTransferObjects(actorType.getPrincipal(), objects);
        }

        for (Access access : actorType.getAccesses()) {
            TransferObjectType target = (TransferObjectType) access.getTarget();
            if (!objects.contains(target)) {
                objects.add(target);
                getAccessibleTransferObjects(target, objects);
            }
        }

        return objects;
    }

    /**
     * Recursively collects accessible transfer objects.
     *
     * @param transferObject the transfer object type
     * @param objects the collection to add to
     * @return the updated collection
     */
    public static UniqueEList<TransferObjectType> getAccessibleTransferObjects(
        TransferObjectType transferObject,
        UniqueEList<TransferObjectType> objects
    ) {
        for (RelationFeature relation : transferObject.getAllRelations()) {
            TransferObjectType target =
                (TransferObjectType) relation.getTarget();
            if (!objects.contains(target)) {
                objects.add(target);
                getAccessibleTransferObjects(target, objects);
            }
        }

        for (Operation operation : transferObject.getAllOperations()) {
            if (operation.getOutput() != null) {
                TransferObjectType target = (TransferObjectType) operation
                    .getOutput()
                    .getTarget();
                if (!objects.contains(target)) {
                    objects.add(target);
                    getAccessibleTransferObjects(target, objects);
                }
            }
        }

        return objects;
    }

    /**
     * Gets the owner transfer object from a visual element.
     *
     * @param visualElement the visual element
     * @return the owning transfer object type, or null
     */
    public static TransferObjectType getOwnerTransferObject(
        VisualElement visualElement
    ) {
        if (visualElement instanceof Component) {
            Component component = (Component) visualElement;
            return (TransferObjectType) component.getRoot().eContainer();
        } else if (visualElement instanceof MenuItem) {
            MenuItem menuItem = (MenuItem) visualElement;
            ActorType actorType = (ActorType) menuItem.eContainer();
            return actorType.getPrincipal();
        } else if (visualElement instanceof MenuItemOperation) {
            MenuItemOperation menuItem = (MenuItemOperation) visualElement;
            ActorType actorType = (ActorType) menuItem.eContainer();
            return actorType.getPrincipal();
        } else if (visualElement instanceof TableOperation) {
            TableOperation tableOperation = (TableOperation) visualElement;
            return (TransferObjectType) (
                (Component) tableOperation.eContainer()
            ).getRoot().eContainer();
        }
        return null;
    }

    /**
     * Gets data members of a specific type from a visual element's owner.
     *
     * @param visualElement the visual element
     * @param dataType the data type class to filter by
     * @return list of matching data members
     */
    public static List<DataMember> getTypedDataMembers(
        VisualElement visualElement,
        java.lang.Class<? extends DataType> dataType
    ) {
        DataMember dm = null;
        if (visualElement instanceof DataField) {
            DataField dataField = (DataField) visualElement;
            dm = dataField.getDataFeature().getMember();
        }
        final DataMember dmFinal = dm;

        UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
        TransferObjectType transfer = getOwnerTransferObject(visualElement);
        if (transfer != null) {
            elist.addAll(
                transfer
                    .getAllAttributes()
                    .stream()
                    .filter(a -> dataType.isInstance(a.getDataType()))
                    .filter(
                        a ->
                            dmFinal == null ||
                            !a.getName().equals(dmFinal.getName())
                    )
                    .map(a -> (DataMember) a)
                    .collect(Collectors.toList())
            );
        }

        // we are only interested in row operations since table operations rely on the owner's boolean attributes which are already collected above
        if (
            visualElement instanceof OperationForm operationForm &&
            operationForm.eContainer() instanceof
                TableOperation tableOperation &&
            tableOperation.isRowOperation()
        ) {
            Tabular tabular = (Tabular) tableOperation.eContainer();
            if (
                tabular instanceof TabularReferenceField tabularReferenceField
            ) {
                elist.addAll(
                    tabularReferenceField
                        .getRelationFeature()
                        .getMember()
                        .getTarget()
                        .getAllAttributes()
                        .stream()
                        .filter(a -> dataType.isInstance(a.getDataType()))
                        .map(a -> (DataMember) a)
                        .collect(Collectors.toList())
                );
            }
        }

        return elist;
    }

    /**
     * Gets boolean data members from a visual element's owner.
     */
    public static List<DataMember> getBooleanDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, BooleanType.class);
    }

    /**
     * Gets numeric data members from a visual element's owner.
     */
    public static List<DataMember> getNumericDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, NumericType.class);
    }

    /**
     * Gets date data members from a visual element's owner.
     */
    public static List<DataMember> getDateDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, DateType.class);
    }

    /**
     * Gets timestamp data members from a visual element's owner.
     */
    public static List<DataMember> getTimestampDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, TimestampType.class);
    }

    /**
     * Gets time data members from a visual element's owner.
     */
    public static List<DataMember> getTimeDataMembers(
        VisualElement visualElement
    ) {
        return getTypedDataMembers(visualElement, TimeType.class);
    }

    /**
     * Gets the hiddenBy reference from a visual element.
     */
    public static DataFeature getHiddenBy(VisualElement visualElement) {
        if (visualElement instanceof Component) {
            return ((Component) visualElement).getHiddenBy();
        } else if (visualElement instanceof MenuItem) {
            return ((MenuItem) visualElement).getHiddenBy();
        }
        return null;
    }

    /**
     * Gets the enabledBy reference from a visual element.
     */
    public static DataFeature getEnabledBy(VisualElement visualElement) {
        if (visualElement instanceof Component) {
            return ((Component) visualElement).getEnabledBy();
        } else if (visualElement instanceof MenuItem) {
            return ((MenuItem) visualElement).getEnabledBy();
        }
        return null;
    }

    /**
     * Gets available data members for a data field.
     */
    public static List<DataMember> getAvailableDataFieldMembers(
        DataField dataField
    ) {
        UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
        TransferObjectType transfer = getOwnerTransferObject(dataField);
        if (transfer != null) {
            elist.addAll(
                transfer
                    .getAllAttributes()
                    .stream()
                    .map(a -> (DataMember) a)
                    .collect(Collectors.toList())
            );
        }
        return elist;
    }

    /**
     * Gets available relation features for a tabular reference field.
     */
    public static List<
        RelationFeature
    > getAvailableTabularReferenceFieldMembers(
        TabularReferenceField tabularRefField
    ) {
        UniqueEList<RelationFeature> elist = new UniqueEList<RelationFeature>();

        TransferObjectType transfer = getOwnerTransferObject(tabularRefField);
        if (transfer != null) {
            elist.addAll(
                transfer.getAllRelations().stream().collect(Collectors.toList())
            );
        }

        return elist;
    }

    /**
     * Gets available aggregated/composition collection relations for a RelationColumn.
     * Only returns OneWayRelationMember relations that are aggregation or composition
     * and are collections (upper != 1), to avoid N+1 select problems from associations.
     */
    public static List<RelationFeature> getAvailableRelationColumnMembers(
        RelationColumn relationColumn
    ) {
        UniqueEList<RelationFeature> elist = new UniqueEList<RelationFeature>();
        if (relationColumn.eContainer() instanceof Tabular) {
            Tabular tabular = (Tabular) relationColumn.eContainer();
            TransferObjectType transfer = (TransferObjectType) tabular.getColumnsOwner();
            if (transfer != null) {
                elist.addAll(
                    getAllRelationFeatures(transfer)
                        .stream()
                        .filter(r -> r instanceof OneWayRelationMember)
                        .filter(r -> {
                            OneWayRelationMember owrm = (OneWayRelationMember) r;
                            return owrm.isComposition() ||
                                   owrm.getRelationKind() == RelationKind.AGGREGATION;
                        })
                        .filter(r -> r.getUpper() != 1)
                        .collect(Collectors.toList())
                );
            }
        }
        return elist;
    }

    /**
     * Gets available data features for a RelationColumn's display attribute.
     * Returns the data members of the relation target type.
     */
    public static List<DataMember> getAvailableRelationColumnDataFeatures(
        RelationColumn relationColumn
    ) {
        UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
        if (relationColumn.getRelationFeature() != null) {
            RelationFeature relFeature = relationColumn.getRelationFeature().getMember();
            if (relFeature != null && relFeature.getTarget() != null) {
                elist.addAll(getAllDataMembers(relFeature.getTarget()));
            }
        }
        return elist;
    }

    /**
     * Gets available operations for an operation form.
     */
    public static List<Operation> getAvailableOperationFormMembers(
        OperationForm operationForm
    ) {
        UniqueEList<Operation> elist = new UniqueEList<Operation>();
        TransferObjectType transfer = getOwnerTransferObject(operationForm);
        if (transfer != null) {
            elist.addAll(
                transfer
                    .getAllOperations()
                    .stream()
                    .collect(Collectors.toList())
            );
        }

        return elist;
    }

    /**
     * Gets available containers for a performable action.
     */
    public static List<Container> getAvaliableActionContainers(
        PerformableAction performableAction
    ) {
        UniqueEList<Container> elist = new UniqueEList<Container>();

        if (performableAction instanceof Component) {
            Component component = (Component) performableAction;
            elist.addAll(
                getAllInstancesOf(component, UiPackage.eINSTANCE.getContainer())
                    .stream()
                    .map(v -> (Container) v)
                    .filter(g -> g.getRoot() == component.getRoot())
                    .toList()
            );
        }

        return elist;
    }

    /**
     * Gets the entity type from a class.
     */
    public static EntityType getEntityType(
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        EntityType entityType = null;
        if (clazz instanceof EntityType) {
            entityType = (EntityType) clazz;
        } else if (clazz.isMapped()) {
            entityType = ((TransferObjectType) clazz).getMappedEntity();
        }
        return entityType;
    }

    /**
     * Checks if an entity is assignable from another.
     */
    public static boolean isEntityAssignable(
        hu.blackbelt.judo.meta.esm.structure.Class base,
        hu.blackbelt.judo.meta.esm.structure.Class test
    ) {
        EntityType baseE = getEntityType(base);
        EntityType testE = getEntityType(test);

        return (
            testE != null &&
            baseE != null &&
            testE.getSelfAndAllSubClasses().contains(baseE)
        );
    }

    /**
     * Gets available static create access points for a reference typed element.
     */
    public static List<Access> getAvaliableStaticCreateAccess(
        ReferenceTypedElement refTypedElement
    ) {
        UniqueEList<Access> elist = new UniqueEList<Access>();

        if (refTypedElement.getTarget().isMapped()) {
            elist.addAll(
                getAllInstancesOf(
                    refTypedElement,
                    AccesspointPackage.eINSTANCE.getAccess()
                )
                    .stream()
                    .map(v -> (Access) v)
                    .filter(a -> a.getTarget().isMapped())
                    .filter(a -> a.isCreateAllowed())
                    .filter(a ->
                        isEntityAssignable(
                            refTypedElement.getTarget(),
                            a.getTarget()
                        )
                    )
                    .toList()
            );
        }

        return elist;
    }

    /**
     * Collects all menu item group descendants recursively.
     */
    private static void collectAllDescendants(
        MenuItem menuItem,
        List<MenuItemGroup> collection
    ) {
        if (menuItem instanceof MenuItemGroup) {
            MenuItemGroup mg = (MenuItemGroup) menuItem;
            collection.add(mg);
            for (MenuItem mi : mg.getMenuItems()) {
                collectAllDescendants(mi, collection);
            }
        }
    }

    /**
     * Gets all descendant menu item groups.
     */
    public static List<MenuItemGroup> getAllDescendantsGroup(
        MenuItem menuItem
    ) {
        List<MenuItemGroup> ret = new UniqueEList<MenuItemGroup>();
        collectAllDescendants(menuItem, ret);
        return ret;
    }

    /**
     * Gets selectable menu item groups for a menu item.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static List<MenuItemGroup> getSelectableMenuItemGroups(
        MenuItem menuItem
    ) {
        List<MenuItemGroup> descendants = getAllDescendantsGroup(menuItem);

        EList<MenuItemGroup> ret = new BasicEList(
            ((ActorType) menuItem.eContainer()).getMenuItems()
                .stream()
                .filter(m -> m instanceof MenuItemGroup)
                .filter(m -> !descendants.contains(m))
                .sorted(Comparator.comparing(MenuItem::getEffectiveLabel))
                .collect(Collectors.toList())
        );
        return ret;
    }

    /**
     * Gets selectable output navigation accesses for an operation form.
     */
    public static List<Access> getSelectableOutputNavigationAccesses(
        OperationForm operationForm
    ) {
        List<Access> ret = new UniqueEList<>();
        ret.add(null);
        TransferObjectType outputType = operationForm
            .getOperationReference()
            .getMember()
            .getOutputType();
        if (outputType == null) {
            return ret;
        }

        ret.addAll(
            getAllInstancesOf(
                operationForm,
                AccesspointPackage.eINSTANCE.getAccess()
            )
                .stream()
                .map(v -> (Access) v)
                .filter(a -> a.getTarget().isMapped())
                .filter(a -> isEntityAssignable(outputType, a.getTarget()))
                .toList()
        );

        return ret;
    }

    /**
     * Gets selectable menu item operation accesses.
     */
    public static List<Access> getSelectableMenuItemOperationAccesses(
        MenuItemOperation menuItemOperation
    ) {
        List<Access> ret = new UniqueEList<>();
        ret.add(null);
        ret.addAll(
            getAllInstancesOf(
                getModel(menuItemOperation),
                AccesspointPackage.eINSTANCE.getAccess()
            )
                .stream()
                .map(v -> (Access) v)
                .filter(a -> a.getUpper() > 0)
                .filter(a -> a.getTarget() instanceof TransferObjectType)
                .toList()
        );
        return ret;
    }

    /**
     * Gets selectable transfer objects for a menu item operation.
     */
    public static List<
        TransferObjectType
    > getSelectableMenuItemOperationTransferObjects(
        MenuItemOperation menuItemOperation
    ) {
        List<TransferObjectType> ret = new UniqueEList<>();

        if (menuItemOperation.getTargetAccess() != null) {
            ret.add(
                (TransferObjectType) menuItemOperation
                    .getTargetAccess()
                    .getTarget()
            );
        } else {
            ret.addAll(
                getAllInstancesOf(
                    getModel(menuItemOperation),
                    StructurePackage.eINSTANCE.getTransferObjectType()
                )
                    .stream()
                    .map(t -> (TransferObjectType) t)
                    .toList()
            );
        }
        return ret;
    }

    /**
     * Gets selectable operations for a menu item operation.
     */
    public static List<Operation> getSelectableMenuItemOperations(
        MenuItemOperation menuItemOperation
    ) {
        List<Operation> ret = new UniqueEList<>();

        if (menuItemOperation.getTargetTransferObjectType() == null) {
            return ret;
        }

        if (menuItemOperation.getTargetAccess() != null) {
            ret.addAll(
                menuItemOperation
                    .getTargetTransferObjectType()
                    .getAllOperations()
                    .stream()
                    .filter(o -> o.getOperationType() == OperationType.INSTANCE)
                    .toList()
            );
        } else {
            ret.addAll(
                menuItemOperation
                    .getTargetTransferObjectType()
                    .getAllOperations()
                    .stream()
                    .filter(o -> o.getOperationType() == OperationType.STATIC)
                    .toList()
            );
        }
        return ret;
    }

    /**
     * Updates the operation name on a MenuItemOperation's OperationForm.
     *
     * @param menuItemOperation the menu item operation
     * @param operation the operation to get the name from
     * @return true
     */
    public static boolean updateOperationMenuItemOperationName(
        MenuItemOperation menuItemOperation,
        Operation operation
    ) {
        menuItemOperation.getOperationForm().setName(operation.getName());
        menuItemOperation.getOperationForm().setOperation(operation.getName());
        return true;
    }

    /**
     * Gets available operations for a table.
     */
    public static List<Operation> availableOperationsForTable(Tabular tabular) {
        List<Operation> ret = new UniqueEList<>();
        Set<Operation> existingOps = tabular
            .getTableOperations()
            .stream()
            .filter(f -> !f.isIsBulk())
            .map(f -> f.getOperationForm().getOperationReference().getMember())
            .collect(Collectors.toSet());

        TransferObjectType owner = (TransferObjectType) tabular
            .getRoot()
            .eContainer();

        if (tabular instanceof TransferObjectTable) {
            ret.addAll(
                owner
                    .getAllOperations()
                    .stream()
                    .filter(o -> o.getOperationType() == OperationType.STATIC)
                    .filter(o -> !existingOps.contains(o))
                    .collect(Collectors.toSet())
            );
        }
        if (tabular instanceof TabularReferenceField) {
            ret.addAll(
                owner
                    .getAllOperations()
                    .stream()
                    .filter(o -> o.getOperationType() != OperationType.ABSTRACT)
                    .filter(
                        o -> o.getOperationType() != OperationType.INITIALIZER
                    )
                    .filter(o -> !existingOps.contains(o))
                    .collect(Collectors.toSet())
            );
        }
        return ret;
    }

    /**
     * Gets available bulk operations for a table.
     */
    public static List<Operation> availableBulkOperationsForTable(
        Tabular tabular
    ) {
        List<Operation> ret = new UniqueEList<>();
        Set<Operation> existingOps = tabular
            .getTableOperations()
            .stream()
            .filter(f -> f.isIsBulk())
            .map(f -> f.getOperationForm().getOperationReference().getMember())
            .collect(Collectors.toSet());

        TransferObjectType owner = (TransferObjectType) tabular
            .getRoot()
            .eContainer();
        if (tabular instanceof TransferObjectTable) {
            ret.addAll(
                tabular
                    .getColumnsOwner()
                    .getAllOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getOperationType() == OperationType.INSTANCE ||
                            o.getOperationType() == OperationType.MAPPED
                    )
                    .filter(o -> o.getInput() == null && o.getOutput() == null)
                    .filter(o -> !existingOps.contains(o))
                    .collect(Collectors.toSet())
            );
        }
        if (tabular instanceof TabularReferenceField) {
            ret.addAll(
                tabular
                    .getColumnsOwner()
                    .getAllOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getOperationType() == OperationType.INSTANCE ||
                            o.getOperationType() == OperationType.MAPPED
                    )
                    .filter(o -> o.getInput() == null && o.getOutput() == null)
                    .filter(o -> !existingOps.contains(o))
                    .collect(Collectors.toSet())
            );
        }
        return ret;
    }

    /**
     * Gets available operations for table rows.
     */
    public static List<Operation> availableOperationsForTableRow(
        Tabular tabular
    ) {
        List<Operation> ret = new UniqueEList<>();
        Set<Operation> existingOps = tabular
            .getRowOperations()
            .stream()
            .map(f -> f.getOperationForm().getOperationReference().getMember())
            .collect(Collectors.toSet());
        if (tabular instanceof TransferObjectTable) {
            ret.addAll(
                tabular
                    .getColumnsOwner()
                    .getAllOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getOperationType() == OperationType.INSTANCE ||
                            o.getOperationType() == OperationType.MAPPED
                    )
                    .filter(o -> !existingOps.contains(o))
                    .collect(Collectors.toSet())
            );
        }
        if (tabular instanceof TabularReferenceField) {
            ret.addAll(
                tabular
                    .getColumnsOwner()
                    .getAllOperations()
                    .stream()
                    .filter(
                        o ->
                            o.getOperationType() == OperationType.INSTANCE ||
                            o.getOperationType() == OperationType.MAPPED
                    )
                    .filter(o -> !existingOps.contains(o))
                    .collect(Collectors.toSet())
            );
        }
        return ret;
    }

    /**
     * Checks if an operation form is for a bulk operation.
     */
    public static Boolean isOperationBulk(OperationForm operationForm) {
        TableOperation tableOperation =
            (TableOperation) operationForm.eContainer();
        return tableOperation.isIsBulk();
    }

    /**
     * Gets available condition attributes for an operation form.
     */
    public static List<DataFeature> getAvailableConditionAttributes(
        OperationForm operationForm
    ) {
        List<DataFeature> ret = new UniqueEList<>();

        TableOperation tableOperation =
            (TableOperation) operationForm.eContainer();

        OperationReference opRef = operationForm.getOperationReference();
        if (tableOperation.isIsBulk() || opRef == null) {
            return ret;
        }
        TransferObjectType transfer = (TransferObjectType) opRef
            .getMember()
            .eContainer();

        ret.addAll(
            transfer
                .getAllAttributes()
                .stream()
                .filter(a -> (a.getDataType() instanceof BooleanType))
                .collect(Collectors.toList())
        );

        return ret;
    }

    /**
     * Gets representation types for a tabular reference field.
     */
    public static List<String> getRepresentationTypes(
        TabularReferenceField tabularRefField
    ) {
        List<String> ret = new UniqueEList<>();
        ret.add("table");
        if (
            tabularRefField.getRelationFeature().getMember().isAssociation() &&
            tabularRefField.getRoot() instanceof TransferObjectView
        ) {
            ret.add("button");
        }
        if (tabularRefField.getRelationFeature().getMember().getUpper() == -1) {
            ret.add("tag");
            ret.add("card");
        }
        return ret;
    }

    /**
     * Gets representation types for a transfer object table.
     */
    public static List<String> getRepresentationTypesForTable(
        TransferObjectTable table
    ) {
        List<String> ret = new UniqueEList<>();
        ret.add("table");
        ret.add("card");
        return ret;
    }

    /**
     * Gets tooltip for a primitive typed element.
     */
    public static String getTooltip(PrimitiveTypedElement element) {
        return (
            element.getFQName() +
            " : " +
            element.getDataType().getDisplayLabel()
        );
    }

    /**
     * Gets tooltip for a data member.
     */
    public static String getTooltipForDataMember(DataMember member) {
        return (
            member.getFQName() +
            " : " +
            member.getDataType().getDisplayLabel() +
            ((member.getGetterExpression() != null)
                ? member.getGetterExpression()
                : "")
        );
    }

    // ========================================
    // ActorType Color Property Setters
    // ========================================

    public static void updatePrimaryColor(ActorType actorType, String value) {
        actorType.setPrimaryColor(value);
    }

    public static void updateSecondaryColor(ActorType actorType, String value) {
        actorType.setSecondaryColor(value);
    }

    public static void updateTextPrimaryColor(
        ActorType actorType,
        String value
    ) {
        actorType.setTextPrimaryColor(value);
    }

    public static void updateTextSecondaryColor(
        ActorType actorType,
        String value
    ) {
        actorType.setTextSecondaryColor(value);
    }

    public static void updateBackgroundColor(
        ActorType actorType,
        String value
    ) {
        actorType.setBackgroundColor(value);
    }

    public static void updateSubtitleColor(ActorType actorType, String value) {
        actorType.setSubtitleColor(value);
    }

    public static void updatePaperBackgroundColor(
        ActorType actorType,
        String value
    ) {
        actorType.setPaperBackgroundColor(value);
    }

    // ========================================
    // Visible Columns/Filters
    // ========================================

    public static EList<AbstractColumnReference> getVisibleColumns(
        TabularReferenceField tabularReferenceField
    ) {
        UniqueEList<AbstractColumnReference> result = new UniqueEList<>();
        result.addAll(tabularReferenceField.getColumns());
        return result;
    }

    public static EList<AbstractFilterReference> getVisibleFilters(
        TabularReferenceField tabularReferenceField
    ) {
        UniqueEList<AbstractFilterReference> result = new UniqueEList<>();
        result.addAll(tabularReferenceField.getFilters());
        return result;
    }

    // ========================================
    // Complex Model Operations
    // ========================================

    /**
     * Deletes a class reference based on its type.
     */
    public static Boolean deleteReference(ClassReference classReference) {
        if (classReference instanceof Mapping) {
            TransferObjectType owner =
                (TransferObjectType) classReference.eContainer();
            EcoreUtil.remove(classReference);
            purifyTransferObject(owner);
        } else if (classReference instanceof Access) {
            deleteAccess((Access) classReference);
        } else if (classReference instanceof RelationFeature) {
            deleteRelation((RelationFeature) classReference);
        } else {
            EcoreUtil.remove(classReference);
        }
        return true;
    }

    /**
     * Deletes the class and all of the references that designate the class.
     */
    public static Boolean deleteClass(
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        EList<hu.blackbelt.judo.meta.esm.structure.Class> superClasses =
            clazz.getAllSuperClasses();

        for (DataFeature attr : new UniqueEList<>(clazz.getAttributes())) {
            deleteAttribute(attr);
        }

        for (RelationFeature relation : new UniqueEList<>(
            clazz.getRelations()
        )) {
            deleteRelation(relation);
        }

        for (EObject obj : getAllInstancesOf(
            clazz,
            StructurePackage.eINSTANCE.getClassReference()
        )) {
            ClassReference reference = (ClassReference) obj;
            if (reference.getTarget().isIdentical(clazz)) {
                deleteReference(reference);
            }
        }

        for (hu.blackbelt.judo.meta.esm.structure.Class superClass : superClasses) {
            purifyTransferObject((TransferObjectType) superClass);
        }

        EcoreUtil.remove(clazz);
        return true;
    }

    /**
     * Sets an entity as abstract and updates related references.
     */
    public static Boolean setEntityAbstract(
        EntityType entityType,
        Boolean value
    ) {
        entityType.setAbstract(value);

        if (value) {
            entityType.setCreateable(false);

            EList<EObject> relations = getAllInstancesOf(
                entityType,
                StructurePackage.eINSTANCE.getEClassifier(
                    "ReferenceTypedElement"
                )
            );
            Iterator<EObject> iter = relations.iterator();

            while (iter.hasNext()) {
                ReferenceTypedElement reference =
                    (ReferenceTypedElement) iter.next();
                TransferObjectType trObj =
                    (TransferObjectType) reference.getTarget();

                if (trObj.isMapped()) {
                    EntityType entity = (EntityType) trObj
                        .getMapping()
                        .getTarget();

                    if (entity.isAbstract()) {
                        if (reference instanceof RelationFeature) {
                            ((RelationFeature) reference).setCreateable(false);
                        }
                    }
                }
            }
        }

        return value;
    }

    /**
     * Deletes the package recursively with all classes within the package.
     */
    public static Boolean deletePackage(Package pkg) {
        UniqueEList<NamespaceElement> elements = new UniqueEList<>();
        elements.addAll(pkg.getElements());

        Iterator<NamespaceElement> iter = elements.iterator();

        while (iter.hasNext()) {
            NamespaceElement element = iter.next();

            if (element instanceof Package) {
                deletePackage((Package) element);
            } else if (
                element instanceof hu.blackbelt.judo.meta.esm.structure.Class
            ) {
                deleteClass(
                    (hu.blackbelt.judo.meta.esm.structure.Class) element
                );
            } else if (element instanceof Measure) {
                deleteMeasure((Measure) element);
            }
        }

        EcoreUtil.remove(pkg);
        return true;
    }

    /**
     * Creates an operation that overrides an inherited operation.
     */
    public static Operation overrideOperation(
        TransferObjectType transferObjectType,
        InheritedOperationReference inheritedOperation
    ) {
        Operation superOperation = inheritedOperation.getMember();
        Operation operation = createOperation(transferObjectType, null);

        operation.setName(superOperation.getName());

        if (superOperation.getOperationType() == OperationType.STATIC) {
            operation.setOperationType(OperationType.STATIC);
        }

        if (superOperation.getInput() != null) {
            operation.setInputType(superOperation.getInputType());
            operation.getInput().setLower(superOperation.getInput().getLower());
            operation.getInput().setUpper(superOperation.getInput().getUpper());
        }

        if (superOperation.getOutput() != null) {
            operation.setOutputType(superOperation.getOutputType());
            operation
                .getOutput()
                .setLower(superOperation.getOutput().getLower());
            operation
                .getOutput()
                .setUpper(superOperation.getOutput().getUpper());
        }

        return operation;
    }

    /**
     * Replaces a one-way relation with a two-way relation.
     */
    public static TwoWayRelationMember replaceOneWayRelation(
        OneWayRelationMember oneWayRelation
    ) {
        TwoWayRelationMember twoWayRelation = createTwoWayRelation(
            (TransferObjectType) oneWayRelation.eContainer(),
            oneWayRelation.getTarget()
        );

        twoWayRelation.setName(oneWayRelation.getName());
        twoWayRelation.setLower(oneWayRelation.getLower());
        twoWayRelation.setUpper(oneWayRelation.getUpper());

        twoWayRelation.setDefaultExpression(
            oneWayRelation.getDefaultExpression()
        );
        twoWayRelation.setRangeExpression(oneWayRelation.getRangeExpression());

        twoWayRelation.setCreateable(oneWayRelation.isCreateable());
        twoWayRelation.setUpdateable(oneWayRelation.isUpdateable());
        twoWayRelation.setDeleteable(oneWayRelation.isDeleteable());

        twoWayRelation.setReverseCascadeDelete(
            oneWayRelation.isReverseCascadeDelete()
        );

        Collection<EStructuralFeature.Setting> usages =
            EcoreUtil.UsageCrossReferencer.find(
                oneWayRelation,
                oneWayRelation.eResource()
            );

        for (EStructuralFeature.Setting use : usages) {
            if (
                use.getEObject() instanceof OneWayRelationMember &&
                use.getEStructuralFeature().getName().equals("binding")
            ) {
                ((OneWayRelationMember) use.getEObject()).setBinding(
                    twoWayRelation
                );
            }

            if (
                use.getEObject() instanceof ReferenceField &&
                use.getEStructuralFeature().getName().equals("relationFeature")
            ) {
                ((ReferenceField) use.getEObject()).setRelationFeature(
                    twoWayRelation
                );
            }
        }

        deleteRelation(oneWayRelation);
        purifyRelation(twoWayRelation);

        return twoWayRelation;
    }

    /**
     * Replaces a two-way relation with a one-way relation.
     */
    public static OneWayRelationMember replaceTwoWayRelation(
        TwoWayRelationMember twoWayRelation
    ) {
        OneWayRelationMember oneWayRelation = createOneWayRelation(
            (TransferObjectType) twoWayRelation.eContainer(),
            twoWayRelation.getTarget()
        );

        oneWayRelation.setName(twoWayRelation.getName());
        oneWayRelation.setLower(twoWayRelation.getLower());
        oneWayRelation.setUpper(twoWayRelation.getUpper());

        oneWayRelation.setDefaultExpression(
            twoWayRelation.getDefaultExpression()
        );
        oneWayRelation.setRangeExpression(twoWayRelation.getRangeExpression());

        oneWayRelation.setCreateable(twoWayRelation.isCreateable());
        oneWayRelation.setUpdateable(twoWayRelation.isUpdateable());
        oneWayRelation.setDeleteable(twoWayRelation.isDeleteable());

        oneWayRelation.setReverseCascadeDelete(
            twoWayRelation.isReverseCascadeDelete()
        );

        Collection<EStructuralFeature.Setting> usages =
            EcoreUtil.UsageCrossReferencer.find(
                twoWayRelation,
                twoWayRelation.eResource()
            );

        for (EStructuralFeature.Setting use : usages) {
            if (
                use.getEObject() instanceof OneWayRelationMember &&
                use.getEStructuralFeature().getName().equals("binding")
            ) {
                ((OneWayRelationMember) use.getEObject()).setBinding(
                    oneWayRelation
                );
            }

            if (
                use.getEObject() instanceof ReferenceField &&
                use.getEStructuralFeature().getName().equals("relationFeature")
            ) {
                ((ReferenceField) use.getEObject()).setRelationFeature(
                    oneWayRelation
                );
            }
        }

        deleteRelation(twoWayRelation);
        purifyRelation(oneWayRelation);

        return oneWayRelation;
    }

    // ========================================
    // AQL Migration: High-Frequency Patterns
    // ========================================

    /**
     * Converts a boolean value to a localized Yes/No label.
     */
    public static String toBooleanLabel(Boolean value) {
        return Boolean.TRUE.equals(value) ? "Yes" : "No";
    }

    /**
     * Gets the name of an object if not null, otherwise returns empty string.
     */
    public static String toOptionalName(Object candidate) {
        if (candidate == null) {
            return "";
        }
        if (candidate instanceof NamedElement) {
            return ((NamedElement) candidate).getName();
        }
        return "";
    }

    /**
     * Converts a string to display case (lowercase with first letter uppercase).
     */
    public static String toDisplayCase(Object candidate) {
        if (candidate == null) {
            return "";
        }
        String str = candidate.toString().toLowerCase();
        if (str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    /**
     * Checks if the name of a NamedElement is empty or whitespace only.
     */
    public static boolean isNameEmpty(NamedElement self) {
        return self.getName() == null || self.getName().trim().isEmpty();
    }

    /**
     * Gets the display label for a VisualElement.
     */
    public static String getVisualElementDisplayLabel(EObject self) {
        if (self instanceof VisualElement) {
            return ((VisualElement) self).getDisplayLabel();
        }
        return "";
    }

    /**
     * Checks if an ActorType is of HUMAN kind.
     */
    public static boolean isHumanActor(ActorType self) {
        return self.getKind() == ActorKind.HUMAN;
    }

    /**
     * Checks if an EObject's container is a TransferObjectType (but not EntityType).
     */
    public static boolean isInTransferObjectType(EObject self) {
        return (
            self.eContainer() instanceof TransferObjectType &&
            !(self.eContainer() instanceof EntityType)
        );
    }

    /**
     * Checks if model is in advanced mode.
     */
    public static boolean isAdvancedMode(EObject self) {
        Model model = getModel(self);
        return model != null && model.isAdvanced();
    }

    /**
     * Checks if a Widget is not inside a TableOperation.
     */
    public static boolean isWidgetNotInTableOperation(EObject self) {
        if (!(self instanceof Widget)) {
            return false;
        }
        return !(self.eContainer() instanceof TableOperation);
    }

    /**
     * Checks if a member is mapped and read-only.
     */
    public static boolean isMappedAndReadOnly(DataFeatureReference self) {
        DataMember member = self.getMember();
        return (
            member != null &&
            member.getMemberType() == MemberType.MAPPED &&
            member.isReadOnly()
        );
    }

    /**
     * Checks if an EObject's container is an EntityType.
     */
    public static boolean isInEntityType(EObject self) {
        return self.eContainer() instanceof EntityType;
    }

    /**
     * Checks if a member's container is exactly a TransferObjectType (not EntityType).
     */
    public static boolean isMemberInTransferObjectType(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        return (
            member != null &&
            member.eContainer() != null &&
            member.eContainer().eClass() ==
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        );
    }

    /**
     * Checks if a member's container is exactly a TransferObjectType (not EntityType).
     */
    public static boolean isMemberInTransferObjectType(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        return (
            member != null &&
            member.eContainer() != null &&
            member.eContainer().eClass() ==
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        );
    }

    /**
     * Checks if a member's container is an EntityType.
     */
    public static boolean isMemberInEntityType(DataFeatureReference self) {
        DataMember member = self.getMember();
        return member != null && member.eContainer() instanceof EntityType;
    }

    /**
     * Checks if a member's container is an EntityType.
     */
    public static boolean isMemberInEntityType(RelationFeatureReference self) {
        RelationFeature member = self.getMember();
        return member != null && member.eContainer() instanceof EntityType;
    }

    /**
     * Checks if an operation's container is an EntityType.
     */
    public static boolean isMemberInEntityType(Operation self) {
        return self != null && self.eContainer() instanceof EntityType;
    }

    /**
     * Checks if an operation's container is exactly a TransferObjectType (not EntityType).
     */
    public static boolean isMemberInTransferObjectType(Operation self) {
        return (
            self != null &&
            self.eContainer() != null &&
            self.eContainer().eClass() ==
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        );
    }

    /**
     * Checks if member is not a query and is in exactly a TransferObjectType (not EntityType).
     */
    public static boolean isNotQueryInTransferObjectType(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        return (
            member != null &&
            !member.isIsQuery() &&
            member.eContainer() != null &&
            member.eContainer().eClass() ==
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        );
    }

    /**
     * Checks if member is not a query and is in exactly a TransferObjectType (not EntityType).
     */
    public static boolean isNotQueryInTransferObjectType(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        return (
            member != null &&
            !member.isIsQuery() &&
            member.eContainer() != null &&
            member.eContainer().eClass() ==
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        );
    }

    /**
     * Checks if member is not a query and is in EntityType.
     */
    public static boolean isNotQueryInEntityType(DataFeatureReference self) {
        DataMember member = self.getMember();
        return (
            member != null &&
            !member.isIsQuery() &&
            member.eContainer() instanceof EntityType
        );
    }

    /**
     * Checks if member is not a query and is in EntityType.
     */
    public static boolean isNotQueryInEntityType(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        return (
            member != null &&
            !member.isIsQuery() &&
            member.eContainer() instanceof EntityType
        );
    }

    /**
     * Checks if member has a specific MemberType.
     */
    public static boolean hasMemberType(
        DataFeatureReference self,
        MemberType memberType
    ) {
        DataMember member = self.getMember();
        return member != null && member.getMemberType() == memberType;
    }

    /**
     * Checks if member is mapped and not read-only (editable).
     */
    public static boolean isMappedAndEditable(DataFeatureReference self) {
        DataMember member = self.getMember();
        return (
            member != null &&
            member.getMemberType() == MemberType.MAPPED &&
            !member.isReadOnly()
        );
    }

    /**
     * Checks if self is not in a TableOperation container.
     */
    public static boolean isNotInTableOperation(EObject self) {
        return !(self.eContainer() instanceof TableOperation);
    }

    /**
     * Checks if member is a query.
     */
    public static boolean isMemberQuery(DataFeatureReference self) {
        DataMember member = self.getMember();
        return member != null && member.isIsQuery();
    }

    /**
     * Checks if member is a query.
     */
    public static boolean isMemberQuery(RelationFeatureReference self) {
        RelationFeature member = self.getMember();
        return member != null && member.isIsQuery();
    }

    /**
     * Checks if member is not a query.
     */
    public static boolean isMemberNotQuery(DataFeatureReference self) {
        DataMember member = self.getMember();
        return member != null && !member.isIsQuery();
    }

    /**
     * Checks if member is not a query.
     */
    public static boolean isMemberNotQuery(RelationFeatureReference self) {
        RelationFeature member = self.getMember();
        return member != null && !member.isIsQuery();
    }

    /**
     * Checks if relation member has a specific MemberType.
     */
    public static boolean hasMemberType(
        RelationFeatureReference self,
        MemberType memberType
    ) {
        RelationFeature member = self.getMember();
        return member != null && member.getMemberType() == memberType;
    }

    /**
     * Checks if operation has a specific OperationType.
     */
    public static boolean hasOperationType(
        OperationReference self,
        OperationType operationType
    ) {
        Operation member = self.getMember();
        return member != null && member.getOperationType() == operationType;
    }

    /**
     * Checks if operation is either STATIC or INSTANCE type.
     */
    public static boolean isOperationTypeStaticOrInstance(
        OperationReference self
    ) {
        Operation member = self.getMember();
        return (
            member != null &&
            (member.getOperationType() == OperationType.STATIC ||
                member.getOperationType() == OperationType.INSTANCE)
        );
    }

    /**
     * Checks if operation is an initializer.
     */
    public static boolean isMemberInitializer(OperationReference self) {
        Operation member = self.getMember();
        return member != null && member.isInitializer();
    }

    /**
     * Checks if data member is required.
     */
    public static boolean isMemberRequired(DataFeatureReference self) {
        DataMember member = self.getMember();
        return member != null && member.isRequired();
    }

    /**
     * Checks if data member is an identifier.
     */
    public static boolean isMemberIdentifier(DataFeatureReference self) {
        DataMember member = self.getMember();
        return member != null && member.isIdentifier();
    }

    /**
     * Checks if relation member has lower bound > 0.
     */
    public static boolean isMemberLowerPositive(RelationFeatureReference self) {
        RelationFeature member = self.getMember();
        return member != null && member.getLower() > 0;
    }

    /**
     * Checks if relation member has reverse cascade delete enabled.
     */
    public static boolean isMemberReverseCascadeDelete(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        return member != null && member.isReverseCascadeDelete();
    }

    // ========================================
    // AQL Migration: Candidate Expression Helpers
    // ========================================

    /**
     * Gets mappable relation binding candidates for a relation member.
     * Only works for members in exactly TransferObjectType (not EntityType).
     */
    public static List<RelationFeature> getRelationBindingCandidates(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (
            member == null ||
            member.eContainer() == null ||
            member.eContainer().eClass() !=
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        ) {
            return new ArrayList<>();
        }

        TransferObjectType container = (TransferObjectType) member.eContainer();
        RelationFeature currentBinding = member.getBinding();
        final EntityType targetMapping;
        if (member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTO =
                (TransferObjectType) member.getTarget();
            targetMapping =
                targetTO.getMapping() != null
                    ? (EntityType) targetTO.getMapping().getTarget()
                    : null;
        } else {
            targetMapping = null;
        }

        List<RelationFeature> candidates = container
            .getMappableRelations()
            .stream()
            .filter(e -> e instanceof RelationFeature)
            .map(e -> (RelationFeature) e)
            .filter(
                e ->
                    e.getLower() == member.getLower() &&
                    e.getUpper() == member.getUpper() &&
                    (targetMapping == null || e.getTarget() == targetMapping)
            )
            .sorted(
                Comparator.comparing(e ->
                    e.getName() != null ? e.getName() : ""
                )
            )
            .filter(e -> !e.equals(currentBinding))
            .collect(Collectors.toList());

        if (currentBinding != null) {
            candidates.add(0, currentBinding);
        }

        return candidates;
    }

    /**
     * Gets mappable attribute binding candidates for a data member.
     * Only works for members in exactly TransferObjectType (not EntityType).
     */
    public static List<DataFeature> getAttributeBindingCandidates(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        if (
            member == null ||
            member.eContainer() == null ||
            member.eContainer().eClass() !=
            StructurePackage.Literals.TRANSFER_OBJECT_TYPE
        ) {
            return new ArrayList<>();
        }

        TransferObjectType container = (TransferObjectType) member.eContainer();
        DataFeature currentBinding = member.getBinding();

        List<DataFeature> candidates = container
            .getMappableAttributes()
            .stream()
            .filter(a -> !a.isIsQuery())
            .filter(
                e ->
                    e instanceof DataMember &&
                    ((DataMember) e).getDataType() == member.getDataType()
            )
            .sorted(
                Comparator.comparing(e ->
                    e.getName() != null ? e.getName() : ""
                )
            )
            .filter(e -> !e.equals(currentBinding))
            .collect(Collectors.toList());

        if (currentBinding != null) {
            candidates.add(0, currentBinding);
        }

        return candidates;
    }

    /**
     * Gets all TransferObjectTypes and Namespaces for selection.
     */
    public static List<EObject> getTransferObjectTypesAndNamespaces(
        EObject self
    ) {
        List<EObject> result = new ArrayList<>();
        result.addAll(
            getAllInstancesOf(
                self,
                StructurePackage.eINSTANCE.getTransferObjectType()
            )
        );
        result.addAll(
            getAllInstancesOf(
                self,
                hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.eINSTANCE.getNamespace()
            )
        );
        return result;
    }

    /**
     * Gets all EntityTypes and Namespaces for selection.
     */
    public static List<EObject> getEntityTypesAndNamespaces(EObject self) {
        List<EObject> result = new ArrayList<>();
        result.addAll(
            getAllInstancesOf(self, StructurePackage.eINSTANCE.getEntityType())
        );
        result.addAll(
            getAllInstancesOf(
                self,
                hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.eINSTANCE.getNamespace()
            )
        );
        return result;
    }

    /**
     * Gets all Primitives sorted by FQName.
     */
    public static List<Primitive> getSortedPrimitives(EObject self) {
        return getAllInstancesOf(
            self,
            hu.blackbelt.judo.meta.esm.type.TypePackage.eINSTANCE.getPrimitive()
        )
            .stream()
            .map(e -> (Primitive) e)
            .sorted(
                Comparator.comparing(p ->
                    p.getFQName() != null ? p.getFQName() : ""
                )
            )
            .collect(Collectors.toList());
    }

    /**
     * Gets cardinality options based on member type.
     */
    public static List<String> getCardinalityOptions(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        if (member != null && member.getMemberType() == MemberType.DERIVED) {
            return Arrays.asList("0..1", "0..*");
        }
        return Arrays.asList("0..1", "1..1", "0..*");
    }

    /**
     * Gets cardinality options based on member type.
     */
    public static List<String> getCardinalityOptions(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member != null && member.getMemberType() == MemberType.DERIVED) {
            return Arrays.asList("0..1", "0..*");
        }
        return Arrays.asList("0..1", "1..1", "0..*");
    }

    // ========================================
    // AQL Migration: Label Expression Helpers
    // ========================================

    /**
     * Gets Column display label.
     */
    public static String getColumnDisplayLabel(EObject self) {
        if (self instanceof Column) {
            return ((Column) self).getDisplayLabel();
        }
        return "";
    }

    /**
     * Gets Filter display label.
     */
    public static String getFilterDisplayLabel(EObject self) {
        if (self instanceof Filter) {
            return ((Filter) self).getDisplayLabel();
        }
        return "";
    }

    /**
     * Gets QueryFeature query display label.
     */
    public static String getQueryFeatureQueryDisplayLabel(EObject self) {
        if (self instanceof QueryFeature) {
            return ((QueryFeature) self).getQueryDisplayLabel();
        }
        return "";
    }

    /**
     * Helper to build a label with container name suffix.
     */
    private static String buildLabelWithContainer(
        String displayLabel,
        EObject member
    ) {
        String containerName = "";
        if (member != null && member.eContainer() instanceof NamedElement) {
            containerName = ((NamedElement) member.eContainer()).getName();
        }
        return displayLabel + " from " + containerName;
    }

    /**
     * Gets member display label with container name.
     */
    public static String getMemberDisplayLabelWithContainer(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        if (member == null) return "";
        return buildLabelWithContainer(member.getDisplayLabel(), member);
    }

    /**
     * Gets member display label with container name.
     */
    public static String getMemberDisplayLabelWithContainer(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member == null) return "";
        return buildLabelWithContainer(member.getDisplayLabel(), member);
    }

    /**
     * Gets member query display label with container name.
     */
    public static String getMemberQueryDisplayLabelWithContainer(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        if (member == null) return "";
        return buildLabelWithContainer(member.getQueryDisplayLabel(), member);
    }

    /**
     * Gets member query display label with container name.
     */
    public static String getMemberQueryDisplayLabelWithContainer(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member == null) return "";
        return buildLabelWithContainer(member.getQueryDisplayLabel(), member);
    }

    /**
     * Gets member simple display label with container name.
     */
    public static String getMemberSimpleDisplayLabelWithContainer(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member == null) return "";
        return buildLabelWithContainer(member.getSimpleDisplayLabel(), member);
    }

    /**
     * Gets properties label with member FQName and CRUD label.
     */
    public static String getMemberPropertiesLabel(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member == null) return "Properties of ";
        return (
            "Properties of " + member.getFQName() + " " + member.getCRUDLabel()
        );
    }

    /**
     * Gets CRUD label with member FQName and CRUD label.
     */
    public static String getMemberCRUDLabel(RelationFeatureReference self) {
        RelationFeature member = self.getMember();
        if (member == null) return "CRUD of ";
        return "CRUD of " + member.getFQName() + " " + member.getCRUDLabel();
    }

    /**
     * Gets properties label with member FQName only.
     */
    public static String getMemberPropertiesLabelSimple(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        if (member == null) return "Properties of ";
        return "Properties of " + member.getFQName();
    }

    /**
     * Gets properties label with member FQName only.
     */
    public static String getMemberPropertiesLabelSimple(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member == null) return "Properties of ";
        return "Properties of " + member.getFQName();
    }

    /**
     * Gets properties label with member display label.
     */
    public static String getMemberPropertiesLabelDisplay(
        DataFeatureReference self
    ) {
        DataMember member = self.getMember();
        if (member == null) return "Properties of ";
        return "Properties of " + member.getDisplayLabel();
    }

    /**
     * Gets properties label with member display label.
     */
    public static String getMemberPropertiesLabelDisplay(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member == null) return "Properties of ";
        return "Properties of " + member.getDisplayLabel();
    }

    /**
     * Gets properties label with FQName.
     */
    public static String getPropertiesLabel(NamedElement self) {
        return "Properties of " + self.getFQName();
    }

    /**
     * Gets properties label with effective label.
     */
    public static String getPropertiesLabelEffective(VisualElement self) {
        return "Properties of " + self.getEffectiveLabel();
    }

    /**
     * Gets supertypes label.
     */
    public static String getSupertypesLabel(NamedElement self) {
        return "Supertypes of " + self.getFQName();
    }

    /**
     * Gets relation feature target FQName or empty string.
     */
    public static String getRelationTargetFQName(EObject self) {
        if (self instanceof RelationFeature) {
            hu.blackbelt.judo.meta.esm.structure.Class target = (
                (RelationFeature) self
            ).getTarget();
            return target != null ? target.getFQName() : "";
        }
        return "";
    }

    /**
     * Gets relation feature upper label or N/A.
     */
    public static String getRelationUpperLabelOrNA(EObject self) {
        if (self instanceof RelationFeature) {
            return ((RelationFeature) self).getUpperLabel();
        }
        return "N/A";
    }

    /**
     * Gets relation feature lower label or N/A.
     */
    public static String getRelationLowerLabelOrNA(EObject self) {
        if (self instanceof RelationFeature) {
            return ((RelationFeature) self).getLowerLabel();
        }
        return "N/A";
    }

    /**
     * Helper to get relation feature property as string if target is mapped, or N/A.
     */
    private static String getRelationPropertyOrNA(
        EObject self,
        java.util.function.Predicate<RelationFeature> propertyGetter
    ) {
        if (self instanceof RelationFeature) {
            RelationFeature rf = (RelationFeature) self;
            if (
                rf.getTarget() instanceof TransferObjectType &&
                ((TransferObjectType) rf.getTarget()).isMapped()
            ) {
                return String.valueOf(propertyGetter.test(rf));
            }
        }
        return "N/A";
    }

    /**
     * Gets relation updateable flag or N/A.
     */
    public static String getRelationUpdateableOrNA(EObject self) {
        return getRelationPropertyOrNA(self, RelationFeature::isUpdateable);
    }

    /**
     * Gets relation deleteable flag or N/A.
     */
    public static String getRelationDeleteableOrNA(EObject self) {
        return getRelationPropertyOrNA(self, RelationFeature::isDeleteable);
    }

    /**
     * Gets relation createable flag or N/A.
     */
    public static String getRelationCreateableOrNA(EObject self) {
        return getRelationPropertyOrNA(self, RelationFeature::isCreateable);
    }

    /**
     * Gets cascade delete label.
     */
    public static String getCascadeDeleteLabel(RelationFeatureReference self) {
        RelationFeature member = self.getMember();
        if (member != null && member.isReverseCascadeDelete()) {
            return "(cascade)";
        }
        return null;
    }

    /**
     * Gets partner line display label for TwoWayRelationMember.
     */
    public static String getPartnerLineDisplayLabel(
        RelationFeatureReference self
    ) {
        RelationFeature member = self.getMember();
        if (member instanceof TwoWayRelationMember) {
            TwoWayRelationMember twm = (TwoWayRelationMember) member;
            if (twm.getPartner() != null) {
                return twm.getPartner().getLineDisplayLabel();
            }
        }
        return null;
    }

    /**
     * Gets contextual name with ellipsis prefix if in different container.
     */
    public static String getContextualName(NamedElement self, EObject view) {
        if (view != null && view.eContainer() != null) {
            EObject viewContainer = view.eContainer();
            EStructuralFeature targetFeature = viewContainer
                .eClass()
                .getEStructuralFeature("target");
            if (targetFeature != null) {
                Object target = viewContainer.eGet(targetFeature);
                if (target != self.eContainer()) {
                    return "(...)::" + self.getName();
                }
            }
        }
        return self.getName();
    }

    /**
     * Gets contextual display label with ellipsis prefix if in different container.
     */
    public static String getContextualDisplayLabel(EObject self, EObject view) {
        String displayLabel = "";
        try {
            java.lang.reflect.Method method = self
                .getClass()
                .getMethod("getDisplayLabel");
            displayLabel = (String) method.invoke(self);
        } catch (Exception e) {
            return "";
        }

        if (view != null && view.eContainer() != null) {
            EObject viewContainer = view.eContainer();
            EStructuralFeature targetFeature = viewContainer
                .eClass()
                .getEStructuralFeature("target");
            if (targetFeature != null) {
                Object target = viewContainer.eGet(targetFeature);
                if (target != self.eContainer()) {
                    return "(...)::" + displayLabel;
                }
            }
        }
        return displayLabel;
    }

    // ========================================
    // AQL Migration: Collection Operation Helpers
    // ========================================

    /**
     * Gets non-query relations from a Class.
     */
    public static List<RelationFeature> getNonQueryRelations(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return self
            .getRelations()
            .stream()
            .filter(r -> !r.isIsQuery())
            .collect(Collectors.toList());
    }

    /**
     * Gets non-query attributes from a Class.
     */
    public static List<DataFeature> getNonQueryAttributes(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return self
            .getAttributes()
            .stream()
            .filter(a -> !a.isIsQuery())
            .collect(Collectors.toList());
    }

    /**
     * Gets inherited non-query relation references.
     */
    public static List<
        RelationFeatureReference
    > getInheritedNonQueryRelationReferences(TransferObjectType self) {
        return self
            .getAllInheritedRelationReferences()
            .stream()
            .filter(r -> r.getMember() != null && !r.getMember().isIsQuery())
            .collect(Collectors.toList());
    }

    /**
     * Gets inherited query relation references.
     */
    public static List<
        RelationFeatureReference
    > getInheritedQueryRelationReferences(TransferObjectType self) {
        return self
            .getAllInheritedRelationReferences()
            .stream()
            .filter(r -> r.getMember() != null && r.getMember().isIsQuery())
            .collect(Collectors.toList());
    }

    /**
     * Gets inherited non-query attribute references.
     */
    public static List<
        DataFeatureReference
    > getInheritedNonQueryAttributeReferences(TransferObjectType self) {
        return self
            .getAllInheritedAttributeReferences()
            .stream()
            .filter(a -> a.getMember() != null && !a.getMember().isIsQuery())
            .collect(Collectors.toList());
    }

    /**
     * Gets inherited query attribute references.
     */
    public static List<
        DataFeatureReference
    > getInheritedQueryAttributeReferences(TransferObjectType self) {
        return self
            .getAllInheritedAttributeReferences()
            .stream()
            .filter(a -> a.getMember() != null && a.getMember().isIsQuery())
            .collect(Collectors.toList());
    }

    /**
     * Gets Containers, Namespaces and TransferObjectTypes for selection.
     */
    public static List<EObject> getContainersNamespacesAndTransferObjectTypes(
        EObject self
    ) {
        List<EObject> result = new ArrayList<>();
        result.addAll(
            getAllInstancesOf(self, UiPackage.eINSTANCE.getContainer())
        );
        result.addAll(
            getAllInstancesOf(
                self,
                hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.eINSTANCE.getNamespace()
            )
        );
        result.addAll(
            getAllInstancesOf(
                self,
                StructurePackage.eINSTANCE.getTransferObjectType()
            )
        );
        return result;
    }

    /**
     * Gets EntityTypes, TransferObjectTypes and Namespaces for selection.
     */
    public static List<EObject> getEntityTypesTransferObjectTypesAndNamespaces(
        EObject self
    ) {
        List<EObject> result = new ArrayList<>();
        result.addAll(
            getAllInstancesOf(self, StructurePackage.eINSTANCE.getEntityType())
        );
        result.addAll(
            getAllInstancesOf(
                self,
                StructurePackage.eINSTANCE.getTransferObjectType()
            )
        );
        result.addAll(
            getAllInstancesOf(
                self,
                hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.eINSTANCE.getNamespace()
            )
        );
        return result;
    }

    /**
     * Gets accesspoint TransferObjectTypes.
     */
    public static List<TransferObjectType> getAccesspointTransferObjectTypes(
        EObject self
    ) {
        return getAllInstancesOf(
            self,
            StructurePackage.eINSTANCE.getTransferObjectType()
        )
            .stream()
            .map(e -> (TransferObjectType) e)
            .filter(TransferObjectType::isAccesspoint)
            .collect(Collectors.toList());
    }

    /**
     * Gets non-accesspoint TransferObjectTypes and Namespaces.
     */
    public static List<
        EObject
    > getNonAccesspointTransferObjectTypesAndNamespaces(EObject self) {
        List<EObject> result = new ArrayList<>();
        getAllInstancesOf(
            self,
            StructurePackage.eINSTANCE.getTransferObjectType()
        )
            .stream()
            .map(e -> (TransferObjectType) e)
            .filter(t -> !t.isAccesspoint())
            .forEach(result::add);
        result.addAll(
            getAllInstancesOf(
                self,
                hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.eINSTANCE.getNamespace()
            )
        );
        return result;
    }

    /**
     * Gets menu items without a menu group.
     */
    public static List<MenuItem> getMenuItemsWithoutGroup(ActorType self) {
        return self
            .getMenuItems()
            .stream()
            .filter(m -> m.getMenuGroup() == null)
            .collect(Collectors.toList());
    }

    /**
     * Gets all components from a Container.
     */
    public static List<EObject> getAllComponents(EObject self) {
        if (self instanceof Container) {
            return new ArrayList<>(((Container) self).getComponents());
        }
        return new ArrayList<>();
    }

    // ========================================
    // AQL Migration: Type Operation Helpers
    // ========================================

    /**
     * Gets the DataMember from a DataFeatureReference.
     */
    public static DataMember getDataFeatureReferenceMember(EObject self) {
        if (self instanceof DataFeatureReference) {
            return ((DataFeatureReference) self).getMember();
        }
        return null;
    }

    /**
     * Gets the RelationFeature from a RelationFeatureReference.
     */
    public static RelationFeature getRelationFeatureReferenceMember(
        EObject self
    ) {
        if (self instanceof RelationFeatureReference) {
            return ((RelationFeatureReference) self).getMember();
        }
        return null;
    }

    /**
     * Gets namespace elements.
     */
    public static List<EObject> getNamespaceElements(EObject self) {
        if (self instanceof Namespace) {
            return new ArrayList<>(((Namespace) self).getElements());
        }
        return new ArrayList<>();
    }

    /**
     * Checks if self is a Container type.
     */
    public static boolean isContainerType(EObject self) {
        return self instanceof Container;
    }

    /**
     * Checks if self is a Tabular type.
     */
    public static boolean isTabularType(EObject self) {
        return self instanceof Tabular;
    }

    /**
     * Gets relation feature simple display label if it's a RelationFeature.
     */
    public static String getRelationFeatureSimpleDisplayLabelIfApplicable(
        Object candidate
    ) {
        if (candidate instanceof RelationFeature) {
            return ((RelationFeature) candidate).getSimpleDisplayLabel();
        }
        return "";
    }

    /**
     * Gets data member display label if it's a DataMember.
     */
    public static String getDataMemberDisplayLabelIfApplicable(
        Object candidate
    ) {
        if (candidate instanceof DataMember) {
            return ((DataMember) candidate).getDisplayLabel();
        }
        return "";
    }

    /**
     * Gets Widget minValueBy if self is a Widget.
     */
    public static Object getWidgetMinValueBy(EObject self) {
        if (self instanceof Widget) {
            return ((Widget) self).getMinValueBy();
        }
        return null;
    }

    /**
     * Gets Widget maxValueBy if self is a Widget.
     */
    public static Object getWidgetMaxValueBy(EObject self) {
        if (self instanceof Widget) {
            return ((Widget) self).getMaxValueBy();
        }
        return null;
    }

    /**
     * Gets description from DataFeatureReference member.
     */
    public static String getDataFeatureReferenceDescription(EObject self) {
        if (self instanceof DataFeatureReference) {
            DataMember member = ((DataFeatureReference) self).getMember();
            if (member != null) {
                return member.getDescription();
            }
        }
        return "";
    }

    /**
     * Gets description from RelationFeatureReference member.
     */
    public static String getRelationFeatureReferenceDescription(EObject self) {
        if (self instanceof RelationFeatureReference) {
            RelationFeature member = (
                (RelationFeatureReference) self
            ).getMember();
            if (member != null) {
                return member.getDescription();
            }
        }
        return "";
    }

    /**
     * Checks if DataMember has non-null dataType.
     */
    public static boolean hasDataType(EObject self) {
        if (self instanceof DataMember) {
            return ((DataMember) self).getDataType() != null;
        }
        return false;
    }

    /**
     * Checks if self is Container or SwitchView.
     */
    public static boolean isContainerOrSwitchView(EObject self) {
        return (
            self instanceof Container ||
            self.eClass().getName().equals("SwitchView")
        );
    }

    /**
     * Gets the container's TransferObjectType FQName.
     */
    public static String getContainerTransferObjectTypeFQName(EObject self) {
        EObject container = self.eContainer();
        if (container instanceof TransferObjectType) {
            return ((TransferObjectType) container).getFQName();
        }
        return "";
    }

    /**
     * Checks if RelationFeature has non-null target.
     */
    public static boolean hasRelationTarget(EObject self) {
        if (self instanceof RelationFeature) {
            return ((RelationFeature) self).getTarget() != null;
        }
        return false;
    }

    /**
     * Gets NamedElement FQName from candidate.
     */
    public static String getNamedElementFQName(Object candidate) {
        if (candidate instanceof NamedElement) {
            return ((NamedElement) candidate).getFQName();
        }
        return "";
    }

    /**
     * Checks if TabularReferenceField has relation member with target table.
     */
    public static boolean isTabularReferenceFieldWithTargetTable(EObject self) {
        if (!(self instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField trf = (TabularReferenceField) self;
        RelationFeatureReference relFeature = trf.getRelationFeature();
        if (relFeature == null) return false;
        RelationFeature member = relFeature.getMember();
        if (member == null) return false;
        hu.blackbelt.judo.meta.esm.structure.Class target = member.getTarget();
        if (!(target instanceof TransferObjectType)) return false;
        return ((TransferObjectType) target).getTable() != null;
    }

    /**
     * Gets representation types for TabularReferenceField.
     */
    public static List<String> getRepresentationTypes(
        TabularReferenceField self,
        EObject root
    ) {
        List<String> ret = new ArrayList<>();
        ret.add("table");
        if (
            self.getRelationFeature().getMember().isAssociation() &&
            root instanceof TransferObjectView
        ) {
            ret.add("button");
        }
        if (self.getRelationFeature().getMember().getUpper() == -1) {
            ret.add("tag");
            ret.add("card");
        }
        return ret;
    }

    /**
     * Gets representation types for TransferObjectTable.
     */
    public static List<String> getRepresentationTypes(
        TransferObjectTable self
    ) {
        List<String> ret = new ArrayList<>();
        ret.add("table");
        ret.add("card");
        return ret;
    }

    /**
     * Gets children elements for the copy containers tree selection dialog.
     * Returns namespace elements for Namespaces, components for Containers,
     * tabs for SwitchViews, and view/form for TransferObjectTypes.
     */
    public static List<EObject> getCopyContainersTreeChildren(EObject self) {
        List<EObject> result = new ArrayList<>();
        if (self instanceof Namespace) {
            result.addAll(((Namespace) self).getElements());
        } else if (self instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) self;
            if (tot.getView() != null) {
                result.add(tot.getView());
            }
            if (tot.getForm() != null) {
                result.add(tot.getForm());
            }
        } else if (self instanceof SwitchView) {
            result.addAll(((SwitchView) self).getTabs());
        } else if (self instanceof Container) {
            result.addAll(((Container) self).getComponents());
        }
        return result;
    }

    /**
     * Gets Containers, SwitchViews, Namespaces and TransferObjectTypes for selection in the copy containers dialog.
     */
    public static List<
        EObject
    > getContainersSwitchViewsNamespacesAndTransferObjectTypes(EObject self) {
        List<EObject> result = new ArrayList<>();
        result.addAll(
            getAllInstancesOf(self, UiPackage.eINSTANCE.getContainer())
        );
        result.addAll(
            getAllInstancesOf(self, UiPackage.eINSTANCE.getSwitchView())
        );
        result.addAll(
            getAllInstancesOf(
                self,
                hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.eINSTANCE.getNamespace()
            )
        );
        result.addAll(
            getAllInstancesOf(
                self,
                StructurePackage.eINSTANCE.getTransferObjectType()
            )
        );
        return result;
    }

    // ========================================================================================
    // Model editing helpers for programmatic clients (CLI). They do what the Designer does
    // through its context menu and diagram tools, without Sirius. Change extend-esm-utils.
    // Invalid arguments throw IllegalArgumentException.
    // ========================================================================================

    private static String nameOf(EObject element) {
        if (element instanceof NamedElement && ((NamedElement) element).getName() != null) {
            return element.eClass().getName() + " " + ((NamedElement) element).getName();
        }
        return element == null ? "null" : element.eClass().getName();
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    // ---------------------------------------------------------------- referrers, delete, move

    /**
     * Returns every non-containment reference that points at the element or anything it
     * contains, from outside the element, in the whole ResourceSet (or resource / root when
     * not in a ResourceSet). Derived and transient references are skipped.
     *
     * @param element the referenced element
     * @return the settings referring to the element or its contents
     */
    public static List<EStructuralFeature.Setting> findReferrers(EObject element) {
        List<EObject> subtree = new ArrayList<>();
        subtree.add(element);
        element.eAllContents().forEachRemaining(subtree::add);
        Set<EObject> inside = new HashSet<>(subtree);

        Resource resource = element.eResource();
        Map<EObject, Collection<EStructuralFeature.Setting>> usages;
        if (resource != null && resource.getResourceSet() != null) {
            usages = EcoreUtil.UsageCrossReferencer.findAll(subtree, resource.getResourceSet());
        } else if (resource != null) {
            usages = EcoreUtil.UsageCrossReferencer.findAll(subtree, resource);
        } else {
            usages = EcoreUtil.UsageCrossReferencer.findAll(subtree, EcoreUtil.getRootContainer(element));
        }

        List<EStructuralFeature.Setting> result = new ArrayList<>();
        for (Collection<EStructuralFeature.Setting> settings : usages.values()) {
            for (EStructuralFeature.Setting setting : settings) {
                EStructuralFeature feature = setting.getEStructuralFeature();
                if (
                    !inside.contains(setting.getEObject()) &&
                    !feature.isDerived() &&
                    !feature.isTransient() &&
                    !result.contains(setting)
                ) {
                    result.add(setting);
                }
            }
        }
        return result;
    }

    /**
     * Deletes an element. Uses the typed delete where one exists (deleteClass, deleteAttribute,
     * deleteRelation, ...), so the Designer's follow-up work is kept, then removes every
     * reference to the element that is still left anywhere in the ResourceSet, so nothing
     * dangles. Call {@link #findReferrers(EObject)} first to refuse deleting a used element.
     *
     * @param element the element to delete
     */
    public static void delete(EObject element) {
        List<EObject> subtree = new ArrayList<>();
        subtree.add(element);
        element.eAllContents().forEachRemaining(subtree::add);
        Resource resource = element.eResource();
        EObject root = EcoreUtil.getRootContainer(element);

        if (element instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
            deleteClass((hu.blackbelt.judo.meta.esm.structure.Class) element);
        } else if (element instanceof Package) {
            deletePackage((Package) element);
        } else if (element instanceof Access) {
            deleteAccess((Access) element);
        } else if (element instanceof RelationFeature) {
            deleteRelation((RelationFeature) element);
        } else if (element instanceof DataMember) {
            deleteAttribute((DataMember) element);
        } else if (element instanceof Operation) {
            deleteOperation((Operation) element);
        } else if (element instanceof Unit) {
            deleteUnit((Unit) element);
        } else if (element instanceof Measure) {
            deleteMeasure((Measure) element);
        } else if (
            element instanceof Generalization &&
            element.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class
        ) {
            removeSuperType(
                (hu.blackbelt.judo.meta.esm.structure.Class) element.eContainer(),
                ((Generalization) element).getTarget()
            );
        } else if (element instanceof ClassReference) {
            deleteReference((ClassReference) element);
        }
        EcoreUtil.remove(element);

        // remove the references the typed delete left behind
        Map<EObject, Collection<EStructuralFeature.Setting>> leftovers;
        if (resource != null && resource.getResourceSet() != null) {
            leftovers = EcoreUtil.UsageCrossReferencer.findAll(subtree, resource.getResourceSet());
        } else if (resource != null) {
            leftovers = EcoreUtil.UsageCrossReferencer.findAll(subtree, resource);
        } else {
            leftovers = EcoreUtil.UsageCrossReferencer.findAll(subtree, root);
        }
        for (Map.Entry<EObject, Collection<EStructuralFeature.Setting>> entry : leftovers.entrySet()) {
            for (EStructuralFeature.Setting setting : entry.getValue()) {
                if (setting.getEStructuralFeature().isChangeable() && !setting.getEStructuralFeature().isDerived()) {
                    EcoreUtil.remove(setting, entry.getKey());
                }
            }
        }
    }

    /**
     * Deletes an element with {@link #delete(EObject)}, then clears references to every object
     * that the typed delete detached as a side effect. Existing delete behaviour is unchanged;
     * programmatic clients that need to save immediately after a delete should use this method.
     *
     * @param element the element to delete
     */
    public static void deleteAndCleanUp(EObject element) {
        Resource resource = element.eResource();
        EObject root = EcoreUtil.getRootContainer(element);
        List<EObject> before = new ArrayList<>();
        if (resource != null && resource.getResourceSet() != null) {
            resource.getResourceSet().getAllContents().forEachRemaining(notifier -> {
                if (notifier instanceof EObject) {
                    before.add((EObject) notifier);
                }
            });
        } else if (resource != null) {
            resource.getAllContents().forEachRemaining(before::add);
        } else {
            before.add(root);
            root.eAllContents().forEachRemaining(before::add);
        }

        delete(element);

        List<EObject> detached = before.stream()
            .filter(candidate -> !candidate.eIsProxy())
            .filter(candidate -> resource != null
                ? candidate.eResource() == null
                : EcoreUtil.getRootContainer(candidate) != root)
            .collect(Collectors.toList());
        if (detached.isEmpty()) {
            return;
        }

        Map<EObject, Collection<EStructuralFeature.Setting>> leftovers;
        if (resource != null && resource.getResourceSet() != null) {
            leftovers = EcoreUtil.UsageCrossReferencer.findAll(detached, resource.getResourceSet());
        } else if (resource != null) {
            leftovers = EcoreUtil.UsageCrossReferencer.findAll(detached, resource);
        } else {
            leftovers = EcoreUtil.UsageCrossReferencer.findAll(detached, root);
        }
        leftovers.forEach((target, settings) -> settings.forEach(setting -> {
            EStructuralFeature feature = setting.getEStructuralFeature();
            if (feature.isChangeable() && !feature.isDerived() && !feature.isTransient()) {
                EcoreUtil.remove(setting, target);
            }
        }));
    }

    /**
     * Moves an element to another position in the list that contains it.
     *
     * @param element the element
     * @param index the new position
     */
    @SuppressWarnings("unchecked")
    public static void move(EObject element, int index) {
        EReference feature = element.eContainmentFeature();
        require(feature != null && feature.isMany(), nameOf(element) + " is not in a containment list");
        EList<EObject> list = (EList<EObject>) element.eContainer().eGet(feature);
        require(index >= 0 && index < list.size(), "Index " + index + " is out of range for " + nameOf(element));
        list.move(index, element);
    }

    /**
     * Moves an element into another parent through the given containment feature. The element
     * keeps its identity (xmi:id) and the references pointing at it. Namespace elements can also
     * be moved with {@link #setNamespace}.
     *
     * @param element the element to move
     * @param newParent the new parent
     * @param feature the containment feature of the new parent
     * @param index the position in a list feature, -1 to append
     */
    @SuppressWarnings("unchecked")
    public static void relocate(EObject element, EObject newParent, EReference feature, int index) {
        require(feature.isContainment(), feature.getName() + " is not a containment feature");
        require(
            newParent.eClass().getEAllReferences().contains(feature),
            feature.getName() + " is not a feature of " + nameOf(newParent)
        );
        require(
            feature.getEReferenceType().isInstance(element),
            feature.getName() + " does not accept " + nameOf(element)
        );
        require(
            newParent != element && !EcoreUtil.isAncestor(element, newParent),
            "Cannot move " + nameOf(element) + " into itself"
        );
        if (!feature.isMany()) {
            Object current = newParent.eGet(feature);
            require(current == null || current == element, feature.getName() + " of " + nameOf(newParent) + " is not empty");
            newParent.eSet(feature, element);
            return;
        }
        EList<EObject> list = (EList<EObject>) newParent.eGet(feature);
        if (list.contains(element)) {
            list.move(index < 0 ? list.size() - 1 : index, element);
        } else {
            list.add(index < 0 ? list.size() : index, element);
        }
    }

    // ---------------------------------------------------------------- inheritance

    private static Set<hu.blackbelt.judo.meta.esm.structure.Class> allSuperTypes(
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        // own walk: getAllSuperClasses() does not terminate on cyclic models
        Set<hu.blackbelt.judo.meta.esm.structure.Class> result = new LinkedHashSet<>();
        Deque<hu.blackbelt.judo.meta.esm.structure.Class> todo = new ArrayDeque<>();
        todo.push(clazz);
        while (!todo.isEmpty()) {
            for (Generalization generalization : todo.pop().getGeneralizations()) {
                if (generalization.getTarget() != null && result.add(generalization.getTarget())) {
                    todo.push(generalization.getTarget());
                }
            }
        }
        return result;
    }

    /**
     * Adds a supertype, with the Designer's checks: no cycle, no duplicate, entity only from
     * entity, and a transfer object can inherit from a mapped one only when it is mapped to the
     * same entity or a subtype of it.
     *
     * @param subType the class getting the supertype
     * @param superType the supertype
     * @return the created generalization
     */
    public static Generalization addSuperType(
        hu.blackbelt.judo.meta.esm.structure.Class subType,
        hu.blackbelt.judo.meta.esm.structure.Class superType
    ) {
        require(
            subType != superType && !allSuperTypes(superType).contains(subType),
            nameOf(superType) + " as supertype of " + nameOf(subType) + " would create a cycle"
        );
        require(
            subType.getGeneralizations().stream().noneMatch(g -> g.getTarget() == superType),
            nameOf(superType) + " is already a supertype of " + nameOf(subType)
        );
        require(
            (subType instanceof EntityType) == (superType instanceof EntityType),
            "Entities inherit from entities, transfer objects from transfer objects"
        );
        if (!(subType instanceof EntityType) && ((TransferObjectType) superType).isMapped()) {
            TransferObjectType sub = (TransferObjectType) subType;
            hu.blackbelt.judo.meta.esm.structure.Class entity = ((TransferObjectType) superType).getMapping().getTarget();
            require(
                sub.isMapped() &&
                (sub.getMapping().getTarget() == entity || allSuperTypes(sub.getMapping().getTarget()).contains(entity)),
                nameOf(subType) + " must be mapped to " + nameOf(entity) + " or its subtype"
            );
        }
        return subType.addGeneralization(superType);
    }

    /**
     * Removes a supertype and purifies the transfer objects that lose the inherited members.
     *
     * @param subType the class
     * @param superType the supertype to remove
     * @return false when it was not a direct supertype
     */
    public static boolean removeSuperType(
        hu.blackbelt.judo.meta.esm.structure.Class subType,
        hu.blackbelt.judo.meta.esm.structure.Class superType
    ) {
        Generalization generalization = subType.getGeneralizations()
            .stream()
            .filter(g -> g.getTarget() == superType)
            .findFirst()
            .orElse(null);
        if (generalization == null) {
            return false;
        }
        List<DataFeature> lostAttributes = new ArrayList<>(superType.getAllAttributes());
        List<RelationFeature> lostRelations = new ArrayList<>(superType.getAllRelations());
        EcoreUtil.remove(generalization);

        if (subType instanceof EntityType) {
            for (EObject candidate : getAllInstancesOf(subType, StructurePackage.eINSTANCE.getTransferObjectType())) {
                TransferObjectType to = (TransferObjectType) candidate;
                if (!(to instanceof EntityType) && to.isMapped() && to.getMapping().getTarget() == subType) {
                    purifyTransferObject(to);
                }
            }
        } else {
            purifyTransferObject((TransferObjectType) subType);
            lostAttributes.forEach(EsmUtils::purifyAttribute);
            lostRelations.forEach(EsmUtils::purifyRelation);
        }
        return true;
    }

    // ---------------------------------------------------------------- principal, mapping

    /**
     * Sets (or clears with null) the principal of an actor. A transfer object can be the
     * principal of one actor only, and a mapped principal cannot be replaced. Claims are removed
     * when the principal changes.
     *
     * @param actor the actor
     * @param principal the new principal or null
     */
    public static void setPrincipal(ActorType actor, TransferObjectType principal) {
        TransferObjectType current = actor.getPrincipal();
        if (principal == current) {
            return;
        }
        if (principal != null) {
            require(
                principal.getActorType() == null,
                nameOf(principal) + " is already the principal of " + nameOf(principal.getActorType())
            );
            require(current == null || !current.isMapped(), nameOf(actor) + " already has a mapped principal");
        }
        actor.getClaims().clear();
        actor.setPrincipal(principal);
    }

    /**
     * Maps a transfer object to an entity (or changes the mapping) and purifies it.
     *
     * @param transferObject the transfer object
     * @param entity the entity
     * @return the mapping
     */
    public static Mapping setMapping(TransferObjectType transferObject, EntityType entity) {
        require(!(transferObject instanceof EntityType), "The mapping of an entity cannot be changed");
        transferObject.setMappedEntity(entity);
        purifyTransferObject(transferObject);
        return transferObject.getMapping();
    }

    /**
     * Removes the mapping of a transfer object and purifies it.
     *
     * @param transferObject the transfer object
     * @return false when it was not mapped
     */
    public static boolean removeMapping(TransferObjectType transferObject) {
        require(!(transferObject instanceof EntityType), "The mapping of an entity cannot be changed");
        if (transferObject.getMapping() == null) {
            return false;
        }
        transferObject.setMappedEntity(null);
        purifyTransferObject(transferObject);
        return true;
    }

    // ---------------------------------------------------------------- operation parameters

    /**
     * Sets (or removes with null) the input parameter of an operation. Initializers have no input.
     *
     * @param operation the operation
     * @param inputType the input type or null
     * @return the input parameter or null
     */
    public static Parameter setInput(Operation operation, TransferObjectType inputType) {
        require(inputType == null || !operation.isInitializer(), "An initializer cannot have an input");
        operation.setInputType(inputType);
        return operation.getInput();
    }

    /**
     * Sets (or removes with null) the output parameter of an operation.
     *
     * @param operation the operation
     * @param outputType the output type or null
     * @return the output parameter or null
     */
    public static Parameter setOutput(Operation operation, TransferObjectType outputType) {
        operation.setOutputType(outputType);
        return operation.getOutput();
    }

    /**
     * Adds a fault parameter (named fault, fault_2, ..., 1..1).
     *
     * @param operation the operation
     * @param faultType the fault type
     * @return the fault parameter
     */
    public static Parameter addFault(Operation operation, TransferObjectType faultType) {
        Parameter fault = OperationFactory.eINSTANCE.createParameter();
        operation.getFaults().add(fault);
        fault.setName(fault.getUniqueName("fault"));
        fault.setLower(1);
        fault.setUpper(1);
        fault.setTarget(faultType);
        return fault;
    }

    /**
     * Removes the fault parameter of the given type.
     *
     * @param operation the operation
     * @param faultType the fault type
     * @return false when there was no such fault
     */
    public static boolean removeFault(Operation operation, TransferObjectType faultType) {
        return operation.getFaults().removeIf(fault -> fault.getTarget() == faultType);
    }

    // ---------------------------------------------------------------- element creators (Designer defaults)

    private static <T extends NamedElement> T named(T element, String prefix) {
        element.setName(element.getUniqueName(prefix));
        return element;
    }

    public static Package createPackage(Namespace parent) {
        Package pkg = NamespaceFactory.eINSTANCE.createPackage();
        parent.getElements().add(pkg);
        return named(pkg, "package");
    }

    public static EnumerationType createEnumerationType(Namespace namespace) {
        EnumerationType enumeration = TypeFactory.eINSTANCE.createEnumerationType();
        namespace.getElements().add(enumeration);
        return named(enumeration, "enumeration");
    }

    /** Adds a member with the next free ordinal, named LITERAL_ordinal. */
    public static EnumerationMember addEnumerationMember(EnumerationType enumeration) {
        EnumerationMember member = TypeFactory.eINSTANCE.createEnumerationMember();
        enumeration.getMembers().add(member);
        member.setOrdinal(getNextOrdinal(member));
        return named(member, "LITERAL_" + member.getOrdinal());
    }

    /** Creates a primitive type of the given type package class (numeric types: precision 9, scale 0). */
    public static Primitive createPrimitiveType(Namespace namespace, EClass primitiveClass) {
        require(
            TypePackage.eINSTANCE.getFlatPrimitiveType().isSuperTypeOf(primitiveClass) &&
            !primitiveClass.isAbstract() &&
            !primitiveClass.isInterface(),
            primitiveClass.getName() + " is not a primitive type"
        );
        Primitive primitive = (Primitive) TypeFactory.eINSTANCE.create(primitiveClass);
        namespace.getElements().add(primitive);
        primitive.setName(getUniqueName(primitive));
        if (primitive instanceof NumericType) {
            ((NumericType) primitive).setPrecision(9);
            ((NumericType) primitive).setScale(0);
        }
        return primitive;
    }

    public static Measure createMeasure(Namespace namespace) {
        Measure measure = MeasureFactory.eINSTANCE.createMeasure();
        namespace.getElements().add(measure);
        return named(measure, "measure");
    }

    /** Adds a unit with rate 1/1. */
    public static Unit addUnit(Measure measure) {
        Unit unit = MeasureFactory.eINSTANCE.createUnit();
        measure.getUnits().add(unit);
        unit.setRateDividend(1.0);
        unit.setRateDivisor(1.0);
        return named(unit, "unit");
    }

    /** Adds a duration unit with rate 1/1. */
    public static DurationUnit addDurationUnit(Measure measure) {
        DurationUnit unit = MeasureFactory.eINSTANCE.createDurationUnit();
        measure.getUnits().add(unit);
        unit.setRateDividend(1.0);
        unit.setRateDivisor(1.0);
        return named(unit, "durationUnit");
    }

    /** Adds a definition term with exponent 1. */
    public static MeasureDefinitionTerm addMeasureDefinitionTerm(Measure measure, Unit unit) {
        MeasureDefinitionTerm term = MeasureFactory.eINSTANCE.createMeasureDefinitionTerm();
        measure.getTerms().add(term);
        term.setUnit(unit);
        term.setExponent(1);
        return term;
    }

    public static MeasuredType createMeasuredType(Namespace namespace, Unit storeUnit) {
        MeasuredType type = MeasureFactory.eINSTANCE.createMeasuredType();
        namespace.getElements().add(type);
        type.setStoreUnit(storeUnit);
        return named(type, "measuredType");
    }

    /**
     * Creates a transfer object mapped to the entity with a binding for every entity attribute
     * and its default pages, like the Designer's "Add transfer object".
     */
    public static TransferObjectType createMappedTransferObject(Namespace namespace, EntityType entity) {
        TransferObjectType transferObject = createTransferObject(namespace);
        transferObject.setName(transferObject.getUniqueName(entity.getName()));
        setMapping(transferObject, entity);
        for (DataFeature attribute : entity.getAllAttributes()) {
            createAttributeBinding(transferObject, attribute);
        }
        fixTransferUi(transferObject);
        return transferObject;
    }

    /**
     * Adds a claim to an actor. The attribute must belong to the principal; null picks the
     * principal's first attribute. A null claim type means UNDEFINED.
     */
    public static Claim addClaim(ActorType actor, ClaimType claimType, DataMember attribute) {
        TransferObjectType principal = actor.getPrincipal();
        require(principal != null, nameOf(actor) + " has no principal");
        DataMember claimed = attribute;
        if (claimed == null) {
            claimed = principal.getAllAttributes()
                .stream()
                .filter(DataMember.class::isInstance)
                .map(DataMember.class::cast)
                .findFirst()
                .orElse(null);
        }
        require(
            claimed != null && principal.getAllAttributes().contains(claimed),
            "The claim attribute must be an attribute of " + nameOf(principal)
        );
        Claim claim = AccesspointFactory.eINSTANCE.createClaim();
        claim.setClaimType(claimType != null ? claimType : ClaimType.UNDEFINED);
        claim.setAttribute(claimed);
        actor.getClaims().add(claim);
        return claim;
    }

    public static MenuItemGroup addMenuItemGroup(ActorType actor, MenuItemGroup parent) {
        MenuItemGroup group = UiFactory.eINSTANCE.createMenuItemGroup();
        actor.getMenuItems().add(group);
        named(group, "Group");
        group.setMenuGroup(parent);
        return group;
    }

    /** Adds an operation menu item; a null target means the transfer object owning the operation. */
    public static MenuItemOperation addMenuItemOperation(
        ActorType actor,
        Operation operation,
        TransferObjectType target,
        MenuItemGroup parent
    ) {
        TransferObjectType targetType = target != null ? target
            : operation.eContainer() instanceof TransferObjectType ? (TransferObjectType) operation.eContainer()
            : null;
        require(targetType != null, "A target transfer object is required for " + nameOf(operation));
        MenuItemOperation item = UiFactory.eINSTANCE.createMenuItemOperation();
        actor.getMenuItems().add(item);
        named(item, "Operation");
        item.setTargetOperation(operation);
        item.setTargetTransferObjectType(targetType);
        item.setOperationForm(UiFactory.eINSTANCE.createOperationForm());
        updateOperationMenuItemOperationName(item, operation);
        item.setMenuGroup(parent);
        return item;
    }

    public static Annotation addAnnotation(Model model) {
        Annotation annotation = NamespaceFactory.eINSTANCE.createAnnotation();
        annotation.setName("New Annotation");
        annotation.setClassName("");
        model.getAnnotations().add(annotation);
        return annotation;
    }

    public static MimeType addMimeType(Model model, String type, String subType) {
        MimeType mimeType = NamespaceFactory.eINSTANCE.createMimeType();
        mimeType.setType(type != null ? type : "type");
        mimeType.setSubType(subType != null ? subType : "subType");
        model.getMimeTypes().add(mimeType);
        return mimeType;
    }

    // ---------------------------------------------------------------- widgets

    /** Name unique on the whole page: prefix, prefix_2, ... (case-insensitive). */
    private static String uniqueWidgetName(EObject anchor, String prefix) {
        EObject page = anchor;
        while (page.eContainer() instanceof VisualElement) {
            page = page.eContainer();
        }
        Set<String> used = new HashSet<>();
        List<EObject> all = new ArrayList<>();
        all.add(page);
        page.eAllContents().forEachRemaining(all::add);
        for (EObject o : all) {
            if (o instanceof NamedElement && ((NamedElement) o).getName() != null) {
                used.add(((NamedElement) o).getName().toLowerCase());
            }
        }
        String name = prefix;
        for (int i = 2; used.contains(name.toLowerCase()); i++) {
            name = prefix + "_" + i;
        }
        return name;
    }

    private static <T extends Component> T addComponent(Container container, T component, String prefix) {
        component.setName(uniqueWidgetName(container, prefix));
        container.getComponents().add(component);
        return component;
    }

    public static Group addGroup(Container container) {
        return addComponent(container, UiFactory.eINSTANCE.createGroup(), "group");
    }

    public static TabBar addTabBar(Container container) {
        return addComponent(container, UiFactory.eINSTANCE.createTabBar(), "tabs");
    }

    public static Stepper addStepper(Container container) {
        return addComponent(container, UiFactory.eINSTANCE.createStepper(), "stepper");
    }

    /** Adds a tab (a group) to a tab bar or stepper; its label is the name with upper first letter. */
    public static Group addTab(SwitchView switchView) {
        Group tab = UiFactory.eINSTANCE.createGroup();
        tab.setName(uniqueWidgetName(switchView, "group"));
        tab.setLabel(tab.getName().substring(0, 1).toUpperCase() + tab.getName().substring(1));
        switchView.getTabs().add(tab);
        return tab;
    }

    public static TextField addTextField(Container container) {
        TextField field = addComponent(container, UiFactory.eINSTANCE.createTextField(), "text");
        field.setLabel(field.getName());
        return field;
    }

    public static Divider addDivider(Container container) {
        return addComponent(container, UiFactory.eINSTANCE.createDivider(), "divider");
    }

    public static Icon addIcon(Container container) {
        Icon icon = addComponent(container, UiFactory.eINSTANCE.createIcon(), "icon");
        icon.setIconName("texture");
        return icon;
    }

    public static Placeholder addPlaceholder(Container container) {
        return addComponent(container, UiFactory.eINSTANCE.createPlaceholder(), "placeholder");
    }

    public static ActionGroup addActionGroup(Container container) {
        ActionGroup group = addComponent(container, UiFactory.eINSTANCE.createActionGroup(), "actionGroup");
        group.setLabel(group.getName());
        group.setIconName("chevron-down");
        return group;
    }

    public static ActionButton addActionButton(Container container) {
        ActionButton button = addComponent(container, UiFactory.eINSTANCE.createActionButton(), "actionButton");
        button.setLabel(button.getName());
        return button;
    }

    public static ActionButton addActionButton(ActionGroup actionGroup) {
        ActionButton button = UiFactory.eINSTANCE.createActionButton();
        button.setName(uniqueWidgetName(actionGroup, "actionButton"));
        button.setLabel(button.getName());
        actionGroup.getActions().add(button);
        return button;
    }

    /**
     * Splits a container in two groups, like the Designer's "Split horizontally / vertically".
     * VERTICAL layout gives Top and Bottom, HORIZONTAL gives Left and Right. The existing
     * components move into the first group.
     *
     * @param container the container to split
     * @param layout the resulting layout of the container
     * @return the two groups
     */
    public static List<Group> splitContainer(Container container, Layout layout) {
        boolean topBottom = layout == Layout.VERTICAL;
        List<Component> existing = new ArrayList<>(container.getComponents());
        Group first = addComponent(container, UiFactory.eINSTANCE.createGroup(), topBottom ? "Top" : "Left");
        Group second = addComponent(container, UiFactory.eINSTANCE.createGroup(), topBottom ? "Bottom" : "Right");
        first.setStretch(Stretch.BOTH);
        second.setStretch(Stretch.BOTH);
        first.getComponents().addAll(existing);
        container.setLayout(layout);
        return List.of(first, second);
    }

    // ---------------------------------------------------------------------------------------------
    // Authoring API (change add-esmutils-authoring-api): one source of ESM editing rules for the
    // Designer and programmatic clients. Query functions are read-only and total. Additive only: no
    // existing EsmUtils function and no EVL rule changes for it. Implementation: EsmCandidates,
    // EsmFieldRules (rule table and field metadata), EsmFieldEditor, EsmAuthoringQueries, EsmPlacement,
    // EsmCreation; the value types are nested at the end of this class. See docs/authoring-api.md.
    // ---------------------------------------------------------------------------------------------

    /**
     * The values the Designer property widget offers for {@code feature} on {@code self}.
     * <p>
     * Empty when the field is free-form (strings, numbers, expressions) or the feature does not belong to the
     * element's class. Otherwise a list without nulls and duplicates, in the Designer's order: EObjects for
     * references, enum instances for enum attributes, {@code TRUE, FALSE} for boolean attributes. Whether the
     * field may be cleared is reported by metadata, never by a null entry. Never modifies the model, never
     * throws.
     *
     * @param self    the element being edited, attached to its container
     * @param feature a structural feature of {@code self}'s class
     * @return the candidates, or empty for free-form / unknown fields
     */
    public static Optional<List<?>> getCandidates(EObject self, EStructuralFeature feature) {
        return EsmCandidates.getCandidates(self, feature);
    }

    /**
     * Same as {@link #getCandidates(EObject, EStructuralFeature)}, addressed by name. Also answers virtual
     * features (for example {@code cardinality}); this is the overload the Designer's AQL calls.
     *
     * @param self        the element being edited
     * @param featureName a structural or virtual feature name
     * @return the candidates, or empty for free-form / unknown fields
     */
    public static Optional<List<?>> getCandidates(EObject self, String featureName) {
        return EsmCandidates.getCandidates(self, featureName);
    }

    /**
     * Converts a candidate returned by {@link #getCandidates(EObject, String)} into the value stored in the
     * feature. The identity for every field except those whose stored type differs from the offered type
     * ({@code OperationForm.operation} stores the operation's simple name).
     */
    public static Object getFeatureValue(EObject self, String featureName, Object candidate) {
        return EsmCandidates.getFeatureValue(self, featureName, candidate);
    }

    /**
     * Operations an operation form may target in its context: page container, action group, table action,
     * bulk action or row action. Operations already used in the same context are excluded, except the form's
     * own current operation. Convert a candidate to the stored {@code OperationForm.operation} value with
     * {@link #getFeatureValue(EObject, String, Object)} (the operation's simple name).
     * <p>
     * Replaces {@code availableOperationsForTable / availableBulkOperationsForTable /
     * availableOperationsForTableRow / getAvailableOperationFormMembers} for property editing. Read-only, total.
     */
    public static List<Operation> getOperationCandidates(OperationForm self) {
        return EsmCandidates.operationCandidates(self);
    }

    /**
     * Re-binding candidates for {@code DataField.dataFeature}: non-query attributes of the page TO not already
     * shown by another data field of the page, plus the field's current binding. Inherited attributes are
     * offered as their {@code InheritedDataFeatureReference}, exactly as the Designer stores them. New fields
     * are created by placement ({@code getPlaceableFeatures} / {@code placeFeature}), not by re-binding.
     */
    public static List<DataFeatureReference> getDataFeatureCandidates(DataField self) {
        return EsmCandidates.dataFeatureCandidates(self);
    }

    /**
     * Re-binding candidates for {@code DataColumn.dataFeature}: non-query attributes of the tabular's row TO
     * ({@code getColumnsOwner()}) not used by another data column of the tabular, plus the current binding.
     */
    public static List<DataFeatureReference> getDataFeatureCandidates(DataColumn self) {
        return EsmCandidates.dataFeatureCandidates(self);
    }

    /**
     * Re-binding candidates for {@code DataFilter.dataFeature}: non-query attributes of the tabular's row TO
     * ({@code getFiltersOwner()}) not used by another data filter of the tabular, plus the current binding.
     */
    public static List<DataFeatureReference> getDataFeatureCandidates(DataFilter self) {
        return EsmCandidates.dataFeatureCandidates(self);
    }

    /**
     * Re-binding candidates for {@code ReferenceField / TabularReferenceField.relationFeature}: non-query
     * relations of the page TO not already shown by another reference field of the page, plus the current
     * binding. Inherited relations are offered as their {@code InheritedRelationFeatureReference}.
     */
    public static List<RelationFeatureReference> getRelationFeatureCandidates(ReferenceField self) {
        return EsmCandidates.relationFeatureCandidates(self);
    }

    /**
     * Re-binding candidates for {@code RelationColumn.relationFeature}: one-way composition or aggregation
     * relations of the row TO with upper bound other than 1, not used by another relation column of the
     * tabular, plus the current binding.
     */
    public static List<RelationFeatureReference> getRelationFeatureCandidates(RelationColumn self) {
        return EsmCandidates.relationFeatureCandidates(self);
    }

    /**
     * Classes that can be added as supertype of {@code self}: the same layer (entities for entities, transfer
     * objects for transfer objects), excluding {@code self} and its descendants (no cycles). A mapped transfer
     * object supertype is only offered when {@code self} is mapped to the same entity or one of its subtypes.
     * Current supertypes are included. Every candidate passes {@link #addSuperType} and the generalization EVL.
     * Also answered by {@code getCandidates(self, "superTypes")}.
     */
    public static List<hu.blackbelt.judo.meta.esm.structure.Class> getSuperTypeCandidates(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        return self == null ? List.of() : EsmCandidates.superTypeCandidates(self);
    }

    /**
     * Entities a transfer object can be mapped to ({@code mappedEntity}), in model order. The Designer widget
     * has no candidate rule and offers every entity; an entity type is only mapped to itself.
     */
    public static List<EntityType> getMappingCandidates(TransferObjectType self) {
        return self == null ? List.of() : EsmCandidates.mappingCandidates(self);
    }

    /**
     * Transfer object types (not entities) usable as operation parameter target for {@code kind}
     * ({@code "input"}, {@code "output"} or {@code "fault"}), in model order. The Designer widgets have no
     * candidate rule; entities are excluded because operation parameters are transfer objects.
     */
    public static List<TransferObjectType> getParameterTargetCandidates(Operation self, String kind) {
        if (self == null || !List.of("input", "output", "fault", "faults").contains(kind)) {
            return List.of();
        }
        return EsmCandidates.parameterTypes(self);
    }

    /**
     * Candidates for a reference that points at a type: {@code ActorType.principal}, {@code Access.target},
     * relation {@code target}, {@code Parameter.target}, query {@code input}, {@code MeasuredType.storeUnit},
     * {@code MeasureDefinitionTerm.unit}. Empty when the reference has no candidate rule.
     */
    @SuppressWarnings("unchecked")
    public static List<EObject> getTargetCandidates(EObject self, EReference feature) {
        return getCandidates(self, feature).map(l -> (List<EObject>) l).orElse(List.of());
    }

    /**
     * The text the Designer displays for {@code candidate} of the field: the simple name (types: the fully
     * qualified name, as the Designer shows them), enum literal, boolean or string. Within one candidate list the
     * labels are unique: colliding labels are replaced by fully qualified names (and {@code #n} suffixes as the
     * last resort). Read-only, total.
     */
    public static String getCandidateLabel(EObject self, String featureName, Object candidate) {
        return EsmCandidates.getCandidateLabel(self, featureName, candidate);
    }

    /** Labels of all candidates of the field, aligned index by index with {@link #getCandidates(EObject, String)}. */
    public static List<String> getCandidateLabels(EObject self, String featureName) {
        return EsmCandidates.getCandidateLabels(self, featureName);
    }

    /**
     * Inverse of {@link #getCandidateLabel}: the candidate with that label; otherwise the only candidate whose simple
     * or fully qualified name equals it. Empty when there is none or the name is ambiguous.
     */
    public static Optional<Object> findCandidateByLabel(EObject self, String featureName, String label) {
        return EsmCandidates.findCandidateByLabel(self, featureName, label);
    }

    /**
     * The element types the Designer can create directly under {@code parent}, each with its containment, in a
     * deterministic order. Feature-bound widgets (placement), connector-produced types (mapping, generalization,
     * parameter), pages and inheritance helpers are never listed; see {@link #getCreationRoute(EClass)}.
     */
    public static List<CreatableType> getCreatableTypes(EObject parent) {
        return EsmCreation
            .getCreatableTypes(parent)
            .stream()
            .map(c -> new CreatableType(c.type(), c.containment()))
            .toList();
    }

    /**
     * Creates {@code type} under {@code parent} through the Designer's creator for that context, so every Designer
     * default applies (unique name, ordinal, member/relation/operation type, entity self-binding, labels). Returns
     * the new element, or empty without changing the model when the type is not directly creatable there (for
     * example any feature-bound widget, which is only produced by placement).
     *
     * @param containment the parent's containment reference; may be null when the type has only one
     */
    public static Optional<EObject> create(EObject parent, EClass type, EReference containment) {
        return EsmCreation.create(parent, type, containment);
    }

    /**
     * How a type that cannot be created with {@link #create} is produced: through a connector feature, placement,
     * page fill, inheritance or a dedicated creator. Empty for directly creatable types.
     */
    public static Optional<CreationRoute> getCreationRoute(EClass type) {
        return EsmCreation.getCreationRoute(type);
    }

    /** {@link #getFeatureValue(EObject, String, Object)} addressed by structural feature. */
    public static Object getFeatureValue(EObject self, EStructuralFeature feature, Object candidate) {
        return feature == null ? candidate : EsmCandidates.getFeatureValue(self, feature.getName(), candidate);
    }

    // ---------------------------------------------------------------- field editing (P2)

    /**
     * Virtual features of a class: Designer fields that do not map to one structural feature
     * ({@code cardinality}, {@code composition}, {@code aggregation}, {@code featuresAsOptional}). Address them
     * by name in {@link #getCandidates(EObject, String)}, {@link #getValue} and {@link #setValue}.
     */
    public static List<VirtualFeature> getVirtualFeatures(EClass type) {
        return EsmFieldEditor.virtualFeatures(type);
    }

    /**
     * Current value of a structural or virtual feature ({@code superTypes} lists the direct supertypes).
     * Empty for unknown features and for virtual features that do not apply to the element.
     */
    public static Optional<Object> getValue(EObject self, String featureName) {
        return EsmFieldEditor.getValue(self, featureName);
    }

    /**
     * Sets a single-valued structural or virtual feature with the Designer's follow-on changes (memberType,
     * dataType, cardinality, aggregation, composition, featuresAsOptional, icons, operation form target).
     * <p>
     * The value is validated against {@link #getCandidates(EObject, String)} when the field has candidates
     * ({@code OperationForm.operation} also accepts the operation's name); null clears only fields the Designer
     * lets the user clear. A rejected or failing write leaves the model unchanged. Never opens a transaction.
     *
     * @return every change made, or the rejection reason
     */
    public static EditResult setValue(EObject self, String featureName, Object value) {
        return EsmFieldEditor.setValue(self, featureName, value);
    }

    /**
     * Adds a value to a many-valued field edited by a Designer list dialog: {@code superTypes}
     * ({@link #addSuperType}), {@code faults} ({@link #addFault}, value = fault type), {@code claims}
     * ({@link #addClaim} with UNDEFINED type, value = attribute), and the reference lists {@code mimeTypes},
     * {@code appliedAnnotations}, {@code additionalMaskFeatures}. A value already present changes nothing.
     */
    public static EditResult addValue(EObject self, String featureName, Object value) {
        return EsmFieldEditor.addValue(self, featureName, value);
    }

    /**
     * Removes a value from a many-valued field (see {@link #addValue}); {@code faults} and {@code claims} also
     * accept the contained {@code Parameter} / {@code Claim}. A value not present changes nothing.
     */
    public static EditResult removeValue(EObject self, String featureName, Object value) {
        return EsmFieldEditor.removeValue(self, featureName, value);
    }

    // ---------------------------------------------------------------- field metadata (P2)

    /**
     * Whether the Designer shows the field for the element in its current state (for example
     * {@code getterExpression} only for DERIVED entity attributes). Accepts structural and virtual features.
     * False for unknown features. Read-only, total.
     */
    public static boolean isFeatureApplicable(EObject self, String featureName) {
        return EsmFieldRules.isFeatureApplicable(self, featureName);
    }

    /**
     * Whether the Designer enables the field: applicable, not reached through an inherited reference, the
     * field's enablement condition holds (for example {@code confirmationMessage} needs a confirmation type),
     * and the EMF feature is changeable. {@link #setValue} rejects exactly the fields where this is false.
     */
    public static boolean isFeatureEditable(EObject self, String featureName) {
        return EsmFieldRules.isFeatureEditable(self, featureName);
    }

    /**
     * The applicability condition of a field as human-readable text (for example {@code memberType=DERIVED}),
     * or empty when the field always applies. Same rule definition as {@link #isFeatureApplicable}.
     */
    public static String getApplicabilityCondition(EClass type, String featureName) {
        return EsmFieldRules.getApplicabilityCondition(type, featureName);
    }

    /** Whether the Designer offers an empty choice for the field (candidate lists never contain null). */
    public static boolean isUnsettable(EObject self, String featureName) {
        return self != null && featureName != null && EsmFieldEditor.isUnsettable(self, featureName);
    }

    /**
     * Whether widgets of the type compute their name from the bound feature or operation (DataField,
     * ReferenceField and TabularReferenceField, OperationForm, DataColumn, DataFilter, RelationColumn).
     */
    public static boolean hasDerivedName(EClass type) {
        return EsmFieldRules.hasDerivedName(type);
    }

    /**
     * For types with a derived name: whether a manually set name is kept and the derived name is only the
     * fallback for an empty name (DataField, ReferenceField, OperationForm). Column and filter names are always
     * derived.
     */
    public static boolean isNameFallback(EClass type) {
        return EsmFieldRules.isNameFallback(type);
    }

    /** Fields of the type that connect it to another element through a wiring function (mapping, supertypes, ...). */
    public static List<ConnectorFeature> getConnectorFeatures(EClass type) {
        return EsmFieldRules.getConnectorFeatures(type);
    }

    /**
     * Required, applicable features of the element that are still unset. Derived widget names and features
     * the runtime API fills itself are ignored. Read-only, total.
     */
    public static List<String> getMissingRequiredFeatures(EObject self) {
        return EsmFieldRules.getMissingRequiredFeatures(self);
    }

    // ---------------------------------------------------------------- feature placement (P3)

    /**
     * The transfer object whose members can be placed into the container: the row TO for a tabular (relation
     * target of an embedded table, the page TO of a table page), the page TO for page containers and action
     * groups. Null when it cannot be determined. Read-only, total.
     */
    public static TransferObjectType getFeatureSource(EObject container) {
        return EsmPlacement.featureSource(container);
    }

    /**
     * Features of {@link #getFeatureSource} that can be placed into the container now in at least one role,
     * in declaration order (attributes, relations, operations). "Already placed" compares members by identity.
     * The rule is the Designer tree tools' ("Create widget / column / filter / operations..."). Read-only, total.
     */
    public static List<Object> getPlaceableFeatures(EObject container) {
        return EsmPlacement.placeableFeatures(container);
    }

    /** Legal placement roles for the feature in the container, default role first; empty when it cannot be placed. */
    public static List<PlacementRole> getPlacementRoles(EObject container, Object feature) {
        return EsmPlacement.roles(container, feature);
    }

    /**
     * Places the feature into the container in the given role with the existing creators ({@code addDataField},
     * {@code addTabularReferenceField}, {@code addOperationForm}, {@code addOperationFormToActionGroup},
     * {@code addDataColumn}, {@code addDataFilter}, {@code addRelationColumn},
     * {@code addOperationFormToTableActions}, {@code addOperationFormToTableRowActions}), so the widget gets
     * the Designer defaults. Returns the created widget (a {@code TableOperation} for table roles), or empty and
     * leaves the model unchanged when the role is not in {@link #getPlacementRoles}.
     */
    public static Optional<EObject> placeFeature(EObject container, Object feature, PlacementRole role) {
        return EsmPlacement.place(container, feature, role);
    }

    /**
     * Fills only the given pages of the transfer object, each exactly as
     * {@link #addFeaturesToRepresentations(TransferObjectType)} fills it.
     */
    public static boolean addFeaturesToRepresentations(TransferObjectType transferObject, Set<PageKind> pages) {
        return EsmPlacement.fill(transferObject, pages);
    }

    /**
     * Creator functions for an element type that needs more than a parent (relations, bindings, queries, access,
     * claims, menu operations), each with its parameters and the Designer call it reproduces. Empty for types
     * created from a parent alone ({@link #create}) and for non-authored types. Read-only and total.
     */
    public static List<Creator> getCreators(EClass type) {
        return EsmCreation.getCreators(type);
    }

    // ---------------------------------------------------------------- icon catalog

    /**
     * Icon names the Designer's icon picker offers (Material Design Icons, same version as the Designer bundle),
     * sorted by name. Works without Eclipse or the Designer. Read-only and total.
     */
    public static List<String> getIconNames() {
        return IconCatalog.names();
    }

    /**
     * Icons whose name, alias or tag contains {@code query} (case-insensitive), as the Designer's icon browser
     * searches; all icons for a null or empty query. Sorted by name. Read-only and total.
     */
    public static List<String> searchIcons(String query) {
        return IconCatalog.search(query);
    }

    /**
     * Whether an icon name is known: an icon of {@link #getIconNames()}, or one of the legacy underscore names the
     * generated UI maps and ESM's own defaults use ({@code chevron_right}, {@code format_size}, {@code table_rows},
     * {@code check_box}). Advisory: {@code iconName} stays free text and {@link #setValue} accepts any string.
     */
    public static boolean isKnownIconName(String name) {
        return IconCatalog.isKnown(name);
    }

    // ---------------------------------------------------------------- relocation targets (P3)

    /**
     * Owners the element can be moved into with {@link #relocate}, each with its containment reference, as the
     * Designer's "Move element" offers them: namespace elements move into any namespace of the model (the model
     * and its packages) via {@code elements}. The element, its descendants and its current owner are excluded.
     * Other elements are not relocatable and get an empty list. Model order; read-only and total.
     */
    public static List<RelocationTarget> getRelocationTargets(EObject element) {
        List<RelocationTarget> result = new ArrayList<>();
        if (!(element instanceof hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) ||
            element.eContainmentFeature() != hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.Literals.NAMESPACE__ELEMENTS) {
            return result;
        }
        for (EObject candidate : getAllInstancesOf(element, hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.Literals.NAMESPACE)) {
            if (candidate == element || candidate == element.eContainer() || EcoreUtil.isAncestor(element, candidate)) {
                continue;
            }
            result.add(new RelocationTarget(candidate, hu.blackbelt.judo.meta.esm.namespace.NamespacePackage.Literals.NAMESPACE__ELEMENTS));
        }
        return result;
    }

    // ---------------------------------------------------------------- page/row helpers of the authoring API

    /**
     * Returns the page (TransferObjectView, TransferObjectForm or TransferObjectTable) that contains the element,
     * or the element itself when it is a page. Unlike {@code VisualElement.getRoot()} it never throws on a
     * detached element; it returns null instead.
     */
    static EObject getPage(EObject element) {
        EObject current = element;
        while (current != null) {
            if (
                current instanceof TransferObjectView ||
                current instanceof TransferObjectForm ||
                current instanceof TransferObjectTable
            ) {
                return current;
            }
            current = current.eContainer();
        }
        return null;
    }

    /**
     * The transfer object type whose instances are the rows of a tabular: the page TO for a
     * TransferObjectTable, the relation target for a TabularReferenceField. Null when it cannot be determined
     * (unset relation, detached table); never throws.
     */
    static TransferObjectType getRowTransferObject(Tabular tabular) {
        if (tabular instanceof TabularReferenceField tabularReferenceField) {
            RelationFeatureReference reference = tabularReferenceField.getRelationFeature();
            RelationFeature member = reference != null ? reference.getMember() : null;
            return member != null && member.getTarget() instanceof TransferObjectType target ? target : null;
        } else if (tabular instanceof TransferObjectTable) {
            return tabular.eContainer() instanceof TransferObjectType owner ? owner : null;
        }
        return null;
    }

    /**
     * The row transfer object of the row operation the element is placed in, or null when the element is not
     * (inside) a row operation of a tabular.
     */
    static TransferObjectType getRowOperationTransferObject(EObject element) {
        EObject current = element;
        while (current != null && !(current instanceof TableOperation)) {
            if (current instanceof Tabular || current instanceof Container) {
                return null;
            }
            current = current.eContainer();
        }
        if (
            current instanceof TableOperation tableOperation &&
            tableOperation.eContainer() instanceof Tabular tabular &&
            tabular.getRowOperations().contains(tableOperation)
        ) {
            return getRowTransferObject(tabular);
        }
        return null;
    }

    /**
     * The transfer object type owning the page that contains the element, or null. Never throws.
     */
    static TransferObjectType getPageOwner(EObject element) {
        EObject page = getPage(element);
        return page != null && page.eContainer() instanceof TransferObjectType owner ? owner : null;
    }

    /**
     * Operations already placed by the given table operations. {@code bulk} filters on {@code isBulk}
     * (null: no filter). Uses {@code TableOperation.operation}, falling back to the operation form's resolved
     * reference; incomplete table operations are skipped.
     */
    static Set<Operation> getPlacedOperations(List<TableOperation> tableOperations, Boolean bulk) {
        Set<Operation> result = new LinkedHashSet<>();
        for (TableOperation tableOperation : tableOperations) {
            if (bulk != null && tableOperation.isIsBulk() != bulk) {
                continue;
            }
            Operation operation = tableOperation.getOperation();
            if (operation == null && tableOperation.getOperationForm() != null) {
                OperationForm form = tableOperation.getOperationForm();
                try {
                    OperationReference reference = form.getOperationReference();
                    operation = reference != null ? reference.getMember() : null;
                } catch (RuntimeException e) {
                    operation = null;
                }
            }
            if (operation != null) {
                result.add(operation);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- authoring API value types

    /**
     * Outcome of an authoring write ({@code EsmUtils.setValue}, {@code addValue}, {@code removeValue}).
     * <p>
     * A write either applies (possibly with follow-on changes on other features or elements, all listed in
     * {@link #changes()}) or is rejected with a human-readable reason and leaves the model unchanged.
     *
     * @param applied   true when the model was changed
     * @param changes   every feature value that changed, in the order it changed; empty when not applied
     * @param rejection the reason the write was refused, empty when applied or when there was nothing to do
     */
    public record EditResult(boolean applied, List<Change> changes, Optional<String> rejection) {

        /**
         * A single feature value change performed by a write.
         *
         * @param element  the element whose feature changed
         * @param feature  the structural feature name
         * @param oldValue value before the change (for many-valued features: the removed value, or null)
         * @param newValue value after the change (for many-valued features: the added value, or null)
         */
        public record Change(EObject element, String feature, Object oldValue, Object newValue) {
        }

        public EditResult {
            changes = changes == null ? List.of() : List.copyOf(changes);
            rejection = rejection == null ? Optional.empty() : rejection;
        }

        /** A successful write with the given changes. */
        public static EditResult applied(List<Change> changes) {
            return new EditResult(!changes.isEmpty(), changes, Optional.empty());
        }

        /** A refused write; the model is unchanged. */
        public static EditResult rejected(String reason) {
            return new EditResult(false, List.of(), Optional.of(reason));
        }

        /** A write that changed nothing because the value was already in place. */
        public static EditResult unchanged() {
            return new EditResult(false, List.of(), Optional.empty());
        }

        /** True when the write was refused. */
        public boolean isRejected() {
            return rejection.isPresent();
        }
    }

    /**
     * The role a transfer-object feature takes when it is placed into a page container or tabular.
     */
    public enum PlacementRole {
        /** A widget in a container: DataField, ReferenceField / TabularReferenceField or OperationForm. */
        FIELD,
        /** A DataColumn of a tabular. */
        COLUMN,
        /** A RelationColumn of a tabular. */
        RELATION_COLUMN,
        /** A DataFilter of a tabular. */
        FILTER,
        /** A non-bulk table operation of a tabular. */
        TABLE_ACTION,
        /** A bulk table operation of a tabular. */
        BULK_ACTION,
        /** A row operation of a tabular. */
        ROW_ACTION,
        /** An OperationForm inside an ActionGroup. */
        ACTION
    }

    /**
     * How an element type that cannot be created directly with {@code EsmUtils.create} is produced.
     *
     * @param kind        the route kind
     * @param ownerType   the class owning the connector feature or receiving the placement/fill, if any
     * @param feature     the connector feature name ({@link Kind#CONNECTOR}) or containment, if any
     * @param role        the placement role ({@link Kind#PLACEMENT}), if any
     * @param description a human-readable instruction, e.g. "set TransferObjectType.mapping"
     */
    public record CreationRoute(
        Kind kind,
        Optional<EClass> ownerType,
        Optional<String> feature,
        Optional<PlacementRole> role,
        String description
    ) {

        /** Route kinds. */
        public enum Kind {
            /** Produced by setting a connector feature on its owner (mapping, superTypes, input, ...). */
            CONNECTOR,
            /** Produced by placing a transfer-object feature into a container ({@code placeFeature}). */
            PLACEMENT,
            /** Produced by filling or adding the pages of a transfer object type. */
            PAGE_FILL,
            /** Derived from inheritance; never created by clients. */
            INHERITANCE,
            /** Produced together with its owner by a dedicated creator (for example menu items). */
            DEDICATED,
            /** Not authored through the Designer or this API (no creation tool, no creator); edit the model directly. */
            NOT_AUTHORED
        }

        public static CreationRoute connector(EClass owner, String feature, String description) {
            return new CreationRoute(Kind.CONNECTOR, Optional.of(owner), Optional.of(feature), Optional.empty(), description);
        }

        public static CreationRoute placement(PlacementRole role, String description) {
            return new CreationRoute(Kind.PLACEMENT, Optional.empty(), Optional.empty(), Optional.of(role), description);
        }

        public static CreationRoute pageFill(EClass owner, String description) {
            return new CreationRoute(Kind.PAGE_FILL, Optional.of(owner), Optional.empty(), Optional.empty(), description);
        }

        public static CreationRoute inheritance(String description) {
            return new CreationRoute(Kind.INHERITANCE, Optional.empty(), Optional.empty(), Optional.empty(), description);
        }

        public static CreationRoute notAuthored(EClass owner, String description) {
            return new CreationRoute(Kind.NOT_AUTHORED, Optional.ofNullable(owner), Optional.empty(), Optional.empty(), description);
        }

        public static CreationRoute dedicated(EClass owner, String description) {
            return new CreationRoute(Kind.DEDICATED, Optional.of(owner), Optional.empty(), Optional.empty(), description);
        }
    }

    /**
     * A creator function for an element type that needs more than a parent, or that has more than one creator, as
     * returned by {@code EsmUtils.getCreators}.
     *
     * @param function     the public static {@code EsmUtils} function
     * @param parameters   its parameters, in order, as {@code Type name}
     * @param designerCall the call the Designer makes for this creation (AQL tool expression or {@code Services} /
     *                     context-menu Java call), or the Designer tool the function reproduces when the Designer
     *                     creates the element inline
     */
    public record Creator(String function, List<String> parameters, String designerCall) {

        public Creator {
            parameters = List.copyOf(parameters);
        }
    }

    /**
     * An element type that {@code EsmUtils.create} can create directly under a parent.
     *
     * @param type        the element class
     * @param containment the containment reference of the parent that receives it
     */
    public record CreatableType(EClass type, EReference containment) {
    }

    /** The pages of a transfer object, for {@code EsmUtils.addFeaturesToRepresentations(TransferObjectType, Set)}. */
    public enum PageKind {
        /** The TransferObjectView. */
        VIEW,
        /** The TransferObjectForm. */
        FORM,
        /** The TransferObjectTable. */
        TABLE
    }

    /**
     * An owner an element can be moved into with {@code EsmUtils.relocate(element, owner, containment, index)}, as
     * returned by {@code EsmUtils.getRelocationTargets}.
     *
     * @param owner       the new parent
     * @param containment the containment reference of the new parent that receives the element
     */
    public record RelocationTarget(EObject owner, EReference containment) {
    }

    /**
     * A Designer field that is not an {@code EStructuralFeature} of the edited element but is computed from,
     * and written to, one or more real features (for example {@code cardinality} over {@code lower}/{@code upper}).
     *
     * @param name             the virtual feature name used with {@code getCandidates(self, name)} and
     *                         {@code setValue(self, name, value)}
     * @param valueType        the Java type of its values ({@code String} or {@code Boolean})
     * @param backingFeatures  the real features a write may change, in the order they are written
     */
    public record VirtualFeature(String name, Class<?> valueType, List<String> backingFeatures) {

        public VirtualFeature {
            backingFeatures = List.copyOf(backingFeatures);
        }
    }

    /**
     * A field that is set from one side and creates or replaces helper objects (mapping, generalization,
     * parameter, claims), as reported by {@code EsmUtils.getConnectorFeatures}. {@code EsmUtils.setValue} and
     * {@code addValue} route these fields through the named wiring function.
     *
     * @param feature        the structural or virtual feature name
     * @param targetType     the type of the connected element
     * @param wiringFunction the {@code EsmUtils} function(s) that perform the connection
     */
    public record ConnectorFeature(String feature, EClass targetType, String wiringFunction) {
    }

    /**
     * Icon catalog behind {@code EsmUtils.getIconNames / searchIcons / isKnownIconName}: the Material Design Icons the
     * Designer's icon picker offers ({@code designer/icons/mdi/meta.json}), as a names-only copy
     * ({@code mdi-icons.tsv} in this package). Search uses the Designer browser's rule
     * ({@code MdiIconRegistry.searchIcons}): case-insensitive substring of "name aliases tags".
     * {@code IconCatalogDriftTest} (model-test) fails when the copy and the Designer's file differ; after an MDI
     * update of the Designer, regenerate {@code mdi-icons.tsv} from it.
     */
    private static final class IconCatalog {

        /**
         * Underscore names that are not MDI names but are valid in the generated UI (it maps {@code _} to {@code -}, and
         * {@code table_rows} / {@code check_box} explicitly) and are written by ESM's own creators.
         */
        static final Set<String> LEGACY_NAMES = Set.of("chevron_right", "format_size", "table_rows", "check_box");

        private record Icon(String name, String searchText) {
        }

        private static volatile List<Icon> icons;

        private IconCatalog() {
        }

        private static List<Icon> icons() {
            List<Icon> result = icons;
            if (result == null) {
                synchronized (IconCatalog.class) {
                    result = icons;
                    if (result == null) {
                        result = load();
                        icons = result;
                    }
                }
            }
            return result;
        }

        private static List<Icon> load() {
            List<Icon> result = new ArrayList<>();
            try (InputStream in = IconCatalog.class.getResourceAsStream("mdi-icons.tsv")) {
                if (in == null) {
                    return Collections.emptyList();
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    String[] columns = line.split("\t", -1);
                    StringBuilder searchText = new StringBuilder(columns[0].toLowerCase(Locale.ROOT));
                    for (int i = 1; i < columns.length; i++) {
                        for (String value : columns[i].split("\\|")) {
                            if (!value.isEmpty()) {
                                searchText.append(' ').append(value.toLowerCase(Locale.ROOT));
                            }
                        }
                    }
                    result.add(new Icon(columns[0], searchText.toString()));
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot read the icon catalog", e);
            }
            result.sort((a, b) -> a.name().compareTo(b.name()));
            return List.copyOf(result);
        }

        static List<String> names() {
            return icons().stream().map(Icon::name).toList();
        }

        static List<String> search(String query) {
            if (query == null || query.isEmpty()) {
                return names();
            }
            String lower = query.toLowerCase(Locale.ROOT);
            return icons().stream().filter(i -> i.searchText().contains(lower)).map(Icon::name).toList();
        }

        static boolean isKnown(String name) {
            if (name == null || name.isEmpty()) {
                return false;
            }
            return LEGACY_NAMES.contains(name) || Collections.binarySearch(names(), name) >= 0;
        }
    }
}
