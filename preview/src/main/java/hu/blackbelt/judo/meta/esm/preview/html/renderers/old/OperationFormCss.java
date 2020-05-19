package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import hu.blackbelt.judo.meta.esm.preview.html.CssRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.Padding;

public class OperationFormCss extends TagRenderer<OperationForm> {

	public OperationFormCss() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();

					sb.append("#" + HtmlRenderer.getId(t.getElement()) + " {");
//					if (t.getElement().getPadding() == Padding.YES) {
//						sb.append("padding: 5px;");								
//					}
					

					if (t.getLast() != null && ((Container) t.getLast()).getEffectiveLayout() == Layout.HORIZONTAL) {
						sb.append("flex-basis:    " + CssRenderer.getFlexBasis(t.getElement()) + ";");
						sb.append("flex-grow:    " + CssRenderer.getFlexGrow(t.getElement()) + ";");
						sb.append("flex-shrink:    " + CssRenderer.getFlexGrow(t.getElement()) + ";");
					} else {
//						sb.append("flex-basis:0;");
//						sb.append("flex-grow:1;");
						sb.append("flex-shrink:1;");						
						sb.append("min-width:" + CssRenderer.getFlexBasis(t.getElement()) + ";");						
					}

					sb.append("align-self:    " + CssRenderer.getEffectiveAlignSelf(t.getElement()) + ";");
					sb.append("}\n");


					sb.append("#" + HtmlRenderer.getId(t.getElement()) + "__button {");
					sb.append("min-width:" + CssRenderer.getFlexBasis(t.getElement()) + ";");						
					sb.append("}\n");					
					
					return sb.toString();				
				}, (t) -> "");
	}

}
