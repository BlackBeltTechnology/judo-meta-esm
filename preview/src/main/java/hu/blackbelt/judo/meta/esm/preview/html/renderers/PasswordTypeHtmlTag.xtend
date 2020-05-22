package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.type.PasswordType

class PasswordTypeHtmlTag extends TagRenderer<PasswordType> {
	
	new() {
		super(	[
					'''
		               <div class="judo-col-«lastAsDataField.basis» judo-form-field mdc-form-field" id="«last.id»">
		                  <label class="mdc-text-field mdc-text-field--filled «IF (last.iconName ?: '').length > 0» mdc-text-field--with-leading-icon«ENDIF» «IF !isEditMode»mdc-text-field--disabled«ENDIF»">
		                  	«IF (last.iconName ?: '').length > 0»<i class="material-icons mdc-text-field__icon mdc-text-field__icon--leading" tabindex="0" role="button">«last.iconName»</i>«ENDIF»
		                  	<span class="mdc-text-field__ripple"></span>
		                  	<input id="«last.id»__input" class="mdc-text-field__input" type="text" aria-labelledby="«last.id»__label" />
		                  	<span class="mdc-floating-label" id="«last.id»__label">«last.label»</span>
		                  	<span class="mdc-line-ripple"></span>
		                  </label>
		               </div>
					'''
				], [
					'''
					'''
				]
		);
	}	
}