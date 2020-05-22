package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import hu.blackbelt.judo.meta.esm.type.BooleanType
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId

class BooleanTypeHtmlTag extends TagRenderer<BooleanType> {
	
	new() {
		super(	[
					'''
		               <div class="judo-col-«lastAsDataField.basis» judo-form-field mdc-form-field judo-checkboxgroup" id="«last.id»">
		                  <span class="mdc-floating-label mdc-floating-label--float-above" id="«last.id»__label">«last.label»</span>
		                  <div class="mdc-switch «IF !isEditMode»mdc-switch--disabled"«ENDIF»">
		                     <div class="mdc-switch__track"></div>
		                     <div class="mdc-switch__thumb-underlay">
		                        <div class="mdc-switch__thumb"></div>
		                        <input id="«last.id»__input" type="checkbox" class="mdc-switch__native-control" role="switch" aria-checked="false" />
		                     </div>
		                  </div>
		               </div>
					'''
				], [
					'''
					'''
				]
		);
	}	
}