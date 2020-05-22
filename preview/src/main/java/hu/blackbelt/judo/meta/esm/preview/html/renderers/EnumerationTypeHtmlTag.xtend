package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.type.EnumerationType
import hu.blackbelt.judo.meta.esm.ui.EnumWidget

class EnumerationTypeHtmlTag extends TagRenderer<EnumerationType> {
	
	new() {
		super(	[
					'''
						«IF lastAsDataField.enumWidget == EnumWidget.RADIO»
							<div class="judo-col-«lastAsDataField.basis» judo-form-field mdc-form-field judo-radiogroup" id="«last.id»">
								<span class="mdc-floating-label mdc-floating-label--float-above" id="radio-label-id">«last.label»</span>

								«FOR member : element.members»
									<div id="«last.id»__radio" class="mdc-radio">
										<input class="mdc-radio__native-control" type="radio" id="«member.FQName»" name="radios" «IF member == element.members.get(0)» checked«ENDIF» />
										<div class="mdc-radio__background">
											<div class="mdc-radio__outer-circle"></div>
											<div class="mdc-radio__inner-circle"></div>
										</div>
										<div class="mdc-radio__ripple"></div>
									</div>
									<label id="«member.FQName»__label" for="«member.FQName»">«member.name»</label>
								«ENDFOR»
							</div>
						«ELSEIF lastAsDataField.enumWidget == EnumWidget.COMBO»
						   <div class="judo-col-«lastAsDataField.basis» judo-form-field mdc-form-field" id="«last.id»">
						      <div class="mdc-select «IF (last.iconName ?: '').length > 0» mdc-select--with-leading-icon«ENDIF»">
						         <div class="mdc-select__anchor">
						            <span class="mdc-select__ripple"></span>
						            «IF (last.iconName ?: '').length > 0»<i class="material-icons mdc-select__icon" tabindex="0" role="button">«last.iconName»</i>«ENDIF»
						            <input id="«last.id»__input" type="text" disabled readonly class="mdc-select__selected-text" />
						            <i class="mdc-select__dropdown-icon"></i>
						            <span id="«last.id»__label" class="mdc-floating-label">«last.label»</span>
						            <span class="mdc-line-ripple"></span>
						         </div>
						         <div class="mdc-select__menu mdc-menu mdc-menu-surface">
						            <ul class="mdc-list">
						            «FOR member : element.members»
						            	<li id="«member.FQName»__li" class="mdc-list-item" data-value="grains">
						            		<span id="«member.FQName»__span" class="mdc-list-item__text">«member.name»</span>
						            	</li>
					                «ENDFOR»
						            </ul>
						         </div>
						      </div>
						   </div>
						«ENDIF»
					'''
				], [
					'''
					'''
				]
		);
	}	
}