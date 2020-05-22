package hu.blackbelt.judo.meta.esm.preview.processors;

import java.util.ArrayList;
import java.util.List;

import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public class ContainerProcessor implements VisualElementProcessor {

	Container root;
	
	public ContainerProcessor(Container item) {
		this.root = item;
	}
	
	public void process(VisualElementRenderer processor) {
		process(root, new ArrayList<>(), processor);
	}
	
    private void process(VisualElement item, List<VisualElement> stack, VisualElementRenderer processor) {
    	processor.start(item, stack);
    	if (item instanceof Container) {
			for (VisualElement subItem : ((Container) item).getComponents()) {
				process(subItem, appendElement(stack, item), processor);
			}
    	}
    	if (item instanceof TabBar) {
			for (VisualElement subItem : ((TabBar) item).getTabs()) {
				process(subItem, stack, processor);
			}
    	}

    	processor.end(item, stack);
    }
    
    
    private static <D> List<D> appendElement(final List<D> list1, final D element) {
        final ArrayList<D> result = new ArrayList<D>(list1);
        result.add(element);
        return result;
    }

}
