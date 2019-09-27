package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext.evlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessPointBuilder;
import static hu.blackbelt.judo.meta.esm.data.util.builder.DataBuilders.newAttributeBuilder;
import static hu.blackbelt.judo.meta.esm.data.util.builder.DataBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.data.util.builder.DataBuilders.newOneWayEndpointBuilder;
import static hu.blackbelt.judo.meta.esm.facade.util.builder.FacadeBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.psm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newTransferAttributeBuilder;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newUnmappedTransferObjectTypeBuilder;
import static org.eclipse.emf.common.util.URI.createURI;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessPoint;
import hu.blackbelt.judo.meta.esm.data.EntityType;
import hu.blackbelt.judo.meta.esm.data.NavigationProperty;
import hu.blackbelt.judo.meta.esm.data.OneWayEndpoint;
import hu.blackbelt.judo.meta.esm.data.StaticData;
import hu.blackbelt.judo.meta.esm.data.StaticNavigation;
import hu.blackbelt.judo.meta.esm.data.util.builder.EntityTypeBuilder;
import hu.blackbelt.judo.meta.esm.data.util.builder.NavigationPropertyBuilder;
import hu.blackbelt.judo.meta.esm.data.util.builder.OneWayEndpointBuilder;
import hu.blackbelt.judo.meta.esm.data.util.builder.StaticDataBuilder;
import hu.blackbelt.judo.meta.esm.data.util.builder.StaticNavigationBuilder;
import hu.blackbelt.judo.meta.esm.expression.util.builder.DataExpressionTypeBuilder;
import hu.blackbelt.judo.meta.esm.expression.util.builder.ReferenceExpressionTypeBuilder;
import hu.blackbelt.judo.meta.esm.facade.TransferAttribute;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.facade.TransferRelation;
import hu.blackbelt.judo.meta.esm.facade.UnboundOperation;
import hu.blackbelt.judo.meta.esm.facade.util.builder.TransferAttributeBuilder;
import hu.blackbelt.judo.meta.esm.facade.util.builder.TransferObjectTypeBuilder;
import hu.blackbelt.judo.meta.esm.facade.util.builder.TransferRelationBuilder;
import hu.blackbelt.judo.meta.esm.facade.util.builder.UnboundOperationBuilder;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.util.builder.CustomTypeBuilder;
import hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType;

public class EsmValidationTest {

    private static final Logger log = LoggerFactory.getLogger(EsmValidationTest.class);
    private final String createdSourceModelName = "urn:esm.judo-meta-esm";
    private ExecutionContext executionContext;
    EsmModelResourceSupport esmModelSupport;

    private EsmUtils esmUtils;

    @BeforeEach
    void setUp() {
    	
        esmModelSupport = esmModelResourceSupportBuilder()
                .uri(createURI(createdSourceModelName))
                .build();

        Log log = new Slf4jLog();

        esmUtils = new EsmUtils(esmModelSupport.getResourceSet(), false);

        // Execution context
        executionContext = executionContextBuilder()
                .log(log)
                .resourceSet(esmModelSupport.getResourceSet())
                .metaModels(ImmutableList.of())
                .modelContexts(ImmutableList.of(
                        wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESM")
                                .resource(esmModelSupport.getResource())
                                .validateModel(false)
                                .build()))
                .injectContexts(ImmutableMap.of("esmUtils", esmUtils))
                .build();
    }
    
    private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
        // run the model / metadata loading
        executionContext.load();

        // Transformation script
        executionContext.executeProgram(
                evlExecutionContextBuilder()
                        .source(new File("../model/src/main/epsilon/validations/esm.evl").toURI())
                        .expectedErrors(expectedErrors)
                        .expectedWarnings(expectedWarnings)
                        .build());

        executionContext.commit();
        executionContext.close();
    }
    

    //---------------------------//
    // namespaceElement.evl test //
    //---------------------------//
    
    @Test
    void testNamespaceElementNameNotEmpty () throws Exception {
        log.info("Testing constraint: ElementNameNotEmpty");
        StringType stringType = newStringTypeBuilder()
        		.withName("")
        		.withMaxLength(255)
        		.build();
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(stringType))
                .build();
        
        esmModelSupport.addContent(m);
        runEpsilon(ImmutableList.of("ElementNameNotEmpty|NamespaceElement name must contain "
        							    + "at least one character. Zero length name found in M"),
        		   Collections.emptyList());
    }

    @Test
    void testNamespaceElementNameContainsValidCharacters () throws Exception {
        log.info("Testing constraint: ElementNameContainsValidCharacters");
        StringType stringType = newStringTypeBuilder()
        		.withName("string$string")
        		.withMaxLength(255)
        		.build();
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(stringType))
                .build();
        esmModelSupport.addContent(m);
        runEpsilon(ImmutableList.of("ElementNameContainsValidCharacters|NamespaceElement's name can only contain "
        							    + "English letters (A-Z, a-z), digits (0-9) and underscore characters (_): string$string"), 
        		   Collections.emptyList());
    }
    
    @Test
    void testElementNameCannotContainSubsequentUnderscores () throws Exception {
        log.info("Testing constraint: ElementNameCannotContainSubsequentUnderscores");
        StringType stringType = newStringTypeBuilder()
        		.withName("__string")
        		.withMaxLength(255)
        		.build();
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(stringType))
                .build();
        esmModelSupport.addContent(m);
        runEpsilon(ImmutableList.of("ElementNameCannotContainSubsequentUnderscores|NamespaceElement's name cannot contain "
        							    + "two subsequent underscore characters: __string"),
        		   Collections.emptyList());
    }

    @Test
    void testNamespaceElementNameFirstCharacterCannotBeDigit () throws Exception {
        log.info("Testing constraint: ElementNameFirstCharacterCannotBeDigit");
        StringType stringType = newStringTypeBuilder()
        		.withName("0string")
        		.withMaxLength(255)
        		.build();
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(stringType))
                .build();
        esmModelSupport.addContent(m);
        runEpsilon(ImmutableList.of("ElementNameFirstCharacterCannotBeDigit|NamespaceElement's name must start "
        							    + "with an English letter or an underscore: 0string"),
        		   Collections.emptyList());
    }

    @Test
    void testNamespaceElementNameLastCharacterCannotBeUnderscore () throws Exception {
        log.info("Testing constraint: ElementNameLastCharacterCannotBeUnderscore");
        StringType stringType = newStringTypeBuilder()
        		.withName("string_")
        		.withMaxLength(255)
        		.build();
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(stringType))
                .build();
        esmModelSupport.addContent(m);
        runEpsilon(ImmutableList.of("ElementNameLastCharacterCannotBeUnderscore|NamespaceElement's name must end "
        								+ "with an English letter or a digit: string_"),
        		   Collections.emptyList());
    }
    
    @Test
    void testStaticNavigationNamesAreUnique() throws Exception {
        log.info("Testing critique: StaticNavigationNamesAreUnique");

        StaticNavigation staticNavigation1 = StaticNavigationBuilder.create().withName("staticNavigation")
        		.withTarget(newEntityTypeBuilder().withName("entity"))
        		.withLower(0)
        		.withUpper(-1)
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("entity").build())
        		.build();
        StaticNavigation staticNavigation2 = StaticNavigationBuilder.create().withName("staticnavigation")
        		.withTarget(newEntityTypeBuilder().withName("entity"))
        		.withLower(0)
        		.withUpper(-1)
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("entity").build())
        		.build();

        Package p1 = PackageBuilder.create().withName("pkg1").withElements(staticNavigation1).build();
        Package p2 = PackageBuilder.create().withName("pkg2").withElements(staticNavigation2).build();
        
        // withPackages -> withElements
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(p1,p2))
                .build();
        esmModelSupport.addContent(m);
        runEpsilon(Collections.emptyList(),
                   ImmutableList.of("StaticNavigationNamesAreUnique|Static navigation name is not unique: staticNavigation",
                        		    "StaticNavigationNamesAreUnique|Static navigation name is not unique: staticnavigation"));
    }
    
    @Test
    void testStaticDataNamesAreUnique() throws Exception {
        log.info("Testing critique: StaticDataNamesAreUnique");

        StaticData staticData1 = StaticDataBuilder.create()
        		.withName("staticData")
        		.withDataType(CustomTypeBuilder.create().withName("custom").build())
        		.withGetterExpression(DataExpressionTypeBuilder.create().withExpression("5").build())
        		.build();
        StaticData staticData2 = StaticDataBuilder.create()
        		.withName("StaticData")
        		.withDataType(CustomTypeBuilder.create().withName("custom").build())
        		.withGetterExpression(DataExpressionTypeBuilder.create().withExpression("5").build())
        		.build();

        Package p1 = PackageBuilder.create().withName("pkg1").withElements(staticData1).build();
        Package p2 = PackageBuilder.create().withName("pkg2").withElements(staticData2).build();
        
        // withPackages -> withElements        
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(p1,p2))
                .build();

        esmModelSupport.addContent(m);
        runEpsilon(Collections.emptyList(),
                   ImmutableList.of("StaticDataNamesAreUnique|Static data name is not unique: staticData",
                		   			"StaticDataNamesAreUnique|Static data name is not unique: StaticData"));
    }
    
    @Test
    void testUnboundOperationNamesAreUnique() throws Exception {
        log.info("Testing critique: UnboundOperationNamesAreUnique");

        UnboundOperation unboundOp1 = UnboundOperationBuilder.create()
        		.withName("unboundoperation")
        		.withBody("body")
        		.build();
        UnboundOperation unboundOp2 = UnboundOperationBuilder.create()
        		.withName("UNBOUNDOPERATION")
        		.withBody("body")
        		.build();
        
        Package p1 = PackageBuilder.create().withName("pkg1").withElements(unboundOp1).build();
        Package p2 = PackageBuilder.create().withName("pkg2").withElements(unboundOp2).build();
        
        // withPackages -> withElements
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(p1,p2))
                .build();

        esmModelSupport.addContent(m);
        runEpsilon(Collections.emptyList(),
                   ImmutableList.of("UnboundOperationNamesAreUnique|Unbound operation name is not unique: unboundoperation",
                		   			"UnboundOperationNamesAreUnique|Unbound operation name is not unique: UNBOUNDOPERATION"));
    }
    
    @Test
    void testAccessPointNamesAreUnique() throws Exception {
        log.info("Testing critique: AccessPointNamesAreUnique");

        AccessPoint accessPoint1 = newAccessPointBuilder().withName("accessPoint").build();
        AccessPoint accessPoint2 = newAccessPointBuilder().withName("AccessPoint").build();
        
        Package p1 = PackageBuilder.create().withName("pkg1").withElements(accessPoint1).build();
        Package p2 = PackageBuilder.create().withName("pkg2").withElements(accessPoint2).build();
        
        // withPackages -> withElements
        Model m = ModelBuilder.create()
        		.withName("M")
                .withElements(ImmutableList.of(p1,p2))
                .build();

        esmModelSupport.addContent(m);
        runEpsilon(Collections.emptyList(),
                   ImmutableList.of("AccessPointNamesAreUnique|Access point name is not unique: accessPoint",
                		   			"AccessPointNamesAreUnique|Access point name is not unique: AccessPoint"));
    }
    
    //-----------------------//
    // namedElement.evl test //
    //-----------------------//
    @Test
    void testNamedElementHasContainer() throws Exception {
        log.info("Testing constraint: NamedElementHasContainer");
        
        Model m = ModelBuilder.create().withName("M").build();
        Package p = PackageBuilder.create().withName("p").build();
        
        esmModelSupport.addContent(m);
        esmModelSupport.addContent(p);
        runEpsilon(ImmutableList.of("NamedElementHasContainer|Named element p has no container"), Collections.emptyList());
    }
    
    @Test
    void testNamedElementIsUniqueInItsContainer() throws Exception {
        log.info("Testing constraint: NamedElementIsUniqueInItsContainer");
        
        // withPackages -> withElements
        Model m = ModelBuilder.create().withName("M")
        		.withElements(ImmutableList.of(PackageBuilder.create().withName("p").build(),
        									   PackageBuilder.create().withName("P").build()))
        		.build();

        esmModelSupport.addContent(m);
        runEpsilon(ImmutableList.of("NamedElementIsUniqueInItsContainer|Named element P is not unique in its container",
        							"NamedElementIsUniqueInItsContainer|Named element p is not unique in its container"),
        		   Collections.emptyList());
    }

    //@Test TODO: withBinding
    void testUnmappedTransferObjectTypeHasNoRelationBinding() throws Exception {
        log.info("Testing constraint: UnmappedTransferObjectTypeHasNoRelationBinding");
        
        StaticNavigation n = StaticNavigationBuilder.create()
        		.withName("N")
        		.withLower(0)
        		.withUpper(-1)
        		.build();
        TransferRelation r = TransferRelationBuilder.create()
        		.withName("R")
        		.withLower(0)
        		.withUpper(-1)
        		//.withBinding(n)
        		.build();
        TransferObjectType t = newTransferObjectTypeBuilder()
        		.withName("T")
        		.withRelations(r)
        		.build();

        Model m = ModelBuilder.create()
        		.withName("M")
        		.withElements(t)
        		.build();
        esmModelSupport.addContent(m);
        
        runEpsilon(ImmutableList.of("UnmappedTransferObjectTypeHasNoRelationBinding|Transfer relation R of "
        								+ "unmapped transfer object T must not have binding."),
        		   Collections.emptyList());
    }
    
    //@Test TODO: withBinding, withCardinality, withNavigationProperties
    void testTargetMatchesBindingTarget() throws Exception {
        log.info("Testing constraint: TargetMatchesBindingTarget");

        OneWayEndpoint e0 = OneWayEndpointBuilder.create()
        		.withName("e1")
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        OneWayEndpoint e1 = OneWayEndpointBuilder.create()
        		.withName("e2")
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        OneWayEndpoint e2 = OneWayEndpointBuilder.create()
        		.withName("e3")
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        
        NavigationProperty n0 = NavigationPropertyBuilder.create()
        		.withName("n0")
        		//.withCardinality(newCardinalityBuilder().build())
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("self.e0").build())
        		.build();
        NavigationProperty n1 = NavigationPropertyBuilder.create()
        		.withName("n1")
        		//.withCardinality(newCardinalityBuilder().build())
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("self.e1").build())
        		.build();
        NavigationProperty n2 = NavigationPropertyBuilder.create()
        		.withName("n2")
        		//.withCardinality(newCardinalityBuilder().build())
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("self.e2").build())
        		.build();
        
        StaticNavigation staticNav1 = StaticNavigationBuilder.create()
        		.withName("staticNav1")
        		//.withCardinality(newCardinalityBuilder().build())
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("targetChild").build())
        		.build();
        StaticNavigation staticNav2 = StaticNavigationBuilder.create()
        		.withName("staticNav2")
        		//.withCardinality(newCardinalityBuilder().build())
        		.withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("friend").build())
        		.build();
        
        EntityType parent = EntityTypeBuilder.create()
        		.withName("parent")
				.withRelations(e0)
				//.withNavigationProperties(n0)
				.build();
        EntityType child = EntityTypeBuilder.create()
        		.withName("child")
				.withSuperEntityTypes(parent)
				.withRelations(ImmutableList.of(e1,e2))
				//.withNavigationProperties(ImmutableList.of(n1,n2))
				.build();
        
        EntityType targetParent = EntityTypeBuilder.create()
        		.withName("targetParent")
        		.build();
        EntityType targetChild = EntityTypeBuilder.create()
        		.withName("targetChild")
        		.withSuperEntityTypes(targetParent)
        		.build();
        EntityType friend = EntityTypeBuilder.create()
        		.withName("friend")
        		.build();
        
        e0.setTarget(targetParent);
        e1.setTarget(targetChild);
        e2.setTarget(friend);
        n0.setTarget(targetParent);
        n1.setTarget(targetChild);
        n2.setTarget(friend);
        staticNav1.setTarget(targetChild);
        staticNav2.setTarget(friend);
        
        TransferObjectType targetTransferObject = newTransferObjectTypeBuilder() 
        		.withName("TargetTransferObject")
        		.withEntityType(targetChild).build();
        
        TransferRelation transferRelation0 = TransferRelationBuilder.create()
        		.withName("TransferRelation0")
        		//.withBinding(e0)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        
        TransferRelation transferRelation1 = TransferRelationBuilder.create()
        		.withName("TransferRelation1")
        		//.withBinding(e1)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        TransferRelation transferRelation2 = TransferRelationBuilder.create()
        		.withName("TransferRelation2")
        		//.withBinding(e2)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        TransferRelation transferRelation3 = TransferRelationBuilder.create()
        		.withName("TransferRelation3")
        		//.withBinding(n0)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        TransferRelation transferRelation4 = TransferRelationBuilder.create()
        		.withName("TransferRelation4")
        		//.withBinding(n1)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        TransferRelation transferRelation5 = TransferRelationBuilder.create()
        		.withName("TransferRelation5")
        		//.withBinding(n2)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        TransferRelation transferRelation6 = TransferRelationBuilder.create()
        		.withName("TransferRelation6")
        		//.withBinding(staticNav1)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();
        TransferRelation transferRelation7 = TransferRelationBuilder.create()
        		.withName("TransferRelation7")
        		//.withBinding(staticNav2)
        		.withTarget(targetTransferObject)
        		//.withCardinality(newCardinalityBuilder().build())
        		.build();

        TransferObjectType transferObject = newTransferObjectTypeBuilder()
							.withName("TransferObject")
							.withRelations(ImmutableList.of(transferRelation0,
															transferRelation1,
															transferRelation2,
															transferRelation3,
															transferRelation4,
															transferRelation5,
															transferRelation6,
															transferRelation7))
							.withEntityType(child)
							.build();
        
        Model model = ModelBuilder.create()
        		.withName("M")
        		.withElements(ImmutableList.of(parent,
        									   child,
        									   targetParent,
        									   targetChild,
        									   friend,
        									   transferObject,
        									   targetTransferObject,
        									   staticNav1,
        									   staticNav2))
        		.build();

        esmModelSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("TargetMatchesBindingTarget|EntityType of mapped transfer object type TargetTransferObject "
        							   + "(target of transfer object relation TransferRelation2) must match "
        							   + "the target of the binding of transfer object relation TransferRelation2.",
        							"TargetMatchesBindingTarget|EntityType of mapped transfer object type TargetTransferObject "
        							   + "(target of transfer object relation TransferRelation5) must match "
        							   + "the target of the binding of transfer object relation TransferRelation5.",
        							"TargetMatchesBindingTarget|EntityType of mapped transfer object type TargetTransferObject "
        							   + "(target of transfer object relation TransferRelation7) must match "
        							   + "the target of the binding of transfer object relation TransferRelation7."),
        		   Collections.emptyList());
    }
    
    //@Test TODO: withBinding, withNavigationProperties
    void testCardinalityMatchesBindingCardinality() throws Exception {
        log.info("Testing constraint: CardinalityMatchesBindingCardinality");

        OneWayEndpoint end0 = OneWayEndpointBuilder.create()
        		.withName("end0")
        		.withLower(0)
        		.withUpper(5)
                .build();
        TransferRelation transferRelation0 = TransferRelationBuilder.create()
        		.withName("TransferRelation0")
                //.withBinding(end0)
        		.withLower(0)
        		.withUpper(5)
                .build();
        
        OneWayEndpoint end1 = OneWayEndpointBuilder.create()
        		.withName("end1")
        		.withLower(1)
        		.withUpper(1)
                .build();
        TransferRelation transferRelation1 = TransferRelationBuilder.create()
        		.withName("TransferRelation1")
                //.withBinding(end1)
        		.withLower(0)
        		.withUpper(5)
                .build();
        
        // in psm: Containment
        OneWayEndpoint oneWayEndpoint = OneWayEndpointBuilder.create()
        		.withName("onewayendpoint")
        		.withLower(2)
        		.withUpper(3)
                .build();
        
        TransferRelation transferRelation2 = TransferRelationBuilder.create()
        		.withName("TransferRelation2")
        		.withLower(2)
        		.withUpper(3)
                .build();
        
        NavigationProperty navigation = NavigationPropertyBuilder.create()
        		.withName("navigation")
        		.withLower(2)
        		.withUpper(3)
                .withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("self.containment").build())
                .build();
        
        TransferRelation transferRelation3 = TransferRelationBuilder.create()
        		.withName("TransferRelation3")
                //.withBinding(navigation)
        		.withLower(1)
        		.withUpper(1)
                .build();
        
        StaticNavigation staticNav0 = StaticNavigationBuilder.create()
        		.withName("staticNav0")
        		.withLower(2)
        		.withUpper(3)
                .withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("entity").build())
                .build();
        TransferRelation transferRelation4 = TransferRelationBuilder.create()
        		.withName("TransferRelation4")
                //.withBinding(staticNav0)
        		.withLower(2)
        		.withUpper(3)
                .build();
        
        StaticNavigation staticNav1 = StaticNavigationBuilder.create()
        		.withName("staticNav1")
        		.withLower(1)
        		.withUpper(1)
                .withGetterExpression(ReferenceExpressionTypeBuilder.create().withExpression("entity").build())
                .build();
        
        TransferRelation transferRelation5 = TransferRelationBuilder.create()
        		.withName("TransferRelation5")
                //.withBinding(staticNav1)
        		.withLower(3)
        		.withUpper(4)
                .build();

        EntityType entity = newEntityTypeBuilder().withName("entity")
                .withRelations(ImmutableList.of(end0,end1,oneWayEndpoint))
                //.withNavigationProperties(navigation)
                .build();

        TransferObjectType transferObject = TransferObjectTypeBuilder.create()
                            .withName("TransferObject")
                            .withRelations(ImmutableList.of(transferRelation0,
                                    						transferRelation1,
                                    						transferRelation2,
                                    						transferRelation3,
                                    						transferRelation4,
                                    						transferRelation5))
                            .withEntityType(entity)
                            .build();

        Model model = ModelBuilder.create().withName("M").withElements(ImmutableList.of(
                    entity,
                    transferObject,
                    staticNav0,
                    staticNav1
                ))
        		.build();

        esmModelSupport.addContent(model);
        
        runEpsilon(ImmutableList.of("CardinalityMatchesBindingCardinality|Transfer object relation TransferRelation1 and its binding must have the same cardinality.",
                					"CardinalityMatchesBindingCardinality|Transfer object relation TransferRelation3 and its binding must have the same cardinality.",
                					"CardinalityMatchesBindingCardinality|Transfer object relation TransferRelation5 and its binding must have the same cardinality."),
                   Collections.emptyList());
    }
    
    //@Test TODO: withBinding
    void testUnmappedTransferObjectTypeHasNoAttributeBinding() throws Exception {
        log.info("Testing constraint: UnmappedTransferObjectTypeHasNoAttributeBinding");
        
        StringType string = newStringTypeBuilder()
        		.withName("Str")
        		.withMaxLength(255)
        		.build();
        StaticData d = StaticDataBuilder.create()
        		.withName("D")
        		.withDataType(string)
        		.withGetterExpression(DataExpressionTypeBuilder.create().withExpression("exp").build()).build();

        TransferAttribute a = TransferAttributeBuilder.create()
        		.withName("A")
        		.withDataType(string)
        		//.withBinding(d)
        		.build();
        
        TransferObjectType t = TransferObjectTypeBuilder.create()
        		.withName("T")
        		.withAttributes(a)
        		.build();
        
        Model m = ModelBuilder.create()
        		.withName("M")
        		.withElements(t)
        		.build();

        esmModelSupport.addContent(m);
        
        runEpsilon(ImmutableList.of("UnmappedTransferObjectTypeHasNoAttributeBinding|Transfer object attribute A of "
        								+ "unmapped transfer object T must not have binding."),
        		   Collections.emptyList());
    }
    
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @Test
    public void testCircularDependencyOfMixins() throws Exception {
        final TransferObjectType g = newTransferObjectTypeBuilder().withName("G").build();
        final TransferObjectType c = newTransferObjectTypeBuilder().withName("C").build();
        final TransferObjectType d = newTransferObjectTypeBuilder().withName("D").withMixins(ImmutableList.of(g)).build();
        final TransferObjectType a = newTransferObjectTypeBuilder().withName("A").withMixins(ImmutableList.of(c, d)).build();
        final TransferObjectType b = newTransferObjectTypeBuilder().withName("B").withMixins(ImmutableList.of(a)).build();
        final TransferObjectType e = newTransferObjectTypeBuilder().withName("E").withMixins(ImmutableList.of(b)).build();
        final TransferObjectType f = newTransferObjectTypeBuilder().withName("F").withMixins(ImmutableList.of(b, d)).build();
        final TransferObjectType h = newTransferObjectTypeBuilder().withName("H").withMixins(ImmutableList.of(f)).build();

        d.getMixins().add(b); // add circular dependency

        final Model model = ModelBuilder.create()
                .withName("Model")
                .withElements(ImmutableList.of(a, b, c, d, e, f, g, h))
                .build();

        esmModelSupport.addContent(model);
        esmUtils.processAllMixins();

        runEpsilon(Arrays.asList("NoCircularDependencyFoundInMixin|Circular dependency found in mixin: A",
                "NoCircularDependencyFoundInMixin|Circular dependency found in mixin: B",
                "NoCircularDependencyFoundInMixin|Circular dependency found in mixin: D"), null);
    }

    @Test
    public void testCircularDependencyOfEntityTypes() throws Exception {
        final EntityType g = newEntityTypeBuilder().withName("G").build();
        final EntityType c = newEntityTypeBuilder().withName("C").build();
        final EntityType d = newEntityTypeBuilder().withName("D").withSuperEntityTypes(ImmutableList.of(g)).build();
        final EntityType a = newEntityTypeBuilder().withName("A").withSuperEntityTypes(ImmutableList.of(c, d)).build();
        final EntityType b = newEntityTypeBuilder().withName("B").withSuperEntityTypes(ImmutableList.of(a)).build();
        final EntityType e = newEntityTypeBuilder().withName("E").withSuperEntityTypes(ImmutableList.of(b)).build();
        final EntityType f = newEntityTypeBuilder().withName("F").withSuperEntityTypes(ImmutableList.of(b, d)).build();
        final EntityType h = newEntityTypeBuilder().withName("H").withSuperEntityTypes(ImmutableList.of(f)).build();

        d.getSuperEntityTypes().add(b); // add circular dependency

        final Model model = ModelBuilder.create()
                .withName("Model")
                .withElements(ImmutableList.of(a, b, c, d, e, f, g, h))
                .build();

        esmModelSupport.addContent(model);
        esmUtils.processAllEntities();

        runEpsilon(Arrays.asList("NoCircularDependencyFoundInEntityType|Circular dependency found in entity type: A",
                "NoCircularDependencyFoundInEntityType|Circular dependency found in entity type: B",
                "NoCircularDependencyFoundInEntityType|Circular dependency found in entity type: D"), null);
    }

    @Test
    public void testOverridingAttributeOfEntityTypes() throws Exception {
        final Primitive stringType = newStringTypeBuilder().withName("String").withMaxLength(255).build();
        final EntityType foo = newEntityTypeBuilder().withName("Foo").build();
        final EntityType base = newEntityTypeBuilder().withName("Base")
                .withAttributes(ImmutableList.of(newAttributeBuilder()
                        .withName("a")
                        .withDataType(stringType)
                        .build()))
                .withRelations(ImmutableList.of(newOneWayEndpointBuilder()
                        .withName("foo")
                        .withTarget(foo)
                        .withContainment(false).withLower(0).withUpper(1)
                        .build()))
                .build();
        final EntityType extending = newEntityTypeBuilder().withName("Ext")
                .withSuperEntityTypes(ImmutableList.of(base))
                .withAttributes(ImmutableList.of(newAttributeBuilder()
                        .withName("a")
                        .withDataType(stringType)
                        .build()))
                .withAttributes(ImmutableList.of(newAttributeBuilder()
                        .withName("foo")
                        .withDataType(stringType)
                        .build()))
                .build();

        final Model model = ModelBuilder.create()
                .withName("Model")
                .withElements(ImmutableList.of(stringType, base, extending))
                .build();

        esmModelSupport.addContent(model);
        esmUtils.processAllEntities();

        runEpsilon(Arrays.asList("NoOverridingAttributeInEntityType|Overriding attribute is not allowed: Ext.a",
                "NoOverridingAttributeInEntityType|Overriding attribute is not allowed: Ext.foo"), null);
    }

    @Test
    public void testOverridingRelationOfEntityTypes() throws Exception {
        final Primitive stringType = newStringTypeBuilder().withName("String").withMaxLength(255).build();
        final EntityType foo = newEntityTypeBuilder().withName("Foo").build();
        final EntityType base = newEntityTypeBuilder().withName("Base")
                .withAttributes(ImmutableList.of(newAttributeBuilder()
                        .withName("a")
                        .withDataType(stringType)
                        .build()))
                .withRelations(ImmutableList.of(newOneWayEndpointBuilder()
                        .withName("foo")
                        .withTarget(foo)
                        .withContainment(false).withLower(0).withUpper(1)
                        .build()))
                .build();
        final EntityType extending = newEntityTypeBuilder().withName("Ext")
                .withSuperEntityTypes(ImmutableList.of(base))
                .withRelations(ImmutableList.of(newOneWayEndpointBuilder()
                        .withName("foo")
                        .withTarget(foo)
                        .withContainment(true).withLower(1).withUpper(1)
                        .build()))
                .withRelations(ImmutableList.of(newOneWayEndpointBuilder()
                        .withName("a")
                        .withTarget(foo)
                        .withContainment(true).withLower(1).withUpper(1)
                        .build()))
                .build();

        final Model model = ModelBuilder.create()
                .withName("Model")
                .withElements(ImmutableList.of(stringType, foo, base, extending))
                .build();

        esmModelSupport.addContent(model);
        esmUtils.processAllEntities();

        runEpsilon(Arrays.asList("NoOverridingRelationInEntityType|Overriding relation is not allowed: Ext.a",
                "NoOverridingRelationInEntityType|Overriding relation is not allowed: Ext.foo"), null);
    }

    @Test
    public void testMappedEntityType() throws Exception {
        final EntityType foo = newEntityTypeBuilder().withName("Foo").build();
        final EntityType base = newEntityTypeBuilder().withName("Base")
                .build();
        final EntityType ext = newEntityTypeBuilder().withName("Ext")
                .withSuperEntityTypes(ImmutableList.of(base))
                .build();

        final TransferObjectType baseTransfer1 = newTransferObjectTypeBuilder().withName("BaseTransfer1")
                .build();
        final TransferObjectType baseTransfer2 = newTransferObjectTypeBuilder().withName("BaseTransfer2")
                .withEntityType(base)
                .build();
        final TransferObjectType baseTransfer3 = newTransferObjectTypeBuilder().withName("BaseTransfer3")
                .withEntityType(ext)
                .build();

        final TransferObjectType extTransfer1 = newTransferObjectTypeBuilder().withName("ExtTransfer1")
                .build();
        final TransferObjectType extTransfer2 = newTransferObjectTypeBuilder().withName("ExtTransfer2")
                .withMixins(ImmutableList.of(baseTransfer1))
                .build();
        final TransferObjectType extTransfer3 = newTransferObjectTypeBuilder().withName("ExtTransfer3")
                .withMixins(ImmutableList.of(baseTransfer2))
                .build();
        final TransferObjectType extTransfer4 = newTransferObjectTypeBuilder().withName("ExtTransfer4")
                .withMixins(ImmutableList.of(baseTransfer3))
                .build();
        final TransferObjectType extTransfer5 = newTransferObjectTypeBuilder().withName("ExtTransfer5")
                .withEntityType(base)
                .build();
        final TransferObjectType extTransfer6 = newTransferObjectTypeBuilder().withName("ExtTransfer6")
                .withEntityType(base)
                .withMixins(ImmutableList.of(baseTransfer1))
                .build();
        final TransferObjectType extTransfer7 = newTransferObjectTypeBuilder().withName("ExtTransfer7")
                .withEntityType(base)
                .withMixins(ImmutableList.of(baseTransfer2))
                .build();
        final TransferObjectType extTransfer8 = newTransferObjectTypeBuilder().withName("ExtTransfer8")
                .withEntityType(base)
                .withMixins(ImmutableList.of(baseTransfer3))
                .build();
        final TransferObjectType extTransfer9 = newTransferObjectTypeBuilder().withName("ExtTransfer9")
                .withEntityType(ext)
                .build();
        final TransferObjectType extTransfer10 = newTransferObjectTypeBuilder().withName("ExtTransfer10")
                .withEntityType(ext)
                .withMixins(ImmutableList.of(baseTransfer1))
                .build();
        final TransferObjectType extTransfer11 = newTransferObjectTypeBuilder().withName("ExtTransfer11")
                .withEntityType(ext)
                .withMixins(ImmutableList.of(baseTransfer2))
                .build();
        final TransferObjectType extTransfer12 = newTransferObjectTypeBuilder().withName("ExtTransfer12")
                .withEntityType(ext)
                .withMixins(ImmutableList.of(baseTransfer3))
                .build();

        final Model model = ModelBuilder.create()
                .withName("Model")
                .withElements(Arrays.asList(foo, base, ext, baseTransfer1, baseTransfer2, baseTransfer3,
                        extTransfer1, extTransfer2, extTransfer3, extTransfer4,
                        extTransfer5, extTransfer6, extTransfer7, extTransfer8,
                        extTransfer9, extTransfer10, extTransfer11, extTransfer12))
                .build();

        esmModelSupport.addContent(model);
        esmUtils.processAllEntities();
        esmUtils.processAllMixins();

        runEpsilon(Arrays.asList("MappedEntityTypeIsValid|Invalid mapped entity type of ExtTransfer8",
                "NoMappedEntityTypeIsDefinedInIncludes|No mapped entity type is allowed in ExtTransfer3",
                "NoMappedEntityTypeIsDefinedInIncludes|No mapped entity type is allowed in ExtTransfer4"), null);
    }


}
