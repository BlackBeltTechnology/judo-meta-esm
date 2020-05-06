package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.EnumWidget;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class BodyTagRenderer extends HtmlRenderer {

	private static Map<Class<?>, TagRenderer> renderers = new HashMap<>(); {
		// Visual element
		renderers.put(TransferObjectTable.class, new TagRenderer<TransferObjectTable>(
				(t) -> { StringBuilder sb = new StringBuilder();
						sb.append("<div class=\"TransferObjectTable\" id=\"" + getId(t.getElement()) + "\">");
						sb.append("\n" + 
						"      <table class=\"highlight responsive-table\">\n" + 
						"        <thead>\n" + 
						"          <tr>\n");
					
						for (Column col : t.getElement().getColumns()) {
							sb.append("<th>" + col.getLabel() + "</th>");
						}

						
						sb.append("          </tr>\n" + 
						"        </thead>\n" + 
						"\n" + 
						"        <tbody>\n");


						for (int i = 0; i < t.getElement().getMaxVisibleElements(); i++) {
							sb.append("<tr>");
							for (Column col : t.getElement().getColumns()) {
								sb.append("<td>" + col.getLabel() + " - " + i + "</td>");
							}							
							sb.append("</tr>");
						}						
						sb.append("        </tbody>\n" + 
						"      </table>");
						
						
						return sb.toString();
						}, 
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
						   "    <span>" +
							
						   "<h5>" + (t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName()) ?  "<i class=\"material-icons left\" style=\"font-size: 2rem;\">" + t.getElement().getIconName() + "</i>" : "") +
						   t.getElement().getLabel() + "</h5></span>" + 
						   "  </div>") + 
					   "  <div id=\"" + getId(t.getElement()) + "-container\">\n", 				
				(t) -> "</div></div>"));

		renderers.put(OperationForm.class, new TagRenderer<OperationForm>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					sb.append("<div name=\"" + getId(t.getElement()) + "\" id=\"" + getId(t.getElement()) + "\" >");
					sb.append("<button name=\"" + getId(t.getElement()) + "__button\" id=\"" + getId(t.getElement()) + "__button\" class=\"waves-effect waves-light btn btn-block\">" +  
							(t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName()) ?  "<i class=\"material-icons medium left\">" + t.getElement().getIconName() + "</i>" : "") +
							t.getElement().getLabel() + "</button>");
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
					if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
						sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					}
					sb.append("<input class=\"NumericType\" type=\"number\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		renderers.put(TimestampType.class, new TagRenderer<TimestampType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
						sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					}
					sb.append("<input class=\"TimestampType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + " \" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		renderers.put(DateType.class, new TagRenderer<DataType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
						sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					}
					sb.append("<input class=\"DateType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + " \" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));


		renderers.put(PasswordType.class, new TagRenderer<PasswordType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
						sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					}
					sb.append("<input class=\"PasswordType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

		renderers.put(StringType.class, new TagRenderer<StringType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
						sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					}
					sb.append("<input class=\"StringType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\""+ "\"/>"); // "data-length=\"" + t.getElement().getMaxLength()  
					sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					return sb.toString();
				}, (t) -> ""));

				
		renderers.put(BooleanType.class, new TagRenderer<BooleanType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = getId(t.getLast()) + "__input";
					//if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
					//	sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					//}
					sb.append("  <!-- Switch -->\n" + 
					"  <div class=\"switch\">\n" + 
					"    <label>\n" + 
					"      Off\n" + 
					"      <input class=\"BooleanType\" type=\"checkbox\" name=\"" + id + "\" id=\"" + id + "\"/>" +
					"      <span class=\"lever\"></span>\n" + 
					"      On\n" + 
					"    </label>\n" + 
					"  </div>");
					
					return sb.toString();
				}, (t) -> ""));

		
		renderers.put(EnumerationType.class, new TagRenderer<EnumerationType>(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					DataField d = (DataField) t.getLast();
					EnumWidget e = d.getEnumWidget();
					if (EnumWidget.COMBO.equals(e)) {
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
							sb.append("<i class=\"material-icons\" style=\"font-size: 2rem\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("<select>\\n\" + \n");
					} else {		
						sb.append("<h5>"  +
								(t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName()) ?  "<i class=\"material-icons left\" style=\"font-size: 2rem\">" + t.getLast().getIconName() + "</i>" : "") +
								d.getLabel() + "</h5>");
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
