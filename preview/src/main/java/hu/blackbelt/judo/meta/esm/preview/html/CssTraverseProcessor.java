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
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.Justify;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.Padding;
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
	
		
	private String getEffectiveJustify(Container c) {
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

	private String getEffectiveLayout(Container c) {
		if (c.getEffectiveLayout() == Layout.HORIZONTAL) {
			return "row";
		} else if (c.getEffectiveLayout() == Layout.VERTICAL) {			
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

	private String getEffectiveAlignItems(Container c) {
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

	private String getEffectiveAlignContents(Container c) {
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

	private String getFlexBasis(Component c) {
		return c.getEffectiveBasis() + "rem";
	}

	private String getFlexGrow(Component c) {
		if (c.getEffectiveGrow()) {
			return "1";
		}
		return "0";
	}

	private String getEffectiveAlignSelf(Component c) {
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

	// https://demos.scotch.io/visual-guide-to-css3-flexbox-flexbox-playground/demos/
	// https://css-tricks.com/snippets/css/a-guide-to-flexbox/

	private static Map<Class<?>, TagRenderer> renderers = new HashMap<>();
	{

		renderers.put(TransferObjectView.class, new TagRenderer<TransferObjectView>(
				(t) -> {
					
					StringBuffer sb = new StringBuffer();
					sb.append("#" + getId(t.getElement()) + " {");

					if (t.getElement().getPadding() == Padding.YES) {
						sb.append("padding: 5px;");								
					}
					
					sb.append("display:flex;");					
					sb.append("flex-direction:" + getEffectiveLayout(t.getElement()) + ";");
					sb.append("flex-wrap:" + getWrap(t.getElement()) + ";");
					sb.append("justify-content: " + getEffectiveJustify(t.getElement()) + ";");
					sb.append("align-items:" + getEffectiveAlignItems(t.getElement())+  ";");
					sb.append("align-content: " + getEffectiveAlignContents(t.getElement()) + ";");
					sb.append("}\n");

					return sb.toString();
				}, (t) -> ""));

		renderers.put(Group.class, new TagRenderer<Group>(
				(t) -> {
					
					StringBuffer sb = new StringBuffer();

					sb.append("#" + getId(t.getElement()) + "{");

					sb.append("display:flex;");
					sb.append("flex-direction: column;");
					if (t.getLast() != null && ((Container) t.getLast()).getEffectiveLayout() == Layout.HORIZONTAL) {
						sb.append("flex-basis:" + getFlexBasis(t.getElement()) + ";");
						sb.append("flex-grow:" + getFlexGrow(t.getElement()) + ";");
						sb.append("flex-shrink:" + getFlexGrow(t.getElement()) + ";");
					} else {
//						sb.append("flex-basis:0;");
//						sb.append("flex-grow:1;");
						sb.append("flex-shrink:1;");						
						sb.append("min-width:" + getFlexBasis(t.getElement()) + ";");						
					}

					sb.append("align-self:    " + getEffectiveAlignSelf(t.getElement()) + ";");
					sb.append("}\n");

					
					sb.append("#" + getId(t.getElement()) + "-header {");
					if (t.getElement().getPadding() == Padding.YES) {
						sb.append("padding: 5px;");								
					}
					sb.append("display:flex;");
					sb.append("flex-direction: row;");
					sb.append("flex-grow: 0;");
					sb.append("flex-shrink: 0;");
					sb.append("justify-content: flex-start");
					sb.append("}\n");

					
					sb.append("#" + getId(t.getElement()) + "-container {");
					if (t.getElement().getPadding() == Padding.YES) {
						sb.append("padding: 5px;");								
					}
					sb.append("flex-grow: 1;");
					sb.append("display:flex;");					
					sb.append("flex-direction:" + getEffectiveLayout(t.getElement()) + ";");
					sb.append("flex-wrap:" + getWrap(t.getElement()) + ";");
					sb.append("align-items:" + getEffectiveAlignItems(t.getElement())+  ";");
					sb.append("justify-content: " + getEffectiveJustify(t.getElement()) + ";");
					sb.append("}\n");

					return sb.toString();
				}, (t) -> ""));

		renderers.put(DataField.class, new TagRenderer<DataField>(
				(t) -> {
					StringBuffer sb = new StringBuffer();

					sb.append("#" + getId(t.getElement()) + " {");
					if (t.getElement().getPadding() == Padding.YES) {
						sb.append("padding: 5px;");								
					}
					
					if (t.getLast() != null && ((Container) t.getLast()).getEffectiveLayout() == Layout.HORIZONTAL) {
						sb.append("flex-basis:    " + getFlexBasis(t.getElement()) + ";");
						sb.append("flex-grow:    " + getFlexGrow(t.getElement()) + ";");
						sb.append("flex-shrink:    " + getFlexGrow(t.getElement()) + ";");
					} else {
//						sb.append("flex-basis:0;");
//						sb.append("flex-grow:1;");
						sb.append("flex-shrink:1;");						
						sb.append("min-width:" + getFlexBasis(t.getElement()) + ";");						
					}

					sb.append("align-self:    " + getEffectiveAlignSelf(t.getElement()) + ";");

					sb.append("}\n");
					return sb.toString();				
				}, (t) -> ""));

		renderers.put(OperationForm.class, new TagRenderer<OperationForm>(
				(t) -> {
					StringBuffer sb = new StringBuffer();

					sb.append("#" + getId(t.getElement()) + " {");
					if (t.getElement().getPadding() == Padding.YES) {
						sb.append("padding: 5px;");								
					}
					

					if (t.getLast() != null && ((Container) t.getLast()).getEffectiveLayout() == Layout.HORIZONTAL) {
						sb.append("flex-basis:    " + getFlexBasis(t.getElement()) + ";");
						sb.append("flex-grow:    " + getFlexGrow(t.getElement()) + ";");
						sb.append("flex-shrink:    " + getFlexGrow(t.getElement()) + ";");
					} else {
//						sb.append("flex-basis:0;");
//						sb.append("flex-grow:1;");
						sb.append("flex-shrink:1;");						
						sb.append("min-width:" + getFlexBasis(t.getElement()) + ";");						
					}

					sb.append("align-self:    " + getEffectiveAlignSelf(t.getElement()) + ";");
					sb.append("}\n");


					sb.append("#" + getId(t.getElement()) + "__button {");
					sb.append("min-width:" + getFlexBasis(t.getElement()) + ";");						
					sb.append("}\n");					
					
					return sb.toString();				
				}, (t) -> ""));

		
	}
	
}
