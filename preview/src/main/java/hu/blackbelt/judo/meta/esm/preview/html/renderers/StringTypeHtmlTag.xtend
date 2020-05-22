package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.type.StringType

class StringTypeHtmlTag extends TagRenderer<StringType> {
	
	new() {
		super(	[
					'''
		               <div class="judo-col-«lastAsDataField.basis» judo-form-field mdc-form-field" id="«last.id»">
		                  <label class="mdc-text-field mdc-text-field--filled «IF (last.iconName ?: '').length > 0» mdc-text-field--with-leading-icon«ENDIF» «IF !isEditMode»mdc-text-field--disabled«ENDIF»">
		                  	«IF (last.iconName ?: '').length > 0»<i class="material-icons mdc-text-field__icon mdc-text-field__icon--leading" tabindex="0" role="button">«last.iconName»</i>«ENDIF»
		                  	<span class="mdc-text-field__ripple"></span>
		                  	«IF lastAsDataField.textMultiLine»
		                  		<textarea id="«last.id»__input" class="mdc-text-field__input" type="text" aria-labelledby="«last.id»__label" cols="40" maxlength="«element.maxLength»"></textarea>
		                  	«ELSE»
		                  		<input id="«last.id»__input" class="mdc-text-field__input" type="text" aria-labelledby="«last.id»__label" />
			                «ENDIF»
		                  	<span class="mdc-floating-label" id="«last.id»__label">«last.label»</span>
		                  	<span class="mdc-line-ripple"></span>
		                  </label>
		                  
		                  «IF isEditMode»
		                  <!--
		                  <div class="mdc-text-field-helper-line">
		                    <div class="mdc-text-field-character-counter">0 / «element.maxLength»</div>
		                  </div>
		                  -->
		                  «ENDIF»
		               </div>
					'''
				], [
					'''
					'''
				]
		);
	}	
}