package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.TextField

class TextFieldCss extends TagRenderer<TextField> {	
	new() {
		super(	[
					'''
		               #«element.id» {
		               		word-wrap: break-word;
		               		text-align: justify;
		               		text-align-last: right;
		               }
					'''
				], [
					'''
					'''
				]
		);
	}	
}