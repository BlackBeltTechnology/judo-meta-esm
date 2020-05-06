package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import java.util.function.Function;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRendererParams;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.TabBar;

public class TabBarHtmlTag extends TagRenderer<TabBar> {

	public TabBarHtmlTag(final Function<Class<?>, TagRenderer> resolver) {
		super(
				(t) -> {
					StringBuilder sb = new StringBuilder();
					if (t.getElement().getTabs().size() > 0) {
						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "\">");

						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__header\"><span>");

						sb.append("<ul class=\"tabs\">");
						//sb.append("<li>dummy</li>");
						for (Group g : t.getElement().getTabs()) {
							sb.append("<li class=\"tab\"><a href=\"#" + HtmlRenderer.getId(g) + "\">" + g.getLabel() + "</a></li>" );
						}
						sb.append("</ul>");

						sb.append("</div>");
						
						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__container\">");


//						for (Group g : t.getElement().getTabs()) {
//							sb.append(resolver.apply(g.getClass()).getStartTag(new TagRendererParams(g, HtmlRenderer.appendElement(t.getStack(), g))));
//							sb.append(resolver.apply(g.getClass()).getEndTag(new TagRendererParams(g, HtmlRenderer.appendElement(t.getStack(), g))));
//						}

						/*
						"      <ul class=\"tabs\">\n" + 
						"        <li class=\"tab col s3\"><a href=\"#test1\">Test 1</a></li>\n" + 
						"        <li class=\"tab col s3\"><a class=\"active\" href=\"#test2\">Test 2</a></li>\n" + 
						"        <li class=\"tab col s3 disabled\"><a href=\"#test3\">Disabled Tab</a></li>\n" + 
						"        <li class=\"tab col s3\"><a href=\"#test4\">Test 4</a></li>\n" + 
						"      </ul>";
						*/

						/*
						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "\" class=\""+ ("".equals(t.getElement().getLabel()) ? "" : "card") + "\">");
						if (!"".equals(t.getElement().getLabel())) {
							   sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__header\"><span>");
							   sb.append("<h5>");
							   if ((t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName()))) {
								   sb.append("<i class=\"material-icons left\" style=\"font-size: 2rem;\">" + t.getElement().getIconName() + "</i>");
							   }
							   sb.append(t.getElement().getLabel());
							   sb.append("</h5></span></div>");
						}
						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__container\">");
						*/						
					}
					return sb.toString(); }, 				
			(t) -> "</div></div>");
		}

}
