package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.sirius.tree.DTreeItem;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.preview.DTreeTraverser;
import hu.blackbelt.judo.meta.esm.preview.DTreeTraverser.TraverseProcessor;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlTraverseProcessor.TagRenderer;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.ui.Align;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Justify;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.impl.DataFieldImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.ReferenceFieldImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.TransferObjectFormImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.TransferObjectTableImpl;
import hu.blackbelt.judo.meta.esm.ui.impl.TransferObjectViewImpl;

public class CssTraverseProcessor extends HtmlTraverseProcessor {
	@Override
	Map<Class<?>, TagRenderer> getRenderds() {
		return renderers;
	}
	
		
	private String getJustify(Container c) {
		if (c.getJustify() == Justify.DEFAULT) {
			// TODO: Inherit from parent
			return "flex-start";
		} else if (c.getJustify() == Justify.CENTER) {
			return "center";
		} else if (c.getJustify() == Justify.START) {
			return "flex-start";
		} else if (c.getJustify() == Justify.END) {
			return "flex-end";
		} else if (c.getJustify() == Justify.SPACE_AROUND) {
			return "space-around";
		} else if (c.getJustify() == Justify.SPACE_BETWEEN) {
			return "space-between";
		}
		return "auto";
	}

	private String getLayout(Container c) {
		if (c.getLayout() == Layout.DEFAULT) {
			// TODO: Inherit from parent
			return "column";
		} else if (c.getLayout() == Layout.HORIZONTAL) {
			return "row";
		} else if (c.getLayout() == Layout.VERTICAL) {			
			return "column";
		}
		return "";
	}


	private String getWrap(Container c) {
		if (c.isWrap()) {
			return "wrap";
		}
		return "nowrap";
	}

	private String getAlignItems(Container c) {
		if (c.getAlign() == Align.DEFAULT) {
			// TODO: Inherit from parent
			return "auto";			
		} else if (c.getAlign() == Align.START) {
			return "flex-start";
		} else if (c.getAlign() == Align.END) {
			return "flex-end";		
		} else if (c.getAlign() == Align.CENTER) {
			return "center";		
		} else if (c.getAlign() == Align.STRETCH) {
			return "stretch";		
		}
		return "auto";
	}

	private String getAlignContents(Container c) {
		if (c.getAlign() == Align.DEFAULT) {
			// TODO: Inherit from parent
			return "auto";			
		} else if (c.getAlign() == Align.START) {
			return "flex-start";
		} else if (c.getAlign() == Align.END) {
			return "flex-end";		
		} else if (c.getAlign() == Align.CENTER) {
			return "center";		
		} else if (c.getAlign() == Align.STRETCH) {
			return "stretch";		
		}
		return "auto";
	}

	private String getFlexBasis(Container c) {
		return c.getBasis() + "rem";
	}

	private String getFlexGrow(Container c) {
		if (c.isGrow()) {
			return "1";
		}
		return "0";
	}

	private String getAlignSelf(Container c) {
		if (c.getAlignSelf() == Align.DEFAULT) {
			// TODO: Inherit from parent
			return "auto";			
		} else if (c.getAlignSelf() == Align.START) {
			return "flex-start";
		} else if (c.getAlignSelf() == Align.END) {
			return "flex-end";		
		} else if (c.getAlignSelf() == Align.CENTER) {
			return "center";		
		} else if (c.getAlignSelf() == Align.STRETCH) {
			return "stretch";		
		}
		return "auto";
	}

	
	private static Map<Class<?>, TagRenderer> renderers = new HashMap<>();
	{
		renderers.put(Group.class, new TagRenderer<Group>(
				(t) -> {
					
					// https://demos.scotch.io/visual-guide-to-css3-flexbox-flexbox-playground/demos/
					// https://css-tricks.com/snippets/css/a-guide-to-flexbox/
					StringBuffer sb = new StringBuffer();
					sb.append("#" + getId(t.getElement()) + "-container {");

					sb.append("display:flex;");					
					sb.append("flex-direction:" + getLayout(t.getElement()) + ";");
					sb.append("flex-wrap:" + getWrap(t.getElement()) + ";");
					sb.append("justify-content: " + getJustify(t.getElement()) + ";");
					sb.append("align-items:" + getAlignItems(t.getElement())+  ";");
					sb.append("align-content: " + getAlignContents(t.getElement()) + ";");
					sb.append("}\n");

					sb.append("#" + getId(t.getElement()) + " {");
					sb.append("flex-basis:    " + getFlexBasis(t.getElement()) + ";");
					sb.append("flex-grow:    " + getFlexGrow(t.getElement()) + ";");
					sb.append("align-self:    " + getAlignSelf(t.getElement()) + ";");

					sb.append("}\n");

					return sb.toString();
				}, (t) -> ""));
	}
	
}
