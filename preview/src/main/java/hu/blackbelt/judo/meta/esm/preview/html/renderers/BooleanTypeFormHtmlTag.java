package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.BooleanType;

public class BooleanTypeFormHtmlTag extends TagRenderer<BooleanType> {

	public BooleanTypeFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					String id = HtmlRenderer.getId(t.getLast()) + "__input";
					//if (t.getLast().getIconName() != null && !"".equals(t.getLast().getIconName())) {
					//	sb.append("<i class=\"material-icons prefix\">" + t.getLast().getIconName() + "</i>");
					//}
					if (t.isEditMode()) {
						sb.append("  <!-- Switch -->\n" + 
						"  <div class=\"switch\">\n" + 
						"    <label>\n" + 
						"      Off\n" + 
						"      <input class=\"BooleanType\" type=\"checkbox\" name=\"" + id + "\" id=\"" + id + "\"/>" +
						"      <span class=\"lever\"></span>\n" + 
						"      On\n" + 
						"    </label>\n" + 
						"  </div>");
					} else {
						sb.append("<span>Yes</span>");
					}										
					return sb.toString();
				}, (t) -> "");
	}

}
