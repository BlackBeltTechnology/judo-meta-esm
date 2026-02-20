package hu.blackbelt.judo.meta.esm.designer;

import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.measure.*;
import hu.blackbelt.judo.meta.esm.namespace.*;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.*;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.ui.*;
/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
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

import java.util.*;
import java.util.stream.Collectors;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.util.*;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.*;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.sirius.business.api.dialect.DialectManager;
import org.eclipse.sirius.business.api.dialect.command.RenameRepresentationCommand;
import org.eclipse.sirius.business.api.query.DRepresentationQuery;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.common.ui.tools.api.util.EclipseUIUtil;
import org.eclipse.sirius.diagram.*;
import org.eclipse.sirius.diagram.ui.tools.api.editor.DDiagramEditor;
import org.eclipse.sirius.ui.business.api.dialect.DialectUIManager;
import org.eclipse.sirius.viewpoint.DRepresentation;
import org.eclipse.sirius.viewpoint.DRepresentationDescriptor;
import org.eclipse.sirius.viewpoint.description.RepresentationDescription;
import org.eclipse.sirius.viewpoint.description.Viewpoint;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;

/**
 * The services class used by VSM.
 */

public class Services {

    public static boolean showMessageDialog(EObject self, String msg) {
        Display display = Display.getDefault();
        Shell shell = display.getActiveShell();
        MessageDialog.openInformation(shell, "Info", msg);
        return true;
    }

    public static boolean showConfirmDialog(EObject self, String msg) {
        Display display = Display.getDefault();
        Shell shell = display.getActiveShell();
        return MessageDialog.openConfirm(shell, "Confirm", msg);
    }

    public static EList<AbstractColumnReference> getVisibleColumns(
        TabularReferenceField self
    ) {
        checkLoaded(self);
        return EsmUtils.getVisibleColumns(self);
    }

    public static EList<AbstractFilterReference> getVisibleFilters(
        TabularReferenceField self
    ) {
        checkLoaded(self);
        return EsmUtils.getVisibleFilters(self);
    }

    public static void buildListeners(Resource resource) {
        boolean adapterAdded = false;
        for (Adapter adapter : resource.eAdapters()) {
            if (adapter instanceof JudoDesignerResourceAdapter) {
                adapterAdded = true;
            }
        }
        if (!adapterAdded) {
            resource.eAdapters().add(new JudoDesignerResourceAdapter());
        }
    }

    public static void removeListeners(Resource resource) {
        Adapter removable = null;
        for (Adapter adapter : resource.eAdapters()) {
            if (adapter instanceof JudoDesignerResourceAdapter) {
                removable = adapter;
            }
        }
        resource.eAdapters().remove(removable);
    }

    public static void checkLoaded(EObject self) {
        if (self == null) {
            return;
        }
        if (self.eResource() != null && !self.eResource().isLoaded()) {
            throw new RuntimeException("Model is not loaded");
        }
    }

    public static EList<EClass> getNamedMetaClasses(EObject self) {
        checkLoaded(self);
        return EsmUtils.getNamedMetaClasses(self);
    }

    public static EList<Annotation> getApplicableAnnotations(EObject self) {
        checkLoaded(self);
        return EsmUtils.getApplicableAnnotations(self);
    }

    public static Access createAccess(
        ActorType self,
        TransferObjectType target
    ) {
        checkLoaded(self);
        checkLoaded(target);
        return EsmUtils.createAccess(self, target);
    }

    public static boolean deleteAccess(Access self) {
        checkLoaded(self);
        return EsmUtils.deleteAccess(self);
    }

    public static ActorType createActor(Namespace self) {
        checkLoaded(self);

        // Model manipulation (delegated to EsmUtils)
        ActorType actor = EsmUtils.createActor(self);

        // Sirius-specific: create MenuTable representation
        Session session = SessionManager.INSTANCE.getSession(self);
        RepresentationDescription rd =
            DialectManager.INSTANCE.getAvailableRepresentationDescriptions(
                session.getSelectedViewpoints(true),
                actor
            )
                .stream()
                .filter(r -> r.getName().equals("MenuTable"))
                .findAny()
                .get();
        DialectManager.INSTANCE.createRepresentation(
            "Menu Table",
            actor,
            rd,
            session,
            new NullProgressMonitor()
        );

        return actor;
    }

    public static void updatePrimaryColor(ActorType self, String value) {
        checkLoaded(self);
        EsmUtils.updatePrimaryColor(self, value);
    }

    public static void updateSecondaryColor(ActorType self, String value) {
        checkLoaded(self);
        EsmUtils.updateSecondaryColor(self, value);
    }

    public static void updateTextPrimaryColor(ActorType self, String value) {
        checkLoaded(self);
        EsmUtils.updateTextPrimaryColor(self, value);
    }

    public static void updateTextSecondaryColor(ActorType self, String value) {
        checkLoaded(self);
        EsmUtils.updateTextSecondaryColor(self, value);
    }

    public static void updateBackgroundColor(ActorType self, String value) {
        checkLoaded(self);
        EsmUtils.updateBackgroundColor(self, value);
    }

    public static void updateSubtitleColor(ActorType self, String value) {
        checkLoaded(self);
        EsmUtils.updateSubtitleColor(self, value);
    }

    public static void updatePaperBackgroundColor(
        ActorType self,
        String value
    ) {
        checkLoaded(self);
        EsmUtils.updatePaperBackgroundColor(self, value);
    }

    public static void updateIconName(VisualElement self, String value) {
        checkLoaded(self);
        self.setIconName(value != null ? value : "");
    }

    public static void updateApplicationIcon(ActorType self, String value) {
        checkLoaded(self);
        self.setApplicationIcon(value != null ? value : "");
    }

    /**
     * Helper to build page name with optional type prefix.
     */
    private static String buildPageName(String typeName, String pageSuffix) {
        return (typeName == null ? "" : typeName + " ") + pageSuffix;
    }

    public static TransferObjectType updateRepresentations(
        TransferObjectType self
    ) {
        checkLoaded(self);

        EsmUtils.fixTransferUi(self);

        updateRepresentation(
            self,
            "ClassTree",
            buildPageName(self.getName(), "Structure")
        );
        updateRepresentation(
            self.getView(),
            "TransferObjectViewTree",
            buildPageName(self.getName(), "View/Edit Page")
        );
        updateRepresentation(
            self.getForm(),
            "TransferObjectFormTree",
            buildPageName(self.getName(), "Form Page")
        );
        updateRepresentation(
            self.getTable(),
            "TransferObjectTableTree",
            buildPageName(self.getName(), "Table Page")
        );

        return self;
    }

    public static EntityType createEntity(Namespace self) {
        checkLoaded(self);

        // Model manipulation (delegated to EsmUtils)
        EntityType entity = EsmUtils.createEntity(self);

        // Sirius-specific: update representations
        updateRepresentations(entity);

        return entity;
    }

    public static TransferObjectType createTransferObject(Namespace self) {
        checkLoaded(self);

        // Model manipulation (delegated to EsmUtils)
        TransferObjectType trobj = EsmUtils.createTransferObject(self);

        // Sirius-specific: update representations
        updateRepresentations(trobj);

        return trobj;
    }

    public static boolean navigateToActorMenu(ActorType self) {
        checkLoaded(self);

        Session session = SessionManager.INSTANCE.getSession(self);
        Optional<DRepresentation> existingRepresentation =
            DialectManager.INSTANCE.getRepresentations(self, session)
                .stream()
                .filter(r ->
                    DialectManager.INSTANCE.getDescription(r)
                        .getName()
                        .equals("MenuTable")
                )
                .findAny();

        if (existingRepresentation.isPresent()) {
            DialectUIManager.INSTANCE.openEditor(
                session,
                existingRepresentation.get(),
                new NullProgressMonitor()
            );
        }

        return true;
    }

    public static boolean navigateToClassTree(EObject self) {
        checkLoaded(self);

        return navigateToTree(self, "ClassTree", "Feature");
    }

    public static boolean navigateToViewTree(EObject self) {
        checkLoaded(self);

        TransferObjectType type = (TransferObjectType) ((
                (TransferObjectView) self
            ).eContainer());

        return navigateToTree(
            self,
            "TransferObjectViewTree",
            buildPageName(type.getName(), "View / Edit Page")
        );
    }

    public static boolean navigateToFormTree(EObject self) {
        checkLoaded(self);

        TransferObjectType type = (TransferObjectType) ((
                (TransferObjectForm) self
            ).eContainer());
        return navigateToTree(
            self,
            "TransferObjectFormTree",
            buildPageName(type.getName(), "Form Page")
        );
    }

    public static boolean navigateToTableTree(EObject self) {
        checkLoaded(self);

        TransferObjectType type = (TransferObjectType) ((
                (TransferObjectTable) self
            ).eContainer());

        return navigateToTree(
            self,
            "TransferObjectTableTree",
            buildPageName(type.getName(), "Table Page")
        );
    }

    public static boolean navigateToTree(
        EObject self,
        final String treeName,
        final String name
    ) {
        checkLoaded(self);

        DRepresentation representation = updateRepresentation(
            self,
            treeName,
            name
        );
        Session session = SessionManager.INSTANCE.getSession(self);
        DialectUIManager.INSTANCE.openEditor(
            session,
            representation,
            new NullProgressMonitor()
        );
        return true;
    }

    public static DRepresentation updateRepresentation(
        EObject self,
        final String representationName,
        final String name
    ) {
        checkLoaded(self);

        Session session = SessionManager.INSTANCE.getSession(self);
        if (session == null) {
            throw new IllegalArgumentException("No session");
        }
        DRepresentation representation;
        Optional<DRepresentation> existingRepresentation =
            DialectManager.INSTANCE.getRepresentations(self, session)
                .stream()
                .filter(r ->
                    DialectManager.INSTANCE.getDescription(r)
                        .getName()
                        .equals(representationName)
                )
                .findAny();

        if (existingRepresentation.isPresent()) {
            representation = existingRepresentation.get();
            if (!representation.getName().equals(name)) {
                DRepresentationDescriptor descriptor = new DRepresentationQuery(
                    representation,
                    session
                ).getRepresentationDescriptor();
                Command renameCommand = new RenameRepresentationCommand(
                    session.getTransactionalEditingDomain(),
                    descriptor,
                    name
                );
                session
                    .getTransactionalEditingDomain()
                    .getCommandStack()
                    .execute(renameCommand);
                SessionManager.INSTANCE.notifyRepresentationRenamed(session);
            }
        } else {
            representation = DialectManager.INSTANCE.createRepresentation(
                name,
                self,
                findRepresentationDescription(session, representationName),
                session,
                new NullProgressMonitor()
            );
            SessionManager.INSTANCE.notifyRepresentationCreated(session);
        }
        return representation;
    }

    public static RepresentationDescription findRepresentationDescription(
        Session session,
        String descriptionName
    ) {
        Collection<Viewpoint> selectedViewpoints =
            session.getSelectedViewpoints(false);
        for (Viewpoint viewpoint : selectedViewpoints) {
            EList<RepresentationDescription> ownedRepresentations =
                viewpoint.getOwnedRepresentations();
            for (RepresentationDescription representationDescription : ownedRepresentations) {
                if (
                    descriptionName.equals(representationDescription.getName())
                ) {
                    return representationDescription;
                }
            }
        }
        return null;
    }

    // just for debugging purpose
    public static Object print(EObject self, Object s) {
        if (s != null) {
            System.out.println(s.toString());
        } else {
            System.out.println("null");
        }

        return s;
    }

    // returns the name of the current diagram element
    public static String getDiagramElementName(EObject self, Object obj) {
        checkLoaded(self);

        if (obj == null || !(obj instanceof DDiagramElement)) {
            return "";
        }

        return ((DDiagramElement) obj).getDiagramElementMapping().getName();
    }

    // deletes the diagram
    public static boolean deleteDiagram(DSemanticDiagram self) {
        checkLoaded(self);

        EcoreUtil.delete(self);

        return true;
    }

    ///////////////////
    //
    // Model queries
    //
    //////////////////

    // returns the root model element
    public static Model getModel(EObject self) {
        checkLoaded(self);

        return (Model) EcoreUtil.getRootContainer(self);
    }

    // returns all model element of a given type
    // parameter self is needed just for convention
    public static UniqueEList<EObject> getAllInstancesOf(
        EObject self,
        EClassifier classifier
    ) {
        checkLoaded(self);
        return EsmUtils.getAllInstancesOf(self, classifier);
    }

    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    // the first character is lower case
    public static String getUniqueName(NamedElement self) {
        checkLoaded(self);
        return EsmUtils.getUniqueName(self);
    }

    // returns a unique name staring with the target name
    // in case of no collision it returns the target name
    // in case of collision it returns the target name appended with an underscore and a number
    // the first character is lower case
    public static String getUniqueName(ReferenceTypedElement self) {
        checkLoaded(self);
        return EsmUtils.getUniqueName(self);
    }

    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    public static String getUniqueName(Class self) {
        checkLoaded(self);
        return EsmUtils.getUniqueName(self);
    }

    // returns true if the name is unique in its container in case insensitive manner
    // otherwise returns false
    public static boolean isUniqueName(NamedElement self) {
        checkLoaded(self);
        return EsmUtils.isUniqueName(self);
    }

    // returns true if the name is unique in a class in case insensitive manner
    // otherwise returns false
    public static boolean isUniqueNameInClass(NamedElement self, Class cls) {
        checkLoaded(self);
        return EsmUtils.isUniqueNameInClass(self, cls);
    }

    // returns a unique name staring with the namePrefix
    // in case of no collision it returns namePrefix
    // in case of collision it returns namePrefix appended with an underscore and a number
    public static int getNextOrdinal(EnumerationMember self) {
        checkLoaded(self);
        return EsmUtils.getNextOrdinal(self);
    }

    public static DDiagram getActiveDiagram() {
        DDiagramEditor editor =
            (DDiagramEditor) (EclipseUIUtil.getActiveEditor());
        return (DDiagram) (editor.getRepresentation());
    }

    public static boolean activateAllFilters(EObject self) {
        checkLoaded(self);

        DDiagram diagram = getActiveDiagram();

        diagram
            .getActivatedFilters()
            .addAll(diagram.getDescription().getFilters());

        return true;
    }

    public static boolean setNamespace(
        NamespaceElement self,
        Namespace target
    ) {
        checkLoaded(self);
        checkLoaded(target);
        return EsmUtils.setNamespace(self, target);
    }

    public static boolean hasAttributeBinding(
        TransferObjectType self,
        DataFeature dataFeature
    ) {
        checkLoaded(self);
        checkLoaded(dataFeature);
        return EsmUtils.hasAttributeBinding(self, dataFeature);
    }

    public static DataMember createAttributeBinding(
        TransferObjectType self,
        DataFeature dataFeature
    ) {
        checkLoaded(self);
        checkLoaded(dataFeature);
        return EsmUtils.createAttributeBinding(self, dataFeature);
    }

    public static boolean hasRelationBinding(
        TransferObjectType self,
        RelationFeature relationFeature
    ) {
        checkLoaded(self);
        checkLoaded(relationFeature);
        return EsmUtils.hasRelationBinding(self, relationFeature);
    }

    public static OneWayRelationMember createRelationBinding(
        TransferObjectType self,
        RelationFeature relationFeature
    ) {
        checkLoaded(self);
        checkLoaded(relationFeature);
        return EsmUtils.createRelationBinding(self, relationFeature);
    }

    public static boolean hasOperationBinding(
        TransferObjectType self,
        Operation operation
    ) {
        checkLoaded(self);
        checkLoaded(operation);
        return EsmUtils.hasOperationBinding(self, operation);
    }

    public static Operation createOperationBinding(
        TransferObjectType self,
        Operation operation
    ) {
        checkLoaded(self);
        checkLoaded(operation);
        return EsmUtils.createOperationBinding(self, operation);
    }

    public static TransferObjectType addTransferObjectType(
        EntityType self,
        Namespace ns
    ) {
        checkLoaded(self);
        checkLoaded(ns);

        TransferObjectType trObj = createTransferObject(ns);
        Mapping mapping = StructureFactory.eINSTANCE.createMapping();

        ns.getElements().add(trObj);
        trObj.setName(trObj.getUniqueName(self.getName()));

        mapping.setTarget(self);
        trObj.setMapping(mapping);

        for (
            Iterator<DataFeature> iterator = self.getAllAttributes().iterator();
            iterator.hasNext();

        ) {
            DataFeature df = iterator.next();
            createAttributeBinding(trObj, df);
        }
        updateRepresentations(trObj);

        /*
        System.out.println("createTransferObjectType 1");
        for (Iterator<RelationFeature> iterator = self.getAllRelations().iterator(); iterator.hasNext();) {
            RelationFeature relation = iterator.next();
            if (selectedEntities.contains(relation.getTarget())) {
                createRelationBinding(trObj, relation);
            }
        }

        for (Iterator<Operation> iterator = self.getAllOperations().iterator(); iterator.hasNext();) {
            createOperationBinding(trObj, iterator.next());
        }
        */

        return trObj;
    }

    public static Boolean deleteReference(ClassReference self) {
        checkLoaded(self);
        return EsmUtils.deleteReference(self);
    }

    // deletes the class and all of the references that designate the class
    public static Boolean deleteClass(Class self) {
        checkLoaded(self);
        return EsmUtils.deleteClass(self);
    }

    public static Boolean setEntityAbstract(EntityType self, Boolean value) {
        checkLoaded(self);
        return EsmUtils.setEntityAbstract(self, value);
    }

    // deletes the package recursively with all classes within the package
    public static Boolean deletePackage(Package self) {
        checkLoaded(self);
        return EsmUtils.deletePackage(self);
    }

    public static DataField setDefaultIcon(DataField self) {
        checkLoaded(self);
        return EsmUtils.setDefaultIcon(self);
    }

    public static DataColumn setDefaultIcon(DataColumn self) {
        checkLoaded(self);
        return EsmUtils.setDefaultIcon(self);
    }

    public static DataFilter setDefaultIcon(DataFilter self) {
        checkLoaded(self);
        return EsmUtils.setDefaultIcon(self);
    }

    public static DataFilter setDefaultFilterOperationType(DataFilter self) {
        checkLoaded(self);
        return EsmUtils.setDefaultFilterOperationType(self);
    }

    public static List<NamedElement> getMissingElementsFromView(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.getMissingElementsFromView(self);
    }

    public static List<NamedElement> getMissingElementsFromForm(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.getMissingElementsFromForm(self);
    }

    public static boolean addFeaturesToRepresentations(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.addFeaturesToRepresentations(self);
    }

    public static List<DataFeature> getTransferObjectTypeAttributes(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.getTransferObjectTypeAttributes(self);
    }

    public static List<DataFeature> getTabularSelectableAttributes(
        Tabular self
    ) {
        checkLoaded(self);
        return EsmUtils.getTabularSelectableAttributes(self);
    }

    public static List<DataFeature> getTransferObjectViewSelectableAttributes(
        TransferObjectView self
    ) {
        checkLoaded(self);
        return EsmUtils.getTransferObjectViewSelectableAttributes(self);
    }

    public static DataField addDataField(
        Container self,
        DataFeatureReference attrRef
    ) {
        checkLoaded(self);
        checkLoaded(attrRef);
        return EsmUtils.addDataField(self, attrRef);
    }

    public static DataColumn addDataColumn(
        Tabular self,
        DataFeatureReference attrRef
    ) {
        checkLoaded(self);
        checkLoaded(attrRef);
        return EsmUtils.addDataColumn(self, attrRef);
    }

    public static DataColumn addDataColumn(
        Tabular self,
        RelationFeatureReference relRef
    ) {
        checkLoaded(self);
        checkLoaded(relRef);

        DataColumn dataColumn = UiFactory.eINSTANCE.createDataColumn();
        self.getColumns().add(dataColumn);

        // dataColumn.setColumnReference(UiFactory.eINSTANCE.createColumnReference());

        dataColumn.setRelationFeature(relRef.getMember());

        setDefaultIcon(dataColumn);
        dataColumn.setLabel(dataColumn.getEffectiveLabel());
        /*
        // TransferObjectType trObj = (TransferObjectType)self.getColumnsOwner();
        DataColumn dataColumn = UiFactory.eINSTANCE.createDataColumn();
        dataColumn.setColumnReference(UiFactory.eINSTANCE.createColumnReference());

        self.getColumns().add(dataColumn);
        setDefaultIcon(dataColumn);

        // if (trObj.getAttributes().contains(attrRef.getMember())) {
        if (self instanceof TabularReferenceField) {
            dataColumn.setDataFeature(attrRef.getMember().getInherited());
        } else {
            dataColumn.setDataFeature(attrRef.getMember());
        }
        */

        return dataColumn;
    }

    public static DataFilter addDataFilter(
        Tabular self,
        DataFeatureReference attrRef
    ) {
        checkLoaded(self);
        checkLoaded(attrRef);
        return EsmUtils.addDataFilter(self, attrRef);
    }

    public String getFilterOperationTypeCaption(
        FilterOperationType filterOperationType
    ) {
        return EsmUtils.getFilterOperationTypeCaption(filterOperationType);
    }

    public Collection<FilterOperationType> getFilterOperationCandidates(
        DataFilter filter
    ) {
        return EsmUtils.getFilterOperationCandidates(filter);
    }

    public static TabularReferenceField addTabularReferenceField(
        Container self,
        RelationFeatureReference relRef
    ) {
        checkLoaded(self);
        checkLoaded(relRef);
        return EsmUtils.addTabularReferenceField(self, relRef);
    }

    public static OperationForm addOperationForm(
        Container self,
        OperationReference opRef
    ) {
        checkLoaded(self);
        checkLoaded(opRef);
        return EsmUtils.addOperationForm(self, opRef);
    }

    public static OperationForm addOperationFormToActionGroup(
        ActionGroup self,
        OperationReference opRef
    ) {
        checkLoaded(self);
        checkLoaded(opRef);
        return EsmUtils.addOperationFormToActionGroup(self, opRef);
    }

    public static Operation createOperation(
        TransferObjectType self,
        Class target
    ) {
        checkLoaded(self);
        checkLoaded(target);
        return EsmUtils.createOperation(self, target);
    }

    public static Operation overrideOperation(
        TransferObjectType self,
        InheritedOperationReference inheritedOperation
    ) {
        checkLoaded(self);
        checkLoaded(inheritedOperation);
        return EsmUtils.overrideOperation(self, inheritedOperation);
    }

    public static DataMember createAttribute(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.createAttribute(self);
    }

    public static DataMember createQuery(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.createQuery(self);
    }

    public static OneWayRelationMember createComplexQuery(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.createComplexQuery(self);
    }

    // deletes the operation and references to it
    public static Boolean deleteOperation(Operation self) {
        checkLoaded(self);
        return EsmUtils.deleteOperation(self);
    }

    // deletes the attribute and references to it
    public static Boolean deleteAttribute(DataFeature self) {
        checkLoaded(self);
        return EsmUtils.deleteAttribute(self);
    }

    public static DataMember fixAttributeProperties(DataMember self) {
        checkLoaded(self);
        return EsmUtils.fixAttributeProperties(self);
    }

    public static DataFeature purifyAttribute(DataFeature self) {
        checkLoaded(self);
        return EsmUtils.purifyAttribute(self);
    }

    public static RelationFeature fixRelationProperties(RelationFeature self) {
        checkLoaded(self);
        return EsmUtils.fixRelationProperties(self);
    }

    public static RelationFeature purifyRelation(RelationFeature self) {
        checkLoaded(self);
        return EsmUtils.purifyRelation(self);
    }

    public static TransferObjectType purifyTransferObject(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.purifyTransferObject(self);
    }

    public static OneWayRelationMember createOneWayRelation(
        Class self,
        Class target
    ) {
        checkLoaded(self);
        checkLoaded(target);
        return EsmUtils.createOneWayRelation(self, target);
    }

    public static TwoWayRelationMember createTwoWayRelation(
        Class self,
        Class target
    ) {
        checkLoaded(self);
        checkLoaded(target);
        return EsmUtils.createTwoWayRelation(self, target);
    }

    // deletes the relation and its partner if it exists
    public static Boolean deleteRelation(RelationFeature self) {
        checkLoaded(self);
        return EsmUtils.deleteRelation(self);
    }

    public static TwoWayRelationMember replaceOneWayRelation(
        OneWayRelationMember self
    ) {
        checkLoaded(self);
        return EsmUtils.replaceOneWayRelation(self);
    }

    public static OneWayRelationMember replaceTwoWayRelation(
        TwoWayRelationMember self
    ) {
        checkLoaded(self);
        return EsmUtils.replaceTwoWayRelation(self);
    }

    // deletes the unit and all of the definition terms that designate the unit
    public static Boolean deleteUnit(Unit self) {
        checkLoaded(self);
        return EsmUtils.deleteUnit(self);
    }

    // deletes the measure with all units within the measure
    public static Boolean deleteMeasure(Measure self) {
        checkLoaded(self);
        return EsmUtils.deleteMeasure(self);
    }

    // returns true if there is at least one PrimitiveTypedElement referring to the Primitive
    // returns false otherwise
    public static Boolean isReferred(Primitive self) {
        checkLoaded(self);
        return EsmUtils.isReferred(self);
    }

    // returns true if there is at least one MeasuredType referring to the Unit
    // returns false otherwise
    public static Boolean isReferred(Unit self) {
        checkLoaded(self);
        return EsmUtils.isReferred(self);
    }

    // returns true if there is at least one MeasuredType referring to one of the Units of the Measure
    // returns false otherwise
    public static Boolean isReferred(Measure self) {
        checkLoaded(self);
        return EsmUtils.isReferred(self);
    }

    public static String getTooltip(PrimitiveTypedElement self) {
        checkLoaded(self);
        return EsmUtils.getTooltip(self);
    }

    public static String getTooltip(DataMember self) {
        checkLoaded(self);
        return EsmUtils.getTooltipForDataMember(self);
    }

    public static UniqueEList<TransferObjectType> getCompatibleTransferObjects(
        TransferObjectType self
    ) {
        checkLoaded(self);
        return EsmUtils.getCompatibleTransferObjects(self);
    }

    public static UniqueEList<TransferObjectType> getAccessibleTransferObjects(
        ActorType self
    ) {
        checkLoaded(self);
        return EsmUtils.getAccessibleTransferObjects(self);
    }

    public static UniqueEList<TransferObjectType> getAccessibleTransferObjects(
        TransferObjectType self,
        UniqueEList<TransferObjectType> objects
    ) {
        checkLoaded(self);
        return EsmUtils.getAccessibleTransferObjects(self, objects);
    }

    /*
    public static UniqueEList<Operation> getAllOperations(TransferObjectType self) {
        UniqueEList<Operation> result = new UniqueEList<>();

        result.addAll(getVisibleInheritedOperations(self));
        result.addAll(self.getOperations());

        return result;
    }

    public static UniqueEList<Operation> getVisibleInheritedOperations(TransferObjectType self) {
        UniqueEList<Operation> result = new UniqueEList<>();

        getInheritedOperations(self).stream()
            .filter(inheritedOperation -> inheritedOperation.getOperationType() != OperationType.ABSTRACT)
            .filter(inheritedOperation -> self.getOperations().stream()
                    .noneMatch(localOperation -> localOperation.isOperationIdentical(inheritedOperation)))
            .forEach(result::add);

        getInheritedOperations(self).stream()
            .filter(inheritedOperation -> inheritedOperation.getOperationType() == OperationType.ABSTRACT)
            .filter(inheritedOperation -> self.getOperations().stream()
                    .noneMatch(localOperation -> localOperation.isOperationIdentical(inheritedOperation)))
            .filter(inheritedOperation -> result.stream()
                    .noneMatch(localOperation -> localOperation.isOperationIdentical(inheritedOperation)))
            .forEach(result::add);

        return result;
    }

    public static UniqueEList<Operation> getInheritedOperations(TransferObjectType self) {
        UniqueEList<Operation> result = new UniqueEList<>();

        for (Class cls : self.getSuperClasses()) {
            if (cls instanceof TransferObjectType) {
                getAllOperations((TransferObjectType)cls).stream()
                .filter(op -> op.getOperationType() != OperationType.STATIC)
                .forEach(result::add);
            }
        }

        return result;
    }
    */

    /*
    public static UniqueEList<OperationReference> getVisibleInheritedOperationReferences(TransferObjectType self) {
        UniqueEList<OperationReference> tmp = new UniqueEList<>();
        for (Operation op : getVisibleInheritedOperations(self)) tmp.add(op.getInherited());
        return tmp;
    }
    */

    /*
    // ******

    public static boolean setLayerActive(EObject self, String name) {
        DDiagram activeDiagram = getActiveDiagram();
        Iterator<AdditionalLayer> iter = activeDiagram.getDescription().getAdditionalLayers().iterator();

        while (iter.hasNext()) {
            AdditionalLayer layer = (AdditionalLayer)iter.next();
            System.out.println(layer.getName());

            if (layer.getName().equals(name)) {
                activeDiagram.getActivatedTransientLayers().add(layer);
            }
        }

        return true;
    }

    public static boolean isLayerActive(DDiagram self, String name) {
        return self.getActivatedTransientLayers().stream().anyMatch(l -> l.getName().equalsIgnoreCase(name));
    }

    public static boolean editEntityAllowed(EObject self) {
        return isLayerActive(getActiveDiagram(), "editEntity");
    }

    public static boolean editTypeAllowed(EObject self) {
        return isLayerActive(getActiveDiagram(), "editType");
    }

    public static boolean editPackageAllowed(EObject self) {
        return isLayerActive(getActiveDiagram(), "editPackage");
    }

    public static boolean editServiceAllowed(EObject self) {
        return isLayerActive(getActiveDiagram(), "editService");
    }

    public static boolean editAccessAllowed(EObject self) {
        return isLayerActive(getActiveDiagram(), "editAccess");
    }

    // returns true if the transfer object type is mapped
    // otherwise returns false
    // note that an entity is always a mapped transfer object type
    public static boolean isMapped(Class self) {
        if (self instanceof EntityType) {
            return true;
        }

        return ((TransferObjectType)self).getMapping() != null;
    }
    */

    public TransferObjectType getOwnerTransferObject(VisualElement self) {
        checkLoaded(self);
        return EsmUtils.getOwnerTransferObject(self);
    }

    public List<DataMember> getTypedDataMembers(
        VisualElement self,
        java.lang.Class<? extends DataType> dataType
    ) {
        checkLoaded(self);
        return EsmUtils.getTypedDataMembers(self, dataType);
    }

    public List<DataMember> getBooleanDataMembers(VisualElement self) {
        return EsmUtils.getBooleanDataMembers(self);
    }

    public List<DataMember> getNumericDataMembers(VisualElement self) {
        return EsmUtils.getNumericDataMembers(self);
    }

    public List<DataMember> getDateDataMembers(VisualElement self) {
        return EsmUtils.getDateDataMembers(self);
    }

    public List<DataMember> getTimestampDataMembers(VisualElement self) {
        return EsmUtils.getTimestampDataMembers(self);
    }

    public List<DataMember> getTimeDataMembers(VisualElement self) {
        return EsmUtils.getTimeDataMembers(self);
    }

    public DataFeature getHiddenBy(VisualElement self) {
        checkLoaded(self);
        return EsmUtils.getHiddenBy(self);
    }

    public DataFeature getEnabledBy(VisualElement self) {
        checkLoaded(self);
        return EsmUtils.getEnabledBy(self);
    }

    public List<EObject> copyContainers(List self, Container toCopy) {
        checkLoaded(toCopy);
        return EsmUtils.copyContainers(self, toCopy);
    }

    public Container copyContainer(Container self, Container toCopy) {
        checkLoaded(self);
        checkLoaded(toCopy);
        return EsmUtils.copyContainer(self, toCopy);
    }

    public DataFeatureReference getDataFeatureReferenceForType(
        TransferObjectType type,
        DataFeature dataFeatureLookingFor
    ) {
        checkLoaded(type);
        checkLoaded(dataFeatureLookingFor);
        return EsmUtils.getDataFeatureReferenceForType(
            type,
            dataFeatureLookingFor
        );
    }

    public RelationFeatureReference getRelationFeatureReferenceForType(
        TransferObjectType type,
        RelationFeature relationFeatureLookingFor
    ) {
        checkLoaded(type);
        checkLoaded(relationFeatureLookingFor);
        return EsmUtils.getRelationFeatureReferenceForType(
            type,
            relationFeatureLookingFor
        );
    }

    public Tabular fixTabularColumns(Tabular tabular, TransferObjectType type) {
        checkLoaded(tabular);
        checkLoaded(type);
        return EsmUtils.fixTabularColumns(tabular, type);
    }

    public Tabular fixTabularFilters(Tabular tabular, TransferObjectType type) {
        checkLoaded(tabular);
        checkLoaded(type);
        return EsmUtils.fixTabularFilters(tabular, type);
    }

    public void fixReferences(Component component, TransferObjectType type) {
        checkLoaded(component);
        checkLoaded(type);
        EsmUtils.fixReferences(component, type);
    }

    public List<DataMember> getAvailableDataFieldMembers(DataField self) {
        checkLoaded(self);
        return EsmUtils.getAvailableDataFieldMembers(self);
    }

    public List<RelationFeature> getAvailableTabularReferenceFieldMembers(
        TabularReferenceField self
    ) {
        checkLoaded(self);
        return EsmUtils.getAvailableTabularReferenceFieldMembers(self);
    }

    public List<Operation> getAvailableOperationFormMembers(
        OperationForm self
    ) {
        checkLoaded(self);
        return EsmUtils.getAvailableOperationFormMembers(self);
    }

    public List<Container> getAvaliableActionContainers(
        PerformableAction self
    ) {
        checkLoaded(self);
        return EsmUtils.getAvaliableActionContainers(self);
    }

    public EntityType getEntityType(Class clazz) {
        return EsmUtils.getEntityType(clazz);
    }

    public boolean isEntityAssignable(Class base, Class test) {
        checkLoaded(test);
        checkLoaded(base);
        return EsmUtils.isEntityAssignable(base, test);
    }

    public List<Access> getAvaliableStaticCreateAccess(
        ReferenceTypedElement self
    ) {
        checkLoaded(self);
        return EsmUtils.getAvaliableStaticCreateAccess(self);
    }

    public hu.blackbelt.judo.meta.esm.structure.Class sortClassFeatures(
        hu.blackbelt.judo.meta.esm.structure.Class clazz
    ) {
        checkLoaded(clazz);

        EsmUtils.sortClassFeatures(clazz);
        return clazz;
    }

    public List<MenuItemGroup> getSelectableMenuItemGroups(MenuItem menuItem) {
        checkLoaded(menuItem);
        return EsmUtils.getSelectableMenuItemGroups(menuItem);
    }

    public List<Access> getSelectableOutputNavigationAccesses(
        OperationForm operationForm
    ) {
        checkLoaded(operationForm);
        return EsmUtils.getSelectableOutputNavigationAccesses(operationForm);
    }

    public List<Access> getSelectableMenuItemOperationAccesses(
        MenuItemOperation menuItemOperation
    ) {
        checkLoaded(menuItemOperation);
        return EsmUtils.getSelectableMenuItemOperationAccesses(
            menuItemOperation
        );
    }

    public List<
        TransferObjectType
    > getSelectableMenuItemOperationTransferObjects(
        MenuItemOperation menuItemOperation
    ) {
        checkLoaded(menuItemOperation);
        return EsmUtils.getSelectableMenuItemOperationTransferObjects(
            menuItemOperation
        );
    }

    public List<Operation> getSelectableMenuItemOperations(
        MenuItemOperation menuItemOperation
    ) {
        checkLoaded(menuItemOperation);
        return EsmUtils.getSelectableMenuItemOperations(menuItemOperation);
    }

    public boolean updateOperartionMenuItemOperationName(
        MenuItemOperation menuItemOperation,
        Operation operation
    ) {
        checkLoaded(menuItemOperation);
        checkLoaded(operation);
        return EsmUtils.updateOperationMenuItemOperationName(
            menuItemOperation,
            operation
        );
    }

    public static TableOperation operationToTableOperation(
        OperationReference opRef,
        boolean isBulk
    ) {
        checkLoaded(opRef);
        return EsmUtils.operationToTableOperation(opRef, isBulk);
    }

    public static TableOperation addOperationFormToTableActions(
        Tabular self,
        OperationReference opRef,
        boolean isBulk
    ) {
        checkLoaded(self);
        checkLoaded(opRef);
        return EsmUtils.addOperationFormToTableActions(self, opRef, isBulk);
    }

    public static List<Operation> availableOperationsForTable(Tabular self) {
        checkLoaded(self);
        return EsmUtils.availableOperationsForTable(self);
    }

    public static List<Operation> availableBulkOperationsForTable(
        Tabular self
    ) {
        checkLoaded(self);
        return EsmUtils.availableBulkOperationsForTable(self);
    }

    public static TableOperation addOperationFormToTableRowActions(
        Tabular self,
        OperationReference opRef
    ) {
        checkLoaded(self);
        checkLoaded(opRef);
        return EsmUtils.addOperationFormToTableRowActions(self, opRef);
    }

    public static List<Operation> availableOperationsForTableRow(Tabular self) {
        checkLoaded(self);
        return EsmUtils.availableOperationsForTableRow(self);
    }

    public static Boolean isOperationBulk(OperationForm self) {
        checkLoaded(self);
        return EsmUtils.isOperationBulk(self);
    }

    public static List<DataFeature> getAvailableConditionAttributes(
        OperationForm self
    ) {
        checkLoaded(self);
        return EsmUtils.getAvailableConditionAttributes(self);
    }

    public static boolean copyColumns(Tabular self) {
        checkLoaded(self);
        return EsmUtils.copyColumns(self);
    }

    public static boolean copyFilters(Tabular self) {
        checkLoaded(self);
        return EsmUtils.copyFilters(self);
    }

    public List<String> getRepresentationTypes(TabularReferenceField self) {
        checkLoaded(self);
        return EsmUtils.getRepresentationTypes(self);
    }

    public List<String> getRepresentationTypes(TransferObjectTable self) {
        checkLoaded(self);
        return EsmUtils.getRepresentationTypes(self);
    }

    // ========================================
    // AQL Migration: High-Frequency Patterns
    // ========================================

    /**
     * Converts a boolean value to a localized Yes/No label.
     */
    public static String toBooleanLabel(EObject self, Boolean value) {
        return EsmUtils.toBooleanLabel(value);
    }

    /**
     * Gets the name of an object if not null, otherwise returns empty string.
     */
    public static String toOptionalName(EObject self, Object candidate) {
        return EsmUtils.toOptionalName(candidate);
    }

    /**
     * Converts a string to display case (lowercase with first letter uppercase).
     */
    public static String toDisplayCase(EObject self, Object candidate) {
        return EsmUtils.toDisplayCase(candidate);
    }

    /**
     * Checks if the name of a NamedElement is empty or whitespace only.
     */
    public static boolean isNameEmpty(
        hu.blackbelt.judo.meta.esm.namespace.NamedElement self
    ) {
        checkLoaded(self);
        return EsmUtils.isNameEmpty(self);
    }

    /**
     * Gets the display label for a VisualElement.
     */
    public static String getVisualElementDisplayLabel(EObject self) {
        checkLoaded(self);
        return EsmUtils.getVisualElementDisplayLabel(self);
    }

    // NOTE: getDataFeatureMember removed - use getDataFeatureReferenceMember instead
    // NOTE: getRelationFeatureMember removed - use getRelationFeatureReferenceMember instead
    // NOTE: isContainer removed - use isContainerType instead
    // NOTE: isTabular removed - use isTabularType instead

    /**
     * Checks if an ActorType is of HUMAN kind.
     */
    public static boolean isHumanActor(ActorType self) {
        checkLoaded(self);
        return EsmUtils.isHumanActor(self);
    }

    /**
     * Checks if an EObject's container is a TransferObjectType.
     */
    public static boolean isInTransferObjectType(EObject self) {
        checkLoaded(self);
        return EsmUtils.isInTransferObjectType(self);
    }

    /**
     * Checks if model is in advanced mode.
     */
    public static boolean isAdvancedMode(EObject self) {
        checkLoaded(self);
        return EsmUtils.isAdvancedMode(self);
    }

    /**
     * Checks if a Widget is not inside a TableOperation.
     */
    public static boolean isWidgetNotInTableOperation(EObject self) {
        return EsmUtils.isWidgetNotInTableOperation(self);
    }

    /**
     * Checks if a member is mapped and read-only.
     */
    public static boolean isMappedAndReadOnly(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMappedAndReadOnly(self);
    }

    // NOTE: getDataMemberDisplayLabel removed - use getDataMemberDisplayLabelIfApplicable instead
    // NOTE: getRelationFeatureSimpleDisplayLabel removed - use getRelationFeatureSimpleDisplayLabelIfApplicable instead

    // ========================================
    // AQL Migration: Precondition Helpers
    // ========================================

    /**
     * Checks if an EObject's container is an EntityType.
     */
    public static boolean isInEntityType(EObject self) {
        checkLoaded(self);
        return EsmUtils.isInEntityType(self);
    }

    /**
     * Checks if a member's container is a TransferObjectType.
     */
    public static boolean isMemberInTransferObjectType(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isMemberInTransferObjectType(self);
    }

    /**
     * Checks if a member's container is a TransferObjectType.
     */
    public static boolean isMemberInTransferObjectType(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isMemberInTransferObjectType(self);
    }

    /**
     * Checks if a member's container is an EntityType.
     */
    public static boolean isMemberInEntityType(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberInEntityType(self);
    }

    /**
     * Checks if a member's container is an EntityType.
     */
    public static boolean isMemberInEntityType(RelationFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberInEntityType(self);
    }

    /**
     * Checks if an operation's container is an EntityType.
     */
    public static boolean isMemberInEntityType(Operation self) {
        checkLoaded(self);
        return EsmUtils.isMemberInEntityType(self);
    }

    /**
     * Checks if an operation's container is exactly a TransferObjectType (not EntityType).
     */
    public static boolean isMemberInTransferObjectType(Operation self) {
        checkLoaded(self);
        return EsmUtils.isMemberInTransferObjectType(self);
    }

    /**
     * Checks if member is not a query and is in TransferObjectType.
     */
    public static boolean isNotQueryInTransferObjectType(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isNotQueryInTransferObjectType(self);
    }

    /**
     * Checks if member is not a query and is in TransferObjectType.
     */
    public static boolean isNotQueryInTransferObjectType(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isNotQueryInTransferObjectType(self);
    }

    /**
     * Checks if member is not a query and is in EntityType.
     */
    public static boolean isNotQueryInEntityType(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isNotQueryInEntityType(self);
    }

    /**
     * Checks if member is not a query and is in EntityType.
     */
    public static boolean isNotQueryInEntityType(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isNotQueryInEntityType(self);
    }

    /**
     * Checks if member has a specific MemberType.
     */
    public static boolean hasMemberType(
        DataFeatureReference self,
        MemberType memberType
    ) {
        checkLoaded(self);
        return EsmUtils.hasMemberType(self, memberType);
    }

    /**
     * Checks if member is mapped and not read-only (editable).
     */
    public static boolean isMappedAndEditable(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMappedAndEditable(self);
    }

    /**
     * Checks if self is not in a TableOperation container.
     */
    public static boolean isNotInTableOperation(EObject self) {
        checkLoaded(self);
        return EsmUtils.isNotInTableOperation(self);
    }

    /**
     * Checks if member is a query.
     */
    public static boolean isMemberQuery(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberQuery(self);
    }

    /**
     * Checks if member is a query.
     */
    public static boolean isMemberQuery(RelationFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberQuery(self);
    }

    /**
     * Checks if member is not a query.
     */
    public static boolean isMemberNotQuery(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberNotQuery(self);
    }

    /**
     * Checks if member is not a query.
     */
    public static boolean isMemberNotQuery(RelationFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberNotQuery(self);
    }

    /**
     * Checks if relation member has a specific MemberType.
     */
    public static boolean hasMemberType(
        RelationFeatureReference self,
        MemberType memberType
    ) {
        checkLoaded(self);
        return EsmUtils.hasMemberType(self, memberType);
    }

    /**
     * Checks if operation has a specific OperationType.
     */
    public static boolean hasOperationType(
        OperationReference self,
        OperationType operationType
    ) {
        checkLoaded(self);
        return EsmUtils.hasOperationType(self, operationType);
    }

    /**
     * Checks if operation is either STATIC or INSTANCE type.
     */
    public static boolean isOperationTypeStaticOrInstance(
        OperationReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isOperationTypeStaticOrInstance(self);
    }

    /**
     * Checks if operation is an initializer.
     */
    public static boolean isMemberInitializer(OperationReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberInitializer(self);
    }

    /**
     * Checks if data member is required.
     */
    public static boolean isMemberRequired(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberRequired(self);
    }

    /**
     * Checks if data member is an identifier.
     */
    public static boolean isMemberIdentifier(DataFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberIdentifier(self);
    }

    /**
     * Checks if relation member has lower bound > 0.
     */
    public static boolean isMemberLowerPositive(RelationFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.isMemberLowerPositive(self);
    }

    /**
     * Checks if relation member has reverse cascade delete enabled.
     */
    public static boolean isMemberReverseCascadeDelete(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.isMemberReverseCascadeDelete(self);
    }

    // ========================================
    // AQL Migration: Candidate Expression Helpers
    // ========================================

    /**
     * Gets mappable relation binding candidates for a relation member.
     */
    public static List<RelationFeature> getRelationBindingCandidates(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getRelationBindingCandidates(self);
    }

    /**
     * Gets mappable attribute binding candidates for a data member.
     */
    public static List<DataFeature> getAttributeBindingCandidates(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getAttributeBindingCandidates(self);
    }

    /**
     * Gets all TransferObjectTypes and Namespaces for selection.
     */
    public static List<EObject> getTransferObjectTypesAndNamespaces(
        EObject self
    ) {
        checkLoaded(self);
        return EsmUtils.getTransferObjectTypesAndNamespaces(self);
    }

    /**
     * Gets all EntityTypes and Namespaces for selection.
     */
    public static List<EObject> getEntityTypesAndNamespaces(EObject self) {
        checkLoaded(self);
        return EsmUtils.getEntityTypesAndNamespaces(self);
    }

    /**
     * Gets all Primitives sorted by FQName.
     */
    public static List<Primitive> getSortedPrimitives(EObject self) {
        checkLoaded(self);
        return EsmUtils.getSortedPrimitives(self);
    }

    /**
     * Gets cardinality options based on member type.
     */
    public static List<String> getCardinalityOptions(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getCardinalityOptions(self);
    }

    /**
     * Gets cardinality options based on member type.
     */
    public static List<String> getCardinalityOptions(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getCardinalityOptions(self);
    }

    // ========================================
    // AQL Migration: Label Expression Helpers
    // ========================================

    /**
     * Gets Column display label.
     */
    public static String getColumnDisplayLabel(EObject self) {
        checkLoaded(self);
        return EsmUtils.getColumnDisplayLabel(self);
    }

    /**
     * Gets Filter display label.
     */
    public static String getFilterDisplayLabel(EObject self) {
        checkLoaded(self);
        return EsmUtils.getFilterDisplayLabel(self);
    }

    /**
     * Gets QueryFeature query display label.
     */
    public static String getQueryFeatureQueryDisplayLabel(EObject self) {
        checkLoaded(self);
        return EsmUtils.getQueryFeatureQueryDisplayLabel(self);
    }

    /**
     * Gets member display label with container name.
     */
    public static String getMemberDisplayLabelWithContainer(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberDisplayLabelWithContainer(self);
    }

    /**
     * Gets member display label with container name.
     */
    public static String getMemberDisplayLabelWithContainer(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberDisplayLabelWithContainer(self);
    }

    /**
     * Gets member query display label with container name.
     */
    public static String getMemberQueryDisplayLabelWithContainer(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberQueryDisplayLabelWithContainer(self);
    }

    /**
     * Gets member query display label with container name.
     */
    public static String getMemberQueryDisplayLabelWithContainer(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberQueryDisplayLabelWithContainer(self);
    }

    /**
     * Gets member simple display label with container name.
     */
    public static String getMemberSimpleDisplayLabelWithContainer(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberSimpleDisplayLabelWithContainer(self);
    }

    /**
     * Gets properties label with member FQName and CRUD label.
     */
    public static String getMemberPropertiesLabel(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberPropertiesLabel(self);
    }

    /**
     * Gets CRUD label with member FQName and CRUD label.
     */
    public static String getMemberCRUDLabel(RelationFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.getMemberCRUDLabel(self);
    }

    /**
     * Gets properties label with member FQName only.
     */
    public static String getMemberPropertiesLabelSimple(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberPropertiesLabelSimple(self);
    }

    /**
     * Gets properties label with member FQName only.
     */
    public static String getMemberPropertiesLabelSimple(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberPropertiesLabelSimple(self);
    }

    /**
     * Gets properties label with member display label.
     */
    public static String getMemberPropertiesLabelDisplay(
        DataFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberPropertiesLabelDisplay(self);
    }

    /**
     * Gets properties label with member display label.
     */
    public static String getMemberPropertiesLabelDisplay(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getMemberPropertiesLabelDisplay(self);
    }

    /**
     * Gets properties label with FQName.
     */
    public static String getPropertiesLabel(
        hu.blackbelt.judo.meta.esm.namespace.NamedElement self
    ) {
        checkLoaded(self);
        return EsmUtils.getPropertiesLabel(self);
    }

    /**
     * Gets properties label with effective label.
     */
    public static String getPropertiesLabelEffective(VisualElement self) {
        checkLoaded(self);
        return EsmUtils.getPropertiesLabelEffective(self);
    }

    /**
     * Gets supertypes label.
     */
    public static String getSupertypesLabel(
        hu.blackbelt.judo.meta.esm.namespace.NamedElement self
    ) {
        checkLoaded(self);
        return EsmUtils.getSupertypesLabel(self);
    }

    /**
     * Gets relation feature target FQName or empty string.
     */
    public static String getRelationTargetFQName(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationTargetFQName(self);
    }

    /**
     * Gets relation feature upper label or N/A.
     */
    public static String getRelationUpperLabelOrNA(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationUpperLabelOrNA(self);
    }

    /**
     * Gets relation feature lower label or N/A.
     */
    public static String getRelationLowerLabelOrNA(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationLowerLabelOrNA(self);
    }

    /**
     * Gets relation updateable flag or N/A.
     */
    public static String getRelationUpdateableOrNA(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationUpdateableOrNA(self);
    }

    /**
     * Gets relation deleteable flag or N/A.
     */
    public static String getRelationDeleteableOrNA(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationDeleteableOrNA(self);
    }

    /**
     * Gets relation createable flag or N/A.
     */
    public static String getRelationCreateableOrNA(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationCreateableOrNA(self);
    }

    /**
     * Gets cascade delete label.
     */
    public static String getCascadeDeleteLabel(RelationFeatureReference self) {
        checkLoaded(self);
        return EsmUtils.getCascadeDeleteLabel(self);
    }

    /**
     * Gets partner line display label for TwoWayRelationMember.
     */
    public static String getPartnerLineDisplayLabel(
        RelationFeatureReference self
    ) {
        checkLoaded(self);
        return EsmUtils.getPartnerLineDisplayLabel(self);
    }

    /**
     * Gets contextual name with ellipsis prefix if in different container.
     */
    public static String getContextualName(
        hu.blackbelt.judo.meta.esm.namespace.NamedElement self,
        EObject view
    ) {
        checkLoaded(self);
        return EsmUtils.getContextualName(self, view);
    }

    /**
     * Gets contextual display label with ellipsis prefix if in different container.
     */
    public static String getContextualDisplayLabel(EObject self, EObject view) {
        checkLoaded(self);
        return EsmUtils.getContextualDisplayLabel(self, view);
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
        checkLoaded(self);
        return EsmUtils.getNonQueryRelations(self);
    }

    /**
     * Gets non-query attributes from a Class.
     */
    public static List<DataFeature> getNonQueryAttributes(
        hu.blackbelt.judo.meta.esm.structure.Class self
    ) {
        checkLoaded(self);
        return EsmUtils.getNonQueryAttributes(self);
    }

    /**
     * Gets inherited non-query relation references.
     */
    public static List<
        RelationFeatureReference
    > getInheritedNonQueryRelationReferences(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.getInheritedNonQueryRelationReferences(self);
    }

    /**
     * Gets inherited query relation references.
     */
    public static List<
        RelationFeatureReference
    > getInheritedQueryRelationReferences(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.getInheritedQueryRelationReferences(self);
    }

    /**
     * Gets inherited non-query attribute references.
     */
    public static List<
        DataFeatureReference
    > getInheritedNonQueryAttributeReferences(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.getInheritedNonQueryAttributeReferences(self);
    }

    /**
     * Gets inherited query attribute references.
     */
    public static List<
        DataFeatureReference
    > getInheritedQueryAttributeReferences(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.getInheritedQueryAttributeReferences(self);
    }

    /**
     * Gets Containers, Namespaces and TransferObjectTypes for selection.
     */
    public static List<EObject> getContainersNamespacesAndTransferObjectTypes(
        EObject self
    ) {
        checkLoaded(self);
        return EsmUtils.getContainersNamespacesAndTransferObjectTypes(self);
    }

    /**
     * Gets Containers, SwitchViews, Namespaces and TransferObjectTypes for selection in the copy containers dialog.
     */
    public static List<
        EObject
    > getContainersSwitchViewsNamespacesAndTransferObjectTypes(EObject self) {
        checkLoaded(self);
        return EsmUtils.getContainersSwitchViewsNamespacesAndTransferObjectTypes(
            self
        );
    }

    /**
     * Gets EntityTypes, TransferObjectTypes and Namespaces for selection.
     */
    public static List<EObject> getEntityTypesTransferObjectTypesAndNamespaces(
        EObject self
    ) {
        checkLoaded(self);
        return EsmUtils.getEntityTypesTransferObjectTypesAndNamespaces(self);
    }

    /**
     * Gets accesspoint TransferObjectTypes.
     */
    public static List<TransferObjectType> getAccesspointTransferObjectTypes(
        EObject self
    ) {
        checkLoaded(self);
        return EsmUtils.getAccesspointTransferObjectTypes(self);
    }

    /**
     * Gets non-accesspoint TransferObjectTypes and Namespaces.
     */
    public static List<
        EObject
    > getNonAccesspointTransferObjectTypesAndNamespaces(EObject self) {
        checkLoaded(self);
        return EsmUtils.getNonAccesspointTransferObjectTypesAndNamespaces(self);
    }

    /**
     * Checks if no ModelTree representation exists for this element.
     * Replaces: aql:self.eInverse(tree::DTree)->select(t | t.description.name == 'ModelTree')->size() == 0
     *
     * @param self the EObject
     * @return true if no ModelTree exists
     */
    public static boolean hasNoModelTreeRepresentation(EObject self) {
        checkLoaded(self);
        return !hasRepresentationOfType(self, "tree::DTree", "ModelTree");
    }

    /**
     * Checks if no MimeTypeTable representation exists for this element.
     * Replaces: aql:self.eInverse(table::DTable)->select(t | t.description.name == 'MimeTypeTable')->size() == 0
     *
     * @param self the EObject
     * @return true if no MimeTypeTable exists
     */
    public static boolean hasNoMimeTypeTableRepresentation(EObject self) {
        checkLoaded(self);
        return !hasRepresentationOfType(self, "table::DTable", "MimeTypeTable");
    }

    /**
     * Checks if no DataTypeTable representation exists for this element.
     * Replaces: aql:self.eInverse(table::DTable)->select(t | t.description.name == 'DataTypeTable')->size() == 0
     *
     * @param self the EObject
     * @return true if no DataTypeTable exists
     */
    public static boolean hasNoDataTypeTableRepresentation(EObject self) {
        checkLoaded(self);
        return !hasRepresentationOfType(self, "table::DTable", "DataTypeTable");
    }

    /**
     * Checks if no AnnotationTable representation exists for this element.
     * Replaces: aql:self.eInverse(table::DTable)->select(t | t.description.name == 'AnnotationTable')->size() == 0
     *
     * @param self the EObject
     * @return true if no AnnotationTable exists
     */
    public static boolean hasNoAnnotationTableRepresentation(EObject self) {
        checkLoaded(self);
        return !hasRepresentationOfType(
            self,
            "table::DTable",
            "AnnotationTable"
        );
    }

    /**
     * Checks if no AccesspointTable representation exists for this element.
     * Replaces: aql:self.eInverse(table::DTable)->select(t | t.description.name == 'Accesspoint Table')->size() == 0
     *
     * @param self the EObject
     * @return true if no AccesspointTable exists
     */
    public static boolean hasNoAccesspointTableRepresentation(EObject self) {
        checkLoaded(self);
        return !hasRepresentationOfType(
            self,
            "table::DTable",
            "Accesspoint Table"
        );
    }

    /**
     * Helper method to check if a representation of given type exists.
     */
    private static boolean hasRepresentationOfType(
        EObject self,
        String representationType,
        String descriptionName
    ) {
        // Get all cross-references to this object
        for (EObject ref : getInverseReferences(self)) {
            EClass eClass = ref.eClass();
            // Check if this is the right type of representation
            String typeName =
                eClass.getEPackage().getName() + "::" + eClass.getName();
            if (
                typeName.equals(representationType) ||
                eClass
                    .getName()
                    .equals(
                        representationType.substring(
                            representationType.indexOf("::") + 2
                        )
                    )
            ) {
                // Check description name
                EStructuralFeature descFeature = eClass.getEStructuralFeature(
                    "description"
                );
                if (descFeature != null) {
                    Object desc = ref.eGet(descFeature);
                    if (desc instanceof EObject) {
                        EStructuralFeature nameFeature = (
                            (EObject) desc
                        ).eClass().getEStructuralFeature("name");
                        if (nameFeature != null) {
                            Object name = ((EObject) desc).eGet(nameFeature);
                            if (descriptionName.equals(name)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Helper to get inverse references for an EObject.
     */
    private static Collection<EObject> getInverseReferences(EObject self) {
        Collection<EObject> result = new ArrayList<>();
        Resource resource = self.eResource();
        if (resource != null && resource.getResourceSet() != null) {
            for (Resource r : resource.getResourceSet().getResources()) {
                for (
                    Iterator<EObject> it = r.getAllContents();
                    it.hasNext();

                ) {
                    EObject obj = it.next();
                    for (EReference ref : obj.eClass().getEAllReferences()) {
                        if (!ref.isContainment()) {
                            Object value = obj.eGet(ref);
                            if (
                                value == self ||
                                (value instanceof Collection &&
                                    ((Collection<?>) value).contains(self))
                            ) {
                                result.add(obj);
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    /**
     * Gets menu items without a menu group.
     */
    public static List<
        hu.blackbelt.judo.meta.esm.ui.MenuItem
    > getMenuItemsWithoutGroup(
        hu.blackbelt.judo.meta.esm.accesspoint.ActorType self
    ) {
        checkLoaded(self);
        return EsmUtils.getMenuItemsWithoutGroup(self);
    }

    /**
     * Gets all components from a Container.
     */
    public static List<EObject> getAllComponents(EObject self) {
        checkLoaded(self);
        return EsmUtils.getAllComponents(self);
    }

    // ========================================
    // AQL Migration: Type Operation Helpers
    // ========================================

    /**
     * Gets the DataMember from a DataFeatureReference.
     */
    public static DataMember getDataFeatureReferenceMember(EObject self) {
        checkLoaded(self);
        return EsmUtils.getDataFeatureReferenceMember(self);
    }

    /**
     * Gets the RelationFeature from a RelationFeatureReference.
     */
    public static RelationFeature getRelationFeatureReferenceMember(
        EObject self
    ) {
        checkLoaded(self);
        return EsmUtils.getRelationFeatureReferenceMember(self);
    }

    /**
     * Gets namespace elements.
     */
    public static List<EObject> getNamespaceElements(EObject self) {
        checkLoaded(self);
        return EsmUtils.getNamespaceElements(self);
    }

    /**
     * Gets children elements for the copy containers tree selection dialog.
     */
    public static List<EObject> getCopyContainersTreeChildren(EObject self) {
        checkLoaded(self);
        return EsmUtils.getCopyContainersTreeChildren(self);
    }

    /**
     * Checks if self is a Container type.
     */
    public static boolean isContainerType(EObject self) {
        checkLoaded(self);
        return EsmUtils.isContainerType(self);
    }

    /**
     * Checks if self is a Tabular type.
     */
    public static boolean isTabularType(EObject self) {
        checkLoaded(self);
        return EsmUtils.isTabularType(self);
    }

    /**
     * Gets relation feature simple display label if it's a RelationFeature.
     */
    public static String getRelationFeatureSimpleDisplayLabelIfApplicable(
        EObject self,
        Object candidate
    ) {
        return EsmUtils.getRelationFeatureSimpleDisplayLabelIfApplicable(
            candidate
        );
    }

    /**
     * Gets data member display label if it's a DataMember.
     */
    public static String getDataMemberDisplayLabelIfApplicable(
        EObject self,
        Object candidate
    ) {
        return EsmUtils.getDataMemberDisplayLabelIfApplicable(candidate);
    }

    /**
     * Gets Widget minValueBy if self is a Widget.
     */
    public static Object getWidgetMinValueBy(EObject self) {
        checkLoaded(self);
        return EsmUtils.getWidgetMinValueBy(self);
    }

    /**
     * Gets Widget maxValueBy if self is a Widget.
     */
    public static Object getWidgetMaxValueBy(EObject self) {
        checkLoaded(self);
        return EsmUtils.getWidgetMaxValueBy(self);
    }

    /**
     * Gets description from DataFeatureReference member.
     */
    public static String getDataFeatureReferenceDescription(EObject self) {
        checkLoaded(self);
        return EsmUtils.getDataFeatureReferenceDescription(self);
    }

    /**
     * Gets description from RelationFeatureReference member.
     */
    public static String getRelationFeatureReferenceDescription(EObject self) {
        checkLoaded(self);
        return EsmUtils.getRelationFeatureReferenceDescription(self);
    }

    /**
     * Checks if DataMember has non-null dataType.
     */
    public static boolean hasDataType(EObject self) {
        checkLoaded(self);
        return EsmUtils.hasDataType(self);
    }

    /**
     * Checks if self is Container or SwitchView.
     */
    public static boolean isContainerOrSwitchView(EObject self) {
        checkLoaded(self);
        return EsmUtils.isContainerOrSwitchView(self);
    }

    /**
     * Gets the container's TransferObjectType FQName.
     */
    public static String getContainerTransferObjectTypeFQName(EObject self) {
        checkLoaded(self);
        return EsmUtils.getContainerTransferObjectTypeFQName(self);
    }

    /**
     * Checks if RelationFeature has non-null target.
     */
    public static boolean hasRelationTarget(EObject self) {
        checkLoaded(self);
        return EsmUtils.hasRelationTarget(self);
    }

    /**
     * Gets NamedElement FQName from candidate.
     */
    public static String getNamedElementFQName(EObject self, Object candidate) {
        return EsmUtils.getNamedElementFQName(candidate);
    }

    /**
     * Checks if TabularReferenceField has relation member with target table.
     */
    public static boolean isTabularReferenceFieldWithTargetTable(EObject self) {
        checkLoaded(self);
        return EsmUtils.isTabularReferenceFieldWithTargetTable(self);
    }

    // ========== Add/Remove Page Methods ==========

    public static boolean hasNoView(TransferObjectType self) {
        checkLoaded(self);
        return self.getView() == null;
    }

    public static boolean hasNoForm(TransferObjectType self) {
        checkLoaded(self);
        return self.getForm() == null;
    }

    public static boolean hasNoTable(TransferObjectType self) {
        checkLoaded(self);
        return self.getTable() == null;
    }

    public static boolean hasAnyMissingPage(TransferObjectType self) {
        checkLoaded(self);
        return self.getView() == null || self.getForm() == null || self.getTable() == null;
    }

    public static TransferObjectView addView(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.addView(self);
    }

    public static TransferObjectForm addForm(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.addForm(self);
    }

    public static TransferObjectTable addTable(TransferObjectType self) {
        checkLoaded(self);
        return EsmUtils.addTable(self);
    }

    public static void addAllPages(TransferObjectType self) {
        checkLoaded(self);
        EsmUtils.addAllPages(self);
    }

    public static void removeEmptyPages(EObject self) {
        checkLoaded(self);
        if (self instanceof TransferObjectType) {
            EsmUtils.removeEmptyPages((TransferObjectType) self);
        } else if (self instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
            EsmUtils.removeEmptyPages((hu.blackbelt.judo.meta.esm.namespace.Package) self);
        } else if (self instanceof Model) {
            EsmUtils.removeEmptyPages((Model) self);
        }
    }
}
