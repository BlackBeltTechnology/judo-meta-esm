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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/** Task 1.10: enum/boolean candidates match the Designer's literal lists and context subsets. */
class EnumCandidatesTest {

    static final File ODESIGN = new File("../designer/description/esm.odesign");
    private static final Pattern LITERAL = Pattern.compile("(\\w+)::(\\w+)::(\\w+)");

    /** A properties picker with a literal candidate list, as declared in esm.odesign. */
    record LiteralPicker(String widget, String domainClass, String feature, List<String> literals, boolean booleans) {
    }

    static List<LiteralPicker> literalPickers() throws Exception {
        Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ODESIGN).getDocumentElement();
        List<LiteralPicker> result = new ArrayList<>();
        NodeList all = root.getElementsByTagName("*");
        for (int i = 0; i < all.getLength(); i++) {
            Element e = (Element) all.item(i);
            String candidates = e.getAttribute("candidatesExpression");
            String type = e.getAttribute("xsi:type");
            if (!type.startsWith("properties:") || !candidates.startsWith("aql:Sequence{")) {
                continue;
            }
            String feature = singleSetFeature(e);
            String browse = changeContext(e);
            if (feature == null || (browse != null && !browse.equals("var:self") && !browse.equals("aql:self") && !browse.startsWith("aql:self.oclAsType("))) {
                continue; // edits another element (member of a reference, parameter): covered by unit tests
            }
            boolean booleans = candidates.equals("aql:Sequence{true, false}");
            List<String> literals = new ArrayList<>();
            Matcher m = LITERAL.matcher(candidates);
            while (m.find()) {
                literals.add(m.group(3));
            }
            if (booleans || !literals.isEmpty()) {
                result.add(new LiteralPicker(e.getAttribute("name"), domainClass(e), feature, literals, booleans));
            }
        }
        return result;
    }

    private static String singleSetFeature(Element widget) {
        NodeList nested = widget.getElementsByTagName("*");
        String feature = null;
        for (int i = 0; i < nested.getLength(); i++) {
            Element n = (Element) nested.item(i);
            if (n.getAttribute("xsi:type").endsWith("SetValue")) {
                if (feature != null && !feature.equals(n.getAttribute("featureName"))) {
                    return null; // virtual or multi-feature edit
                }
                feature = n.getAttribute("featureName");
            }
        }
        return feature;
    }

    private static String changeContext(Element widget) {
        NodeList nested = widget.getElementsByTagName("*");
        for (int i = 0; i < nested.getLength(); i++) {
            Element n = (Element) nested.item(i);
            if (n.getAttribute("xsi:type").endsWith("ChangeContext")) {
                return n.getAttribute("browseExpression");
            }
        }
        return null;
    }

    static String domainClass(Element e) {
        Node p = e;
        while (p instanceof Element el) {
            if (!el.getAttribute("domainClass").isEmpty()) {
                return el.getAttribute("domainClass");
            }
            p = p.getParentNode();
        }
        return null;
    }

    /** A concrete class equal to or below {@code domain} that owns {@code feature}, or null. */
    static EClass concreteClass(String domain, String feature) {
        if (domain == null || !domain.contains("::")) {
            return null;
        }
        String[] parts = domain.split("::");
        if (parts.length < 2) {
            return null;
        }
        EClassifier classifier = null;
        for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
            if (sub.getName().equals(parts[0])) {
                classifier = sub.getEClassifier(parts[1]);
            }
        }
        if (!(classifier instanceof EClass domainClass)) {
            return null;
        }
        for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
            for (EClassifier c : sub.getEClassifiers()) {
                if (
                    c instanceof EClass candidate &&
                    !candidate.isAbstract() &&
                    !candidate.isInterface() &&
                    (candidate == domainClass || candidate.getEAllSuperTypes().contains(domainClass)) &&
                    candidate.getEStructuralFeature(feature) != null
                ) {
                    return candidate;
                }
            }
        }
        return null;
    }

    @Test
    void dispatcherMatchesEveryLiteralListOfThePropertiesView() throws Exception {
        List<LiteralPicker> pickers = literalPickers();
        int checked = 0;
        List<String> mismatches = new ArrayList<>();
        for (LiteralPicker picker : pickers) {
            EClass concrete = concreteClass(picker.domainClass(), picker.feature());
            if (concrete == null) {
                continue;
            }
            EObject instance = EcoreUtil.create(concrete);
            EStructuralFeature feature = concrete.getEStructuralFeature(picker.feature());
            Optional<List<?>> actual = EsmUtils.getCandidates(instance, feature);
            List<String> actualNames = actual.map(l -> l.stream().map(String::valueOf).toList()).orElse(List.of());
            List<String> expected = picker.booleans() ? List.of("true", "false") : picker.literals();
            if (!expected.equals(actualNames)) {
                mismatches.add(picker.widget() + " " + concrete.getName() + "." + picker.feature() + ": expected " + expected + " but was " + actualNames);
            }
            checked++;
        }
        assertEquals(List.of(), mismatches);
        assertTrue(checked >= 60, "only " + checked + " literal pickers were checked");
    }

    @Test
    void memberTypeDependsOnOwnerMappingAndMode() {
        AuthoringFixture f = new AuthoringFixture();
        DataMember unmappedAttr = AuthoringFixture.transientAttribute(AuthoringFixture.transferObject(f.p, "Free"), "x", f.stringType);
        Model model = f.model;
        model.setAdvanced(false); // Model.advanced defaults to true

        assertEquals(Optional.of(List.of(MemberType.MAPPED)), EsmUtils.getCandidates(f.title, "memberType"));
        assertEquals(Optional.of(List.of(MemberType.TRANSIENT)), EsmUtils.getCandidates(unmappedAttr, "memberType"));
        model.setAdvanced(true);
        assertEquals(Optional.of(List.of(MemberType.MAPPED, MemberType.DERIVED, MemberType.TRANSIENT)), EsmUtils.getCandidates(f.title, "memberType"));
        assertEquals(Optional.of(List.of(MemberType.TRANSIENT, MemberType.DERIVED)), EsmUtils.getCandidates(unmappedAttr, "memberType"));
        assertEquals(
            Optional.of(List.of(MemberType.STORED, MemberType.DERIVED)),
            EsmUtils.getCandidates(f.rootEntity.getAttributes().get(0), "memberType")
        );
        assertEquals(Optional.of(List.of(MemberType.MAPPED, MemberType.DERIVED, MemberType.TRANSIENT)), EsmUtils.getCandidates(f.rows, "memberType"));
        assertEquals(Optional.of(List.of(RelationKind.ASSOCIATION, RelationKind.AGGREGATION)), EsmUtils.getCandidates(f.rows, "relationKind"));
    }

    @Test
    void abstractOperationsOnlyInAdvancedMode() {
        AuthoringFixture f = new AuthoringFixture();
        Operation entityOp = hu.blackbelt.judo.meta.esm.operation.OperationFactory.eINSTANCE.createOperation();
        entityOp.setName("e");
        f.rootEntity.getOperations().add(entityOp);
        f.model.setAdvanced(false); // Model.advanced defaults to true

        assertEquals(
            Optional.of(List.of(OperationType.INSTANCE, OperationType.STATIC, OperationType.INITIALIZER)),
            EsmUtils.getCandidates(entityOp, "operationType")
        );
        f.model.setAdvanced(true);
        assertEquals(
            Optional.of(List.of(OperationType.INSTANCE, OperationType.ABSTRACT, OperationType.STATIC, OperationType.INITIALIZER)),
            EsmUtils.getCandidates(entityOp, "operationType")
        );
        assertEquals(
            Optional.of(List.of(OperationType.INSTANCE, OperationType.MAPPED, OperationType.STATIC, OperationType.INITIALIZER)),
            EsmUtils.getCandidates(f.rootStatic, "operationType")
        );
    }

    @Test
    void existingFunctionsAreReachable() {
        AuthoringFixture f = new AuthoringFixture();

        assertEquals(Optional.of(EsmUtils.getSortedPrimitives(f.title)), EsmUtils.getCandidates(f.title, "dataType"));
        assertEquals(Optional.of(EsmUtils.getAttributeBindingCandidates(f.title)), EsmUtils.getCandidates(f.title, "binding"));
        assertEquals(Optional.of(EsmUtils.getRelationBindingCandidates(f.rows)), EsmUtils.getCandidates(f.rows, "binding"));
        assertEquals(Optional.of(EsmUtils.getTabularSelectableAttributes(f.rowsField)), EsmUtils.getCandidates(f.rowsField, "additionalMaskFeatures"));
        assertEquals(Optional.of(EsmUtils.getRepresentationTypes(f.rowsField)), EsmUtils.getCandidates(f.rowsField, "representationComponent"));
        assertTrue(EsmUtils.getCandidates(f.rowActionForm, "postCallAccessNavigation").isPresent());
        assertTrue(EsmUtils.getCandidates(f.titleField, "actionContainer").isEmpty(), "DataField is not a PerformableAction");
    }
}
