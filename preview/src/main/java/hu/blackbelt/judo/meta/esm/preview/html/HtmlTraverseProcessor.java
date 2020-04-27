package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.sirius.tree.DTreeItem;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.preview.ContainerTraverser;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public abstract class HtmlTraverseProcessor implements ContainerTraverser.TraverseProcessor {

	
	static class TagRendererParams<T> {
		T current;
		List<VisualElement> stack;
	
		public TagRendererParams(T current, List<VisualElement> stack) {
			this.current = current;
			this.stack = stack;
		}
		
		public T getElement() {
			return current;
		}

		public List<VisualElement> getStack() {
			return stack;
		}

	}

	static class TagRenderer<T> {
		Function<TagRendererParams<T>, String> start;
		Function<TagRendererParams<T>, String> end;
		
		TagRenderer(Function<TagRendererParams<T>, String> start, Function<TagRendererParams<T>, String> end) {
			this.start = start;
			this.end = end;
		}
		
		public String getStartTag(TagRendererParams<T> o) {
			return start.apply(o);
		};
		
		public String getEndTag(TagRendererParams<T> o) {			
			return end.apply(o);
		}
	}

	static String getParentId(List<VisualElement> stack) {
		return getId(stack.get(stack.size() - 1));
	}
		
	public static String getId(EObject t) {
		String id = "";
		XMLResource resource = (XMLResource) t.eResource();
		EObject current = t;
		while (current != null) {
			  if (current instanceof NamedElement) {
				  id = getNamedElementFQName((NamedElement) current)
						  .replaceAll("::", "__") + ("".equals(id) ? "" : "__") + id;
				  current = null;
			  } else {
				  id = Integer.toString(current.eContainer().eContents().indexOf(current)) + ("".equals(id) ? "" : "__") + id;
				  //id = resource.getID(current) + ("".equals(id) ? "" : "__") + id;
				  current = current.eContainer();
			  }
		}
		return id;
	}
	
    static String getNamedElementFQName(NamedElement namedElement) {
        String fqName = namedElement.getName();
        EObject container = namedElement.eContainer();

        while (container instanceof NamedElement) {
            fqName = ((NamedElement) container).getName() + "__" + fqName;
            container = container.eContainer();
        }

        //fqName = ((Model) container).getName() + "__" + fqName;

        return fqName;
    }

	abstract Map<Class<?>, TagRenderer> getRenderds();
	
	@Override
	public void start(VisualElement item, List<VisualElement> stack) {
		//sb.append(String.join("", Collections.nCopies(stack.size(), "\t")));		
		//sb.append(resolveRedererForClass(item.getTarget().getClass()).getStartTag(item.getTarget()));		
		sb.append(resolveRedererForClass(item.getClass()).getStartTag(new TagRendererParams(item, stack)));		
		//sb.append("\n");
	}

	@Override
	public void end(VisualElement item, List<VisualElement> stack) {
		//sb.append(String.join("", Collections.nCopies(stack.size(), "\t")));
		// sb.append(resolveRedererForClass(item.getTarget().getClass()).getEndTag(item.getTarget()));		
		sb.append(resolveRedererForClass(item.getClass()).getEndTag(new TagRendererParams(item, stack)));
		//sb.append("\n");
	}

	static TagRenderer dummy = new TagRenderer((t) -> "", (t) -> "");
	
	public <T> TagRenderer resolveRedererForClass(Class<T> clazz) {
		TagRenderer<? super T> ret = dummy;
		if (clazz.getInterfaces().length > 0) {
			Class iface = clazz.getInterfaces()[0];
			if (getRenderds().containsKey(iface)) {
				ret = getRenderds().get(iface);
			}			
		}
		return ret;		
	}
	
	
	
	StringBuffer sb = new StringBuffer();
		
    public String toString() {
    	return sb.toString();
    }

    protected static <D> List<D> appendElement(final List<D> list1, final D element) {
        final ArrayList<D> result = new ArrayList<D>(list1);
        result.add(element);
        return result;
    }

}
