package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getFlexGrow
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getFlexBasis
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getEffectiveLayout
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getEffectiveAlignContents
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getEffectiveAlignItems
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getWrap
import static extension hu.blackbelt.judo.meta.esm.preview.html.CssRenderer.getEffectiveJustify


import hu.blackbelt.judo.meta.esm.ui.Group

class GroupCss extends TagRenderer<Group> {	
	new() {
		super(	[
					'''
						#«element.id» {
							/* As client */
							flex-grow: «getFlexGrow(element)»;
							flex-shrink: «getFlexGrow(element)»;
							flex-basis: 1; /* «getFlexBasis(element)»; */
							/* As container */
							display:flex;					
							flex-direction: «getEffectiveLayout(element)»;
							flex-wrap: «getWrap(element)»;
							align-items: «getEffectiveAlignItems(element)»;
							align-contents: «getEffectiveAlignContents(element)»;
							justify-content: «getEffectiveJustify(element)»;
						}
					'''
				], [
					'''
					'''
				]
		);
	}	
}
