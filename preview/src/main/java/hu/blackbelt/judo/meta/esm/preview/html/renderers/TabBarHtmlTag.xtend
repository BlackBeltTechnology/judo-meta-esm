package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.TabBar
import java.util.function.Function
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import hu.blackbelt.judo.meta.esm.ui.Group

class TabBarHtmlTag extends TagRenderer<TabBar> {	
	
	new(Function<Class<?>, TagRenderer> resolver) {
		super(	[
					'''
					«IF (element.tabs.size > 0)»
						<div id="«element.id»" class="judo-col-«element.basis» mdc-tab-bar" role="tablist">
							<div class="mdc-tab-scroller">
								<div class="mdc-tab-scroller__scroll-area">
									<div class="mdc-tab-scroller__scroll-content">
									«FOR tab : element.tabs»
										<button class="mdc-tab «IF tab.first» mdc-tab--active«ENDIF»" role="tab" «IF tab.first»aria-selected="true"«ENDIF» tabindex="0">
											<span class="mdc-tab__content">
												«IF (tab.iconName ?: '').length > 0»<span class="mdc-tab__icon material-icons" aria-hidden="true">«tab.iconName»</span>«ENDIF»
												<span class="mdc-tab__text-label">«tab.label»</span>
											</span>
											<span class="mdc-tab-indicator mdc-tab-indicator--active">
												<span class="mdc-tab-indicator__content mdc-tab-indicator__content--underline"></span>
											</span>
											<span class="mdc-tab__ripple"></span>
										</button>
									«ENDFOR»
									</div>
								</div>
								<hr class="mdc-list-divider">
							</div>
		               «ENDIF»
					'''
				], [
					'''
						«IF (element.tabs.size > 0)»
						</div>
		               «ENDIF»
					'''
				]
		);
	}
	
	static def boolean isFirst(Group g) {
		return (g.eContainer as TabBar).tabs.get(0) == g
	} 	
}