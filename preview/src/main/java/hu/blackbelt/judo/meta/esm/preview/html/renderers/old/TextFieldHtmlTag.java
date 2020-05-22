package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.TextField;

public class TextFieldHtmlTag extends TagRenderer<TextField> {

	public TextFieldHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();

					String id = HtmlRenderer.getId(t.getLast());

					sb.append("<span id=\"" + id +"\">");						
					sb.append(t.getElement().getText());
					sb.append("</span>");

					return sb.toString();
				}, (t) -> "");
	}

}
