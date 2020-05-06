package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;

public class OperationFormHtmlTag extends TagRenderer<OperationForm> {

	public OperationFormHtmlTag() {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					sb.append("<div name=\"" + HtmlRenderer.getId(t.getElement()) + "\" id=\"" + HtmlRenderer.getId(t.getElement()) + "\" >");
					sb.append("<button name=\"" + HtmlRenderer.getId(t.getElement()) + "__button\" id=\"" + HtmlRenderer.getId(t.getElement()) + "__button\" class=\"waves-effect waves-light btn btn-block\">" +  
							(t.getElement().getIconName() != null && !"".equals(t.getElement().getIconName()) ?  "<i class=\"material-icons medium left\">" + t.getElement().getIconName() + "</i>" : "") +
							t.getElement().getLabel() + "</button>");
					sb.append("</div>");
					return sb.toString();
				}, (t) -> "");
	}

}
