package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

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
					/*
					String id = HtmlRenderer.getId(t.getElement());
					if (t.getElement().getTabs().size() > 0) {
						sb.append("<div id=\"" + id + "\" class=\"mdl-tabs mdl-js-tabs mdl-js-ripple-effect\">");
						sb.append("<div id=\"" + id + "__header\" class=\"mdl-tabs__tab-bar\">");
						for (Group g : t.getElement().getTabs()) {
							sb.append("<a href=\"#" + HtmlRenderer.getId(g) + "__tab\" class=\"mdl-tabs__tab\">" + g.getLabel() + "</a>" );
						}
						sb.append("</div>");
						sb.append("<div id=\"" + HtmlRenderer.getId(t.getElement()) + "__container\">");

					} */
					return sb.toString(); }, 				
			(t) -> "<!--</div></div>-->");
		}

}
