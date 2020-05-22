package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.CssRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.Padding;
import hu.blackbelt.judo.meta.esm.ui.TextField;

public class TextFieldCss extends TagRenderer<TextField> {

	public TextFieldCss() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();

					String id = HtmlRenderer.getId(t.getLast());

					sb.append("#" + HtmlRenderer.getId(t.getElement()) + " {");
//					if (t.getElement().getPadding() == Padding.YES) {
//						sb.append("margin: 5px;");								
//					}
					sb.append("}");
					
					return sb.toString();
				}, (t) -> "");
	}

}
