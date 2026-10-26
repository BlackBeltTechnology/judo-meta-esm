package hu.blackbelt.judo.meta.esm.runtime;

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

import hu.blackbelt.judo.meta.esm.EsmPackage;
import hu.blackbelt.judo.meta.esm.operation.OperationPackage;
import hu.blackbelt.judo.meta.esm.structure.StructurePackage;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Task 1.14: every Designer property picker is answered by the candidate dispatcher, and the odesign delegates to
 * it. Pickers still using inline AQL or a legacy function are listed in {@code odesign-picker-allowlist.txt}; the
 * list may only shrink (task 4.2 empties it).
 */
class OdesignPickerCoverageTest {

    static final File ODESIGN = new File("../designer/description/esm.odesign");
    static final File ALLOW_LIST = new File("src/test/resources/odesign-picker-allowlist.txt");

    /** Delegating form: {@code aql:self.getCandidates('feature')}, optionally followed by {@code ->prepend(null)}. */
    static final Pattern DELEGATING = Pattern.compile("aql:self\\.getCandidates\\('\\w+'\\)(->prepend\\(null\\))?");

    /**
     * Pickers the dispatcher deliberately does not answer, with the reason. Keyed by widget name.
     */
    static final Set<String> EXCLUDED = Set.of(
        // dialog-internal selects that fill a dialog variable, not a feature (the list editor's add value is the
        // answered feature: appliedAnnotations / mimeTypes)
        "SelectAnnotationGroup::Select",
        "SelectMimeTypeGroup::Select",
        // namespace location of an element: relocation targets (task 3.6)
        "package",
        // empty widgets without value or edit operation, deleted by task 4.7
        "Operation::TransferObjectPropertiesGroup::Modifier",
        "VisualElement::TabluarReference::OnBlur",
        // unnamed reference widget without referenceNameExpression (TabularReferenceField target table link)
        ""
    );

    /** Virtual features answered from task group 2 (field editing); covered once they are registered. */
    static final Set<String> PENDING_VIRTUAL = Set.of("cardinality", "aggregation", "composition", "featuresAsOptional");

    record Picker(String key, String widget, String domain, String feature, String candidates) {
    }

    static List<Picker> pickers() throws Exception {
        Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ODESIGN).getDocumentElement();
        List<Picker> result = new ArrayList<>();
        NodeList all = root.getElementsByTagName("*");
        for (int i = 0; i < all.getLength(); i++) {
            Element e = (Element) all.item(i);
            String type = e.getAttribute("xsi:type");
            boolean select = type.equals("properties:SelectDescription") || type.equals("properties:RadioDescription");
            boolean reference = type.endsWith("ExtReferenceDescription");
            if (!select && !reference) {
                continue;
            }
            String feature = reference ? referenceName(e) : setFeature(e);
            String domain = EnumCandidatesTestSupport.domainClass(e);
            String name = e.getAttribute("name");
            result.add(new Picker(domain + "|" + name + "|" + feature, name, domain, feature, e.getAttribute("candidatesExpression")));
        }
        return result;
    }

    private static String referenceName(Element e) {
        String expression = e.getAttribute("referenceNameExpression");
        if (expression.startsWith("aql:'") && expression.endsWith("'")) {
            return expression.substring(5, expression.length() - 1);
        }
        return expression.isEmpty() ? null : expression;
    }

    /** The feature a select edits: the first SetValue's feature (multi-feature edits are virtual features). */
    private static String setFeature(Element widget) {
        NodeList nested = widget.getElementsByTagName("*");
        Set<String> features = new TreeSet<>();
        for (int i = 0; i < nested.getLength(); i++) {
            Element n = (Element) nested.item(i);
            if (n.getAttribute("xsi:type").endsWith("SetValue")) {
                features.add(n.getAttribute("featureName"));
            }
        }
        String name = widget.getAttribute("name").toLowerCase();
        for (String virtual : PENDING_VIRTUAL) {
            if (name.endsWith("::" + virtual.toLowerCase()) || name.equals(virtual.toLowerCase())) {
                return virtual;
            }
        }
        String last = name.substring(name.lastIndexOf(':') + 1);
        if (last.equals("addfeature")) {
            return "additionalMaskFeatures"; // list dialog adding to additionalMaskFeatures
        }
        if (features.isEmpty()) {
            // edited through a service call (e.g. setEntityAbstract): the widget is named after the feature
            return last.isEmpty() ? null : Character.toLowerCase(widget.getAttribute("name").substring(widget.getAttribute("name").lastIndexOf(':') + 1).charAt(0))
                + widget.getAttribute("name").substring(widget.getAttribute("name").lastIndexOf(':') + 2);
        }
        // the edited feature is the one named like the widget, else the first one
        return features.stream().filter(f -> f.equalsIgnoreCase(last)).findFirst().orElse(features.iterator().next());
    }

    /** Classes whose instances a picker on {@code domain} may edit (the domain family, and members of references). */
    static List<EClass> editedClasses(String domain) {
        EClass domainClass = EnumCandidatesTestSupport.eClass(domain);
        List<EClass> result = new ArrayList<>();
        if (domainClass == null) {
            return result;
        }
        List<EClass> roots = new ArrayList<>(List.of(domainClass));
        if (domainClass == StructurePackage.Literals.DATA_FEATURE_REFERENCE) {
            roots.add(StructurePackage.Literals.DATA_MEMBER);
        } else if (domainClass == StructurePackage.Literals.RELATION_FEATURE_REFERENCE) {
            roots.add(StructurePackage.Literals.RELATION_FEATURE);
        } else if (domainClass == OperationPackage.Literals.OPERATION_REFERENCE) {
            roots.add(OperationPackage.Literals.OPERATION);
            roots.add(OperationPackage.Literals.PARAMETER);
        } else if (domainClass == hu.blackbelt.judo.meta.esm.ui.UiPackage.Literals.MENU_ITEM_OPERATION) {
            roots.add(hu.blackbelt.judo.meta.esm.ui.UiPackage.Literals.OPERATION_FORM); // its operationForm
        }
        for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
            for (EClassifier c : sub.getEClassifiers()) {
                if (c instanceof EClass candidate && roots.stream().anyMatch(r -> r == candidate || candidate.getEAllSuperTypes().contains(r))) {
                    result.add(candidate);
                }
            }
        }
        return result;
    }

    static boolean answered(String domain, String feature) {
        List<EClass> classes = editedClasses(domain);
        if (classes.isEmpty()) {
            // group without (valid) domainClass in the odesign: any class owning the feature
            classes = editedClasses("ecore::any");
            for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
                for (EClassifier c : sub.getEClassifiers()) {
                    if (c instanceof EClass candidate && candidate.getEStructuralFeature(feature) != null) {
                        classes.add(candidate);
                    }
                }
            }
        }
        for (EClass type : classes) {
            if (EsmFieldRules.lookup(type, feature).filter(r -> r.candidates() != null).isPresent()) {
                return true;
            }
            EStructuralFeature structural = type.getEStructuralFeature(feature);
            if (structural instanceof EAttribute attribute) {
                Class<?> instanceClass = attribute.getEAttributeType().getInstanceClass();
                if (attribute.getEAttributeType() instanceof EEnum || instanceClass == boolean.class || instanceClass == Boolean.class) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void everyPickerIsAnsweredByTheDispatcher() throws Exception {
        List<String> unanswered = new ArrayList<>();
        for (Picker picker : pickers()) {
            if (EXCLUDED.contains(picker.widget()) || (picker.feature() != null && PENDING_VIRTUAL.contains(picker.feature()))) {
                continue;
            }
            if (picker.feature() == null || !answered(picker.domain(), picker.feature())) {
                unanswered.add(picker.key());
            }
        }
        assertEquals(List.of(), unanswered);
    }

    @Test
    void inlinePickersAreOnTheShrinkingAllowList() throws Exception {
        Set<String> notDelegating = new TreeSet<>();
        for (Picker picker : pickers()) {
            if (EXCLUDED.contains(picker.widget())) {
                continue;
            }
            if (!DELEGATING.matcher(picker.candidates()).matches()) {
                notDelegating.add(picker.key());
            }
        }
        Set<String> allowed = new TreeSet<>(
            Files.readAllLines(ALLOW_LIST.toPath()).stream().map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList()
        );
        Set<String> newInline = new TreeSet<>(notDelegating);
        newInline.removeAll(allowed);
        Set<String> obsolete = new TreeSet<>(allowed);
        obsolete.removeAll(notDelegating);
        assertEquals(Set.of(), newInline, "picker(s) with inline candidates not on the allow list: delegate to getCandidates");
        assertEquals(Set.of(), obsolete, "allow list entries that now delegate (or no longer exist): remove them");
    }

    /** Small adapter around the XML/EClass helpers shared with {@code EnumCandidatesTest}. */
    static final class EnumCandidatesTestSupport {

        static String domainClass(Element e) {
            Node p = e;
            while (p instanceof Element el) {
                if (!el.getAttribute("domainClass").isEmpty()) {
                    return el.getAttribute("domainClass");
                }
                p = p.getParentNode();
            }
            return "";
        }

        static EClass eClass(String domain) {
            String[] parts = domain.split("::");
            if (parts.length < 2) {
                return null;
            }
            for (EPackage sub : EsmPackage.eINSTANCE.getESubpackages()) {
                if (sub.getName().equals(parts[0]) && sub.getEClassifier(parts[1]) instanceof EClass c) {
                    return c;
                }
            }
            return null;
        }
    }
}
