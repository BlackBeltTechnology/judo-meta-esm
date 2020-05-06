package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.NumericType;

public class NumericTypeFormHtmlTag extends TagRenderer<NumericType> {

	public NumericTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = HtmlRenderer.getId(t.getLast()) + "__input";
					if (t.isEditMode()) {
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
							sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("<input class=\"NumericType\" type=\"number\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
						sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					} else {
						sb.append("<span>0.00</span>");
					}
					return sb.toString();
				}, (t) -> "");
	}

}
