package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.EnumWidget;

public class EnumerationTypeHtmlFormTag extends TagRenderer<EnumerationType> {

	public EnumerationTypeHtmlFormTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();					
					DataField d = (DataField) t.getLast();
					EnumWidget e = d.getEnumWidget();
					
					if (t.isEditMode()) {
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
					} else {
						sb.append("<span>" + t.getElement().getMembers().get(0) + "</span>");
					}

					return sb.toString();
				}, (t) -> "");
		}

}
