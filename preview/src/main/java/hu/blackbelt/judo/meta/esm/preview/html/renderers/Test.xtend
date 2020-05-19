package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView

class Test extends TagRenderer<TransferObjectView> {
	
	new() {
		super(	[
					'''
						<html>
						«editMode»
						</html>	
					'''
				], [
					'''
					'''
				]
		);
	}	
}