package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class StringTypeHtmlTagOld extends TagRenderer<StringType> {

	public StringTypeHtmlTagOld() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();

					String id = HtmlRenderer.getId(t.getLast()) + "__input";

					if (t.isEditMode()) {

						/*
						sb.append("<div class=\"mdl-textfield mdl-js-textfield mdl-textfield--floating-label\"");
						
						sb.append(">\n");
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("  <input class=\"mdl-textfield__input\" type=\"text\" id=\"" + id + "\" pattern=\"[A-Z,a-z, ]*\"");						
						sb.append("  value=\"" + t.getLast().getLabel() + "\"");						
						sb.append(">");
						sb.append("  <label class=\"mdl-textfield__label\" for=\"" + id + "\">" + t.getLast().getLabel() + "</label>\n" + 
								"  <span class=\"mdl-textfield__error\">Letters and spaces only</span>\n" + 
								"</div>");
								*/
						sb.append(
						"<label class=\"mdc-text-field mdc-text-field--filled\" data-mdc-auto-init=\"MDCTextField\">\n" + 
						"  <span class=\"mdc-text-field__ripple\"></span>\n" + 
						"  <input class=\"mdc-text-field__input\" type=\"text\" aria-labelledby=\"label\">\n" + 
						"  <span id=\"label\" class=\"mdc-floating-label\">Input Label</span>\n" + 
						"  <span class=\"mdc-line-ripple\"></span>\n" + 
						"</label>"
						);
					} else {
						sb.append("<div class=\"mdl-textfield mdl-textfield--floating-label has-placeholder\">\n");
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("  <p class=\"mdl-textfield__input\" type=\"text\" id=\"" + id +"\">");						
						sb.append(t.getLast().getLabel());
						sb.append("</p>");
						sb.append("  <label class=\"mdl-textfield__label\" for=\"" + id + "\">" + t.getLast().getLabel() + "</label>\n"); 
						sb.append("</div>");						
					}

					return sb.toString();
				}, (t) -> "");
	}

}
