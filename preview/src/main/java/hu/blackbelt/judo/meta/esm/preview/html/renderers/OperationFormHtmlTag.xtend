package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.Group
import hu.blackbelt.judo.meta.esm.ui.TabBar
import hu.blackbelt.judo.meta.esm.ui.OperationForm

class OperationFormHtmlTag extends TagRenderer<OperationForm> {	
	
	new() {
		super(	[
					'''
						<div id="«element.id»" class="judo-buttongroup judo-col-«element.basis»">
						   <button class="mdc-button mdc-button--raised">
						      <div class="mdc-button__ripple"></div>
						      «IF (element.iconName ?: '').length > 0»<i class="material-icons mdc-button__icon" aria-hidden="true">«element.iconName»</i>«ENDIF»
						      <span class="mdc-button__label">«element.label»</span>
						   </button>
						</div>
					'''
				], [
					'''
					'''
				]
		);
	}	
	
	static def isTabBar(Group g) {
		return g.eContainer instanceof TabBar;
	}

	static def isFirstTabBar(Group g) {
		return (g.eContainer as TabBar).tabs.get(0) == g;
	}


}