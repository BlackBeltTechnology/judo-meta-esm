package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.BooleanType;

public class BooleanTypeFormHtmlTag extends TagRenderer<BooleanType> {

	public BooleanTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = HtmlRenderer.getId(t.getLast()) + "__input";

					if (t.isEditMode()) {
						sb.append("<label class=\"mdl-switch mdl-js-switch mdl-js-ripple-effect\" for=\"" + id + "\">\n" + 
								"  <span class=\"mdl-switch__label\">"+ t.getLast().getLabel() + "</span>\n" + 
								"  <input type=\"checkbox\" id=\""+ id + "\" class=\"mdl-switch__input\">\n" + 
						"</label>");

					} else {
						sb.append("<div class=\"mdl-textfield mdl-textfield--floating-label has-placeholder\">\n");
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
								sb.append("  <i class=\"material-icons mdl-textfield__icon--leading\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("  <p class=\"mdl-textfield__input\" type=\"text\" id=\"" + id +"\">");						
						sb.append("Yes");
						sb.append("</p>");
						sb.append("  <label class=\"mdl-textfield__label\" for=\"" + id + "\">" + t.getLast().getLabel() + "</label>\n"); 
						sb.append("</div>");
					}										
					return sb.toString();
				}, (t) -> "");
	}

}
