package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model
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

import hu.blackbelt.judo.meta.esm.accesspoint.AccesspointPackage;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasurePackage;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespacePackage;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.CreationRoute;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.Creator;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils.PlacementRole;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.TypePackage;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;

/**
 * Creation routing behind {@code EsmUtils.getCreatableTypes / create / getCreationRoute}.
 * <p>
 * The creation table maps (parent class, containment, child class) to the existing typed creator, so that
 * {@code create} applies exactly the Designer's defaults. Feature-bound widgets and connector-produced types are
 * absent from the table by construction; {@link #getCreationRoute(EClass)} names how they are produced.
 * {@code CreationCoverageTest} (model-test) checks that every containable type is creatable or routed.
 * <p>
 * Package-private implementation detail; the public API is the static facade on {@link EsmUtils}.
 */
final class EsmCreation {

    /** A directly creatable child type: where it goes and how it is created. */
    record Creatable(EClass parent, EReference containment, EClass type, Function<EObject, EObject> creator) {
    }

    private static final List<Creatable> TABLE = new ArrayList<>();
    private static final Map<EClass, CreationRoute> ROUTES = new LinkedHashMap<>();
    private static final Map<EClass, List<Creator>> CREATORS = new LinkedHashMap<>();

    static {
        registerTable();
        registerRoutes();
        registerCreators();
    }

    private EsmCreation() {
    }

    private static EObject withPages(TransferObjectType type) {
        EsmUtils.fixTransferUi(type);
        return type;
    }

    private static void add(EClass parent, EReference containment, EClass type, Function<EObject, EObject> creator) {
        TABLE.add(new Creatable(parent, containment, type, creator));
    }

    private static void registerTable() {
        EClass ns = NamespacePackage.Literals.NAMESPACE;
        EReference elements = NamespacePackage.Literals.NAMESPACE__ELEMENTS;
        add(ns, elements, NamespacePackage.Literals.PACKAGE, p -> EsmUtils.createPackage((Namespace) p));
        // Services.createEntity / createTransferObject: the EsmUtils creator, then updateRepresentations, whose model
        // part is EsmUtils.fixTransferUi (view, form and table pages)
        add(ns, elements, StructurePackage.Literals.ENTITY_TYPE, p -> withPages(EsmUtils.createEntity((Namespace) p)));
        add(ns, elements, StructurePackage.Literals.TRANSFER_OBJECT_TYPE, p -> withPages(EsmUtils.createTransferObject((Namespace) p)));
        add(ns, elements, TypePackage.Literals.ENUMERATION_TYPE, p -> EsmUtils.createEnumerationType((Namespace) p));
        add(ns, elements, AccesspointPackage.Literals.ACTOR_TYPE, p -> EsmUtils.createActor((Namespace) p));
        add(ns, elements, MeasurePackage.Literals.MEASURE, p -> EsmUtils.createMeasure((Namespace) p));
        for (EClass primitive : List.of(
            TypePackage.Literals.STRING_TYPE,
            TypePackage.Literals.NUMERIC_TYPE,
            TypePackage.Literals.BOOLEAN_TYPE,
            TypePackage.Literals.DATE_TYPE,
            TypePackage.Literals.TIME_TYPE,
            TypePackage.Literals.TIMESTAMP_TYPE,
            TypePackage.Literals.BINARY_TYPE,
            TypePackage.Literals.PASSWORD_TYPE,
            TypePackage.Literals.XML_TYPE,
            TypePackage.Literals.CUSTOM_TYPE
        )) {
            add(ns, elements, primitive, p -> EsmUtils.createPrimitiveType((Namespace) p, primitive));
        }

        add(TypePackage.Literals.ENUMERATION_TYPE, TypePackage.Literals.ENUMERATION_TYPE__MEMBERS,
            TypePackage.Literals.ENUMERATION_MEMBER, p -> EsmUtils.addEnumerationMember((EnumerationType) p));
        add(MeasurePackage.Literals.MEASURE, MeasurePackage.Literals.MEASURE__UNITS,
            MeasurePackage.Literals.UNIT, p -> EsmUtils.addUnit((Measure) p));
        add(MeasurePackage.Literals.MEASURE, MeasurePackage.Literals.MEASURE__UNITS,
            MeasurePackage.Literals.DURATION_UNIT, p -> EsmUtils.addDurationUnit((Measure) p));

        add(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, StructurePackage.Literals.CLASS__ATTRIBUTES,
            StructurePackage.Literals.DATA_MEMBER, p -> EsmUtils.createAttribute((TransferObjectType) p));
        add(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, StructurePackage.Literals.TRANSFER_OBJECT_TYPE__OPERATIONS,
            OperationPackage.Literals.OPERATION, p -> EsmUtils.createOperation((TransferObjectType) p, null));

        add(NamespacePackage.Literals.MODEL, NamespacePackage.Literals.MODEL__ANNOTATIONS,
            NamespacePackage.Literals.ANNOTATION, p -> EsmUtils.addAnnotation((Model) p));
        add(AccesspointPackage.Literals.ACTOR_TYPE, AccesspointPackage.Literals.ACTOR_TYPE__MENU_ITEMS,
            UiPackage.Literals.MENU_ITEM_GROUP, p -> EsmUtils.addMenuItemGroup((ActorType) p, null));

        EClass container = UiPackage.Literals.CONTAINER;
        EReference components = UiPackage.Literals.CONTAINER__COMPONENTS;
        add(container, components, UiPackage.Literals.GROUP, p -> EsmUtils.addGroup((Container) p));
        add(container, components, UiPackage.Literals.TAB_BAR, p -> EsmUtils.addTabBar((Container) p));
        add(container, components, UiPackage.Literals.STEPPER, p -> EsmUtils.addStepper((Container) p));
        add(container, components, UiPackage.Literals.TEXT_FIELD, p -> EsmUtils.addTextField((Container) p));
        add(container, components, UiPackage.Literals.DIVIDER, p -> EsmUtils.addDivider((Container) p));
        add(container, components, UiPackage.Literals.ICON, p -> EsmUtils.addIcon((Container) p));
        add(container, components, UiPackage.Literals.PLACEHOLDER, p -> EsmUtils.addPlaceholder((Container) p));
        add(container, components, UiPackage.Literals.ACTION_GROUP, p -> EsmUtils.addActionGroup((Container) p));
        add(container, components, UiPackage.Literals.ACTION_BUTTON, p -> EsmUtils.addActionButton((Container) p));
        add(UiPackage.Literals.SWITCH_VIEW, UiPackage.Literals.SWITCH_VIEW__TABS,
            UiPackage.Literals.GROUP, p -> EsmUtils.addTab((SwitchView) p));
        add(UiPackage.Literals.ACTION_GROUP, UiPackage.Literals.ACTION_GROUP__ACTIONS,
            UiPackage.Literals.ACTION_BUTTON, p -> EsmUtils.addActionButton((ActionGroup) p));
    }

    private static void registerRoutes() {
        // feature-bound widgets: only by placement
        ROUTES.put(UiPackage.Literals.DATA_FIELD, CreationRoute.placement(PlacementRole.FIELD, "place an attribute of the page transfer object as field"));
        ROUTES.put(UiPackage.Literals.TABULAR_REFERENCE_FIELD, CreationRoute.placement(PlacementRole.FIELD, "place a relation of the page transfer object as field"));
        ROUTES.put(UiPackage.Literals.OPERATION_FORM, CreationRoute.placement(PlacementRole.FIELD, "place an operation of the page transfer object as field or action"));
        ROUTES.put(UiPackage.Literals.DATA_COLUMN, CreationRoute.placement(PlacementRole.COLUMN, "place an attribute of the row transfer object as column"));
        ROUTES.put(UiPackage.Literals.RELATION_COLUMN, CreationRoute.placement(PlacementRole.RELATION_COLUMN, "place a collection relation of the row transfer object as relation column"));
        ROUTES.put(UiPackage.Literals.DATA_FILTER, CreationRoute.placement(PlacementRole.FILTER, "place an attribute of the row transfer object as filter"));
        ROUTES.put(UiPackage.Literals.TABLE_OPERATION, CreationRoute.placement(PlacementRole.ROW_ACTION, "place an operation as row, table or bulk action"));

        // connectors: set the feature on the owner
        ROUTES.put(StructurePackage.Literals.MAPPING, CreationRoute.connector(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "mappedEntity", "set TransferObjectType.mappedEntity (setMapping)"));
        ROUTES.put(StructurePackage.Literals.GENERALIZATION, CreationRoute.connector(StructurePackage.Literals.CLASS, EsmCandidates.SUPER_TYPES, "add a supertype (addSuperType)"));
        ROUTES.put(OperationPackage.Literals.PARAMETER, CreationRoute.connector(OperationPackage.Literals.OPERATION, "input", "set Operation input / output (setInput, setOutput) or add a fault (addFault)"));

        // pages
        ROUTES.put(UiPackage.Literals.TRANSFER_OBJECT_VIEW, CreationRoute.pageFill(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "add the view page (addView / addAllPages / fixTransferUi)"));
        ROUTES.put(UiPackage.Literals.TRANSFER_OBJECT_FORM, CreationRoute.pageFill(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "add the form page (addForm / addAllPages / fixTransferUi)"));
        ROUTES.put(UiPackage.Literals.TRANSFER_OBJECT_TABLE, CreationRoute.pageFill(StructurePackage.Literals.TRANSFER_OBJECT_TYPE, "add the table page (addTable / addAllPages / fixTransferUi)"));

        // inheritance helpers
        ROUTES.put(StructurePackage.Literals.INHERITED_DATA_FEATURE_REFERENCE, CreationRoute.inheritance("created with its attribute"));
        ROUTES.put(StructurePackage.Literals.INHERITED_RELATION_FEATURE_REFERENCE, CreationRoute.inheritance("created with its relation"));
        ROUTES.put(OperationPackage.Literals.INHERITED_OPERATION_REFERENCE, CreationRoute.inheritance("created with its operation"));
        ROUTES.put(UiPackage.Literals.COLUMN_REFERENCE, CreationRoute.inheritance("created when columns are copied"));
        ROUTES.put(UiPackage.Literals.FILTER_REFERENCE, CreationRoute.inheritance("created when filters are copied"));

        // created by dedicated creators that need more than a parent
        ROUTES.put(StructurePackage.Literals.ONE_WAY_RELATION_MEMBER, CreationRoute.dedicated(StructurePackage.Literals.CLASS, "createOneWayRelation(source, target) or createComplexQuery(owner)"));
        ROUTES.put(StructurePackage.Literals.TWO_WAY_RELATION_MEMBER, CreationRoute.dedicated(StructurePackage.Literals.CLASS, "createTwoWayRelation(source, target)"));
        ROUTES.put(AccesspointPackage.Literals.ACCESS, CreationRoute.dedicated(AccesspointPackage.Literals.ACTOR_TYPE, "createAccess(actor, target)"));
        ROUTES.put(AccesspointPackage.Literals.CLAIM, CreationRoute.dedicated(AccesspointPackage.Literals.ACTOR_TYPE, "addClaim(actor, claimType, attribute)"));
        ROUTES.put(UiPackage.Literals.MENU_ITEM_OPERATION, CreationRoute.dedicated(AccesspointPackage.Literals.ACTOR_TYPE, "addMenuItemOperation(actor, operation, target, group)"));
        ROUTES.put(UiPackage.Literals.MENU_ITEM_ACCESS, CreationRoute.dedicated(AccesspointPackage.Literals.ACTOR_TYPE, "created for an access of the actor"));
        ROUTES.put(MeasurePackage.Literals.MEASURED_TYPE, CreationRoute.dedicated(NamespacePackage.Literals.NAMESPACE, "createMeasuredType(namespace, storeUnit)"));
        ROUTES.put(MeasurePackage.Literals.MEASURE_DEFINITION_TERM, CreationRoute.dedicated(MeasurePackage.Literals.MEASURE, "addMeasureDefinitionTerm(measure, unit)"));
        ROUTES.put(NamespacePackage.Literals.MIME_TYPE, CreationRoute.dedicated(NamespacePackage.Literals.MODEL, "addMimeType(model, type, subType)"));
        // no Designer creation tool and no creator: not part of authoring
        ROUTES.put(StructurePackage.Literals.ENTITY_SEQUENCE, CreationRoute.notAuthored(StructurePackage.Literals.ENTITY_TYPE, "entity sequences have no Designer creation tool"));
        ROUTES.put(StructurePackage.Literals.NAMESPACE_SEQUENCE, CreationRoute.notAuthored(NamespacePackage.Literals.NAMESPACE, "namespace sequences have no Designer creation tool"));
        ROUTES.put(StructurePackage.Literals.INVARIANT_CONSTRAINT, CreationRoute.notAuthored(StructurePackage.Literals.ENTITY_TYPE, "invariant constraints have no Designer creation tool"));
        ROUTES.put(StructurePackage.Literals.STATIC_DATA, CreationRoute.notAuthored(NamespacePackage.Literals.NAMESPACE, "static data has no Designer creation tool"));
        ROUTES.put(StructurePackage.Literals.STATIC_NAVIGATION, CreationRoute.notAuthored(NamespacePackage.Literals.NAMESPACE, "static navigations have no Designer creation tool"));
    }

    /** The whole creation table (all parents), in registration order. */
    static List<Creatable> table() {
        return List.copyOf(TABLE);
    }

    private static void creator(EClass type, String function, List<String> parameters, String designerCall) {
        CREATORS.computeIfAbsent(type, t -> new java.util.ArrayList<>()).add(new Creator(function, parameters, designerCall));
    }

    /** Creators the Designer uses (or reproduces) for types needing more than a parent, in Designer tool order. */
    private static void registerCreators() {
        EClass dataMember = StructurePackage.Literals.DATA_MEMBER;
        creator(dataMember, "createAttribute", List.of("TransferObjectType owner"), "aql:self.createAttribute() (Services.createAttribute)");
        creator(dataMember, "createQuery", List.of("TransferObjectType owner"), "aql:container.createQuery() (tool createPrimitiveQuery)");
        creator(dataMember, "createAttributeBinding", List.of("TransferObjectType transferObject", "DataFeature dataFeature"),
            "aql:self.createAttributeBinding(attr) (Services.createAttributeBinding)");
        EClass oneWay = StructurePackage.Literals.ONE_WAY_RELATION_MEMBER;
        creator(oneWay, "createOneWayRelation", List.of("Class source", "Class target"), "aql:source.createOneWayRelation(target) (Services.createOneWayRelation)");
        creator(oneWay, "createComplexQuery", List.of("TransferObjectType owner"), "aql:container.createComplexQuery() (tool createComplexQuery)");
        creator(oneWay, "createRelationBinding", List.of("TransferObjectType transferObject", "RelationFeature relationFeature"),
            "aql:self.createRelationBinding(relation) (Services.createRelationBinding)");
        creator(StructurePackage.Literals.TWO_WAY_RELATION_MEMBER, "createTwoWayRelation", List.of("Class source", "Class target"),
            "aql:source.createTwoWayRelation(target) (Services.createTwoWayRelation)");
        EClass operation = OperationPackage.Literals.OPERATION;
        creator(operation, "createOperation", List.of("TransferObjectType owner", "Class outputTarget"), "aql:self.createOperation(output) (Services.createOperation)");
        creator(operation, "createOperationBinding", List.of("TransferObjectType transferObject", "Operation operation"),
            "aql:self.createOperationBinding(operation) (Services.createOperationBinding)");
        creator(AccesspointPackage.Literals.ACCESS, "createAccess", List.of("ActorType actor", "TransferObjectType target"),
            "aql:self.createAccess(target) (Services.createAccess)");
        creator(AccesspointPackage.Literals.CLAIM, "addClaim", List.of("ActorType actor", "ClaimType claimType", "DataMember attribute"),
            "ActorType::RealmGroup::Claims add: new Claim in actor.claims, claimType UNDEFINED, attribute = first principal attribute (= addClaim(actor, null, null))");
        creator(UiPackage.Literals.MENU_ITEM_OPERATION, "addMenuItemOperation",
            List.of("ActorType actor", "Operation operation", "TransferObjectType target", "MenuItemGroup parent"),
            "tool createMenuOperationItem: new MenuItemOperation in actor.menuItems named getUniqueName('Operation') with an OperationForm; operation and target then set in the properties view");
    }

    /** Creators for {@code type} (see {@link Creator}); empty when the type needs only a parent or is not authored. */
    static List<Creator> getCreators(EClass type) {
        return type == null ? List.of() : List.copyOf(CREATORS.getOrDefault(type, List.of()));
    }

    /** Directly creatable child types of {@code parent}, each with its containment, in table order. */
    static List<Creatable> getCreatableTypes(EObject parent) {
        if (parent == null) {
            return List.of();
        }
        return TABLE.stream().filter(c -> c.parent().isInstance(parent)).toList();
    }

    /**
     * Creates {@code type} under {@code parent} with the typed creator (and therefore the Designer defaults).
     * {@code containment} may be null when the type has a single containment under the parent. Empty, without
     * any change, when the type cannot be created this way.
     */
    static Optional<EObject> create(EObject parent, EClass type, EReference containment) {
        if (parent == null || type == null) {
            return Optional.empty();
        }
        return getCreatableTypes(parent)
            .stream()
            .filter(c -> c.type() == type)
            .filter(c -> containment == null || c.containment() == containment)
            .findFirst()
            .map(c -> c.creator().apply(parent));
    }

    /** How a type that is not directly creatable is produced; empty for directly creatable types. */
    static Optional<CreationRoute> getCreationRoute(EClass type) {
        if (type == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(ROUTES.get(type));
    }
}
