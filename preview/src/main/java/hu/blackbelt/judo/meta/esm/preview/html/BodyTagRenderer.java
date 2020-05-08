package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.esm.preview.html.renderers.BooleanTypeFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.DataFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.DateTypeFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.EnumerationTypeHtmlFormTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.GroupHtmlFormTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.NumericTypeFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.OperationFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.PasswordTypeFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.ReferenceFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.StringTypeFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TabBarHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TextFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TimestampTypeFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectTableHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectViewHtmlTag;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.EnumWidget;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class BodyTagRenderer extends HtmlRenderer {

	private static Map<Class<?>, TagRenderer> renderers = new HashMap<>(); {
		// Visual element
		renderers.put(TransferObjectTable.class, new TransferObjectTableHtmlTag((t) -> resolveRedererForClass(t)));

		// Container types
		renderers.put(TransferObjectView.class, new TransferObjectViewHtmlTag());
		renderers.put(TransferObjectForm.class, new TransferObjectFormHtmlTag());
		renderers.put(Group.class, new GroupHtmlFormTag());
		renderers.put(OperationForm.class, new OperationFormHtmlTag());
		renderers.put(TabBar.class, new TabBarHtmlTag((t) -> resolveRedererForClass(t)));
		
		// Field types
		renderers.put(ReferenceField.class, new ReferenceFieldHtmlTag());

		renderers.put(DataField.class, new DataFieldHtmlTag((t) -> resolveRedererForClass(t)));

		renderers.put(NumericType.class, new NumericTypeFormHtmlTag());
		renderers.put(TimestampType.class, new TimestampTypeFormHtmlTag());
		renderers.put(DateType.class, new DateTypeFormHtmlTag());
		renderers.put(PasswordType.class, new PasswordTypeFormHtmlTag());
		renderers.put(StringType.class, new StringTypeFormHtmlTag());
		renderers.put(BooleanType.class, new BooleanTypeFormHtmlTag());		
		renderers.put(EnumerationType.class, new EnumerationTypeHtmlFormTag());

		renderers.put(TextField.class, new TextFieldHtmlTag());

		
		renderers.put(EObject.class, new TagRenderer<EObject>(
				(t) -> {
					return "";
				}, (t) -> ""));

	}

	@Override
	Map<Class<?>, TagRenderer> getRenderers() {
		return renderers;
	}
}
