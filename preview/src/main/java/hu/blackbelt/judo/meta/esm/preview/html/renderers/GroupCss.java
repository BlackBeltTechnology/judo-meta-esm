package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.CssRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.Padding;
import hu.blackbelt.judo.meta.esm.ui.TabBar;

public class GroupCss extends TagRenderer<Group> {

	public GroupCss() {
		super(
				(t) -> {
					
					StringBuffer sb = new StringBuffer();

					sb.append("#" + HtmlRenderer.getId(t.getElement()) + "{");

					sb.append("display:flex;");
					sb.append("flex-direction: column;");
					if (t.getLast() != null && ((Container) t.getLast()).getEffectiveLayout() == Layout.HORIZONTAL) {
						sb.append("flex-basis:" + CssRenderer.getFlexBasis(t.getElement()) + ";");
						sb.append("flex-grow:" + CssRenderer.getFlexGrow(t.getElement()) + ";");
						sb.append("flex-shrink:" + CssRenderer.getFlexGrow(t.getElement()) + ";");
					} else {
//						sb.append("flex-basis:0;");
//						sb.append("flex-grow:1;");
						sb.append("flex-shrink:1;");						
						sb.append("min-width:" + CssRenderer.getFlexBasis(t.getElement()) + ";");						
					}

					sb.append("align-self:    " + CssRenderer.getEffectiveAlignSelf(t.getElement()) + ";");
					if (!("".equals(t.getElement().getLabel()) || (t.getElement().eContainer() instanceof TabBar))) {
						sb.append("margin-right:5px;");						
						sb.append("margin-bottom:5px;");						
					}
					sb.append("}\n");

					sb.append("#" + HtmlRenderer.getId(t.getElement()) + "__header {");
//					if (t.getElement().getPadding() == Padding.YES) {
//						sb.append("padding: 5px;");								
//					}
					sb.append("padding-left: 16px;");								
					sb.append("display:flex;");
					sb.append("flex-direction: row;");
					sb.append("flex-grow: 0;");
					sb.append("flex-shrink: 0;");
					sb.append("justify-content: flex-start");
					sb.append("}\n");

					
					sb.append("#" + HtmlRenderer.getId(t.getElement()) + "__container {");
//					if (t.getElement().getPadding() == Padding.YES) {
//						sb.append("padding: 5px;");								
//					}
					sb.append("flex-grow: 1;");
					sb.append("display:flex;");					
					sb.append("flex-direction:" + CssRenderer.getEffectiveLayout(t.getElement()) + ";");
					sb.append("flex-wrap:" + CssRenderer.getWrap(t.getElement()) + ";");
					sb.append("align-items:" + CssRenderer.getEffectiveAlignItems(t.getElement())+  ";");
					sb.append("align-content: " + CssRenderer.getEffectiveAlignContents(t.getElement()) + ";");
					sb.append("justify-content: " + CssRenderer.getEffectiveJustify(t.getElement()) + ";");
					sb.append("}\n"); 

					return sb.toString();
				}, (t) -> "");
		}

}
