package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.Icon

class IconHtmlTag extends TagRenderer<Icon> {	
	new() {
		super(	[
					'''
		               <i class="judo-col-«element.basis» material-icons judo-form-field" tabindex="0" role="button" id="«element.id»">«element.iconName»</i>			
					'''
				], [
					'''
					'''
				]
		);
	}	
}