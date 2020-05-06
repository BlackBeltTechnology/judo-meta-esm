package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.TimestampType;

public class TimestampTypeFormHtmlTag extends TagRenderer<TimestampType> {

	public TimestampTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					if (t.isEditMode()) {
						String id = HtmlRenderer.getId(t.getLast()) + "__input";
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
							sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("<input class=\"TimestampType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
						sb.append("<label for=\"" + id + " \" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					} else {
						sb.append("<span>2012.12.12 13:68:22.111</span>");
					}					
					return sb.toString();
				}, (t) -> "");
	}

}
