package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.PasswordType;

public class PasswordTypeFormHtmlTag extends TagRenderer<PasswordType> {

	public PasswordTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = HtmlRenderer.getId(t.getLast()) + "__input";
					if (t.isEditMode()) {
						if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
							sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
						}
						sb.append("<input class=\"PasswordType\" type=\"text\" name=\"" + id + "\" id=\"" + id + "\" class=\"validate\"/>"); 
						sb.append("<label for=\"" + id + "\" data-error=\"Invalid\">" + t.getLast().getLabel() + "</label>");
					} else {
						sb.append("<span>*****</span>");
					}					
					return sb.toString();
				}, (t) -> "");
	}

}
