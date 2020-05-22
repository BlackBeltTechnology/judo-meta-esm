package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;

public class ReferenceFieldHtmlTag extends TagRenderer<ReferenceField> {

	public ReferenceFieldHtmlTag() {
		super(
				(t) -> "<div class=\"ReferenceField\" id=\"" + HtmlRenderer.getId(t.getElement()) + "\">", 
				(t) -> "</div>");
	}

}
