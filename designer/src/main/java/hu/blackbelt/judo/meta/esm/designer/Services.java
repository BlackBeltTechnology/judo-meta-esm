package hu.blackbelt.judo.meta.esm.designer;

import java.util.*;
import java.util.stream.*;

import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.util.*;
import org.eclipse.emf.common.util.*;

import org.eclipse.sirius.diagram.*;

import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.measure.*;
import hu.blackbelt.judo.meta.esm.namespace.*;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.operation.*;

import org.eclipse.sirius.common.ui.tools.api.util.EclipseUIUtil;
import org.eclipse.sirius.diagram.ui.tools.api.editor.*;

import org.eclipse.sirius.diagram.DDiagram;
import org.eclipse.sirius.diagram.description.AdditionalLayer;

/**
 * The services class used by VSM.
 */

public class Services {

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
		if (obj == null || !(obj instanceof DDiagramElement)) {
			return null;
		}
		
		return ((DDiagramElement)obj).getDiagramElementMapping().getName();
	}

	// deletes the diagram
	public static boolean deleteDiagram(DSemanticDiagram self) {
		EcoreUtil.delete(self);
		
		return true;
	}
	
	///////////////////
	//
	// Label providers
	//
	//////////////////

	// returns the label of the element
	// for debug purpose only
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

    public static String getLabel(PrimitiveTypedElement self) {
    	String tmp = self.getName() + " : ";

    	if (self.getDataType() !=  null) {
    		tmp += getLabel(self.getDataType());
    	}
    	
    	return  tmp;
    }
    
    /*
    public static String getLabel(ReferenceTypedElement self) {
    	return self.getName() + " " + getCardinalityLabel(self);
    }
    */

    public  static String getCRUDLabel(RelationFeature self) {
    	String tmp = "";
    	
    	if (self.isCreateable()) tmp += "C";
    	if (self.isUpdateable()) tmp += "U";
    	if (self.isDeleteable()) tmp += "D";
    	
    	if (tmp.length() > 0 ) tmp = "{" + tmp + "} "; 
    	
    	return tmp;
    }
    
    public static String getLabel(RelationFeature self) {
    	String tmp = getCRUDLabel(self) + self.getName() + " : " + self.getTarget().getName() + " " + getCardinalityLabel(self);

    	if (self.isReverseCascadeDelete()) {
    		tmp = "!" + tmp;
    	}

    	return tmp;
    }

    public static String getLineLabel(RelationFeature self) {
    	return getCardinalityLabel(self) + System.lineSeparator() + self.getName() + System.lineSeparator() + getCRUDLabel(self);
    }

    public static String getLabel(Parameter self) {
    	String tmp = self.getName();

    	if (self.getTarget() != null) {
    		tmp = tmp + " : " + self.getTarget().getName();
    		tmp = tmp + getCardinalityLabel(self);
    	}
    	
    	return tmp;
    }
    
    // aql:if self.oclIsTypeOf(measure::MeasuredType) then self.oclAsType(measure::MeasuredType).storeUnit.eContainer().oclAsType(measure::Measure).name + ' in ' + self.oclAsType(measure::MeasuredType).storeUnit.name + ' (' + self.oclAsType(measure::MeasuredType).storeUnit.symbol + ')' else self.eClass().name endif
    public static String getFlatPrimitiveDetail(FlatPrimitiveType self) {
    	String tmp = "";
    	
    	if (self instanceof MeasuredType) {
    		MeasuredType measuredType = (MeasuredType)self;
    		Measure measure = (Measure)measuredType.eContainer();

    		tmp = tmp + measure.getName() + " in " + measuredType.getStoreUnit().getName() + " (" + measuredType.getStoreUnit().getSymbol() + ")";
    	} else if (self instanceof TimestampType) {
    		TimestampType timestampType = (TimestampType)self;
    		
    		tmp = tmp + timestampType.eClass().getName() + " (" + timestampType.getBaseUnit().getName() + ")";
    	} else {
    		tmp = tmp + self.eClass().getName();
    	}
    	
    	return tmp;
    }
        
    public static String getParametersLabel(Operation self) {
    	String tmp = "(";

    	if (self.getInput() != null && self.getInput().getTarget() != null) {
    		tmp = tmp + self.getInput().getTarget().getName();
    		tmp = tmp + getCardinalityLabel(self.getInput());
    	}

    	tmp = tmp + ")";

    	if (self.getOutput() != null && self.getOutput().getTarget() != null) {
    		tmp = tmp + " : " + self.getOutput().getTarget().getName();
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
    
    
	///////////////////
	//
	// Model queries
	//
	//////////////////

    
	// returns the root model element
    public static Model getModel(EObject self) {
    	return (Model)EcoreUtil.getRootContainer(self);
    }
    
    // returns all model element of a given type
    // parameter self is needed just for convention 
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
    
    // returns a unique name staring with the namePrefix
    // in case of no collision it returns namePrefix
    // in case of collision it returns namePrefix appended with an underscore and a number
    public static String getUniqueName(NamedElement self, String namePrefix) {
    	int number = 1;
    	Optional<EObject> collidingEObject;
    	String name;
    	
    	do {
    		String candidate = namePrefix + (number == 1 ? "" : ("_" + number));
    		name = candidate;
    		number = number + 1;

    		collidingEObject = self.eContainer().eContents().stream()
    								.filter(eobj -> eobj instanceof NamedElement && candidate.equalsIgnoreCase( ((NamedElement) eobj).getName() ))
    								.findAny();

    	} while (collidingEObject.isPresent());
    	
    	return name;
    }

    
    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    // the first character is lower case
    public static String getUniqueName(NamedElement self) {
    	String namePrefix = self.eClass().getName().substring(0, 1).toLowerCase() + self.eClass().getName().substring(1);

    	return getUniqueName(self, namePrefix);
    }
    
    // returns a unique name staring with the target name
    // in case of no collision it returns the target name
    // in case of collision it returns the target name appended with an underscore and a number
    // the first character is lower case
    public static String getUniqueName(ReferenceTypedElement self) {
    	String namePrefix = self.getTarget().getName().substring(0, 1).toLowerCase() + self.getTarget().getName().substring(1);

    	return getUniqueName(self, namePrefix);
    }

    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    public static String getUniqueName(Class self) {
    	String namePrefix = self.eClass().getName();

    	return getUniqueName(self, namePrefix);
    }

    // returns a unique name staring with the metaclass name
    // in case of no collision it returns the metaclass name
    // in case of collision it returns the metaclass name appended with an underscore and a number
    public static String getUniqueName(AccessPoint self) {
    	String namePrefix = self.eClass().getName();

    	return getUniqueName(self, namePrefix);
    }

    // returns the fully qualified name of the element
    // the fully qualified name starts with the model name
    // the separator character is '::'
    // in case of bound operation, data feature and relation feature the last separator is '.'
    public static String getFQName(NamedElement self) {
		String separator = "::";

		if (self instanceof BoundOperation ||
	    	self instanceof DataFeature ||
	    	self instanceof RelationFeature)
    	{
    		separator = ".";
    	}
    	
		if (self instanceof Unit ||
		    self instanceof EnumerationMember)
    	{
    		separator = "#";
    	}

		if (self.eContainer() != null) {
			return getFQName((NamedElement)self.eContainer()) + separator + self.getName();
		} else {
			return self.getName();
		}
    }

    // returns true if the name is unique in its container in case insensitive manner
    // otherwise returns false
    public static boolean isUniqueName(NamedElement self) {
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
    	UniqueEList<EObject> elements = new UniqueEList<>();

		elements.addAll(getAllAttributes(cls));
		elements.addAll(getAllRelations(cls));
		
		if (cls instanceof TransferObjectType) {
			elements.addAll(getAllOperations((TransferObjectType)cls));
		}
		
		return elements.stream()
				.filter(eobj -> eobj instanceof NamedElement && self.getName().equalsIgnoreCase( ((NamedElement) eobj).getName() ))
				.count() == 1;
    }

    // returns true if the relation member should be visible on diagrams, because only one side of the two way reference pair shall be visible
    // otherwise returns false
    public static boolean isVisible(TwoWayRelationMember self) {
    	if (self.isPrimary() == self.getPartner().isPrimary()) {
    		self.setPrimary(true);
    		self.getPartner().setPrimary(false);
    	}
    	
    	return self.isPrimary();
    }
    
    
    
    // ******
    public static DDiagram getActiveDiagram() {
		DDiagramEditor editor = (DDiagramEditor)(EclipseUIUtil.getActiveEditor());
		return (DDiagram)(editor.getRepresentation());
	}
    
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
    
    
    /*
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
	*/

    // returns true if the transfer object type is mapped
    // otherwise returns false
    // note that an entity is always a mapped transfer object type 
    public static boolean isMapped(Class self) {
    	if (self instanceof EntityType) {
    		return true;
    	}
    	
    	return ((TransferObjectType)self).getMapping() != null;
    }
    
    public static Boolean deleteReference(ClassReference self) {
    	if (self instanceof Mapping) {
    		Class owner = (Class)self.eContainer();
    		Iterator<DataFeature> iter = owner.getAttributes().iterator();
    		
        	while (iter.hasNext()) {
        		DataMember attr = (DataMember)iter.next();
        		attr.setDataMemberType(DataMemberType.ATTRIBUTE);
        	}
    	}
    	
		EcoreUtil.delete(self);
    	    	
    	return true;
    }
    
    // deletes the class and all of the references that designate the class
	public static Boolean deleteClass(Class self) {
		EList<EObject> references = getAllInstancesOf(self, StructurePackage.eINSTANCE.getEClassifier("ClassReference"));
    	Iterator<EObject> iter = references.iterator();
		
    	while (iter.hasNext()) {
    		ClassReference reference = (ClassReference)iter.next();
    		
    		if (getFQName(reference.getTarget()).equalsIgnoreCase(getFQName(self))) {
    			deleteReference(reference);
    		}
    	}

    	EcoreUtil.delete(self);
    	
		return true;
	}

	// deletes the package recursively with all classes within the package
	public static Boolean deletePackage(Package self) {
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
    		} else if (element instanceof UnboundOperation) {
    			deleteUnboundOperation((UnboundOperation)element);
    		}
    	}

    	EcoreUtil.delete(self);

		return true;
	}

    // deletes the relation and its partner if it exists
	public static Boolean deleteRelation(RelationFeature self) {
		if (self instanceof TwoWayRelationMember) {
	    	EcoreUtil.delete(((TwoWayRelationMember)self).getPartner());
		}

    	EcoreUtil.delete(self);
    	
		return true;
	}

    // deletes the operation and its exposed services if they exist
	public static Boolean deleteUnboundOperation(UnboundOperation self) {
		EList<EObject> references = getAllInstancesOf(self, AccesspointPackage.eINSTANCE.getEClassifier("ExposedService"));
    	Iterator<EObject> iter = references.iterator();
		
    	while (iter.hasNext()) {
    		ExposedService reference = (ExposedService)iter.next();
    		
    		if (getFQName(reference.getOperation()).equalsIgnoreCase(getFQName(self))) {
    			EcoreUtil.delete(reference);
    		}
    	}

    	EcoreUtil.delete(self);
    	
		return true;
	}

	// deletes the unit and all of the definition terms that designate the unit
	public static Boolean deleteUnit(Unit self) {
		System.out.println("deleteUnit");
		EList<EObject> terms = getAllInstancesOf(self, MeasurePackage.eINSTANCE.getEClassifier("MeasureDefinitionTerm"));
    	Iterator<EObject> iter = terms.iterator();
		
    	while (iter.hasNext()) {
    		MeasureDefinitionTerm term = (MeasureDefinitionTerm)iter.next();
    		
    		if (term.getUnit() != null && getFQName(term.getUnit()).equalsIgnoreCase(getFQName(self))) {
    			EcoreUtil.delete(term);
    		}
    	}

    	EcoreUtil.delete(self);
    	
		return true;
	}
	
	// deletes the measure with all units within the measure
	public static Boolean deleteMeasure(Measure self) {
		UniqueEList<Unit> units = new UniqueEList<>();
		units.addAll(self.getUnits());
		Iterator<Unit> iter = units.iterator();

    	while (iter.hasNext()) {
    		deleteUnit(iter.next());
       	}

    	EcoreUtil.delete(self);

		return true;
	}
	
	// returns true if there is at least one PrimitiveTypedElement referring to the Primitive
	// returns false otherwise
	public static Boolean isReferred(Primitive self) {
		EList<EObject> references = getAllInstancesOf(self, StructurePackage.eINSTANCE.getEClassifier("PrimitiveTypedElement"));
    	Iterator<EObject> iter = references.iterator();
		
    	while (iter.hasNext()) {
    		PrimitiveTypedElement reference = (PrimitiveTypedElement)iter.next();
    		
    		if (getFQName(reference.getDataType()).equalsIgnoreCase(getFQName(self))) {
    			return true;
    		}
    	}
    	
		return false;
	}
		
	// returns true if there is at least one MeasuredType referring to the Unit
	// returns false otherwise
	public static Boolean isReferred(Unit self) {
		EList<EObject> references = getAllInstancesOf(self, MeasurePackage.eINSTANCE.getEClassifier("MeasuredType"));
    	Iterator<EObject> iter = references.iterator();
		
    	while (iter.hasNext()) {
    		MeasuredType reference = (MeasuredType)iter.next();
    		
    		if (getFQName(reference.getStoreUnit()).equalsIgnoreCase(getFQName(self))) {
    			return true;
    		}
    	}
    	
		return false;
	}

	// returns true if there is at least one MeasuredType referring to one of the Units of the Measure
	// returns false otherwise
	public static Boolean isReferred(Measure self) {
    	Iterator<Unit> iter = self.getUnits().iterator();
		
    	while (iter.hasNext()) {
    		if (isReferred(iter.next())) {
    			return true;
    		}
    	}
    	
		return false;
	}

	public static String getTooltip(PrimitiveTypedElement self) {
    	return getFQName(self) + " : " + getLabel(self.getDataType());
    }
    
    public static String getTooltip(DataMember self) {
    	return getFQName(self) + " : " + getLabel(self.getDataType())
    			+ ((self.getGetterExpression() != null) ? self.getGetterExpression() : "");
    }


    /*
    public static EList<DataFeature> getAllAttributes(TransferObjectType self) {
    	UniqueEList<DataFeature> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getAttributes());
    	tmp.addAll(getMixinAttributes(self));
    	
    	return tmp;
    }
    
    public static EList<DataFeature> getMixinAttributes(TransferObjectType self) {
    	UniqueEList<DataFeature> tmp = new UniqueEList<>();

    	for (Class cls : self.getSuperClasses()) {
     		if (cls instanceof TransferObjectType) {
     			tmp.addAll(getAllAttributes((TransferObjectType)cls));
     		}
    	}
    	
    	return tmp;
    }
    
    public static EList<RelationFeature> getAllRelations(TransferObjectType self) {
    	UniqueEList<RelationFeature> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getRelations());
    	tmp.addAll(getMixinRelations(self));

    	return tmp;
    }

    public static EList<RelationFeature> getMixinRelations(TransferObjectType self) {
    	UniqueEList<RelationFeature> tmp = new UniqueEList<>();
    	
    	for (Class cls : self.getSuperClasses()) {
     		if (cls instanceof TransferObjectType) {
     			tmp.addAll(getAllRelations((TransferObjectType)cls));
     		}
    	}

    	return tmp;
    }
    */

    public static EList<Class> getSuperClasses(Class self) {
    	UniqueEList<Class> result = new UniqueEList<>();
    	
    	for (Generalization gen : self.getGeneralizations()) {
    		result.add(gen.getTarget());
    	}

    	return result;
    }
        
    // returns true if two operations are compatible from inheritance point of view
    // TODO: parameter checking is missing
    public static boolean isOperationCompatible(BoundOperation self, BoundOperation operation) {
    	return self.getName().equalsIgnoreCase(operation.getName());
    }
    
    // returns 
    public static EList<BoundOperation> getInheritedOperations(TransferObjectType self) {
    	UniqueEList<BoundOperation> result = new UniqueEList<>();
    	
    	for (Class cls : getSuperClasses(self)) {
    		if (cls instanceof TransferObjectType) {
    			result.addAll(getAllOperations((TransferObjectType)cls));
    		}
    	}

    	return result;
    }

    public static EList<BoundOperation> getAllOperations(TransferObjectType self) {
    	UniqueEList<BoundOperation> result = new UniqueEList<>();
    	
    	result.addAll(getVisibleInheritedOperations(self));
    	result.addAll(self.getOperations());

    	return result;
    }

    public static EList<BoundOperation> getVisibleInheritedOperations(TransferObjectType self) {
    	UniqueEList<BoundOperation> result = new UniqueEList<>();
    	
    	getInheritedOperations(self).stream()
    		.filter(inheritedOperation -> self.getOperations().stream()
    				.noneMatch(localOperation -> isOperationCompatible(inheritedOperation, localOperation)))
    		.forEach(result::add);
    	
    	return result;
    }
    
    public static EList<DataFeature> getAllAttributes(Class self) {
    	UniqueEList<DataFeature> tmp = new UniqueEList<>();

    	tmp.addAll(self.getAttributes());
    	tmp.addAll(getInheritedAttributes(self));
    	
    	return tmp;
    }

    public static EList<DataFeature> getInheritedAttributes(Class self) {
    	UniqueEList<DataFeature> tmp = new UniqueEList<>();
    	
    	for (Class cls : getSuperClasses(self)) {
        	tmp.addAll(getAllAttributes(cls));
    	}
    	
    	return tmp;
    }

    public static EList<RelationFeature> getAllRelations(Class self) {
    	UniqueEList<RelationFeature> tmp = new UniqueEList<>();
    	
    	tmp.addAll(self.getRelations());
    	tmp.addAll(getInheritedRelations(self));
    	
    	return tmp;
    }

    public static EList<RelationFeature> getInheritedRelations(Class self) {
    	UniqueEList<RelationFeature> tmp = new UniqueEList<>();
    	
    	for (Class cls : getSuperClasses(self)) {
        	tmp.addAll(getAllRelations(cls));
    	}
    	
    	return tmp;
    }
    
    // returns all supertypes of a class recursively
    public static EList<Class> getAllSupertypes(Class self) {
    	UniqueEList<Class> tmp = new UniqueEList<>();
    	
    	tmp.addAll(getSuperClasses(self));
    	
    	for (Class cls : getSuperClasses(self)) {
        	tmp.addAll(getAllSupertypes(cls));
    	}
    	
    	return tmp;
    }

    // returns self and all supertypes of a class recursively
    public static EList<Class> getSelfAndAllSupertypes(Class self) {
    	UniqueEList<Class> tmp = new UniqueEList<>();
    	
    	tmp.add(self);
    	tmp.addAll(getAllSupertypes(self));
    	
    	return tmp;
    }

    // returns all direct subtypes of a class
    public static EList<Class> getSubtypes(Class self) {
    	return getAllInstancesOf(self, StructurePackage.eINSTANCE.getEClassifier("Class")).stream()
					.map(e -> (Class)e)
					.filter(e -> getSuperClasses(e).stream()
								.anyMatch(f -> getFQName(f).equalsIgnoreCase(getFQName(self))))
					.collect(Collectors.toCollection(UniqueEList::new));
    }
    
    // returns all subtypes of a class recursively
    public static EList<Class> getAllSubtypes(Class self) {
    	UniqueEList<Class> tmp = new UniqueEList<>();

    	tmp.addAll(getSubtypes(self));
    	
    	for (Class cls : getSubtypes(self)) {
        	tmp.addAll(getAllSubtypes(cls));
    	}
    	
    	return tmp;
    }

    // returns self and all subtypes of a class recursively
    public static EList<Class> getSelfAndAllSubtypes(Class self) {
    	UniqueEList<Class> tmp = new UniqueEList<>();
    	
    	tmp.add(self);
    	tmp.addAll(getAllSubtypes(self));
    	
    	return tmp;
    }
}
