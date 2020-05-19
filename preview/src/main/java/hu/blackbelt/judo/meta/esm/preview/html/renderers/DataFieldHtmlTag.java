package hu.blackbelt.judo.meta.esm.preview.html.renderers;

import java.util.function.Function;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRendererParams;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.ui.DataField;

public class DataFieldHtmlTag extends TagRenderer<DataField> {

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public DataFieldHtmlTag(final Function<Class<?>, TagRenderer<?>> resolver) {
		super(
				(t) -> {
					StringBuffer sb = new StringBuffer();
					DataType dataType = t.getElement().getDataFeature().getMember().getDataType();
					sb.append("<div id = " + HtmlRenderer.getId(t.getElement()) + ">");
					sb.append(resolver.apply(dataType.getClass()).getStartTag(new TagRendererParams(dataType, HtmlRenderer.appendElement(t.getStack(), t.getElement()))));
					sb.append(resolver.apply(dataType.getClass()).getEndTag(new TagRendererParams(dataType, HtmlRenderer.appendElement(t.getStack(), t.getElement()))));					
					return sb.toString();
				},
				(t) -> "</div>");
	}

}
