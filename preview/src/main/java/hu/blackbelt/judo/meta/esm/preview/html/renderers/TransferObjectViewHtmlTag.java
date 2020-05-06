package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class TransferObjectViewHtmlTag extends TagRenderer<TransferObjectView> {

	public TransferObjectViewHtmlTag() {
		super(
				(t) -> "<div class=\"TransferObjectView\" id=\"" + HtmlRenderer.getId(t.getElement()) + "\">", 
				(t) -> "</div>");
	}

}
