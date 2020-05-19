package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.TextField

class TextFieldHtmlTag extends TagRenderer<TextField> {	
	new() {
		super(	[
					'''
						<span class="judo-col-«element.basis»" id="«element.id»">
							«element.text»
						</span>
					'''
				], [
					'''
					'''
				]
		);
	}	
}