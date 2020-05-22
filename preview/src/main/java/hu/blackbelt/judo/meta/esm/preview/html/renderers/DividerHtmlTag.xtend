package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId

import hu.blackbelt.judo.meta.esm.ui.Divider

class DividerHtmlTag extends TagRenderer<Divider> {	
	new() {
		super(	[
					'''
	                  <hr class="judo-col-«element.basis» mdc-list-divider judo-form-field" id="«element.id»"/>
					'''
				], [
					'''
					'''
				]
		);
	}	
}