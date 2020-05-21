package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.Group
import hu.blackbelt.judo.meta.esm.ui.TabBar

class GroupHtmlTag extends TagRenderer<Group> {	
	
	new() {
		super(	[
					'''
						««« Tab baar specific attributes, when the container is TabBar  »»»
			            «IF (element.tabBar)»
			            	<div id="«element.id»_tab" class="judo-tab«IF (element.firstTabBar)» judo-tab--active«ENDIF»">
			            «ENDIF»

			            <div id="«element.id»" class="
			            	«IF element.frame»judo-card«ENDIF» 
			            	«IF element.frame && (element.label ?: '').length > 0 && !element.tabBar» judo-card--with-title«ENDIF» 
			            	«IF element.frame && (element.iconName ?: '').length > 0 && !element.tabBar» judo-card--with-icon«ENDIF»
			            	">
			            	
			            	«IF (element.label ?: '').length > 0  && !element.tabBar»
			            	<div id="«element.id»__label" class="judo-card-title">
			            	<h2 id="«element.id»__label_h2">«element.label»</h2>
			            	<hr class="mdc-list-divider">
			            	</div>
			            	«ENDIF»
			            	«IF element.frame &&  (element.iconName ?: '').length > 0 && !element.tabBar»
			            		<div id="«element.id»__icon"class="judo-card-icon">
			            			<button id="«element.id»__icon_button" class="mdc-fab" aria-label="Icon">
			            				<span class="mdc-fab__icon material-icons">«element.iconName»</span>
			            			</button>
			            		</div>
			                 «ENDIF»
					'''
				], [
					'''
						</div>
						«IF (element.tabBar)»
						</div>
						«ENDIF»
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