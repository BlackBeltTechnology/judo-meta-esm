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
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorKind;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * EVL/Java parity for the OperationForm input-table chain
 * MappedInputTargetTableIsDefined -> MappedInputTargetHasAttributes -> MappedInputTargetTableHasColumn.
 * In EVL each rule is guarded by satisfies() of the previous one, so they only fire for MAPPED input targets.
 * See change: split-etl-artifacts (rackinspect trial: 63 Java-only errors on unmapped inputs).
 */
public class EsmValidationOperationFormInputTest extends AbstractEsmValidationTest {

    private final List<NamespaceElement> elements = new ArrayList<>();
    private final List<Operation> operations = new ArrayList<>();
    private final List<OperationForm> forms = new ArrayList<>();
    private StringType str;

    private void init(ValidatorType type) {
        this.validatorType = type;
        initModel();
        str = newStringTypeBuilder().withName("String").withMaxLength(256).build();
        elements.add(str);
        ActorType actor = newActorTypeBuilder().withName("actor").withKind(ActorKind.HUMAN).build();
        elements.add(actor);
    }

    private DataMember attribute(String name) {
        DataMember member = newDataMemberBuilder().withName(name).withDataType(str).withMemberType(MemberType.STORED).build();
        useDataMember(member).withBinding(member).build();
        return member;
    }

    private DataMember transientAttribute(String name) {
        return newDataMemberBuilder().withName(name).withDataType(str).withMemberType(MemberType.TRANSIENT).build();
    }

    private EntityType mappedEntity(String name, boolean withTable, DataMember... attributes) {
        EntityType entity = newEntityTypeBuilder().withName(name).build();
        var builder = useEntityType(entity).withMapping(newMappingBuilder().withTarget(entity).build());
        if (attributes.length > 0) {
            builder.withAttributes(attributes);
        }
        if (withTable) {
            builder.withTable(newTransferObjectTableBuilder().withName(name + "Table").withLabel(name + "Table").build());
        } else {
            builder.withForm(newTransferObjectFormBuilder().withName(name + "Form").build());
        }
        builder.build();
        elements.add(entity);
        return entity;
    }

    private TransferObjectType unmappedInput(String name, boolean withTable, DataMember... attributes) {
        TransferObjectType to = newTransferObjectTypeBuilder().withName(name).build();
        var builder = useTransferObjectType(to);
        if (attributes.length > 0) {
            builder.withAttributes(attributes);
        }
        if (withTable) {
            builder.withTable(newTransferObjectTableBuilder().withName(name + "Table").withLabel(name + "Table").build());
        } else {
            builder.withForm(newTransferObjectFormBuilder().withName(name + "Form").build());
        }
        builder.build();
        elements.add(to);
        return to;
    }

    private void operationWithInput(String name, TransferObjectType input) {
        operations.add(newOperationBuilder()
            .withName(name)
            .withOperationType(OperationType.STATIC)
            .withInput(newParameterBuilder().withName("input").withTarget(input).build())
            .withCustomImplementation(false)
            .withBody("// ignored")
            .withBinding("")
            .build());
        forms.add(newOperationFormBuilder().withName(name).withOperation(name).withLabel(name).build());
    }

    private void buildModel() {
        EntityType host = newEntityTypeBuilder().withName("host").build();
        useEntityType(host)
            .withMapping(newMappingBuilder().withTarget(host).build())
            .withView(newTransferObjectViewBuilder().withName("hostView").withLabel("hostView").withComponents(forms).build())
            .withOperations(operations)
            .build();
        elements.add(host);
        Model model = newModelBuilder().withName("model").withElements(elements).build();
        esmModel.addContent(model);
    }

    @ParameterizedTest(name = "mappedInputsReportMissingTableAttributesAndColumns [{0}]")
    @EnumSource(ValidatorType.class)
    void mappedInputsReportMissingTableAttributesAndColumns(ValidatorType type) throws Exception {
        init(type);
        operationWithInput("noTable", mappedEntity("mappedNoTable", false));
        operationWithInput("noAttributes", mappedEntity("mappedNoAttributes", true));
        operationWithInput("noColumns", mappedEntity("mappedNoColumns", true, attribute("name")));
        buildModel();

        runValidation(ImmutableList.of(
            "MappedInputTargetTableIsDefined",
            "MappedInputTargetHasAttributes",
            "MappedInputTargetTableHasColumn"
        ), null);
    }

    @ParameterizedTest(name = "unmappedInputsAreNotCheckedForTableAttributesOrColumns [{0}]")
    @EnumSource(ValidatorType.class)
    void unmappedInputsAreNotCheckedForTableAttributesOrColumns(ValidatorType type) throws Exception {
        init(type);
        operationWithInput("unmappedNoAttributes", unmappedInput("UnmappedNoAttributes", true));
        operationWithInput("unmappedNoColumns", unmappedInput("UnmappedNoColumns", true, transientAttribute("name")));
        buildModel();

        runValidation(ImmutableList.of(), null);
    }
}
