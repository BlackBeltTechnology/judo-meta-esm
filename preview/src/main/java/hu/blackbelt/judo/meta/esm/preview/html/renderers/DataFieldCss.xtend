package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getFlexGrow
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getFlexBasis
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getEffectiveAlignSelf

import hu.blackbelt.judo.meta.esm.ui.DataField

class DataFieldCss extends TagRenderer<DataField> {	
	new() {
		super(	[
					'''
						#«element.id» {
							flex-grow: «getFlexGrow(element)»;
							flex-shrink: «getFlexGrow(element)»;
							align-self: «getEffectiveAlignSelf(element)»;
							flex-basis: «getFlexBasis(element)»;
						}
					'''
				], [
					'''
					'''
				]
		);
	}	
}