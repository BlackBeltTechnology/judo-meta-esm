package hu.blackbelt.judo.meta.esm;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newMappingBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataColumnBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newGroupBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newOperationFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTabularReferenceFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectTableBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;

import java.util.Collection;
import java.util.Collections;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableList;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class EsmValidationUITest {

	private static final Logger logger = LoggerFactory.getLogger(EsmValidationUITest.class);
	private final String createdSourceModelName = "urn:esm.judo-meta-esm";
	// private ExecutionContext executionContext;
	// EsmModelResourceSupport esmModelSupport;
	private EsmModel esmModel;
	private Log log = new Slf4jLog();
	// private EsmUtils esmUtils;

	@BeforeEach
	void setUp() {
		esmModel = EsmModel.buildEsmModel().uri(URI.createURI(createdSourceModelName)).name("test").build();
	}

	private void runEpsilon(Collection<String> expectedErrors, Collection<String> expectedWarnings) throws Exception {
		try {
			logger.debug("ESM diagnostics: {}", esmModel.getDiagnosticsAsString());
			Assertions.assertTrue(esmModel.isValid());
			EsmEpsilonValidator.validateEsm(log, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI(),
					expectedErrors, expectedWarnings);
		} catch (EvlScriptExecutionException ex) {
			logger.error("EVL failed", ex);
			logger.error("\u001B[31m - expected errors: {}\u001B[0m", expectedErrors);
			logger.error("\u001B[31m - unexpected errors: {}\u001B[0m", ex.getUnexpectedErrors());
			logger.error("\u001B[31m - errors not found: {}\u001B[0m", ex.getErrorsNotFound());
			logger.error("\u001B[33m - expected warnings: {}\u001B[0m", expectedWarnings);
			logger.error("\u001B[33m - unexpected warnings: {}\u001B[0m", ex.getUnexpectedWarnings());
			logger.error("\u001B[33m - warnings not found: {}\u001B[0m", ex.getWarningsNotFound());
			throw ex;
		}
	}

	@Test
	void testForms() throws Exception {
		log.info("Testing constraint: DataFeatureInTableIsValid");

		StringType str = newStringTypeBuilder().withName("str").withMaxLength(256).build();

		EntityType other = newEntityTypeBuilder().withName("other").build();
		other.setMapping(newMappingBuilder().withTarget(other).build());
		
		DataMember attribute0 = newDataMemberBuilder().withName("attribute0").withDataType(str).withIdentifier(true).build();
		attribute0.setBinding(attribute0);
		other.getAttributes().add(attribute0);

		EntityType parent = newEntityTypeBuilder().withName("parent").build();
		parent.setMapping(newMappingBuilder().withTarget(parent).build());

		EntityType entityType = newEntityTypeBuilder().withName("entityType")
				.withGeneralizations(newGeneralizationBuilder().withTarget(parent)).build();
		entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

		DataMember attribute1 = newDataMemberBuilder().withName("attribute1").withDataType(str).withIdentifier(true).build();
		attribute1.setBinding(attribute1);
		parent.getAttributes().add(attribute1);

		OneWayRelationMember relation1 = newOneWayRelationMemberBuilder().withName("relation1").withTarget(other)
				.build();
		relation1.setBinding(relation1);
		parent.getRelations().add(relation1);

		DataMember attribute2 = newDataMemberBuilder().withName("attribute2").withDataType(str).build();
		attribute2.setBinding(attribute2);
		entityType.getAttributes().add(attribute2);

		OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("relation2").withTarget(other)
				.build();
		relation2.setBinding(relation2);
		entityType.getRelations().add(relation2);

		DataMember attribute3 = newDataMemberBuilder().withName("attribute3").withDataType(str).build();
		attribute3.setBinding(attribute3);
		other.getAttributes().add(attribute3);

		OneWayRelationMember relation3 = newOneWayRelationMemberBuilder().withName("relation3").withTarget(parent)
				.build();
		relation3.setBinding(relation3);
		other.getRelations().add(relation3);

		Operation operation1 = newOperationBuilder().withName("operation1").withOperationType(OperationType.INSTANCE)
				.withCustomImplementation(false).withBinding("").withBody("// to do").build();

		Operation operation2 = newOperationBuilder().withName("operation2").withOperationType(OperationType.INSTANCE)
				.withCustomImplementation(false).withBinding("").withBody("// to do").build();

		entityType.getOperations().addAll(ImmutableList.of(operation1, operation2));

		Operation operation3 = newOperationBuilder().withName("operation3").withOperationType(OperationType.INSTANCE)
				.withCustomImplementation(false).withBinding("").withBody("// to do").build();

		Operation operation4 = newOperationBuilder().withName("operation4").withOperationType(OperationType.INSTANCE)
				.withCustomImplementation(false).withBinding("").withBody("// to do").build();

		other.getOperations().addAll(ImmutableList.of(operation3, operation4));

		TransferObjectTable table = newTransferObjectTableBuilder().withName("table").build();
		TransferObjectView view = newTransferObjectViewBuilder().withName("view").build();
		TransferObjectForm form = newTransferObjectFormBuilder().withName("form").build();

		entityType.setForm(form);
		entityType.setTable(table);
		entityType.setView(view);

		Group group1 = newGroupBuilder().withName("group1").withFrame(false).build();
		Group group2 = newGroupBuilder().withName("group2").withFrame(false).build();

		view.getComponents().add(group1);
		group1.getComponents().add(group2);

		OperationForm opForm = newOperationFormBuilder().withName("opForm").withOperation("operation3").build();
		form.getComponents().add(opForm);

		DataField dataField = newDataFieldBuilder().withName("dataField").withDataFeature(attribute3).build();
		group1.getComponents().add(dataField);

		TabularReferenceField refField = newTabularReferenceFieldBuilder().withName("refField")
				.withRelationFeature(relation3).build();
		group2.getComponents().add(refField);

		DataColumn col = newDataColumnBuilder().withName("dataCol").withDataFeature(attribute3).build();
		table.getColumns().add(col);

		Model m = newModelBuilder().withName("M").withElements(ImmutableList.of(entityType, parent, str, other))
				.build();

		esmModel.addContent(m);
		
    	EsmUtils.getAllContents(m, RelationFeature.class).forEach(r -> {
    		r.setRangeType(RangeType.DERIVED);
    		r.setRangeExpression(EsmUtils.getNamespaceElementFQName(r.getTarget()));
    	});
    	
		runEpsilon(ImmutableList.of(
				"OperationIsValid|Operation: operation3 of operation form M::entityType::form::operation3 must belong to the root type: entityType",
				"DataFeatureInTableIsValid|Attribute: attribute3 of data column M::entityType::table::attribute3 must belong to the root type: entityType",
				"DataFeatureIsValid|Attribute: attribute3 of data field M::entityType::view::group1::attribute3 must belong to the root type: entityType",
				"RelationFeatureIsValid|Reference: relation3 of reference field M::entityType::view::group1::group2::relation3 must belong to the root type: entityType"),
				ImmutableList.of(
						"RelationFeatureTargetShouldHaveTableIfTargetDefinedTabular|Relation feature of target defined tabular: relation3 should reference a transfer object type with table."
						));
	}
}
