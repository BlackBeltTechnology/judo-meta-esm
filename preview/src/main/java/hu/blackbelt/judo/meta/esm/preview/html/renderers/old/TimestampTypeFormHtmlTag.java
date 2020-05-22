package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.TimestampType;

public class TimestampTypeFormHtmlTag extends TagRenderer<TimestampType> {

	public TimestampTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = HtmlRenderer.getId(t.getLast()) + "__input";
					if (t.isEditMode()) {
						sb.append("<div class=\"mdl-textfield mdl-js-textfield mdl-textfield--floating-label\">\n");
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("  <input class=\"mdl-textfield__input\" type=\"text\" id=\"" + id + "\" pattern=\"[A-Z,a-z, ]*\">\n" + 
								"  <label class=\"mdl-textfield__label\" for=\"" + id + "\">" + t.getLast().getLabel() + "</label>\n" + 
								"  <span class=\"mdl-textfield__error\">Letters and spaces only</span>\n" + 
								"</div>");

					} else {
						sb.append("<div class=\"mdl-textfield mdl-textfield--floating-label has-placeholder\">\n");
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("  <p class=\"mdl-textfield__input\" type=\"text\" id=\"" + id +"\">");						
						sb.append("2012.12.12 13:22:45.222");
						sb.append("</p>");
						sb.append("  <label class=\"mdl-textfield__label\" for=\"" + id + "\">" + t.getLast().getLabel() + "</label>\n"); 
						sb.append("</div>");						
					}					
					return sb.toString();
				}, (t) -> "");
	}

}
