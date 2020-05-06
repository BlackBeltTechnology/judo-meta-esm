package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.TabBar;

public class GroupHtmlFormTag extends TagRenderer<Group> {

	public GroupHtmlFormTag() {
		super(
				(t) -> {
					StringBuilder sb = new StringBuilder();
				
					sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "\" class=\""+ ("".equals(t.getElement().getLabel()) || (t.getElement().eContainer() instanceof TabBar) ? "" : "card") + "\">");
					if (!"".equals(t.getElement().getLabel()) && !(t.getElement().eContainer() instanceof TabBar)) {
						   sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__header\"><span>");
						   sb.append("<h5>");
						   if ((t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName()))) {
							   sb.append("<i class=\"material-icons left\" style=\"font-size: 2rem;\">" + t.getElement().getIconName() + "</i>");
						   }
						   sb.append(t.getElement().getLabel());
						   sb.append("</h5></span></div>");
					}
					sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__container\">");
	
				    return sb.toString(); }, 				
			(t) -> "</div></div>");
		}

}
