package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.esm.preview.html.renderers.ReferenceFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.StringTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectViewHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.OperationFormHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectTableHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TabBarHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TabularReferenceFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.GroupHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.IconHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.NumericTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.PasswordTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TextFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TimestampTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.BooleanTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.DataFieldHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.DateTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.DividerHtmlTag;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.EnumerationTypeHtmlTag;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class BodyTagRenderer extends HtmlRenderer {

	private static Map<Class<?>, TagRenderer<?>> renderers = new HashMap<>(); {
		// Visual element
		renderers.put(TransferObjectTable.class, new TransferObjectTableHtmlTag((t) -> resolveRedererForClass(t)));

		// Container types
		renderers.put(TransferObjectView.class, new TransferObjectViewHtmlTag());
		renderers.put(TransferObjectForm.class, new TransferObjectFormHtmlTag());
		renderers.put(Group.class, new GroupHtmlTag());
		renderers.put(OperationForm.class, new OperationFormHtmlTag());
		renderers.put(TabBar.class, new TabBarHtmlTag((t) -> resolveRedererForClass(t)));
		
		// Field types
		renderers.put(ReferenceField.class, new ReferenceFieldHtmlTag());

		renderers.put(DataField.class, new DataFieldHtmlTag((t) -> resolveRedererForClass(t)));
		renderers.put(TabularReferenceField.class, new TabularReferenceFieldHtmlTag((t) -> resolveRedererForClass(t)));

		
		renderers.put(NumericType.class, new NumericTypeHtmlTag());
		renderers.put(TimestampType.class, new TimestampTypeHtmlTag());
		renderers.put(DateType.class, new DateTypeHtmlTag());
		renderers.put(PasswordType.class, new PasswordTypeHtmlTag());
		renderers.put(StringType.class, new StringTypeHtmlTag());
		renderers.put(BooleanType.class, new BooleanTypeHtmlTag());		
		renderers.put(EnumerationType.class, new EnumerationTypeHtmlTag());

		renderers.put(TextField.class, new TextFieldHtmlTag());
		renderers.put(Divider.class, new DividerHtmlTag());
		renderers.put(Icon.class, new IconHtmlTag());

		
		renderers.put(EObject.class, new TagRenderer<EObject>(
				(t) -> {
					return "";
				}, (t) -> ""));

	}

	@Override
	Map<Class<?>, TagRenderer<?>> getRenderers() {
		return renderers;
	}
}
