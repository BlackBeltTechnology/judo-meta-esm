package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;

public class TransferObjectFormHtmlTag extends TagRenderer<TransferObjectForm> {

	public TransferObjectFormHtmlTag() {
		super(
				(t) -> "<div class=\"TransferObjectForm\" id=\"" + HtmlRenderer.getId(t.getElement()) + "\">", 
				(t) -> "</div>");
	}

}
