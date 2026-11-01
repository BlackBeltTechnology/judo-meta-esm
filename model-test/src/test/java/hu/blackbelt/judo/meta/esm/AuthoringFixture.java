package hu.blackbelt.judo.meta.esm;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceFactory;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.StructureFactory;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TypeFactory;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import org.eclipse.emf.common.util.URI;

/**
 * Fixture for the authoring-API tests (change {@code add-esmutils-authoring-api}).
 * <pre>
 * A
 * +-- t: Boolean, String, Integer, Date
 * +-- p: RootEntity (flag, title, count, due, rows -&gt; RowEntity [0..*]), RowEntity (rowFlag, rowName, rowDue)
 *        Root (TO mapped to RootEntity): flag:Boolean, title:String, count:Integer, due:Date,
 *        rows -&gt; Row [0..*], static op rootStatic(), instance op rootInstance(); pages via fixTransferUi;
 *        view: DataField title, TabularReferenceField rows with
 *              row action rowOp (rowAction), table action rootStatic (tableAction)
 *        table page: row action rootInstance (tableRowAction)
 *        Row (TO mapped to RowEntity): rowFlag:Boolean, rowName:String, rowDue:Date, instance op rowOp()
 * The fixture passes EVL without errors (see {@link #evlErrors()}).
 * </pre>
 */
public class AuthoringFixture {

    public final EsmModel esmModel;
    public final Model model;
    public Package t, p;
    public BooleanType booleanType;
    public StringType stringType;
    public NumericType integerType;
    public DateType dateType;
    public hu.blackbelt.judo.meta.esm.structure.EntityType rootEntity, rowEntity;
    public TransferObjectType root, row;
    public DataMember flag, title, count, due, rowFlag, rowName, rowDue;
    public OneWayRelationMember rows;
    public Operation rootStatic, rootInstance, rowOp;
    public DataField titleField;
    public TabularReferenceField rowsField;
    public TableOperation rowAction, tableAction, tableRowAction;
    public OperationForm rowActionForm, tableActionForm, tableRowActionForm;

    public AuthoringFixture() {
        esmModel = EsmModel.buildEsmModel().uri(URI.createURI("urn:esm.authoring")).build();
        model = NamespaceFactory.eINSTANCE.createModel();
        model.setName("A");
        esmModel.addContent(model);
        build();
    }

    private void build() {
        t = EsmTestFixture.pkg(model, "t");
        booleanType = TypeFactory.eINSTANCE.createBooleanType();
        booleanType.setName("Boolean");
        stringType = TypeFactory.eINSTANCE.createStringType();
        stringType.setName("String");
        stringType.setMaxLength(255);
        integerType = TypeFactory.eINSTANCE.createNumericType();
        integerType.setName("Integer");
        integerType.setPrecision(9);
        integerType.setScale(0);
        dateType = TypeFactory.eINSTANCE.createDateType();
        dateType.setName("Date");
        t.getElements().add(booleanType);
        t.getElements().add(stringType);
        t.getElements().add(integerType);
        t.getElements().add(dateType);

        p = EsmTestFixture.pkg(model, "p");
        rootEntity = EsmTestFixture.entity(p, "RootEntity");
        DataMember eFlag = EsmTestFixture.stored(rootEntity, "flag", booleanType, false);
        DataMember eTitle = EsmTestFixture.stored(rootEntity, "title", stringType, false);
        DataMember eCount = EsmTestFixture.stored(rootEntity, "count", integerType, false);
        DataMember eDue = EsmTestFixture.stored(rootEntity, "due", dateType, false);
        rowEntity = EsmTestFixture.entity(p, "RowEntity");
        DataMember eRowFlag = EsmTestFixture.stored(rowEntity, "rowFlag", booleanType, false);
        DataMember eRowName = EsmTestFixture.stored(rowEntity, "rowName", stringType, false);
        DataMember eRowDue = EsmTestFixture.stored(rowEntity, "rowDue", dateType, false);
        OneWayRelationMember eRows = EsmUtils.createOneWayRelation(rootEntity, rowEntity);
        eRows.setName("rows");
        eRows.setLower(0);
        eRows.setUpper(-1);
        eRows.setRelationKind(hu.blackbelt.judo.meta.esm.structure.RelationKind.AGGREGATION);

        root = EsmTestFixture.mappedTo(p, "Root", rootEntity);
        flag = EsmTestFixture.mapped(root, "flag", eFlag);
        title = EsmTestFixture.mapped(root, "title", eTitle);
        count = EsmTestFixture.mapped(root, "count", eCount);
        due = EsmTestFixture.mapped(root, "due", eDue);

        row = EsmTestFixture.mappedTo(p, "Row", rowEntity);
        rowFlag = EsmTestFixture.mapped(row, "rowFlag", eRowFlag);
        rowName = EsmTestFixture.mapped(row, "rowName", eRowName);
        rowDue = EsmTestFixture.mapped(row, "rowDue", eRowDue);
        rowOp = operation(row, "rowOp", OperationType.INSTANCE);

        rows = EsmUtils.createOneWayRelation(root, row);
        rows.setName("rows");
        rows.setLower(0);
        rows.setUpper(-1);
        rows.setMemberType(MemberType.MAPPED);
        rows.setRelationKind(hu.blackbelt.judo.meta.esm.structure.RelationKind.AGGREGATION);
        rows.setBinding(eRows);

        rootStatic = operation(root, "rootStatic", OperationType.STATIC);
        rootInstance = operation(root, "rootInstance", OperationType.INSTANCE);

        EsmUtils.fixTransferUi(root);
        titleField = EsmUtils.addDataField(root.getView(), title);
        rowsField = EsmUtils.addTabularReferenceField(root.getView(), rows);
        rowAction = EsmUtils.addOperationFormToTableRowActions(rowsField, rowOp);
        rowActionForm = rowAction.getOperationForm();
        tableAction = EsmUtils.addOperationFormToTableActions(rowsField, rootStatic, false);
        tableActionForm = tableAction.getOperationForm();
        tableRowAction = EsmUtils.addOperationFormToTableRowActions(root.getTable(), rootInstance);
        tableRowActionForm = tableRowAction.getOperationForm();
    }

    /**
     * Runs the full EVL suite and returns every error as {@code Constraint|message} (empty when there are none).
     */
    public java.util.List<String> evlErrors() {
        hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger log =
            new hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger(
                hu.blackbelt.epsilon.runtime.execution.impl.LogLevel.ERROR
            );
        try {
            hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm(
                log,
                esmModel,
                hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                java.util.Collections.emptyList(),
                null
            );
            return java.util.List.of();
        } catch (hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException e) {
            // the validator logs one summary line: "  - unexpected errors: [Constraint|message, ...]"
            String buffer = log.getBuffer();
            java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("unexpected errors: \\[(.*)\\]")
                .matcher(buffer);
            if (!m.find()) {
                throw new IllegalStateException("EVL failed but no error summary was found:\n" + buffer);
            }
            java.util.List<String> errors = m.group(1).isEmpty()
                ? java.util.List.of()
                : java.util.Arrays.stream(m.group(1).split(", (?=[A-Za-z]+\\|)")).map(String::trim).toList();
            return errors;
        } catch (Exception e) {
            throw new IllegalStateException("EVL could not run: " + log.getBuffer(), e);
        }
    }

    /** {@link #evlErrors()} restricted to the given constraint names. */
    public java.util.List<String> evlErrors(String... constraints) {
        java.util.List<String> names = java.util.List.of(constraints);
        return evlErrors()
            .stream()
            .filter(e -> names.contains(e.substring(0, Math.max(0, e.indexOf('|')))))
            .sorted()
            .toList();
    }

    public static Operation operation(TransferObjectType owner, String name, OperationType type) {
        Operation op = EsmUtils.createOperation(owner, null);
        op.setName(name);
        op.setOperationType(type);
        op.setCustomImplementation(true);
        return op;
    }

    public static TransferObjectType transferObject(Package pkg, String name) {
        TransferObjectType to = StructureFactory.eINSTANCE.createTransferObjectType();
        to.setName(name);
        pkg.getElements().add(to);
        return to;
    }

    public static DataMember transientAttribute(TransferObjectType owner, String name, Primitive type) {
        DataMember a = StructureFactory.eINSTANCE.createDataMember();
        a.setName(name);
        a.setDataType(type);
        a.setMemberType(MemberType.TRANSIENT);
        a.setDefaultExpression("");
        a.setGetterExpression("");
        a.setInherited(StructureFactory.eINSTANCE.createInheritedDataFeatureReference());
        owner.getAttributes().add(a);
        return a;
    }
}
