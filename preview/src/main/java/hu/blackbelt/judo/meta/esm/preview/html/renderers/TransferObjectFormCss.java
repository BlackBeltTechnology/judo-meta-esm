package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.CssRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.Padding;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class TransferObjectFormCss extends TagRenderer<TransferObjectForm> {

	public TransferObjectFormCss() {
		super(
				(t) -> {
					
					StringBuffer sb = new StringBuffer();
					sb.append("#" + HtmlRenderer.getId(t.getElement()) + " {");

//					if (t.getElement().getPadding() == Padding.YES) {
//						sb.append("padding: 5px;");								
//					}
					
					sb.append("display:flex;");					
					sb.append("flex-direction:" + CssRenderer.getEffectiveLayout(t.getElement()) + ";");
					sb.append("flex-wrap:" + CssRenderer.getWrap(t.getElement()) + ";");
					sb.append("justify-content: " + CssRenderer.getEffectiveJustify(t.getElement()) + ";");
					sb.append("align-items:" + CssRenderer.getEffectiveAlignItems(t.getElement())+  ";");
					sb.append("align-content: " + CssRenderer.getEffectiveAlignContents(t.getElement()) + ";");
					sb.append("}\n");

					return sb.toString();
				}, (t) -> "");
	}

}
