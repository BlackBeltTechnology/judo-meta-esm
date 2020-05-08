package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.HashMap;
import java.util.Map;

import hu.blackbelt.judo.meta.esm.preview.html.renderers.DataFieldCss;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.GroupCss;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.OperationFormCss;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TabBarCss;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TextFieldCss;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectFormCss;
import hu.blackbelt.judo.meta.esm.preview.html.renderers.TransferObjectViewCss;
import hu.blackbelt.judo.meta.esm.ui.Align;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Justify;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.Padding;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

public class CssRenderer extends HtmlRenderer {
	@Override
	Map<Class<?>, TagRenderer> getRenderers() {
		return renderers;
	}
	// https://demos.scotch.io/visual-guide-to-css3-flexbox-flexbox-playground/demos/
	// https://css-tricks.com/snippets/css/a-guide-to-flexbox/

	private static Map<Class<?>, TagRenderer> renderers = new HashMap<>();
	{

		renderers.put(TransferObjectView.class, new TransferObjectViewCss());
		renderers.put(TransferObjectForm.class, new TransferObjectFormCss());

		renderers.put(Group.class, new GroupCss());

		renderers.put(DataField.class, new DataFieldCss());
		renderers.put(OperationForm.class, new OperationFormCss());
		renderers.put(TabBar.class, new TabBarCss());
		renderers.put(TextField.class, new TextFieldCss());

	}

	public static String getEffectiveJustify(Container c) {
		if (c.getEffectiveJustify() == Justify.CENTER) {
			return "center";
		} else if (c.getEffectiveJustify() == Justify.START) {
			return "flex-start";
		} else if (c.getEffectiveJustify() == Justify.END) {
			return "flex-end";
		} else if (c.getEffectiveJustify() == Justify.SPACE_AROUND) {
			return "space-around";
		} else if (c.getEffectiveJustify() == Justify.SPACE_BETWEEN) {
			return "space-between";
		}
		return "auto";
	}

	public static String getEffectiveLayout(Container c) {
		if (c.getEffectiveLayout() == Layout.HORIZONTAL) {
			return "row";
		} else if (c.getEffectiveLayout() == Layout.VERTICAL) {
			return "column";
		}
		return "";
	}

	public static String getWrap(Container c) {
		if (c.isWrap()) {
			return "wrap";
		}
		return "nowrap";
	}

	public static String getEffectiveAlignItems(Container c) {
		if (c.getEffectiveAlign() == Align.START) {
			return "flex-start";
		} else if (c.getEffectiveAlign() == Align.END) {
			return "flex-end";
		} else if (c.getEffectiveAlign() == Align.CENTER) {
			return "center";
		} else if (c.getEffectiveAlign() == Align.STRETCH) {
			return "stretch";
		}
		return "auto";
	}

	public static String getEffectiveAlignContents(Container c) {
		if (c.getEffectiveAlign() == Align.START) {
			return "flex-start";
		} else if (c.getEffectiveAlign() == Align.END) {
			return "flex-end";
		} else if (c.getEffectiveAlign() == Align.CENTER) {
			return "center";
		} else if (c.getEffectiveAlign() == Align.STRETCH) {
			return "stretch";
		}
		return "auto";
	}

	public static String getFlexBasis(Component c) {
		return c.getEffectiveBasis() + "rem";
	}

	public static String getFlexGrow(Component c) {
		if (c.getEffectiveGrow()) {
			return "1";
		}
		return "0";
	}

	public static String getEffectiveAlignSelf(Component c) {
		if (c.getEffectiveAlignSelf() == Align.START) {
			return "flex-start";
		} else if (c.getEffectiveAlignSelf() == Align.END) {
			return "flex-end";
		} else if (c.getEffectiveAlignSelf() == Align.CENTER) {
			return "center";
		} else if (c.getEffectiveAlignSelf() == Align.STRETCH) {
			return "stretch";
		}
		return "auto";
	}

}
