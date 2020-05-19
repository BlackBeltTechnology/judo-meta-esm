package hu.blackbelt.judo.meta.esm.preview.html;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.preview.processors.VisualElementRenderer;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public abstract class HtmlRenderer implements VisualElementRenderer {

	
	public static class TagRendererParams<T> {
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

		public VisualElement getLast() {
			return stack.get(stack.size() - 1);
		}

		public Container getLastAsContainer() {
			return (Container) stack.get(stack.size() - 1);
		}

		public DataField getLastAsDataField() {
			return (DataField) stack.get(stack.size() - 1);
		}

		public boolean isEditMode() {
			return (stack.get(0) instanceof TransferObjectForm);
		}

	}

	public static class TagRenderer<T> {
		Function<TagRendererParams<T>, String> start;
		Function<TagRendererParams<T>, String> end;
		
		public TagRenderer(Function<TagRendererParams<T>, String> start, Function<TagRendererParams<T>, String> end) {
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

	public static String getId(EObject t) {
		String id = "";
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
        return fqName;
    }

	abstract Map<Class<?>, TagRenderer<?>> getRenderers();
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void start(VisualElement item, List<VisualElement> stack) {
		sb.append(resolveRedererForClass(item.getClass()).getStartTag(new TagRendererParams(item, stack)));		
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void end(VisualElement item, List<VisualElement> stack) {
		sb.append(resolveRedererForClass(item.getClass()).getEndTag(new TagRendererParams(item, stack)));
	}

	static TagRenderer<?> dummy = new TagRenderer<Object>((t) -> "", (t) -> "");
	
	@SuppressWarnings("unchecked")
	public <T> TagRenderer<? super T> resolveRedererForClass(Class<T> clazz) {
		TagRenderer<? super T> ret = (TagRenderer<? super T>) dummy;
		if (clazz.getInterfaces().length > 0) {
			Class<?> iface = clazz.getInterfaces()[0];
			if (getRenderers().containsKey(iface)) {
				ret = (TagRenderer<? super T>) getRenderers().get(iface);
			}			
		}
		return ret;		
	}
	
	
	
	StringBuffer sb = new StringBuffer();
		
    public String toString() {
    	return sb.toString();
    }

    public static <D> List<D> appendElement(final List<D> list1, final D element) {
        final ArrayList<D> result = new ArrayList<D>(list1);
        result.add(element);
        return result;
    }

}
