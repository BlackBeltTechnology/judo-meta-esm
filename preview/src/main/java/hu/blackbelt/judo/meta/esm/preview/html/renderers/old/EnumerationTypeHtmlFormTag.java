package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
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
						String id = HtmlRenderer.getId(t.getLast()) + "__input";

						if (EnumWidget.RADIO.equals(e)) {
							sb.append("<div class=\"mdl-enumerationfield\">\n");
							if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
							}
							sb.append("<p class=\"mdl-enumerationfield-title\">" + d.getLabel() + "</p>");

							for (EnumerationMember m : t.getElement().getMembers()) {
								sb.append("<label class=\"mdl-radio mdl-js-radio mdl-js-ripple-effect\" for=\"" + m.getFQName() +"\">\n" + 
										"  <input checked class=\"mdl-radio__button\" id=\""+ m.getFQName() + "\" name=\""+ d.getFQName() + "\" type=\"radio\"\n" + 
										"   value=\"on\">\n" + 
										"  <span class=\"mdl-radio__label\">" + m.getName() + "</span>\n" + 
										"</label>\n");
							}
							sb.append("</div>");
						} else  if (EnumWidget.COMBO.equals(e)) {

							sb.append("<div class=\"mdl-textfield mdl-js-textfield mdl-textfield--floating-label getmdl-select\">");
							if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
							}
							sb.append("<input class=\"mdl-textfield__input\" type=\"text\" id=\"" + id + "\" readonly />");

							sb.append("  <input type=\"hidden\" name=\"" + id + "\"/>");						

							sb.append("<i class=\"mdl-icon-toggle__label material-icons\">keyboard_arrow_down</i>");
							sb.append("<label class=\"mdl-textfield__label\" for=\"" + id + "\">" + t.getLast().getLabel() + "</label>");
							sb.append("<ul class=\"mdl-menu mdl-menu--bottom-left mdl-js-menu\" for=\"" + id +"\" >");

							for (EnumerationMember m : t.getElement().getMembers()) {
								sb.append("<li class=\"mdl-menu__item\" data-val=\"" + m.getName() + "\">" + m.getName() + "</li>");
							}
							sb.append("</ul>");
							sb.append("</div>");

						}
					} else {
						String id = d.getFQName();

						sb.append("<div class=\"mdl-textfield mdl-textfield--floating-label has-placeholder\">\n");
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("  <p class=\"mdl-textfield__input\" type=\"text\" id=\"" + id +"\">");						
						sb.append(t.getElement().getMembers().get(0).getName());
						sb.append("</p>");
						sb.append("  <label class=\"mdl-textfield__label\" for=\"" + id + "\">" + d.getLabel() + "</label>\n"); 
						sb.append("</div>");

					}

					return sb.toString();
				}, (t) -> "");
		}

}
