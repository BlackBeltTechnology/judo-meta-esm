package hu.blackbelt.judo.meta.esm.designer;

import java.util.*;
import java.util.stream.*;

import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.util.*;
import org.eclipse.emf.common.util.*;

import org.eclipse.sirius.diagram.*;

import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.data.*;
import hu.blackbelt.judo.meta.esm.measure.*;
import hu.blackbelt.judo.meta.esm.namespace.*;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.facade.*;
import hu.blackbelt.judo.meta.esm.accesspoint.*;

import org.eclipse.sirius.common.ui.tools.api.util.EclipseUIUtil;
import org.eclipse.sirius.diagram.ui.tools.api.editor.*;

/**
 * The services class used by VSM.
 */

public class Services {
	
	public static Object print(EObject self, Object s) {
		if (s != null) {
			System.out.println(s.toString());
		} else {
			System.out.println("null");
		}
		
		return s;
    }

    public static Model getModel(EObject self) {
    	return (Model)EcoreUtil.getRootContainer(self);
    }
    
    public static EList<EObject> getAllInstancesOf(EObject self, EClassifier classifier) {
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
    
    public static String getUniqueName(NamedElement self, String namePrefix) {
    	int number = 1;
    	Optional<EObject> collidingEObject;
    	String name;
    	
    	do {
    		String candidate = namePrefix + (number == 1 ? "" : ("_" + number));
    		name = candidate;
    		number = number + 1;

    		collidingEObject = self.eContainer().eContents().stream()
    								.filter(eobj -> eobj instanceof NamedElement && candidate.equals( ((NamedElement) eobj).getName() ))
    								.findAny();

    	} while (collidingEObject.isPresent());
    	
    	return name;
    }

    public static String getUniqueName(NamedElement self) {
    	String namePrefix = self.eClass().getName().substring(0, 1).toLowerCase() + self.eClass().getName().substring(1);

    	return getUniqueName(self, namePrefix);
    }
    
    public static String getUniqueName(ReferenceTypedElement self) {
    	String namePrefix = self.getTarget().getName().substring(0, 1).toLowerCase() + self.getTarget().getName().substring(1);

    	return getUniqueName(self, namePrefix);
    }

    public static String getUniqueName(TransferRelation self) {
    	String namePrefix = self.getTarget().getName().substring(0, 1).toLowerCase() + self.getTarget().getName().substring(1);

    	return getUniqueName(self, namePrefix);
    }

    public static String getUniqueName(EntityType self) {
    	String namePrefix = self.eClass().getName();

    	return getUniqueName(self, namePrefix);
    }

    public static String getUniqueName(StaticNavigation self) {
    	String namePrefix = self.eClass().getName();

    	return getUniqueName(self, namePrefix);
    }

    public static String getUniqueName(ExposedGraph self) {
    	String namePrefix = self.getTarget().getName().substring(0, 1).toLowerCase() + self.getTarget().getName().substring(1);

    	return getUniqueName(self, namePrefix);
    }

    public static String getFQName(NamedElement self) {
		String separator = "::";

		if (self instanceof BoundOperation ||
    		self instanceof AttributeFeature ||
    		self instanceof RelationFeature ||
    		self instanceof TransferAttribute ||
    		self instanceof TransferRelation)
    	{
    		separator = ".";
    	}
    	
		if (self.eContainer() != null) {
			return getFQName((NamedElement)self.eContainer()) + separator + self.getName();
		} else {
			return self.getName();
		}
    }

    public static boolean isUniqueName(NamedElement self) {
    	if (self.eContainer() == null) {
    		return true;
    				
    	}
    	
		return self.eContainer().eContents().stream()
				.filter(eobj -> eobj instanceof NamedElement && self.getName().equals( ((NamedElement) eobj).getName() ))
				.count() == 1;
    }

    public static boolean isUniqueNameInEntity(NamedElement self, EntityType entity) {
    	UniqueEList<EObject> elements = new UniqueEList<>();

		elements.addAll(getAllAttributes(entity));
		elements.addAll(getAllRelations(entity));
		
		return elements.stream()
				.filter(eobj -> eobj instanceof NamedElement && self.getName().equals( ((NamedElement) eobj).getName() ))
				.count() == 1;
    }
    
    public static boolean isUniqueNameInTransferObject(NamedElement self, TransferObjectType trObject) {
    	UniqueEList<EObject> elements = new UniqueEList<>();
    	
    	if (getFQName((NamedElement)self.eContainer()).equals(getFQName(trObject))) {
    		return isUniqueName(self);
    	}
    	
    	if (self instanceof TransferAttribute) {
    		elements.addAll(getMixinAttributes(trObject));    		
    	} else {
    		elements.addAll(getAllAttributes(trObject));    		
    	}

    	if (self instanceof TransferRelation) {
        	elements.addAll(getMixinRelations(trObject));
    	} else {
        	elements.addAll(getAllRelations(trObject));
    	}

    	if (self instanceof BoundOperation) {
    		elements.addAll(getMixinOperations(trObject));
    	} else {
    		elements.addAll(getAllOperations(trObject));
    	}
		
		return elements.stream()
				.filter(eobj -> eobj instanceof NamedElement && self.getName().equals( ((NamedElement) eobj).getName() ))
				.count() == 1;
    }

    public static boolean isOverrideInTransferObject(NamedElement self, TransferObjectType trObject) {
    	if (getFQName((NamedElement)self.eContainer()).equals(getFQName(trObject))) {
    		return false;
    	}

    	if (self instanceof TransferAttribute) {
    		return trObject.getAttributes().stream()
    				.filter(eobj -> eobj instanceof NamedElement && self.getName().equals( ((NamedElement) eobj).getName() ))
    				.count() > 0;
    	}

    	if (self instanceof TransferRelation) {
    		return trObject.getRelations().stream()
    				.filter(eobj -> eobj instanceof NamedElement && self.getName().equals( ((NamedElement) eobj).getName() ))
    				.count() > 0;
    	}

    	if (self instanceof BoundOperation) {
    		return trObject.getOperations().stream()
    				.filter(eobj -> eobj instanceof NamedElement && self.getName().equals( ((NamedElement) eobj).getName() ))
    				.count() > 0;
    	}
    	
    	return false;
    }

    public static boolean isVisible(TwoWayEndpoint self) {
    	if (self.isPrimary() == self.getPartner().isPrimary()) {
    		self.setPrimary(true);
    		self.getPartner().setPrimary(false);
    	}
    	
    	return self.isPrimary();
    }
    
    public static DDiagram getActiveDiagram() {
		DDiagramEditor editor = (DDiagramEditor)(EclipseUIUtil.getActiveEditor());
		return (DDiagram)(editor.getRepresentation());
	}

    // ******
    public static boolean isLayerActive(DDiagram self, String name) {
    	return self.getActivatedTransientLayers().stream().anyMatch(l -> l.getName().equals(name));    	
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

    public static boolean isMapped(TransferObjectType self) {
    	return self.getEntityType() != null;
    }
    
    public static boolean isBound(TransferAttribute self) {
    	return isMapped((TransferObjectType)self.eContainer()) && self.getPrimitiveTypedElement() != null;
    }
    
    public static boolean isBound(TransferRelation self) {
    	return isMapped((TransferObjectType)self.eContainer()) && self.getReferenceTypedElement() != null && isMapped(self.getTarget());
    }
        
    public static boolean hasElement(AccessPoint self, UnboundOperation operation) {
		return self.eContents().stream()
				.anyMatch(eobj -> eobj instanceof ExposedService && getFQName(operation).equals( getFQName( ((ExposedService) eobj).getOperation()) ));
    }

    public static TransferAttribute synchronize(TransferAttribute self) {
		// self.setName(self.getPrimitiveTypedElement().getName());
		self.setDataType(self.getPrimitiveTypedElement().getDataType());

		if (self.getPrimitiveTypedElement() instanceof AttributeFeature) {
			self.setRequired(((AttributeFeature)self.getPrimitiveTypedElement()).isRequired());
		}

		return self;
    }

    public static TransferRelation synchronize(TransferRelation self) {
		//self.setName(self.getReferenceTypedElement().getName());
    	self.setLower(self.getReferenceTypedElement().getLower());
    	self.setUpper(self.getReferenceTypedElement().getUpper());
		
		if (self.getReferenceTypedElement() instanceof OneWayEndpoint) {
			self.setEmbedded(((OneWayEndpoint) self.getReferenceTypedElement()).isContainment());
		} else {
			self.setEmbedded(false);						
		}

		/*
		if (self.getReferenceTypedElement().getTarget() != null) {
			self.setTarget(self.getReferenceTypedElement().getTarget().getDefaultTransferObjectType());
		}
		*/

		return self;
    }

    public static ExposedGraph synchronize(ExposedGraph self) {
    	self.setLower(self.getStaticNavigation().getLower());
    	self.setUpper(self.getStaticNavigation().getUpper());
		
		return self;
    }
    
    public static Namespace buildTransferObjectTypes(Namespace originPackage, Namespace targetPackage) {
    	UniqueEList<TransferObjectType> trObjectList = new UniqueEList<>();
    	
    	copyPackageStructure(originPackage, targetPackage);
    	createTransferObjectTypes(originPackage, targetPackage, trObjectList);
    	linkTransferObjectTypes(trObjectList);
    	
    	return originPackage;
    }

    public static UniqueEList<TransferObjectType> linkTransferObjectTypes(UniqueEList<TransferObjectType> trObjectList) {
    	Iterator<TransferObjectType> iter = trObjectList.iterator();
    	
    	while (iter.hasNext()) {
    		TransferObjectType trObject = iter.next();
    		
    		Iterator<RelationFeature> relIter = getAllRelations(trObject.getEntityType()).iterator();
        	while (relIter.hasNext()) {
        		RelationFeature relation = relIter.next();
        		TransferObjectType target = trObjectList.stream().filter(t -> getFQName(t.getEntityType()).equals(getFQName(relation.getTarget()))).findFirst().get();
        		
        		TransferRelation trRelation = FacadeFactory.eINSTANCE.createTransferRelation();
        		trObject.getRelations().add(trRelation);
        		trRelation.setName(relation.getName());
        		trRelation.setTarget(target);
        		trRelation.setReferenceTypedElement(relation);
        		synchronize(trRelation);
        	}
    	}
    	
    	return trObjectList;
    }

    public static Namespace createTransferObjectTypes(Namespace originPackage, Namespace targetPackage, UniqueEList<TransferObjectType> trObjectList) {
    	Iterator<NamespaceElement> iter = originPackage.getElements().iterator();
    	
    	while (iter.hasNext()) {
    		NamespaceElement element = iter.next();

    		if (element instanceof EntityType) {
    			EntityType entity = (EntityType)element;

    			TransferObjectType trObject = FacadeFactory.eINSTANCE.createTransferObjectType();
    			trObjectList.add(trObject);
    			
    			targetPackage.getElements().add(trObject);

    			trObject.setName(getUniqueName(trObject, entity.getName() + "_TransferObject"));
    			trObject.setEntityType(entity);
    			
    			Iterator<AttributeFeature> attrIter = getAllAttributes(entity).iterator();

    	    	while (attrIter.hasNext()) {
        			AttributeFeature attr = attrIter.next();
        			
        			TransferAttribute trAttr = FacadeFactory.eINSTANCE.createTransferAttribute();
        			trObject.getAttributes().add(trAttr);
        			
        			trAttr.setName(attr.getName());
        			trAttr.setPrimitiveTypedElement(attr);
        			
        			synchronize(trAttr);
    	    	}
    		}

    		if (element instanceof Package) {
    			Optional<NamespaceElement> targetSubPackage = targetPackage.getElements().stream()
    					.filter(e -> e instanceof Package && e.getName().equals(element.getName()))
    					.findFirst();
    			
    			if (targetSubPackage.isPresent()) {
    				createTransferObjectTypes((Namespace)element, (Namespace)targetSubPackage.get(), trObjectList);
    			}
    		}
    	}
    		
    	return originPackage;
    }
    
	public static Namespace copyPackageStructure(Namespace originPackage, Namespace targetPackage) {
    	Iterator<NamespaceElement> iter = originPackage.getElements().iterator();
    	UniqueEList<NamespaceElement> newPackages = new UniqueEList<>();
    	
    	while (iter.hasNext()) {
    		NamespaceElement element = iter.next();
    		
    		if (element instanceof Package) {
    			Package currentPackage = (Package)element;
    			Optional<NamespaceElement> newPackage = targetPackage.getElements().stream().filter(e -> e instanceof Package && e.getName().equals(currentPackage.getName())).findFirst();
    			
    			if (!newPackage.isPresent()) {
    				newPackage = Optional.of(NamespaceFactory.eINSTANCE.createPackage());
    				newPackage.get().setName(currentPackage.getName());
    				newPackages.add(newPackage.get());
    			}
    			
				copyPackageStructure(currentPackage, (Package)newPackage.get());
    		}
       	}
    	
		targetPackage.getElements().addAll(newPackages);

		return originPackage;
	}

	
	public static Boolean deleteEntityType(EntityType entity) {
		EList<EObject> references = getAllInstancesOf(entity, DataPackage.eINSTANCE.getEClassifier("ReferenceTypedElement"));
    	Iterator<EObject> iter = references.iterator();
		
    	while (iter.hasNext()) {
    		ReferenceTypedElement reference = (ReferenceTypedElement)iter.next();
    		
    		if (getFQName(reference.getTarget()).equals(getFQName(entity))) {
    			EcoreUtil.delete(reference);
    		}
    	}
    	
    	EcoreUtil.delete(entity);
    	
		return true;
	}

	public static Boolean deleteTransferObjectType(TransferObjectType trObject) {
		EList<EObject> references = getAllInstancesOf(trObject, FacadePackage.eINSTANCE.getEClassifier("TransferRelation"));
    	Iterator<EObject> iterTransferRelation = references.iterator();
		
    	while (iterTransferRelation.hasNext()) {
    		TransferRelation reference = (TransferRelation)iterTransferRelation.next();
    		
    		if (getFQName(reference.getTarget()).equals(getFQName(trObject))) {
    			EcoreUtil.delete(reference);
    		}
    	}
    	
		EList<EObject> exposedGraphs = getAllInstancesOf(trObject, AccesspointPackage.eINSTANCE.getEClassifier("ExposedGraph"));
    	Iterator<EObject> iterExposedGraph = exposedGraphs.iterator();
		
    	while (iterExposedGraph.hasNext()) {
    		ExposedGraph exposedGraph = (ExposedGraph)iterExposedGraph.next();
    		
    		if (getFQName(exposedGraph.getTarget()).equals(getFQName(trObject))) {
    			EcoreUtil.delete(exposedGraph);
    		}
    	}

    	EcoreUtil.delete(trObject);
    	
		return true;
	}

	public static Boolean deletePackage(Package self) {
		UniqueEList<NamespaceElement> elements = new UniqueEList<>();
		elements.addAll(self.getElements());
		
    	Iterator<NamespaceElement> iter = elements.iterator();

    	while (iter.hasNext()) {
    		NamespaceElement element = (NamespaceElement)iter.next();
    		
    		if (element instanceof Package) {
    			deletePackage((Package)element);
    		} else if (element instanceof EntityType) {
    			deleteEntityType((EntityType)element);
    		} else if (element instanceof TransferObjectType) {
    			deleteTransferObjectType((TransferObjectType)element);
    		}
    	}

    	EcoreUtil.delete(self);

		return true;
	}
    
    
    public static String getLabel(EObject self) {
    	return self.toString();
    }

    public static String getLabel(NamedElement self) {
    	return self.getName();
    }

    public static String getLabel(DataType self) {
    	String tmp;
       
    	if (self instanceof MeasuredType) {
    		tmp = self.getName() + " [" + ((MeasuredType)self).getStoreUnit().getSymbol() + "]";
    	} else {
    		tmp = self.getName();
    	}
       
    	return tmp;
     }

    public static String getTooltip(Attribute self) {
    	return getFQName(self) + " : " + getLabel(self.getDataType());
    }
    
    public static String getTooltip(DataProperty self) {
    	return getFQName(self) + " : " + getLabel(self.getDataType())
    			+ ((self.getGetterExpression() != null && self.getGetterExpression().getExpression() != null) ? "\ngetter:" + self.getGetterExpression().getExpression() : "")
    			+ ((self.getSetterExpression() != null && self.getSetterExpression().getExpression() != null) ? "\nsetter:" + self.getSetterExpression().getExpression() : "");
    }

    public static String getTooltip(PrimitiveTypedElement self) {
    	if (self instanceof Attribute) {
    		return getTooltip((Attribute)self);
    	}

    	if (self instanceof DataProperty) {
    		return getTooltip((DataProperty)self);
    	}
    	
    	return null;
    }

    public static String getTooltip(AttributeFeature self) {
    	return getTooltip((PrimitiveTypedElement)self);
    }
        
    public static String getTooltip(TransferAttribute self) {
    	if (self.getPrimitiveTypedElement() != null) {
    		return getTooltip(self.getPrimitiveTypedElement());
    	} else {
    		return "";
    	}
    }

    public static String getLabel(PrimitiveTypedElement self) {
    	String tmp = self.getName() + " : ";
    	
    	if (self.getDataType() !=  null) {
    		tmp += getLabel(self.getDataType());
    	}
    	
    	return  tmp;
    }

    public static String getLabel(TransferAttribute self) {
    	return self.getName() + " : " + getLabel(self.getDataType());
    }

    public static String getLabel(StaticNavigation self) {
    	String tmp = self.getName() + " " + getCardinalityLabel(self) + " : ";
    	
    	if (self.getTarget() != null) {
    		tmp += self.getTarget().getName();
    	}
    	
    	return tmp;
    }
    
    public static String getLabel(Parameter self) {
    	String tmp = self.getName();

    	if (self.getType() != null) {
    		tmp = tmp + " : " + self.getType().getName();
    		tmp = tmp + getCardinalityLabel(self);
    	}
    	
    	return tmp;
    }
    
    public static String getParametersLabel(Operation self) {
    	String tmp = "(";

    	if (self.getInput() != null && self.getInput().getType() != null) {
    		tmp = tmp + self.getInput().getType().getName();
    		tmp = tmp + getCardinalityLabel(self.getInput());
    	}

    	tmp = tmp + ")";

    	if (self.getOutput() != null && self.getOutput().getType() != null) {
    		tmp = tmp + " : " + self.getOutput().getType().getName();
    		tmp = tmp + getCardinalityLabel(self.getOutput());
    	}

    	return tmp;    	
    }
    
    public static String getLabel(Operation self) {
    	return self.getName() + getParametersLabel(self);
    }

    public static String getLabel(ExposedService self) {
    	return getFQName(self.getOperation()) + getParametersLabel(self.getOperation());
    }

    public static String getCardinalityLabel(Cardinality self) {
    	String tmp = "[" + self.getLower() + "..";
    	
    	if (self.getUpper() == -1) {
    		tmp += "*";
    	} else {
    		tmp += self.getUpper();
    	}
 
    	tmp += "] ";
    	
    	return tmp;
    }
    
    public static String getLabel(RelationFeature self) {
    	return self.getName() + " " + getCardinalityLabel(self);
    }

    public static String getLabel(TransferRelation self) {
    	return self.getName() + " " + getCardinalityLabel(self)  + " : " + self.getTarget().getName();
    }

    public static String getRoleLabel(TransferRelation self) {
    	return self.getName() + " " + getCardinalityLabel(self);
    }

    public static String getLabel(ExposedGraph self) {
    	return self.getName() + " " + getCardinalityLabel(self);
    }

    public static EList<TransferAttribute> getAllAttributes(TransferObjectType self) {
    	UniqueEList<TransferAttribute> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getAttributes());
    	
    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllAttributes(trObject));
    	}
    	
    	return tmp;
    }

    public static EList<TransferObjectType> getAllMixins(TransferObjectType self) {
    	UniqueEList<TransferObjectType> tmp = new UniqueEList<>();

    	tmp.addAll(self.getMixins());

    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllMixins(trObject));
    	}
    	
    	return tmp;
    }
    
    public static EList<TransferAttribute> getMixinAttributes(TransferObjectType self) {
    	UniqueEList<TransferAttribute> tmp = new UniqueEList<>();
    	
    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllAttributes(trObject));
    	}
    	
    	return tmp;
    }
    
    public static EList<TransferRelation> getAllRelations(TransferObjectType self) {
    	UniqueEList<TransferRelation> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getRelations());
    	
    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllRelations(trObject));
    	}
    	
    	return tmp;
    }

    public static EList<TransferRelation> getMixinRelations(TransferObjectType self) {
    	UniqueEList<TransferRelation> tmp = new UniqueEList<>();
    	
    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllRelations(trObject));
    	}
    	
    	return tmp;
    }

    public static EList<BoundOperation> getAllOperations(TransferObjectType self) {
    	UniqueEList<BoundOperation> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getOperations());
    	
    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllOperations(trObject));
    	}
    	
    	return tmp;
    }

    public static EList<BoundOperation> getMixinOperations(TransferObjectType self) {
    	UniqueEList<BoundOperation> tmp = new UniqueEList<>();
    	
    	for (TransferObjectType trObject : self.getMixins()) {
        	tmp.addAll(getAllOperations(trObject));
    	}
    	
    	return tmp;
    }
    
    // aql:self.getAllInstancesOf(data::StaticNavigation)->concat(self.eContainer().entityType.getAllRelations())
    public static EList<ReferenceTypedElement> getCandidateReferenceTypedElements(TransferRelation self) {
    	TransferObjectType trObject = (TransferObjectType)self.eContainer();
    	UniqueEList<ReferenceTypedElement> result = new UniqueEList<>();
    	
    	result.addAll(getAllInstancesOf(self, DataPackage.eINSTANCE.getEClassifier("StaticNavigation")).stream().map(e -> (ReferenceTypedElement)e).collect(Collectors.toCollection(UniqueEList::new)));
    	if (trObject.getEntityType() != null) {
    		result.addAll(getAllRelations(trObject.getEntityType()));
    	}
    	
    	return result;
    }
    
    // aql:self.getAllInstancesOf(data::StaticData)->concat(self.eContainer().entityType.getAllAttributes())
    public static EList<PrimitiveTypedElement> getCandidatePrimitiveTypedElements(TransferAttribute self) {
    	TransferObjectType trObject = (TransferObjectType)self.eContainer();
    	UniqueEList<PrimitiveTypedElement> result = new UniqueEList<>();
    	
    	result.addAll(getAllInstancesOf(self, DataPackage.eINSTANCE.getEClassifier("StaticData")).stream().map(e -> (PrimitiveTypedElement)e).collect(Collectors.toCollection(UniqueEList::new)));
    	if (trObject.getEntityType() != null) {
    		result.addAll(getAllAttributes(trObject.getEntityType()));
    	}
    	
    	return result;
    }

    /***********/
    
    public static EList<AttributeFeature> getAllAttributes(EntityType self) {
    	UniqueEList<AttributeFeature> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getAttributes());
    	
    	for (EntityType entity : self.getSuperEntityTypes()) {
        	tmp.addAll(getAllAttributes(entity));
    	}
    	
    	return tmp;
    }

    public static EList<AttributeFeature> getInheritedAttributes(EntityType self) {
    	UniqueEList<AttributeFeature> tmp = new UniqueEList<>();
    	
    	for (EntityType entity : self.getSuperEntityTypes()) {
        	tmp.addAll(getAllAttributes(entity));
    	}
    	
    	return tmp;
    }

    public static EList<RelationFeature> getAllRelations(EntityType self) {
    	UniqueEList<RelationFeature> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getRelations());
    	
    	for (EntityType entity : self.getSuperEntityTypes()) {
        	tmp.addAll(getAllRelations(entity));
    	}
    	
    	return tmp;
    }

    public static EList<RelationFeature> getInheritedRelations(EntityType self) {
    	UniqueEList<RelationFeature> tmp = new UniqueEList<>();
    	
    	for (EntityType entity : self.getSuperEntityTypes()) {
        	tmp.addAll(getAllRelations(entity));
    	}
    	
    	return tmp;
    }

    public static EList<EntityType> getAllTargets(EntityType self) {
    	UniqueEList<EntityType> tmp = new UniqueEList<>();
    	
    	getAllRelations(self).stream().map(r -> r.getTarget()).forEach(tmp::add);
    	
    	return tmp;
    }
    
    public static EList<EntityType> getAllSupertypes(EntityType self) {
    	UniqueEList<EntityType> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getSuperEntityTypes());
    	
    	for (EntityType entity : self.getSuperEntityTypes()) {
        	tmp.addAll(getAllSupertypes(entity));
    	}
    	
    	return tmp;
    }

    public static EList<EntityType> getTypeAndAllSupertypes(EntityType self) {
    	UniqueEList<EntityType> tmp = new UniqueEList<>();
    	
    	tmp.add(self);
    	tmp.addAll(getAllSupertypes(self));
    	
    	return tmp;
    }
    
    public static EList<EntityType> getSubtypes(EntityType self) {
    	return getAllInstancesOf(self, DataPackage.eINSTANCE.getEClassifier("EntityType")).stream()
					.map(e -> (EntityType)e)
					.filter(e -> e.getSuperEntityTypes().stream()
								.anyMatch(f -> getFQName(f).equals(getFQName(self))))
					.collect(Collectors.toCollection(UniqueEList::new));
    }
    
    public static EList<EntityType> getAllSubtypes(EntityType self) {
    	UniqueEList<EntityType> tmp = new UniqueEList<>();

    	tmp.addAll(getSubtypes(self));
    	
    	for (EntityType entity : getSubtypes(self)) {
        	tmp.addAll(getAllSubtypes(entity));
    	}
    	
    	return tmp;
    }

    public static EList<EntityType> getTypeAndAllSubtypes(EntityType self) {
    	UniqueEList<EntityType> tmp = new UniqueEList<>();
    	
    	tmp.add(self);
    	tmp.addAll(getAllSubtypes(self));
    	
    	return tmp;
    }
}
