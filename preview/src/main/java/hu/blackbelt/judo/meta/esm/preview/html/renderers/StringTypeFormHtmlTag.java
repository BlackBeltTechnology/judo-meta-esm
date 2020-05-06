package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.StringType;

public class StringTypeFormHtmlTag extends TagRenderer<StringType> {

	public StringTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					if (t.isEditMode()) {
						String id = HtmlRenderer.getId(t.getLast()) + "__input";
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
							sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("<input class=\"StringType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\""+ "\"/>"); // "data-length=\"" + t.getElement().getMaxLength()  
						sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					} else {
						sb.append("<span>" + t.getLast().getLabel() + "</span>");
					}					
					return sb.toString();
				}, (t) -> "");
	}

}
