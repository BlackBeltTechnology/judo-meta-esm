package hu.blackbelt.judo.meta.esm.preview;

import java.util.ArrayList;
import java.util.List;

import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public class ContainerTraverser {

	public interface TraverseProcessor {
		public void start(VisualElement item, List<VisualElement> stack);
		public void end(VisualElement item, List<VisualElement> stack);		
	}
	
	Container root;
	
	public ContainerTraverser(Container item) {
		this.root = item;
	}
	
	public void traverse(TraverseProcessor processor) {
		traverse(root, new ArrayList<>(), processor);
	}

	
    private void traverse(VisualElement item, List<VisualElement> stack, TraverseProcessor processor) {
    	processor.start(item, stack);
    	if (item instanceof Container) {
        	for (VisualElement subItem : ((Container) item).getComponents()) {
        		traverse(subItem, appendElement(stack, item), processor);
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
