package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.sirius.tree.DTreeItem;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.preview.DTreeTraverser;
import hu.blackbelt.judo.meta.esm.preview.DTreeTraverser.TraverseProcessor;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlTraverseProcessor.TagRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlTraverseProcessor.TagRendererParams;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.EnumWidget;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.impl.DataFieldImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.ReferenceFieldImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.TransferObjectFormImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.TransferObjectTableImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.TransferObjectViewImpl;

public class BodyTagTraverseProcessor extends HtmlTraverseProcessor {

	private static Map<Class<?>, TagRenderer> renderers = new HashMap<>(); {
		// Visual element
		renderers.put(TransferObjectTable.class, new TagRenderer<TransferObjectTable>(
				(t) -> "<div class=\"TransferObjectTable\" id=\"" + getId(t.getElement()) + "\">", 
				(t) -> "</div>"));


		// Container types
		renderers.put(TransferObjectView.class, new TagRenderer<TransferObjectView>(
				(t) -> "<div class=\"TransferObjectView\" id=\"" + getId(t.getElement()) + "\">", 
				(t) -> "</div>"));


		renderers.put(TransferObjectForm.class, new TagRenderer<TransferObjectForm>(
				(t) -> "<div class=\"TransferObjectForm\" id=\"" + getId(t.getElement()) + "\">", 
				(t) -> "</div>"));

		renderers.put(Group.class, new TagRenderer<Group>(
				(t) -> "<div id=\"" + getId(t.getElement()) + "\" class=\""+ ("".equals(t.getElement().getLabel()) ? "" : "card") +"\">" + 
					   ("".equals(t.getElement().getLabel()) ? "" :
						   "  <div id=\"" + getId(t.getElement()) + "-header\">" + 
						   "    <div><h5>" + t.getElement().getLabel() + "</h5></div>" + 
						   "  </div>") + 
					   "  <div id=\"" + getId(t.getElement()) + "-container\">\n", 				
				(t) -> "</div></div>"));

		renderers.put(OperationForm.class, new TagRenderer<OperationForm>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					sb.append("<div name=\"" + getId(t.getElement()) + "\" id=\"" + getId(t.getElement()) + "\" >");
					sb.append("<button name=\"" + getId(t.getElement()) + "__button\" id=\"" + getId(t.getElement()) + "__button\" class=\"waves-effect waves-light btn btn-block\">" +  t.getElement().getLabel() + "</button>");
					sb.append("</div>");
					return sb.toString();
				}, (t) -> ""));

		
		// Field types
		// TODO: Reference field have to be extracted
		renderers.put(ReferenceField.class, new TagRenderer<ReferenceField>(
				(t) -> "<div class=\"ReferenceField\" id=\"" + getId(t.getElement()) + "\">", 
				(t) -> "</div>"));

		renderers.put(DataField.class, new TagRenderer<DataField>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					sb.append("<div id=\"" + getId(t.getElement()) + "\" class=\"input-field\">");					
					DataType dataType = t.getElement().getDataFeature().getMember().getDataType();
					sb.append(resolveRedererForClass(dataType.getClass()).getStartTag(new TagRendererParams(dataType, appendElement(t.getStack(), t.getElement()))));
					sb.append(resolveRedererForClass(dataType.getClass()).getEndTag(new TagRendererParams(dataType, appendElement(t.getStack(), t.getElement()))));					
					return sb.toString();
				},
				(t) -> "</div>"));

		renderers.put(NumericType.class, new TagRenderer<NumericType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					sb.append("<input class=\"NumericType\" type=\"number\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		renderers.put(TimestampType.class, new TagRenderer<TimestampType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					sb.append("<input class=\"TimestampType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + " \" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		renderers.put(DateType.class, new TagRenderer<DataType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					sb.append("<input class=\"DateType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + " \" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));


		renderers.put(PasswordType.class, new TagRenderer<PasswordType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					sb.append("<input class=\"PasswordType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		renderers.put(StringType.class, new TagRenderer<StringType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					sb.append("<input class=\"StringType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\""+ "\"/>"); // "data-length=\"" + t.getElement().getMaxLength()  
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

				
		renderers.put(BooleanType.class, new TagRenderer<BooleanType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					sb.append("<input class=\"BooleanType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		
		renderers.put(EnumerationType.class, new TagRenderer<EnumerationType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					DataField d = (DataField) t.getLast();
					EnumWidget e = d.getEnumWidget();
					if (EnumWidget.COMBO.equals(e)) {
						sb.append("<select>\\n\" + \n");
					} else {						
						sb.append("<h5>" +  d.getLabel() + "</h5>");
					}

					
					for (EnumerationMember m : t.getElement().getMembers()) {
						if (EnumWidget.RADIO.equals(e)) {
							sb.append("    <p>\n" + 
									"      <label>\n" + 
									"        <input class=\"with-gap\" name=\"" + t.getElement().getFQName() + "\" type=\"radio\"  />\n" + 
									"        <span>" + m.getName() + "</span>\n" + 
									"      </label>\n" + 
									"    </p>\n");														
						} else {									
							sb.append("<option value=\"" + m.getOrdinal() + "\">" + m.getName() +"</option>\n");
						}
					}					

					
					if (EnumWidget.COMBO.equals(e)) {
						sb.append("</select>\n <label>" +  d.getLabel() + "</label>");
					} else {						
					}

					return sb.toString();
				}, (t) -> ""));

		
		renderers.put(EObject.class, new TagRenderer<EObject>(
				(t) -> {
					return "";
				}, (t) -> ""));

	}

	@Override
	Map<Class<?>, TagRenderer> getRenderds() {
		return renderers;
	}
}
