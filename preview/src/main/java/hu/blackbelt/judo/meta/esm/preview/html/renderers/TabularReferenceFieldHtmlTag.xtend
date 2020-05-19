package hu.blackbelt.judo.meta.esm.preview.html.renderers

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId
import hu.blackbelt.judo.meta.esm.ui.Column
import hu.blackbelt.judo.meta.esm.ui.DataColumn
import hu.blackbelt.judo.meta.esm.type.Primitive
import hu.blackbelt.judo.meta.esm.type.NumericType
import java.util.function.Function
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField

class TabularReferenceFieldHtmlTag extends TagRenderer<TabularReferenceField> {	
	new(Function<Class<?>, TagRenderer<?>> resolver) {
		super(	[
					'''
						<div id="«element.id»" class="judo-col-«element.basis» mdc-data-table">
						  <table id="«element.id»_table" class="mdc-data-table__table" aria-label="«element.name»">
						    <thead id="«element.id»_thead">
						      <tr id="«element.id»_tr"  class="mdc-data-table__header-row">
						      	«FOR column : element.columns»
						      		<th id="«column.id»_th" class="mdc-data-table__header-cell «column.headerDataTypeClass»" role="columnheader" scope="col">«column.label»</th>
							    «ENDFOR»
						      </tr>
						    </thead>
						    <tbody class="mdc-data-table__content">
						    «FOR i:1..5»
						    	<tr class="mdc-data-table__row">
						    	«FOR column : element.columns»
						    		<td class="mdc-data-table__cell">«column.label» «i»</td>
							    «ENDFOR»
							«ENDFOR»
						    </tbody>
						  </table>
						</div>               
					'''
				], [
					'''
					'''
				]
		);
	}
	
	
	static def getHeaderDataTypeClass(Column column) {
		
		if (column instanceof DataColumn) {
			var Primitive primitive = (column as DataColumn).dataFeature.member.dataType;
			if (primitive instanceof NumericType) {
				return "mdc-data-table__header-cell--numeric"
			}
		}
		return "";
	}

	static def getCellDataTypeClass(Column column) {
		
		if (column instanceof DataColumn) {
			var Primitive primitive = (column as DataColumn).dataFeature.member.dataType;
			if (primitive instanceof NumericType) {
				return "mdc-data-table__cell--numeric"
			}
		}
		return "";
	}

}