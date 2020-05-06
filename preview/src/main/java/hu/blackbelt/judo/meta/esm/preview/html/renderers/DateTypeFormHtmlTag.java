package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.DateType;

public class DateTypeFormHtmlTag extends TagRenderer<DateType> {

	public DateTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					if (t.isEditMode()) {
						String id = HtmlRenderer.getId(t.getLast()) + "__input";
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
							sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("<input class=\"DateType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
						sb.append("<label for=\"" + id + " \" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					} else {
						sb.append("<span>2012.12.12</span>");
					}					
					return sb.toString();
				}, (t) -> "");
	}

}
