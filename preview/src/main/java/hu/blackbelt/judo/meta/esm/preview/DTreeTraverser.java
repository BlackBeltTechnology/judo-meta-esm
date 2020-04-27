package hu.blackbelt.judo.meta.esm.preview;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.eclipse.sirius.tree.DTreeItem;

public class DTreeTraverser {

	public interface TraverseProcessor {
		public void start(DTreeItem item, List<DTreeItem> stack);
		public void end(DTreeItem item, List<DTreeItem> stack);		
	}
	
	DTreeItem root;
	
	public DTreeTraverser(DTreeItem item) {
		this.root = item;
	}
	
	public void traverse(TraverseProcessor processor) {
		traverse(root, new ArrayList<>(), processor);
	}

	
    private void traverse(DTreeItem item, List<DTreeItem> stack, TraverseProcessor processor) {
    	processor.start(item, stack);
    	for (DTreeItem subItem : item.getOwnedTreeItems()) {
    		traverse(subItem, appendElement(stack, item), processor);
    	}
    	processor.end(item, stack);
    }
    
    
    private static <D> List<D> appendElement(final List<D> list1, final D element) {
        final ArrayList<D> result = new ArrayList<D>(list1);
        result.add(element);
        return result;
    }

}
