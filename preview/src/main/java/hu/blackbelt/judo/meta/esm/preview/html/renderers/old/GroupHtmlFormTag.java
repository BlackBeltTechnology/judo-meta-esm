package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.TabBar;

public class GroupHtmlFormTag extends TagRenderer<Group> {

	public GroupHtmlFormTag() {
		super(
				(t) -> {
					StringBuilder sb = new StringBuilder();
				
//					sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "\" class=\""+ ("".equals(t.getElement().getLabel()) || (t.getElement().eContainer() instanceof TabBar) ? "" : "card") + "\">");

					if (t.getElement().eContainer() instanceof TabBar) {
						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__tab\" class=\"mdl-tabs__panel");
						if (t.getElement().eContainer().eContents().indexOf(t.getElement()) == 0) {
							sb.append(" is-active");
						}
						sb.append("\">");
					}

					
					sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + 
							"\" class=\""+ ("".equals(t.getElement().getLabel()) || (t.getElement().eContainer() instanceof TabBar) ? "" : "mdl-shadow--2dp "));
					
					if (!(t.getElement().eContainer() instanceof TabBar) && t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName())) {
						sb.append("group-fab-container");
					}
							
							
					sb.append("\">");

					if (!(t.getElement().eContainer() instanceof TabBar) && t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName())) {

						sb.append("<div class=\"mdl-color--accent mdl-color-text--white group-fab\">\n" + 
								"					<i class=\"material-icons group-fab-icon\">" + t.getElement().getIconName() + "</i>\n" + 
									"</div>");
					}

					if (!"".equals(t.getElement().getLabel()) && !(t.getElement().eContainer() instanceof TabBar)) {
						   sb.append("<div class=\"group-header\" id=\"" + HtmlRenderer.getId(t.getElement()) + "__header\"><span>");
						   sb.append("<h5>");
						   //if ((t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName()))) {
						   //   sb.append("<i class=\"material-icons left\" style=\"font-size: 2rem;\">" + t.getElement().getIconName() + "</i>");
						   // }
						   sb.append(t.getElement().getLabel());
						   sb.append("</h5></span></div>");
					}
					sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__container\">");


					
				    return sb.toString(); }, 				
			(t) -> { 
					StringBuilder sb = new StringBuilder();
					sb.append("</div></div>");
					if (t.getElement().eContainer() instanceof TabBar) {
						sb.append("</div>");
					}
					return sb.toString();
			});
		}

}
