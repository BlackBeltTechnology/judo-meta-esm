package hu.blackbelt.judo.meta.esm.designer;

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

import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.*;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.util.*;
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

import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.measure.*;
import hu.blackbelt.judo.meta.esm.namespace.*;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.operation.*;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;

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

    public static EList<AbstractColumnReference> getVisibleColumns(TabularReferenceField self) {
        UniqueEList<AbstractColumnReference> result = new UniqueEList<>();

        result.addAll(self.getColumns());

        return result;
    }

    public static EList<AbstractFilterReference> getVisibleFilters(TabularReferenceField self) {
        UniqueEList<AbstractFilterReference> result = new UniqueEList<>();

        result.addAll(self.getFilters());

        return result;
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

    
    public static EList<EClass> getNamedMetaClasses(EObject self)  {
    	checkLoaded(self);

    	UniqueEList<EClass> result = new UniqueEList<>();

        TreeIterator<EObject> iter = hu.blackbelt.judo.meta.esm.EsmPackage.eINSTANCE.eAllContents();

        while(iter.hasNext()) {
            EObject e = iter.next();

            if (e instanceof EClass) {
                EClass clazz = (EClass)e;
                if (clazz.getEAllSuperTypes().stream().anyMatch(c -> c.getName().equals("NamedElement"))) {
                    result.add(clazz);
                };
            }
        }

        return result;
    }

    public static EList<Annotation> getApplicableAnnotations(EObject self) {
    	checkLoaded(self);

    	UniqueEList<Annotation> result = new UniqueEList<>();

        for (Annotation annotation : getModel(self).getAnnotations()) {
            if (annotation.getClassName().equals("") ||
                self.eClass().getInstanceClass().getName().equals(annotation.getClassName()) ||
                self.eClass().getEAllSuperTypes().stream().anyMatch(c -> c.getInstanceClass().getName().equals(annotation.getClassName()))) {

                result.add(annotation);
            }
        };

        return result;
    }

    public static Access createAccess(ActorType self, TransferObjectType target) {
    	checkLoaded(self);
    	checkLoaded(target);

    	Access access = AccesspointFactory.eINSTANCE.createAccess();
        self.getAccesses().add(access);

        access.setTarget(target);
        access.setLower(0);
        access.setUpper(-1);

        access.setCreateable(false);
        access.setDeleteable(false);
        access.setUpdateable(false);

        access.setName(access.getUniqueName(target.getName().substring(0, 1).toLowerCase() + target.getName().substring(1)));

        MenuItemAccess miAccess = UiFactory.eINSTANCE.createMenuItemAccess();
        miAccess.setAccess(access);
        self.getMenuItems().add(miAccess);
        miAccess.setName(miAccess.getUniqueName("Menu"));
        miAccess.setLabel(miAccess.getEffectiveLabel());

        return access;
    }

    public static boolean deleteAccess(Access self) {
    	checkLoaded(self);

    	ActorType actor = (ActorType)self.eContainer();

        Iterator<MenuItem> iter = actor.getMenuItems().iterator();

        while (iter.hasNext()) {
            MenuItem menuItem = iter.next();

               if (menuItem instanceof MenuItemAccess) {
                   MenuItemAccess menuItemAccess = (MenuItemAccess)menuItem;

                   if (menuItemAccess.getAccess() == null || menuItemAccess.getAccess().isIdentical(self)) {
                       iter.remove();
                       EcoreUtil.remove(menuItem);
                   }
               }
        }

           EcoreUtil.remove(self);

        return true;
    }

    public static ActorType createActor(Namespace self) {
    	checkLoaded(self);

    	ActorType actor = AccesspointFactory.eINSTANCE.createActorType();
        self.getElements().add(actor);
        actor.setName(actor.getUniqueName("Actor"));

        Session session = SessionManager.INSTANCE.getSession(self);

        RepresentationDescription rd = DialectManager.INSTANCE.getAvailableRepresentationDescriptions(session.getSelectedViewpoints(true), actor).stream()
                .filter(r -> r.getName().equals("MenuTable"))
                .findAny()
                .get();

        DialectManager.INSTANCE.createRepresentation("Menu Table", actor, rd, session, new NullProgressMonitor());

        return actor;
    }

    public static void updatePrimaryColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setPrimaryColor(value);
    }
    
    public static void updateSecondaryColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setSecondaryColor(value);
    }

    public static void updateTextPrimaryColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setTextPrimaryColor(value);
    }
    
    public static void updateTextSecondaryColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setTextSecondaryColor(value);
    }

    public static void updateBackgroundColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setBackgroundColor(value);
    }

    public static void updateSubtitleColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setSubtitleColor(value);
    }
    
    public static void updatePaperBackgroundColor(ActorType self, String value) {
    	checkLoaded(self);
    	
    	self.setPaperBackgroundColor(value);
    }
      
    public static TransferObjectType updateRepresentations(TransferObjectType self) {
    	checkLoaded(self);
    	
    	EsmUtils.fixTransferUi(self);

        updateRepresentation(self, "ClassTree",
    			(self.getName() == null ? "" : self.getName() + " ") + "Structure");
        updateRepresentation(self.getView(), "TransferObjectViewTree",
        		(self.getName() == null ? "" : self.getName() + " ") + "View/Edit Page");
        updateRepresentation(self.getForm(), "TransferObjectFormTree",
        		(self.getName() == null ? "" : self.getName() + " ") + "Form Page");
        updateRepresentation(self.getTable(), "TransferObjectTableTree",
        		(self.getName() == null ? "" : self.getName() + " ") + "Table Page");

        return self;
    }

    public static EntityType createEntity(Namespace self) {
    	checkLoaded(self);
    	
    	EntityType entity = StructureFactory.eINSTANCE.createEntityType();
        self.getElements().add(entity);
        entity.setName(entity.getUniqueName("Entity"));

        entity.setCreateable(false);
        entity.setUpdateable(false);
        entity.setDeleteable(false);

        Mapping mapping = StructureFactory.eINSTANCE.createMapping();
        mapping.setTarget(entity);
        entity.setMapping(mapping);

        updateRepresentations(entity);

        return entity;
    }

    public static TransferObjectType createTransferObject(Namespace self) {
    	checkLoaded(self);
    	
    	TransferObjectType trobj = StructureFactory.eINSTANCE.createTransferObjectType();
        self.getElements().add(trobj);
        trobj.setName(trobj.getUniqueName("TransferObject"));

        updateRepresentations(trobj);

        return trobj;
    }

    public static boolean navigateToActorMenu(ActorType self) {
    	checkLoaded(self);
    	
    	Session session = SessionManager.INSTANCE.getSession(self);
        Optional<DRepresentation> existingRepresentation = DialectManager.INSTANCE.getRepresentations(self, session).stream()
                .filter(r -> DialectManager.INSTANCE.getDescription(r).getName().equals("MenuTable"))
                .findAny();

        if (existingRepresentation.isPresent()) {
            DialectUIManager.INSTANCE.openEditor(session, existingRepresentation.get(), new NullProgressMonitor());
        }

        return true;
    }

    public static boolean navigateToClassTree(EObject self) {
    	checkLoaded(self);
    	
    	return navigateToTree(self, "ClassTree", "Feature");
    }

    public static boolean navigateToViewTree(EObject self) {
    	checkLoaded(self);
    	
    	TransferObjectType type = (TransferObjectType) (((TransferObjectView) self).eContainer());

    	return navigateToTree(self, "TransferObjectViewTree", 
        		(type.getName() == null ? "" : type.getName() + " ") + "View / Edit Page");
    }

    public static boolean navigateToFormTree(EObject self) {
    	checkLoaded(self);
    	
    	TransferObjectType type = (TransferObjectType) (((TransferObjectForm) self).eContainer());
        return navigateToTree(self, "TransferObjectFormTree",
        		(type.getName() == null ? "" : type.getName() + " ") + "Form Page");
    }

    public static boolean navigateToTableTree(EObject self) {
    	checkLoaded(self);
    	
    	TransferObjectType type = (TransferObjectType) (((TransferObjectTable) self).eContainer());

    	return navigateToTree(self, "TransferObjectTableTree",
        		(type.getName() == null ? "" : type.getName() + " ") + "Table Page");
    }

    public static boolean navigateToTree(EObject self, final String treeName, final String name) {        
    	checkLoaded(self);
    	
    	DRepresentation representation = updateRepresentation(self, treeName, name);
        Session session = SessionManager.INSTANCE.getSession(self);
    	DialectUIManager.INSTANCE.openEditor(session, representation, new NullProgressMonitor());
        return true;
    }

    public static DRepresentation updateRepresentation(EObject self, final String representationName, final String name) {
    	checkLoaded(self);
    	
    	Session session = SessionManager.INSTANCE.getSession(self);
        if (session == null) {
        	throw new IllegalArgumentException("No session");
        }
        DRepresentation representation;
        Optional<DRepresentation> existingRepresentation = DialectManager.INSTANCE.getRepresentations(self, session).stream()
                .filter(r -> DialectManager.INSTANCE.getDescription(r).getName().equals(representationName))
                .findAny();

        if (existingRepresentation.isPresent()) {
            representation = existingRepresentation.get();
            if (!representation.getName().equals(name)) {
                DRepresentationDescriptor descriptor = new DRepresentationQuery(representation, session).getRepresentationDescriptor();
            	Command renameCommand = new RenameRepresentationCommand(session.getTransactionalEditingDomain(), descriptor, name);
              	session.getTransactionalEditingDomain().getCommandStack().execute(renameCommand);            	  
                SessionManager.INSTANCE.notifyRepresentationRenamed(session);
            }
        } else {
        	representation = DialectManager.INSTANCE.createRepresentation(name, self, 
        			findRepresentationDescription(session, representationName), session, new NullProgressMonitor());
            SessionManager.INSTANCE.notifyRepresentationCreated(session);
        }
        return representation;        
    }

    public static RepresentationDescription findRepresentationDescription(Session session, String descriptionName) {
    	Collection<Viewpoint> selectedViewpoints = session.getSelectedViewpoints(false);
        for (Viewpoint viewpoint : selectedViewpoints) {
            EList<RepresentationDescription> ownedRepresentations = viewpoint.getOwnedRepresentations();
            for (RepresentationDescription representationDescription : ownedRepresentations) {
                if (descriptionName.equals(representationDescription.getName())) {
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

        return ((DDiagramElement)obj).getDiagramElementMapping().getName();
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
    	
    	return (Model)EcoreUtil.getRootContainer(self);
    }

    // returns all model element of a given type
    // parameter self is needed just for convention
    public static UniqueEList<EObject> getAllInstancesOf(EObject self, EClassifier classifier) {
    	checkLoaded(self);
    	
    	UniqueEList<EObject> elist = new UniqueEList<EObject>();
        Model model = getModel(self);

        if (classifier.isInstance(model)) {
            elist.add(model);
        }

        TreeIterator<EObject> iter = model.eAllContents();
        while (iter.hasNext()) {
            EObject eobj = iter.next();

            if (classifier.isInstance(eobj)) {
                elist.add(eobj);
            }
        }

        return elist;
    }

    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    // the first character is lower case
    public static String getUniqueName(NamedElement self) {
    	checkLoaded(self);
    	
    	String namePrefix = self.eClass().getName().substring(0, 1).toLowerCase() + self.eClass().getName().substring(1);

        return self.getUniqueName(namePrefix);
    }

    // returns a unique name staring with the target name
    // in case of no collision it returns the target name
    // in case of collision it returns the target name appended with an underscore and a number
    // the first character is lower case
    public static String getUniqueName(ReferenceTypedElement self) {
    	checkLoaded(self);
    	
    	if (self.getTarget() == null) {
            return getUniqueName((NamedElement)self);
        }

        String namePrefix = self.getTarget().getName().substring(0, 1).toLowerCase() + self.getTarget().getName().substring(1);

        return self.getUniqueName(namePrefix);
    }

    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    public static String getUniqueName(Class self) {
    	checkLoaded(self);
    	
    	String namePrefix = self.eClass().getName();

        return self.getUniqueName(namePrefix);
    }

    // returns true if the name is unique in its container in case insensitive manner
    // otherwise returns false
    public static boolean isUniqueName(NamedElement self) {
    	checkLoaded(self);
    	
    	if (self.eContainer() == null) {
            return true;
        }

        return self.eContainer().eContents().stream()
                .filter(eobj -> eobj instanceof NamedElement && self.getName().equalsIgnoreCase( ((NamedElement) eobj).getName() ))
                .count() == 1;
    }

    // returns true if the name is unique in a class in case insensitive manner
    // otherwise returns false
    public static boolean isUniqueNameInClass(NamedElement self, Class cls) {
    	checkLoaded(self);
    	
    	UniqueEList<EObject> elements = new UniqueEList<>();

        elements.addAll(cls.getAllAttributes());
        elements.addAll(cls.getAllRelations());

        if (cls instanceof TransferObjectType) {
            elements.addAll(((TransferObjectType)cls).getAllOperations());
        }

        return elements.stream()
                .filter(eobj -> eobj instanceof NamedElement && self.getName().equalsIgnoreCase( ((NamedElement) eobj).getName() ))
                .count() == 1;
    }

    // returns a unique name staring with the namePrefix
    // in case of no collision it returns namePrefix
    // in case of collision it returns namePrefix appended with an underscore and a number
    public static int getNextOrdinal(EnumerationMember self) {
    	checkLoaded(self);
    	
    	int i = 0;
        Optional<EObject> collidingEObject;

        do {
            i += 1;
            int candidate = i;

            collidingEObject = self.eContainer().eContents().stream()
                                    .filter(member -> ((EnumerationMember)member).getOrdinal() == candidate)
                                    .findAny();

        } while (collidingEObject.isPresent());

        return i;
    }

    public static DDiagram getActiveDiagram() {
        DDiagramEditor editor = (DDiagramEditor)(EclipseUIUtil.getActiveEditor());
        return (DDiagram)(editor.getRepresentation());
    }

    public static boolean activateAllFilters(EObject self) {
    	checkLoaded(self);
    	
    	DDiagram diagram = getActiveDiagram();

        diagram.getActivatedFilters().addAll(diagram.getDescription().getFilters());

        return true;
    }

    public static boolean setNamespace(NamespaceElement self, Namespace target) {
    	checkLoaded(self);
    	checkLoaded(target);
    	
    	Namespace source = (Namespace)self.eContainer();
        source.getElements().remove(self);
        target.getElements().add(self);

        return true;
    }

    public static boolean hasAttributeBinding(TransferObjectType self, DataFeature dataFeature) {
    	checkLoaded(self);
    	checkLoaded(dataFeature);

    	for (Iterator<DataFeature> iterator = self.getAllAttributes().iterator(); iterator.hasNext();) {
            DataMember attr = (DataMember)iterator.next();

            if (attr.getMemberType() == MemberType.MAPPED && attr.getBinding().isIdentical(dataFeature)) {
                return true;
            }
        }
        return false;
    }

    public static DataMember createAttributeBinding(TransferObjectType self, DataFeature dataFeature) {
    	checkLoaded(self);
    	checkLoaded(dataFeature);
    	
    	DataMember attr = createAttribute(self);

        attr.setName(dataFeature.getName());
        attr.setDataType(dataFeature.getDataType());
        attr.setRequired(dataFeature.isRequired());
        attr.setMemberType(MemberType.MAPPED);
        attr.setBinding(dataFeature);
        attr.setGetterExpression("");
        attr.setDefaultExpression("");

        // self.getAttributes().add(attr);

        return attr;
    }

    public static boolean hasRelationBinding(TransferObjectType self, RelationFeature relationFeature) {
    	checkLoaded(self);
    	checkLoaded(relationFeature);

    	for (Iterator<RelationFeature> iterator = self.getAllRelations().iterator(); iterator.hasNext();) {
            OneWayRelationMember relation = (OneWayRelationMember)iterator.next();

            if (relation.getMemberType() == MemberType.MAPPED && relation.getBinding().isIdentical(relationFeature)) {
                return true;
            }
        }
        return false;
    }

    public static OneWayRelationMember createRelationBinding(TransferObjectType self, RelationFeature relationFeature) {
    	checkLoaded(self);
    	checkLoaded(relationFeature);

    	OneWayRelationMember rel = createOneWayRelation(self, relationFeature.getTarget());

        rel.setName(relationFeature.getName());
        rel.setLower(relationFeature.getLower());
        rel.setUpper(relationFeature.getUpper());
        rel.setMemberType(MemberType.MAPPED);
        rel.setBinding(relationFeature);
        rel.setGetterExpression("");
        rel.setDefaultExpression("");
        rel.setRangeExpression("");

        self.getRelations().add(rel);

        return rel;
    }

    public static boolean hasOperationBinding(TransferObjectType self, Operation operation) {
    	checkLoaded(self);
    	checkLoaded(operation);

    	for (Iterator<Operation> iterator = self.getOperations().iterator(); iterator.hasNext();) {
            Operation op = (Operation)iterator.next();

            if (op.getOperationType() == OperationType.MAPPED && op.getBinding().equals(operation.getName())) {
                return true;
            }
        }
        return false;
    }

    public static Operation createOperationBinding(TransferObjectType self, Operation operation) {
    	checkLoaded(self);
    	checkLoaded(operation);

    	Operation op = createOperation(self, null);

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

        self.getOperations().add(op);

        return op;
    }

    public static TransferObjectType addTransferObjectType(EntityType self, Namespace ns) {
    	checkLoaded(self);
    	checkLoaded(ns);
    	
    	TransferObjectType trObj = createTransferObject(ns);
        Mapping mapping = StructureFactory.eINSTANCE.createMapping();

        ns.getElements().add(trObj);
        trObj.setName(trObj.getUniqueName(self.getName()));

        mapping.setTarget(self);
        trObj.setMapping(mapping);

        for (Iterator<DataFeature> iterator = self.getAllAttributes().iterator(); iterator.hasNext();) {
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

    	if (self instanceof Mapping) {
            TransferObjectType owner = (TransferObjectType)self.eContainer();
            EcoreUtil.remove(self);
            purifyTransferObject(owner);
        } else if (self instanceof Access) {
            deleteAccess((Access)self);
        } else if (self instanceof RelationFeature) {
            deleteRelation((RelationFeature)self);
        } else {
            EcoreUtil.remove(self);
        }

        return true;
    }

    // deletes the class and all of the references that designate the class
    public static Boolean deleteClass(Class self) {
    	checkLoaded(self);

    	EList<Class> superClasses = self.getAllSuperClasses();

        for (DataFeature attr: new UniqueEList<>(self.getAttributes())) {
            deleteAttribute(attr);
        }

        for (RelationFeature relation: new UniqueEList<>(self.getRelations())) {
            deleteRelation(relation);
        }

        for (EObject obj : getAllInstancesOf(self, StructurePackage.eINSTANCE.getEClassifier("ClassReference"))) {
            ClassReference reference = (ClassReference)obj;

            if (reference.getTarget().isIdentical(self)) {
                deleteReference(reference);
            }
        }

        for (Class superClass : superClasses) {
            purifyTransferObject((TransferObjectType)superClass);
        }

        EcoreUtil.remove(self);

        return true;
    }

    public static Boolean setEntityAbstract(EntityType self, Boolean value) {
    	checkLoaded(self);

    	self.setAbstract(value);

        if (value) {
            self.setCreateable(false);

            EList<EObject> relations = getAllInstancesOf(self, StructurePackage.eINSTANCE.getEClassifier("ReferenceTypedElement"));
            Iterator<EObject> iter = relations.iterator();

            while (iter.hasNext()) {
                ReferenceTypedElement reference = (ReferenceTypedElement)iter.next();
                TransferObjectType trObj = (TransferObjectType)reference.getTarget();

                if (trObj.isMapped()) {
                    EntityType entity = (EntityType)trObj.getMapping().getTarget();

                    if (entity.isAbstract()) {
                        if (reference instanceof RelationFeature) ((RelationFeature)reference).setCreateable(false);
                    }
                }
            }
        }

        return value;
    }

    // deletes the package recursively with all classes within the package
    public static Boolean deletePackage(Package self) {
    	checkLoaded(self);

    	UniqueEList<NamespaceElement> elements = new UniqueEList<>();
        elements.addAll(self.getElements());

        Iterator<NamespaceElement> iter = elements.iterator();

        while (iter.hasNext()) {
            NamespaceElement element = (NamespaceElement)iter.next();

            if (element instanceof Package) {
                deletePackage((Package)element);
            } else if (element instanceof Class) {
                deleteClass((Class)element);
            } else if (element instanceof Measure) {
                deleteMeasure((Measure)element);
            }
            /*
               else if (element instanceof UnboundOperation) {
                deleteUnboundOperation((UnboundOperation)element);
            }
            */
        }

        EcoreUtil.remove(self);

        return true;
    }

    public static DataField setDefaultIcon(DataField self) {
    	checkLoaded(self);
    	
    	if (self.getDataFeature().getMember().getDataType() instanceof StringType) {
            self.setIconName("format-size");
        } else if (self.getDataFeature().getMember().getDataType() instanceof NumericType) {
            self.setIconName("numeric");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimestampType) {
            self.setIconName("calendar-clock");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimeType) {
            self.setIconName("clock-digital");
        } else if (self.getDataFeature().getMember().getDataType() instanceof DateType) {
            self.setIconName("calendar-blank");
        } else if (self.getDataFeature().getMember().getDataType() instanceof PasswordType) {
            self.setIconName("form-textbox-password");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BooleanType) {
            self.setIconName("toggle-switch");
        } else if (self.getDataFeature().getMember().getDataType() instanceof EnumerationType) {
            self.setIconName("format-list-numbered");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BinaryType) {
            self.setIconName("file-document-outline");
        }

        return self;
    }

    public static DataColumn setDefaultIcon(DataColumn self) {
    	checkLoaded(self);
    	
    	if (self.getDataFeature().getMember().getDataType() instanceof StringType) {
            self.setIconName("format-size");
        } else if (self.getDataFeature().getMember().getDataType() instanceof NumericType) {
            self.setIconName("numeric");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimestampType) {
            self.setIconName("calendar-clock");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimeType) {
            self.setIconName("clock-digital");
        } else if (self.getDataFeature().getMember().getDataType() instanceof DateType) {
            self.setIconName("calendar-blank");
        } else if (self.getDataFeature().getMember().getDataType() instanceof PasswordType) {
            self.setIconName("form-textbox-password");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BooleanType) {
            self.setIconName("toggle-switch");
        } else if (self.getDataFeature().getMember().getDataType() instanceof EnumerationType) {
            self.setIconName("format-list-numbered");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BinaryType) {
            self.setIconName("file-document-outline");
        }

        return self;
    }

    public static DataFilter setDefaultIcon(DataFilter self) {
    	checkLoaded(self);
    	
    	if (self.getDataFeature().getMember().getDataType() instanceof StringType) {
            self.setIconName("format-size");
        } else if (self.getDataFeature().getMember().getDataType() instanceof NumericType) {
            self.setIconName("numeric");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimestampType) {
            self.setIconName("calendar-clock");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimeType) {
            self.setIconName("clock-digital");
        } else if (self.getDataFeature().getMember().getDataType() instanceof DateType) {
            self.setIconName("calendar-blank");
        } else if (self.getDataFeature().getMember().getDataType() instanceof PasswordType) {
            self.setIconName("form-textbox-password");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BooleanType) {
            self.setIconName("toggle-switch");
        } else if (self.getDataFeature().getMember().getDataType() instanceof EnumerationType) {
            self.setIconName("format-list-numbered");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BinaryType) {
            self.setIconName("file-document-outline");
        }

        return self;
    }

    public static DataFilter setDefaultFilterOperationType(DataFilter self) {
    	checkLoaded(self);
    	
    	if (self.getDataFeature().getMember().getDataType() instanceof StringType) {
            self.setDefaultOperation(FilterOperationType.LIKE);
        } else if (self.getDataFeature().getMember().getDataType() instanceof NumericType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimestampType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimeType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof DateType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof PasswordType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof BooleanType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof EnumerationType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        } else if (self.getDataFeature().getMember().getDataType() instanceof BinaryType) {
            self.setDefaultOperation(FilterOperationType.EQUAL);
        }

        return self;
    }

    public static List<NamedElement> getMissingElementsFromView(TransferObjectType self) {
    	checkLoaded(self);
    	
    	EList<NamedElement> result = new UniqueEList<>();
        for (DataFeature attr : self.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (!self.getView().includesFeature(attr)) {
                    result.add(attr);
                }
            }
        }
        for (RelationFeature rel : self.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (!self.getView().includesFeature(rel)) {
                    result.add(rel);
                }
            }
        }
        for (Operation op : self.getAllOperations()) {
            if (!self.getView().includesFeature(op)) {
                result.add(op);
            }
        }   	
    	return result;
    }

    public static List<NamedElement> getMissingElementsFromForm(TransferObjectType self) {
    	checkLoaded(self);
    	
    	EList<NamedElement> result = new UniqueEList<>();
        for (DataFeature attr : self.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (!self.getForm().includesFeature(attr)) {
                    result.add(attr);
                }
            }
        }
        for (RelationFeature rel : self.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (!self.getForm().includesFeature(rel)) {
                    result.add(rel);
                }
            }
        }
        for (Operation op : self.getAllOperations()) {
            if (!self.getForm().includesFeature(op)) {
                result.add(op);
            }
        }   	
    	return result;
    }

    public static boolean addFeaturesToRepresentations(TransferObjectType self) {
    	checkLoaded(self);
    	
    	for (DataFeature attr : self.getAllAttributes()) {
            if (!attr.isIsQuery()) {
                if (!self.getView().includesFeature(attr)) {
                    addDataField(self.getView(), attr);
                }

                if (!self.getForm().includesFeature(attr)) {
                    addDataField(self.getForm(), attr);
                }

                if (!self.getTable().includesFeature(attr)) {
                    addDataColumn(self.getTable(), attr);
                }

                if (!self.getTable().includesFeature(attr)) {
                    addDataFilter(self.getTable(), attr);
                }

            }
        }

        for (RelationFeature rel : self.getAllRelations()) {
            if (!rel.isIsQuery()) {
                if (!self.getView().includesFeature(rel)) {
                    addTabularReferenceField(self.getView(), rel);
                }

                if (!self.getForm().includesFeature(rel)) {
                    addTabularReferenceField(self.getForm(), rel);
                }
            }
        }

        for (Operation op : self.getAllOperations()) {
            if (!self.getView().includesFeature(op)) {
                addOperationForm(self.getView(), op);
            }
        }

        return true;
    }



    public static List<DataFeature> getTransferObjectTypeAttributes(TransferObjectType self) {
    	checkLoaded(self);
    	
    	UniqueEList<DataFeature> ret = new UniqueEList<DataFeature>();
    	for (DataFeature attr : self.getAllAttributes()) {
            if (!attr.isIsQuery()) {
            	ret.add(attr);            	
            }
        }
    	return ret;
    }

    public static List<DataFeature> getTabularSelectableAttributes(Tabular self) {
    	checkLoaded(self);
    	
    	TransferObjectType transfer = (TransferObjectType) self.getColumnsOwner();
    	return getTransferObjectTypeAttributes(transfer);
    }

    public static List<DataFeature> getTransferObjectViewSelectableAttributes(TransferObjectView self) {
    	checkLoaded(self);
    	
    	TransferObjectType transfer = (TransferObjectType) self.eContainer();
    	return getTransferObjectTypeAttributes(transfer);
    }

    
    public static DataField addDataField(Container self, DataFeatureReference attrRef) {
    	checkLoaded(self);
    	checkLoaded(attrRef);
    	
    	TransferObjectType trObj = (TransferObjectType)self.getRoot().eContainer();
        DataField dataField = UiFactory.eINSTANCE.createDataField();

        self.getComponents().add(dataField);

        if (trObj.getAttributes().contains(attrRef.getMember())) {
            dataField.setDataFeature(attrRef.getMember());
        } else {
            dataField.setDataFeature(attrRef.getMember().getInherited());
        }

        setDefaultIcon(dataField);
        dataField.setLabel(dataField.getEffectiveLabel());

        return dataField;
    }

    public static DataColumn addDataColumn(Tabular self, DataFeatureReference attrRef) {
    	checkLoaded(self);
    	checkLoaded(attrRef);

    	DataColumn dataColumn = UiFactory.eINSTANCE.createDataColumn();
        self.getColumns().add(dataColumn);

        // dataColumn.setColumnReference(UiFactory.eINSTANCE.createColumnReference());

        dataColumn.setDataFeature(attrRef.getMember());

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

    public static DataColumn addDataColumn(Tabular self, RelationFeatureReference relRef) {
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

    public static DataFilter addDataFilter(Tabular self, DataFeatureReference attrRef) {
    	checkLoaded(self);
    	checkLoaded(attrRef);

    	DataFilter dataFilter = UiFactory.eINSTANCE.createDataFilter();
        self.getFilters().add(dataFilter);

        dataFilter.setDataFeature(attrRef.getMember());
        
        setDefaultFilterOperationType(dataFilter);
        setDefaultIcon(dataFilter);
        dataFilter.setLabel(dataFilter.getEffectiveLabel());
        return dataFilter;
    }

    public String getFilterOperationTypeCaption(FilterOperationType filterOperationType) {
    	if (filterOperationType == null) {
    		return "";
    	} else {
    		return filterOperationType.getLiteral();
    	}
    }
    
    public Collection<FilterOperationType> getFilterOperationCandidates(DataFilter filter) {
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
        } else if (dataMember.getDataType() instanceof NumericType || 
        		dataMember.getDataType() instanceof TimestampType || 
        		dataMember.getDataType() instanceof TimeType ||
        		dataMember.getDataType() instanceof DateType) {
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

    public static TabularReferenceField addTabularReferenceField(Container self, RelationFeatureReference relRef) {
    	checkLoaded(self);
    	checkLoaded(relRef);
    	
    	TransferObjectType trObj = (TransferObjectType)self.getRoot().eContainer();
        TabularReferenceField tabularReferenceField = UiFactory.eINSTANCE.createTabularReferenceField();

        self.getComponents().add(tabularReferenceField);

        if (trObj.getRelations().contains(relRef.getMember())) {
            tabularReferenceField.setRelationFeature(relRef.getMember());
        } else {
            tabularReferenceField.setRelationFeature(relRef.getMember().getInherited());
        }

        tabularReferenceField.setIconName("table_rows");
        tabularReferenceField.setLabel(tabularReferenceField.getEffectiveLabel());
        tabularReferenceField.setCol(12);
        tabularReferenceField.setRepresentationComponent(relRef.getMember().isAssociation() ? "button" : "table");

        if (relRef.getMember().getUpper() != 1 && relRef.getMember().isAggregation()) {
              tabularReferenceField.setRow(4);
        }

        for (DataFeature attr : relRef.getMember().getTarget().getAllAttributes()) {
            addDataColumn(tabularReferenceField, attr);
            addDataFilter(tabularReferenceField, attr);

            /*
            DataColumn dataColumn = UiFactory.eINSTANCE.createDataColumn();
            tabularReferenceField.getColumns().add(dataColumn);

            dataColumn.setLabel(attr.getName());
            dataColumn.setDataFeature(attr.getInherited());
            */
        }

        return tabularReferenceField;
    }

    public static OperationForm addOperationForm(Container self, OperationReference opRef) {
    	checkLoaded(self);
    	checkLoaded(opRef);
    	
    	OperationForm opForm = UiFactory.eINSTANCE.createOperationForm();

        self.getComponents().add(opForm);
        opForm.setOperation(opRef.getMember().getName());

        opForm.setIconName("chevron_right");
        opForm.setLabel(opForm.getEffectiveLabel());

        return opForm;
    }

    public static OperationForm addOperationFormToActionGroup(ActionGroup self, OperationReference opRef) {
    	checkLoaded(self);
    	checkLoaded(opRef);
   	
    	OperationForm opForm = UiFactory.eINSTANCE.createOperationForm();

        self.getActions().add(opForm);
        opForm.setOperation(opRef.getMember().getName());
        opForm.setIconName("chevron_right");
        opForm.setLabel(opForm.getEffectiveLabel());

        return opForm;
    }

    public static Operation createOperation(TransferObjectType self, Class target) {
    	checkLoaded(self);
    	checkLoaded(target);
    	
    	Operation op = OperationFactory.eINSTANCE.createOperation();
        self.getOperations().add(op);

        if (target == null) {
            op.setName(op.getUniqueName("action"));
        } else {
            op.setName(op.getUniqueName("function"));

            Parameter output = OperationFactory.eINSTANCE.createParameter();
            op.setOutput(output);
            output.setName("output");
            output.setTarget(target);
            output.setLower(1);
            output.setUpper(1);
        }

        op.setBinding("");
        op.setBody("");
        op.setCustomImplementation(false);

        if (!(self instanceof EntityType)) {
            op.setOperationType(OperationType.STATIC);
        }

        op.setInherited(OperationFactory.eINSTANCE.createInheritedOperationReference());

        return op;
    }

    public static Operation overrideOperation(TransferObjectType self, InheritedOperationReference inheritedOperation) {
    	checkLoaded(self);
    	checkLoaded(inheritedOperation);

    	Operation superOperation = inheritedOperation.getMember();
        Operation operation = createOperation(self, null);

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
            operation.getOutput().setLower(superOperation.getOutput().getLower());
            operation.getOutput().setUpper(superOperation.getOutput().getUpper());
        }

        return operation;
    }

    public static DataMember createAttribute(TransferObjectType self) {
    	checkLoaded(self);
    	
    	Model model = getModel(self);
        Primitive defaultPrimitive = model.getDefaultPrimitive();

        if (defaultPrimitive == null)
            defaultPrimitive = getAllInstancesOf(self, TypePackage.eINSTANCE.getEClassifier("Primitive")).stream().map(c -> (Primitive)c).sorted(Comparator.comparing(Primitive::getFQName)).findFirst().get();

        if (defaultPrimitive == null)
            return null;

        DataMember attr = StructureFactory.eINSTANCE.createDataMember();
        self.getAttributes().add(attr);

        attr.setName(attr.getUniqueName("attribute"));
        attr.setDataType(defaultPrimitive);

        attr.setDefaultExpression("");
        attr.setGetterExpression("");

        if (self instanceof EntityType) {
            attr.setBinding(attr);
        } else {
            attr.setMemberType(MemberType.TRANSIENT);
        }

        attr.setInherited(StructureFactory.eINSTANCE.createInheritedDataFeatureReference());

        return attr;
    }

    public static DataMember createQuery(TransferObjectType self) {
    	checkLoaded(self);
    	
    	DataMember attr = createAttribute(self);

        attr.setName(attr.getUniqueName("query"));
        attr.setMemberType(MemberType.DERIVED);
        attr.setIsQuery(true);
        self.getQueries().add(attr);

        return attr;
    }

    public static OneWayRelationMember createComplexQuery(TransferObjectType self) {
    	checkLoaded(self);
    	
    	OneWayRelationMember rel = createOneWayRelation(self, self);

        rel.setName(rel.getUniqueName("query"));
        rel.setMemberType(MemberType.DERIVED);
        rel.setRelationKind(RelationKind.ASSOCIATION);
        rel.setIsQuery(true);

        self.getQueries().add(rel);

        return rel;
    }

    // deletes the operation and references to it
    public static Boolean deleteOperation(Operation self) {
    	checkLoaded(self);
    	
    	UniqueEList<EObject> eObjects = getAllInstancesOf(self, UiPackage.eINSTANCE.getEClassifier("OperationForm"));
        EcoreUtil.remove(self);

        eObjects.stream()
            .map(obj -> (OperationForm)obj)
            .filter(form -> form.getOperationReference() == null)
            .forEach(form -> EcoreUtil.remove(form));

        return true;
    }

    // deletes the attribute and references to it
    public static Boolean deleteAttribute(DataFeature self) {
    	checkLoaded(self);
    	
    	Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());
        usages.addAll(EcoreUtil.UsageCrossReferencer.find(self.getInherited(), self.eResource()));

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof DataField || use.getEObject() instanceof DataColumn || use.getEObject() instanceof DataFilter || use.getEObject() instanceof Claim) {
                EcoreUtil.remove(use.getEObject());
            }
        }

        EcoreUtil.remove(self);

        return true;
    }

    public static DataMember fixAttributeProperties(DataMember self) {
    	checkLoaded(self);
    	
    	TransferObjectType owner = (TransferObjectType)self.eContainer();

        if (self.getMemberType() == MemberType.MAPPED && !owner.isMapped()) {
            self.setMemberType(MemberType.TRANSIENT);
            self.setBinding(null);
        }

        if (self.getMemberType() == MemberType.MAPPED && self.getBinding() != null) {
            if (!owner.getMapping().getTarget().getAllAttributes().contains(self.getBinding())) {
                // || self.getDataType() != self.getBinding().getDataType()) {
                self.setBinding(null);
            }
        }

        if (self.isIsQuery()) {
            if (owner.getQueries().contains(self)) {
                owner.getQueries().remove(self);
            }
        }
        return self;
    }

    public static DataFeature purifyAttribute(DataFeature self) {
    	checkLoaded(self);
    	
    	fixAttributeProperties((DataMember)self);

        Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());
        usages.addAll(EcoreUtil.UsageCrossReferencer.find(self.getInherited(), self.eResource()));

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof DataMember) {
                DataMember dataMember = (DataMember) use.getEObject();
                if (dataMember.getBinding() != null && dataMember.getBinding().isIdentical(self)) {
                    fixAttributeProperties((DataMember) use.getEObject());
                }
            }

            if (use.getEObject() instanceof DataField) {
                DataField dataField = (DataField) use.getEObject();
                Class owner = (Class)dataField.getRoot().eContainer();

                if (!(owner.getAllAttributes().contains(self))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (owner.getAttributes().contains(self)) {
                        dataField.setDataFeature(self);
                    } else {
                        dataField.setDataFeature(self.getInherited());
                    }
                }
            }

            if (use.getEObject() instanceof DataColumn) {
                DataColumn dataColumn = (DataColumn) use.getEObject();
                Class owner = ((Tabular)dataColumn.eContainer()).getColumnsOwner();

                if (!(owner.getAllAttributes().contains(self))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (dataColumn.eContainer() instanceof TransferObjectTable && owner.getAttributes().contains(self)) {
                        dataColumn.setDataFeature(self);
                    } else {
                        dataColumn.setDataFeature(self.getInherited());
                    }
                }
            }

            if (use.getEObject() instanceof DataFilter) {
                DataFilter dataFilter = (DataFilter) use.getEObject();
                Class owner = ((Tabular)dataFilter.eContainer()).getFiltersOwner();

                if (!(owner.getAllAttributes().contains(self))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (dataFilter.eContainer() instanceof TransferObjectTable && owner.getAttributes().contains(self)) {
                    	dataFilter.setDataFeature(self);
                    } else {
                    	dataFilter.setDataFeature(self.getInherited());
                    }
                }
            }

        }

        return self;
    }

    public static RelationFeature fixRelationProperties(RelationFeature self) {
    	checkLoaded(self);
    	
    	if (!(self instanceof OneWayRelationMember)) return self;

        OneWayRelationMember relation = (OneWayRelationMember)self;
        TransferObjectType source = (TransferObjectType)self.eContainer();
        TransferObjectType target = (TransferObjectType)self.getTarget();

        if (target == null) return self;

        if (!source.isMapped()) {
            relation.setRelationKind(RelationKind.AGGREGATION);
        }

        if (!target.isMapped()) {
            relation.setMemberType(MemberType.TRANSIENT);
            relation.setRelationKind(RelationKind.AGGREGATION);
            relation.setBinding(null);
        }

        if (!source.isMapped() && relation.getMemberType() == MemberType.MAPPED) {
            relation.setMemberType(MemberType.TRANSIENT);
            relation.setRelationKind(RelationKind.AGGREGATION);
            relation.setBinding(null);
        }

        if (relation.getMemberType() == MemberType.MAPPED && relation.getBinding() != null) {
            if (!source.getMapping().getTarget().getAllRelations().contains(relation.getBinding())) {
                relation.setBinding(null);
            }
        }

        if (relation.getMemberType() == MemberType.TRANSIENT) {
            relation.setCreateable(false);
            relation.setUpdateable(false);
            relation.setDeleteable(false);
        }

        if (self.isIsQuery()) {
            if (source.getQueries().contains(self)) {
                source.getQueries().remove(self);
            }
        }
        return self;
    }

    public static RelationFeature purifyRelation(RelationFeature self) {
    	checkLoaded(self);
    	
    	fixRelationProperties(self);

        Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());
        usages.addAll(EcoreUtil.UsageCrossReferencer.find(self.getInherited(), self.eResource()));

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof OneWayRelationMember) {
                OneWayRelationMember oneWayRelationMember = (OneWayRelationMember) use.getEObject();
                if (oneWayRelationMember.getBinding() != null && oneWayRelationMember.getBinding().isIdentical(self)) {
                    fixRelationProperties((RelationFeature) use.getEObject());
                }
            }

            if (use.getEObject() instanceof TabularReferenceField) {
                TabularReferenceField referenceField = (TabularReferenceField) use.getEObject();
                Class columnsOwner = referenceField.getColumnsOwner();

                Class owner = (Class)referenceField.getRoot().eContainer();

                if (!(owner.getAllRelations().contains(self))) {
                    EcoreUtil.remove(use.getEObject());
                } else {
                    if (owner.getRelations().contains(self)) {
                        referenceField.setRelationFeature(self);
                    } else {
                        referenceField.setRelationFeature(self.getInherited());
                    }

                    UniqueEList<EObject> toRemove = new UniqueEList<>();
                    for (Column column : referenceField.getColumns()) {
                        DataColumn dataColumn = (DataColumn)column;

                        if (columnsOwner != null && !(columnsOwner.getAllAttributes().contains(dataColumn.getDataFeature().getMember()))) {
                            toRemove.add(column);
                        }
                    }

                    for (Filter filter : referenceField.getFilters()) {
                        DataFilter dataFilter = (DataFilter) filter;

                        if (columnsOwner != null && !(columnsOwner.getAllAttributes().contains(dataFilter.getDataFeature().getMember()))) {
                            toRemove.add(filter);
                        }
                    }

                    for (EObject eobj : toRemove) {
                        EcoreUtil.remove(eobj);
                    }
                }
            }
        }

        return self;
    }

    public static TransferObjectType purifyTransferObject(TransferObjectType self) {
    	checkLoaded(self);
    	
    	if (!self.isMapped()) {
            self.setCreateable(false);
            self.setUpdateable(false);
            self.setDeleteable(false);
        }

        for (DataFeature attr : self.getAllAttributes()) {
            purifyAttribute(attr);
        }

        for (RelationFeature relation : self.getAllRelations()) {
            purifyRelation(relation);
        }

        return self;
    }

    public static OneWayRelationMember createOneWayRelation(Class self, Class target) {
    	checkLoaded(self);
    	checkLoaded(target);
    	
    	OneWayRelationMember rel = StructureFactory.eINSTANCE.createOneWayRelationMember();
        rel.setTarget(target);
        self.getRelations().add(rel);

        rel.setName(getUniqueName(rel));
        rel.setDefaultExpression("");
        rel.setGetterExpression("");
        rel.setRangeExpression("");
        rel.setCreateable(false);
        rel.setUpdateable(false);
        rel.setDeleteable(false);

        if (self instanceof EntityType) {
            rel.setBinding(rel);
        } else {
            rel.setMemberType(MemberType.TRANSIENT);
            rel.setRelationKind(RelationKind.AGGREGATION);
        }

        rel.setInherited(StructureFactory.eINSTANCE.createInheritedRelationFeatureReference());

        return rel;
    }

    public static TwoWayRelationMember createTwoWayRelation(Class self, Class target) {
    	checkLoaded(self);
    	checkLoaded(target);

    	TwoWayRelationMember rel = StructureFactory.eINSTANCE.createTwoWayRelationMember();
        rel.setTarget(target);
        rel.setPrimary(true);
        self.getRelations().add(rel);

        rel.setName(getUniqueName(rel));
        rel.setDefaultExpression("");
        rel.setRangeExpression("");
        rel.setInherited(StructureFactory.eINSTANCE.createInheritedRelationFeatureReference());
        rel.setCreateable(false);
        rel.setUpdateable(false);
        rel.setDeleteable(false);

        TwoWayRelationMember relBack = StructureFactory.eINSTANCE.createTwoWayRelationMember();
        relBack.setTarget(self);
        target.getRelations().add(relBack);

        relBack.setName(getUniqueName(relBack));
        relBack.setDefaultExpression("");
        relBack.setRangeExpression("");
        relBack.setInherited(StructureFactory.eINSTANCE.createInheritedRelationFeatureReference());
        relBack.setUpper(1);
        relBack.setCreateable(false);
        relBack.setUpdateable(false);
        relBack.setDeleteable(false);

        rel.setPartner(relBack);
        relBack.setPartner(rel);

        return rel;
    }

    // deletes the relation and its partner if it exists
    public static Boolean deleteRelation(RelationFeature self) {
    	checkLoaded(self);

        Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());
        usages.addAll(EcoreUtil.UsageCrossReferencer.find(self.getInherited(), self.eResource()));

        if (self instanceof TwoWayRelationMember) {
            usages.addAll(EcoreUtil.UsageCrossReferencer.find(((TwoWayRelationMember)self).getPartner(), self.eResource()));
            usages.addAll(EcoreUtil.UsageCrossReferencer.find(((TwoWayRelationMember)self).getPartner().getInherited(), self.eResource()));
        }

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof ReferenceField) {
                EcoreUtil.remove(use.getEObject());
            }
        }

        if (self instanceof TwoWayRelationMember) {
            EcoreUtil.remove(((TwoWayRelationMember)self).getPartner());
        }

        EcoreUtil.remove(self);

        return true;
    }

    public static TwoWayRelationMember replaceOneWayRelation(OneWayRelationMember self) {
    	checkLoaded(self);

    	TwoWayRelationMember twoWayRelation = createTwoWayRelation((TransferObjectType)self.eContainer(), self.getTarget());

        twoWayRelation.setName(self.getName());
        twoWayRelation.setLower(self.getLower());
        twoWayRelation.setUpper(self.getUpper());

        twoWayRelation.setDefaultExpression(self.getDefaultExpression());
        twoWayRelation.setRangeExpression(self.getRangeExpression());

        twoWayRelation.setCreateable(self.isCreateable());
        twoWayRelation.setUpdateable(self.isUpdateable());
        twoWayRelation.setDeleteable(self.isDeleteable());

        twoWayRelation.setReverseCascadeDelete(self.isReverseCascadeDelete());

        Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof OneWayRelationMember && use.getEStructuralFeature().getName().equals("binding")) {
                ((OneWayRelationMember)use.getEObject()).setBinding(twoWayRelation);
            }

//            if (use.getEObject() instanceof MenuItemRelation && use.getEStructuralFeature().getName().equals("relationFeature")) {
//                ((MenuItemRelation)use.getEObject()).setRelationFeature(twoWayRelation);
//            }

            if (use.getEObject() instanceof ReferenceField && use.getEStructuralFeature().getName().equals("relationFeature")) {
                ((ReferenceField)use.getEObject()).setRelationFeature(twoWayRelation);
            }
        }

        deleteRelation(self);
        purifyRelation(twoWayRelation);

        return twoWayRelation;
    }

    public static OneWayRelationMember replaceTwoWayRelation(TwoWayRelationMember self) {
    	checkLoaded(self);

    	OneWayRelationMember oneWayRelation = createOneWayRelation((TransferObjectType)self.eContainer(), self.getTarget());

        oneWayRelation.setName(self.getName());
        oneWayRelation.setLower(self.getLower());
        oneWayRelation.setUpper(self.getUpper());

        oneWayRelation.setDefaultExpression(self.getDefaultExpression());
        oneWayRelation.setRangeExpression(self.getRangeExpression());

        oneWayRelation.setCreateable(self.isCreateable());
        oneWayRelation.setUpdateable(self.isUpdateable());
        oneWayRelation.setDeleteable(self.isDeleteable());

        oneWayRelation.setReverseCascadeDelete(self.isReverseCascadeDelete());

        Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());

        for (EStructuralFeature.Setting use : usages) {
            if (use.getEObject() instanceof OneWayRelationMember && use.getEStructuralFeature().getName().equals("binding")) {
                ((OneWayRelationMember)use.getEObject()).setBinding(oneWayRelation);
            }

//            if (use.getEObject() instanceof MenuItemRelation && use.getEStructuralFeature().getName().equals("relationFeature")) {
//                ((MenuItemRelation)use.getEObject()).setRelationFeature(oneWayRelation);
//            }

            if (use.getEObject() instanceof ReferenceField && use.getEStructuralFeature().getName().equals("relationFeature")) {
                ((ReferenceField)use.getEObject()).setRelationFeature(oneWayRelation);
            }
        }

        deleteRelation(self);
        purifyRelation(oneWayRelation);

        return oneWayRelation;
    }

    // deletes the unit and all of the definition terms that designate the unit
    public static Boolean deleteUnit(Unit self) {
    	checkLoaded(self);

    	EList<EObject> terms = getAllInstancesOf(self, MeasurePackage.eINSTANCE.getEClassifier("MeasureDefinitionTerm"));
        Iterator<EObject> iter = terms.iterator();

        while (iter.hasNext()) {
            MeasureDefinitionTerm term = (MeasureDefinitionTerm)iter.next();

            if (term.getUnit() != null && term.getUnit().isIdentical(self)) {
                EcoreUtil.remove(term);
            }
        }

        EcoreUtil.remove(self);

        return true;
    }

    // deletes the measure with all units within the measure
    public static Boolean deleteMeasure(Measure self) {
    	checkLoaded(self);

    	UniqueEList<Unit> units = new UniqueEList<>();
        units.addAll(self.getUnits());
        Iterator<Unit> iter = units.iterator();

        while (iter.hasNext()) {
            deleteUnit(iter.next());
           }

        EcoreUtil.remove(self);

        return true;
    }

    // returns true if there is at least one PrimitiveTypedElement referring to the Primitive
    // returns false otherwise
    public static Boolean isReferred(Primitive self) {
    	checkLoaded(self);

    	EList<EObject> references = getAllInstancesOf(self, StructurePackage.eINSTANCE.getEClassifier("PrimitiveTypedElement"));
        Iterator<EObject> iter = references.iterator();

        while (iter.hasNext()) {
            PrimitiveTypedElement reference = (PrimitiveTypedElement)iter.next();

            if (reference.getDataType() != null && reference.getDataType().isIdentical(self)) {
                return true;
            }
        }

        return false;
    }

    // returns true if there is at least one MeasuredType referring to the Unit
    // returns false otherwise
    public static Boolean isReferred(Unit self) {
    	checkLoaded(self);

    	EList<EObject> references = getAllInstancesOf(self, MeasurePackage.eINSTANCE.getEClassifier("MeasuredType"));
        Iterator<EObject> iter = references.iterator();

        while (iter.hasNext()) {
            MeasuredType reference = (MeasuredType)iter.next();

            if (reference.getStoreUnit() != null && reference.getStoreUnit().isIdentical(self)) {
                return true;
            }
        }

        return false;
    }

    // returns true if there is at least one MeasuredType referring to one of the Units of the Measure
    // returns false otherwise
    public static Boolean isReferred(Measure self) {
    	checkLoaded(self);

    	Iterator<Unit> iter = self.getUnits().iterator();

        while (iter.hasNext()) {
            if (isReferred(iter.next())) {
                return true;
            }
        }

        return false;
    }

    public static String getTooltip(PrimitiveTypedElement self) {
    	checkLoaded(self);
    	
        return self.getFQName() + " : " + self.getDataType().getDisplayLabel();
    }

    public static String getTooltip(DataMember self) {
    	checkLoaded(self);

    	return self.getFQName() + " : " + self.getDataType().getDisplayLabel()
                + ((self.getGetterExpression() != null) ? self.getGetterExpression() : "");
    }

    public static UniqueEList<TransferObjectType> getCompatibleTransferObjects(TransferObjectType self) {
    	checkLoaded(self);

    	EList<TransferObjectType> result = new UniqueEList<>();

        result.add(self);

        if (self.isMapped()) {
            for (Class cls : self.getMapping().getTarget().getSelfAndAllSubClasses()) {
                EntityType entity = (EntityType) cls;

                result.add(entity);

                Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(self, self.eResource());

                for (EStructuralFeature.Setting use : usages) {
                    if (use.getEObject() instanceof TransferObjectType) {
                        TransferObjectType obj = (TransferObjectType) use.getEObject();

                        if (obj.isMapped() && obj.getMapping().getTarget().isIdentical(entity)) {
                            result.add(obj);
                        }
                    }
                }
            }
        }

        return (UniqueEList<TransferObjectType>)result;
    }

    public static UniqueEList<TransferObjectType> getAccessibleTransferObjects(ActorType self) {
    	checkLoaded(self);

    	UniqueEList<TransferObjectType> objects = new UniqueEList<>();

        if (self.getPrincipal() != null) {
            objects.add(self.getPrincipal());
            getAccessibleTransferObjects(self.getPrincipal(), objects);
        }

        for (Access access : self.getAccesses()) {
            TransferObjectType target = (TransferObjectType)access.getTarget();
            if (!objects.contains(target)) {
                objects.add(target);
                getAccessibleTransferObjects(target, objects);
            }
        }

        return objects;
    }

    public static UniqueEList<TransferObjectType> getAccessibleTransferObjects(TransferObjectType self, UniqueEList<TransferObjectType> objects) {
    	checkLoaded(self);

    	for (RelationFeature relation : self.getAllRelations()) {
            TransferObjectType target = (TransferObjectType)relation.getTarget();
            if (!objects.contains(target)) {
                objects.add(target);
                getAccessibleTransferObjects(target, objects);
            }
        }

        for (Operation operation : self.getAllOperations()) {
            if (operation.getOutput() != null) {
                TransferObjectType target = (TransferObjectType)operation.getOutput().getTarget();
                if (!objects.contains(target)) {
                    objects.add(target);
                    getAccessibleTransferObjects(target, objects);
                }
            }
        }

        return objects;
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

    	if (self instanceof Component) {
    		Component component = (Component) self;
    		return (TransferObjectType) component.getRoot().eContainer();
    	} else if (self instanceof MenuItem) {
    		MenuItem menuItem = (MenuItem) self;
    		ActorType actorType = (ActorType) menuItem.eContainer();
    		return actorType.getPrincipal();
    	} else if (self instanceof MenuItemOperation) {
    		MenuItemOperation menuItem = (MenuItemOperation) self;
    		ActorType actorType = (ActorType) menuItem.eContainer();
    		return actorType.getPrincipal();
    	} else if (self instanceof TableOperation) {
    		TableOperation tableOperation = (TableOperation) self;
    		return (TransferObjectType) ((Component) tableOperation.eContainer()).getRoot().eContainer();
    	}    	
    	return null;
    }

    public List<DataMember> getTypedDataMembers(VisualElement self, java.lang.Class<? extends DataType> dataType) {
    	checkLoaded(self);
    	
    	DataMember dm = null; 
    	if (self instanceof DataField) {
       		DataField dataField = (DataField) self;
       		dm = dataField.getDataFeature().getMember();
    	}
    	final DataMember dmFinal = dm;

    	UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
    	TransferObjectType transfer = getOwnerTransferObject(self);
    	if (transfer != null) {    		
            elist.addAll(transfer.getAllAttributes().stream()
            		.filter(a -> dataType.isInstance(a.getDataType()))
            		.filter(a -> dmFinal == null || !a.getName().equals(dmFinal.getName()))
            		.map(a -> (DataMember) a).collect(Collectors.toList()));
    	}

        // we are only interested in row operations since table operations rely on the owner's boolean attributes which are already collected above
        if (self instanceof OperationForm operationForm && operationForm.eContainer() instanceof TableOperation tableOperation && tableOperation.isRowOperation()) {
        	Tabular tabular = (Tabular) tableOperation.eContainer();
        	if (tabular instanceof TabularReferenceField tabularReferenceField) {
        		elist.addAll(tabularReferenceField.getRelationFeature().getMember().getTarget().getAllAttributes().stream()
            			.filter(a -> dataType.isInstance(a.getDataType()))
            			.map(a -> (DataMember) a)
            			.collect(Collectors.toList())
    			);
        	}
        	
        }
        
        return elist;
    }
    
    public List<DataMember> getBooleanDataMembers(VisualElement self) {
        return getTypedDataMembers(self, BooleanType.class);
    }

    public List<DataMember> getNumericDataMembers(VisualElement self) {
        return getTypedDataMembers(self, NumericType.class);
    }

    public List<DataMember> getDateDataMembers(VisualElement self) {
        return getTypedDataMembers(self, DateType.class);
    }
    
    public List<DataMember> getTimestampDataMembers(VisualElement self) {
        return getTypedDataMembers(self, TimestampType.class);
    }

    public List<DataMember> getTimeDataMembers(VisualElement self) {
        return getTypedDataMembers(self, TimeType.class);
    }

    public DataFeature getHiddenBy(VisualElement self) {
    	checkLoaded(self);

    	if (self instanceof Component) {
    		return ((Component) self).getHiddenBy();
    	} else if (self instanceof MenuItem) {
    		return ((MenuItem) self).getHiddenBy();

    	}    	
    	return null;
    }

    public DataFeature getEnabledBy(VisualElement self) {
    	checkLoaded(self);

    	if (self instanceof Component) {
    		return ((Component) self).getEnabledBy();
    	} else if (self instanceof MenuItem) {
    		return ((MenuItem) self).getEnabledBy();

    	}    	
    	return null;
    }
    

    public List<EObject> copyContainers(List self, Container toCopy) {
    	checkLoaded(toCopy);

    	List<EObject> toIterate = new UniqueEList<>(self);
    	List<EObject> ret = new UniqueEList<>();
    	for (EObject iter : toIterate) {
    		if (iter instanceof Container) {
    			ret.add(copyContainer((Container) iter, toCopy));
    		}
    	}    	
    	return ret;    	
    }

    public Container copyContainer(Container self, Container toCopy) {
    	checkLoaded(self);
    	checkLoaded(toCopy);

    	TransferObjectType target = (TransferObjectType) self.getRoot().eContainer();

    	if ((toCopy instanceof TransferObjectView) || (toCopy instanceof TransferObjectForm)) {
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
    
    
    public DataFeatureReference getDataFeatureReferenceForType(TransferObjectType type, DataFeature dataFeatureLookingFor) {
    	checkLoaded(type);
    	checkLoaded(dataFeatureLookingFor);

    	DataFeatureReference ret = null;
   		DataFeature dataFeature = type.getAllAttributes().stream()
   				.filter(a -> a.getName().equals(dataFeatureLookingFor.getName()))
   				.findFirst().orElse(null);
        if (dataFeature != null) {
            if (type.getAttributes().contains(dataFeature)) {
                ret = dataFeature;
            } else {
                ret = dataFeature.getInherited();
            }       	
        }
        return ret;
    }

    public RelationFeatureReference getRelationFeatureReferenceForType(TransferObjectType type, RelationFeature relationFeatureLookingFor) {
    	checkLoaded(type);
    	checkLoaded(relationFeatureLookingFor);

    	RelationFeatureReference ret = null;
    	RelationFeature relationFeature = type.getAllRelations().stream(
    			).filter(a -> a.getName().equals(relationFeatureLookingFor.getName()))
    			.findFirst().orElse(null);
        if (relationFeature != null) {
            if (type.getRelations().contains(relationFeature)) {
                ret = relationFeature;
            } else {
                ret = relationFeature.getInherited();
            }       	
        }
        return ret;
    }
    
    public Tabular fixTabularColumns(Tabular tabular, TransferObjectType type) {
    	checkLoaded(tabular);
    	checkLoaded(type);

    	List<Column> columnsToRemove = new ArrayList<>();
   		for (Column column : tabular.getColumns()) {
   			DataColumn dataColumn = (DataColumn) column;
   			DataFeatureReference dataFeatureReference = 
   					getDataFeatureReferenceForType(type, dataColumn.getDataFeature().getMember());
   			if (dataFeatureReference == null) {
   				columnsToRemove.add(dataColumn);
   			} else {
   				dataColumn.setDataFeature(dataFeatureReference);
   			}
   		}
		EcoreUtil.removeAll(columnsToRemove);
		return tabular;
    }

    public Tabular fixTabularFilters(Tabular tabular, TransferObjectType type) {
    	checkLoaded(tabular);
    	checkLoaded(type);

    	List<Filter> filtersToRemove = new ArrayList<>();
   		for (Filter filter : tabular.getFilters()) {
   			DataFilter dataFilter = (DataFilter) filter;
   			DataFeatureReference dataFeatureReference = 
   					getDataFeatureReferenceForType(type, dataFilter.getDataFeature().getMember());
   			if (dataFeatureReference == null) {
   				filtersToRemove.add(dataFilter);
   			} else {
   				dataFilter.setDataFeature(dataFeatureReference);
   			}
   		}
		EcoreUtil.removeAll(filtersToRemove);
		return tabular;
    }

    public void fixReferences(Component component, TransferObjectType type) {
    	checkLoaded(component);
    	checkLoaded(type);
    	
    	if (component.getHiddenBy() != null) {
    		    		component.setHiddenBy(type.getAllAttributes().stream()
    				.filter(a -> a.getName().equals(component.getHiddenBy().getName())).findFirst().orElse(null));
    	}
       	if (component.getEnabledBy() != null) {
    		component.setEnabledBy(type.getAllAttributes().stream()
    				.filter(a -> a.getName().equals(component.getEnabledBy().getName())).findFirst().orElse(null));
    	}    	
       	
       	if (component instanceof SwitchView) {
       		for (Group tab : ((SwitchView) component).getTabs()) {
       			fixReferences(tab, type);
       		}
       	}
       	if (component instanceof DataField) {
       		DataField dataField = (DataField) component;
       		DataFeatureReference dataFeatureReference = 
       				getDataFeatureReferenceForType(type, dataField.getDataFeature().getMember());
            dataField.setDataFeature(dataFeatureReference);
       	}
       	if (component instanceof ReferenceField) {
       		ReferenceField referenceField = (ReferenceField) component;
       		RelationFeatureReference relationFeatureReference = 
       				getRelationFeatureReferenceForType(type, referenceField.getRelationFeature().getMember());
        	referenceField.setRelationFeature(relationFeatureReference);
       	}
       	if (component instanceof ActionGroup) {
       		ActionGroup actionGroup = (ActionGroup) component;
    		for (OperationForm comp : actionGroup.getActions()) {
    			fixReferences(comp, type);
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
       		fixTabularColumns(tabular, (TransferObjectType) tabular.getRelationFeature().getMember().getTarget());
       		fixTabularFilters(tabular, (TransferObjectType) tabular.getRelationFeature().getMember().getTarget());
       	}
    }
        
    public List<DataMember> getAvailableDataFieldMembers(DataField self) {
    	checkLoaded(self);

    	UniqueEList<DataMember> elist = new UniqueEList<DataMember>();
    	TransferObjectType transfer = getOwnerTransferObject(self);
    	if (transfer != null) {
            elist.addAll(transfer.getAllAttributes().stream()
            		.map(a -> (DataMember) a).collect(Collectors.toList()));    		
    	}
        return elist;    	
    }

    public List<RelationFeature> getAvailableTabularReferenceFieldMembers(TabularReferenceField self) {    	
    	checkLoaded(self);

    	UniqueEList<RelationFeature> elist = new UniqueEList<RelationFeature>();

    	TransferObjectType transfer = getOwnerTransferObject(self);
    	if (transfer != null) {
        	elist.addAll(transfer.getAllRelations().stream()
            		.collect(Collectors.toList()));    		
    	}

        return elist;	
    }
    
    public List<Operation> getAvailableOperationFormMembers(OperationForm self) {
    	checkLoaded(self);

    	UniqueEList<Operation> elist = new UniqueEList<Operation>();
    	TransferObjectType transfer = getOwnerTransferObject(self);
    	if (transfer != null) {
            elist.addAll(transfer.getAllOperations().stream()
            		.collect(Collectors.toList()));    		
    	}
    	
        return elist;	
    }

    public List<Container> getAvaliableActionContainers(PerformableAction self) {
    	checkLoaded(self);

    	UniqueEList<Container> elist = new UniqueEList<Container>();
        
    	if (self instanceof Component) {
    		Component component = (Component) self;
            elist.addAll(getAllInstancesOf(component, UiPackage.eINSTANCE.getEClassifier("Container"))
    		.stream().map(v -> (Container) v)
    		.filter(g -> g.getRoot() == component.getRoot())
    		.toList());
    	}

        return elist;
    }

    public EntityType getEntityType(Class clazz) {
    	EntityType entityType = null;
    	if (clazz instanceof EntityType) {
        	entityType = (EntityType) clazz;
    	} else if (clazz.isMapped()) {
    		entityType = ((TransferObjectType) clazz).getMappedEntity();
    	}
    	return entityType;
    }
    
    public boolean isEntityAssignable(Class base, Class test) {
    	checkLoaded(test);
    	checkLoaded(base);

    	EntityType baseE = getEntityType(base);
    	EntityType testE = getEntityType(test);

    	return testE != null && baseE != null && testE.getSelfAndAllSubClasses().contains(baseE);    		
    }
    
    
    public List<Access> getAvaliableStaticCreateAccess(ReferenceTypedElement self) {
    	checkLoaded(self);

    	UniqueEList<Access> elist = new UniqueEList<Access>();
        
        if (self.getTarget().isMapped()) {
	        elist.addAll(getAllInstancesOf(self, AccesspointPackage.eINSTANCE.getEClassifier("Access"))
			.stream().map(v -> (Access) v)
			.filter(a -> a.getTarget().isMapped())
			.filter(a -> a.isCreateAllowed())
			.filter(a -> isEntityAssignable(self.getTarget(), a.getTarget()))
			.toList());
        }

        return elist;
    }

    public hu.blackbelt.judo.meta.esm.structure.Class sortClassFeatures(hu.blackbelt.judo.meta.esm.structure.Class clazz) {
    	checkLoaded(clazz);

    	EsmUtils.sortClassFeatures(clazz);
    	return clazz;
    }

    private void collectAllDescendants(MenuItem menuItem, List<MenuItemGroup> collection) {
    	checkLoaded(menuItem);

    	if (menuItem instanceof MenuItemGroup) {
    		MenuItemGroup mg = (MenuItemGroup) menuItem;
    		collection.add(mg);
    		for (MenuItem mi : mg.getMenuItems()) {
    			collectAllDescendants(mi, collection);
    		}
    	}
    }

    private List<MenuItemGroup> getAllDescendantsGroup(MenuItem menuItem) {
    	checkLoaded(menuItem);

    	List<MenuItemGroup> ret = new UniqueEList<MenuItemGroup>();
    	collectAllDescendants(menuItem, ret);
    	return ret;
    }

    public List<MenuItemGroup> getSelectableMenuItemGroups(MenuItem menuItem) {
    	checkLoaded(menuItem);

    	// Original acceleo: aql:self.eContainer().oclAsType(accesspoint::ActorType).menuItems->filter(ui::MenuItemGroup)->sortedBy(i | i.getEffectiveLabel())->prepend(null)
    	List<MenuItemGroup> descendants = getAllDescendantsGroup(menuItem);
    		
    	@SuppressWarnings({ "unchecked", "rawtypes" })
		EList<MenuItemGroup> ret = new BasicEList(((ActorType) menuItem.eContainer()).getMenuItems().stream()
    		.filter(m -> m instanceof MenuItemGroup)
    		.filter(m -> !descendants.contains(m))
    		.sorted(Comparator.comparing(MenuItem::getEffectiveLabel)).collect(Collectors.toList()));
    	return ret;    	    	
    }
    
    
    public List<Access> getSelectableOutputNavigationAccesses(OperationForm operationForm) {
    	checkLoaded(operationForm);

    	List<Access> ret = new UniqueEList<>();
    	ret.add(null);
    	TransferObjectType outputType = operationForm.getOperationReference().getMember().getOutputType();
    	if (outputType == null) {
    		return ret;
    	}

    	ret.addAll(getAllInstancesOf(operationForm, AccesspointPackage.eINSTANCE.getEClassifier("Access"))
			.stream().map(v -> (Access) v)
			.filter(a -> a.getTarget().isMapped())
			.filter(a -> isEntityAssignable(outputType, a.getTarget()))
			.toList());

    	return ret;    	    	
    }

    public List<Access> getSelectableMenuItemOperationAccesses(MenuItemOperation menuItemOperation) {
    	checkLoaded(menuItemOperation);

    	List<Access> ret = new UniqueEList<>();
    	ret.add(null);
    	ret.addAll(getAllInstancesOf(getModel(menuItemOperation), AccesspointPackage.eINSTANCE.getEClassifier("Access"))
			.stream().map(v -> (Access) v)
			.filter(a -> a.getUpper() > 0)
			.filter(a -> a.getTarget() instanceof TransferObjectType).toList());
    	return ret;    	    	
    }

    public List<TransferObjectType> getSelectableMenuItemOperationTransferObjects(MenuItemOperation menuItemOperation) {
    	checkLoaded(menuItemOperation);
    	List<TransferObjectType> ret = new UniqueEList<>();

    	if (menuItemOperation.getTargetAccess() != null) {
        	ret.add((TransferObjectType) menuItemOperation.getTargetAccess().getTarget());
    	} else {
        	ret.addAll(getAllInstancesOf(getModel(menuItemOperation), StructurePackage.eINSTANCE.getEClassifier("TransferObjectType")).stream().map(t -> (TransferObjectType) t).toList());
    		
    	}       	
    	return ret;    	    	
    }

    
    public List<Operation> getSelectableMenuItemOperations(MenuItemOperation menuItemOperation) {
    	checkLoaded(menuItemOperation);

      	List<Operation> ret = new UniqueEList<>();
      	
      	if (menuItemOperation.getTargetTransferObjectType() == null) {
      		return ret;
      	}
      	
      	if (menuItemOperation.getTargetAccess() != null) {
          	ret.addAll(menuItemOperation.getTargetTransferObjectType().getAllOperations().stream()
    			.filter(o -> o.getOperationType() == OperationType.INSTANCE).toList()); 
      	} else {
      		ret.addAll(menuItemOperation.getTargetTransferObjectType().getAllOperations().stream()
          		.filter(o -> o.getOperationType() == OperationType.STATIC).toList());
      	}
      	return ret;
    }

    public boolean updateOperartionMenuItemOperationName(MenuItemOperation menuItemOperation, Operation operation) {
    	menuItemOperation.getOperationForm().setName(operation.getName());
    	menuItemOperation.getOperationForm().setOperation(operation.getName());
    	return true;
    }
    
    public static TableOperation operationToTableOperation(OperationReference opRef, boolean isBulk) {
    	checkLoaded(opRef);

    	TableOperation tabOp = UiFactory.eINSTANCE.createTableOperation();
    	tabOp.setIsBulk(isBulk);
    	tabOp.setOperation(opRef.getMember());
    	
    	OperationForm opForm = UiFactory.eINSTANCE.createOperationForm();
        opForm.setOperation(opRef.getMember().getName());
        opForm.setName(opRef.getMember().getName() + (isBulk ? "Bulk" : ""));

        opForm.setIconName("chevron_right");
        opForm.setLabel(opForm.getEffectiveLabel());
        
        tabOp.setName(opRef.getMember().getName() + "TableOperation" + (isBulk ? "Bulk" : ""));
        tabOp.setLabel(opRef.getMember().getDisplayLabel() + (isBulk ? " (BULK)" : ""));

    	tabOp.setOperationForm(opForm);
 
        return tabOp;
    }

    public static TableOperation addOperationFormToTableActions(Tabular self, OperationReference opRef, boolean isBulk) {
    	checkLoaded(self);
    	checkLoaded(opRef);

    	TableOperation tableOp = operationToTableOperation(opRef, isBulk);
        self.getTableOperations().add(tableOp);
        return tableOp;
    }

    
    public static List<Operation> availableOperationsForTable(Tabular self) {
    	checkLoaded(self);

    	List<Operation> ret = new UniqueEList<>();
       	Set<Operation> existingOps = self.getTableOperations().stream()
       			.filter(f -> !f.isIsBulk())
       			.map(f -> f.getOperationForm().getOperationReference().getMember()).collect(Collectors.toSet());

       	TransferObjectType owner = (TransferObjectType) self.getRoot().eContainer();

       	if (self instanceof TransferObjectTable) {
           	ret.addAll(owner.getAllOperations().stream()
           			.filter(o -> o.getOperationType() == OperationType.STATIC)
           			.filter(o -> !existingOps.contains(o)).collect(Collectors.toSet()));       		           	
       	}
       	if (self instanceof TabularReferenceField) {

           	ret.addAll(owner.getAllOperations().stream()
           			.filter(o -> o.getOperationType() != OperationType.ABSTRACT)
           			.filter(o -> o.getOperationType() != OperationType.INITIALIZER)
           			.filter(o -> !existingOps.contains(o)).collect(Collectors.toSet()));       		

       	}
       	return ret;           	
    }


    public static List<Operation> availableBulkOperationsForTable(Tabular self) {
    	checkLoaded(self);

    	List<Operation> ret = new UniqueEList<>();
       	Set<Operation> existingOps = self.getTableOperations().stream()
       			.filter(f -> f.isIsBulk())
       			.map(f -> f.getOperationForm().getOperationReference().getMember()).collect(Collectors.toSet());

       	TransferObjectType owner = (TransferObjectType) self.getRoot().eContainer();
       	if (self instanceof TransferObjectTable) {
           	ret.addAll(self.getColumnsOwner().getAllOperations().stream()
           			.filter(o -> o.getOperationType() == OperationType.INSTANCE || o.getOperationType() == OperationType.MAPPED)
           			.filter(o -> o.getInput() == null && o.getOutput() == null)
           			.filter(o -> !existingOps.contains(o)).collect(Collectors.toSet()));       		
       	}
       	if (self instanceof TabularReferenceField) {
           	ret.addAll(self.getColumnsOwner().getAllOperations().stream()
           			.filter(o -> o.getOperationType() == OperationType.INSTANCE || o.getOperationType() == OperationType.MAPPED)
           			.filter(o -> o.getInput() == null && o.getOutput() == null)
           			.filter(o -> !existingOps.contains(o)).collect(Collectors.toSet()));       		

       	}
       	return ret;           	
    }


    public static TableOperation addOperationFormToTableRowActions(Tabular self, OperationReference opRef) {
    	checkLoaded(self);
    	checkLoaded(opRef);

    	TableOperation tableOp = operationToTableOperation(opRef, false);
        self.getRowOperations().add(tableOp);
        return tableOp;
    }

    
    public static List<Operation> availableOperationsForTableRow(Tabular self) {
    	checkLoaded(self);

    	List<Operation> ret = new UniqueEList<>();
       	Set<Operation> existingOps = self.getRowOperations().stream().map(f -> f.getOperationForm().getOperationReference().getMember()).collect(Collectors.toSet());
       	if (self instanceof TransferObjectTable) {
           	ret.addAll(self.getColumnsOwner().getAllOperations().stream()
           			.filter(o -> o.getOperationType() == OperationType.INSTANCE || o.getOperationType() == OperationType.MAPPED)
           			.filter(o -> !existingOps.contains(o)).collect(Collectors.toSet()));       		
       	}
       	if (self instanceof TabularReferenceField) {
           	ret.addAll(self.getColumnsOwner().getAllOperations().stream()
           			.filter(o -> o.getOperationType() == OperationType.INSTANCE || o.getOperationType() == OperationType.MAPPED)
           			.filter(o -> !existingOps.contains(o)).collect(Collectors.toSet()));       		
       	}       	
       	return ret;           	
    }
    
    public static Boolean isOperationBulk(OperationForm self) {
    	checkLoaded(self);

    	TableOperation tableOperation = (TableOperation) self.eContainer();       	
       	return tableOperation.isIsBulk();
    }

    public static List<DataFeature> getAvailableConditionAttributes(OperationForm self) {
    	checkLoaded(self);

    	List<DataFeature> ret = new UniqueEList<>();
       	
       	TableOperation tableOperation = (TableOperation) self.eContainer();
       	
       	OperationReference opRef =  self.getOperationReference();
       	if (tableOperation.isIsBulk() || opRef == null) {
       		return ret;
       	}
       	TransferObjectType trnasfer = (TransferObjectType) opRef.getMember().eContainer();
       	
       	ret.addAll(trnasfer.getAllAttributes().stream().filter(a -> (a.getDataType() instanceof BooleanType)).collect(Collectors.toList()));
       	
       	return ret;
    }
    
    public static boolean copyColumns(Tabular self) {
    	checkLoaded(self);

    	if (self instanceof TabularReferenceField) {
    		TabularReferenceField tabularReferenceField = (TabularReferenceField) self;

        	List<String> existingColumns = tabularReferenceField.getColumns().stream().map(c -> c.getName()).toList();

    		TransferObjectType transferObjectType = (TransferObjectType) tabularReferenceField.getRelationFeature().getMember().getTarget();
    		if (transferObjectType.getTable() != null) {
    			List<Column> columns = transferObjectType.getTable().getColumns().stream()
    					.filter(c -> !existingColumns.contains(c.getName()))
    					.toList();

    			for (Column col : columns) {
    				tabularReferenceField.getColumns().add(EcoreUtil.copy(col));
    			}    			
    		}
    	}
    	
    	return true;
    }

    public static boolean copyFilters(Tabular self) {
    	checkLoaded(self);

    	if (self instanceof TabularReferenceField) {
    		TabularReferenceField tabularReferenceField = (TabularReferenceField) self;

        	List<String> existingFilters = tabularReferenceField.getFilters().stream().map(c -> c.getName()).toList();

    		TransferObjectType transferObjectType = (TransferObjectType) tabularReferenceField.getRelationFeature().getMember().getTarget();
    		if (transferObjectType.getTable() != null) {
    			List<Filter> filters = transferObjectType.getTable().getFilters().stream()
    					.filter(c -> !existingFilters.contains(c.getName()))
    					.toList();

    			for (Filter col : filters) {
    				tabularReferenceField.getFilters().add(EcoreUtil.copy(col));
    			}    			
    		}
    	}
    	
    	return true;
    }

    public List<String> getRepresentationTypes(TabularReferenceField self) {
    	checkLoaded(self);

    	List<String> ret = new UniqueEList<>();
       	ret.add("table");
   		if (self.getRelationFeature().getMember().isAssociation() && self.getRoot() instanceof TransferObjectView) {
   			ret.add("button");
   		}
       	if (self.getRelationFeature().getMember().getUpper() == -1) {
       		ret.add("tag");
       		ret.add("card");
       	}
       	return ret;
    }
    
    public List<String> getRepresentationTypes(TransferObjectTable self) {
    	checkLoaded(self);

    	List<String> ret = new UniqueEList<>();
       	ret.add("table");
   		ret.add("card");
       	return ret;
    }
    
}
