package hu.blackbelt.judo.meta.esm.preview.processors;

import java.util.ArrayList;
import java.util.List;

import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public class TransferObjectTableProcessor implements VisualElementProcessor {

	TransferObjectTable root;
	
	public TransferObjectTableProcessor(TransferObjectTable item) {
		this.root = item;
	}
	
	public void process(VisualElementRenderer processor) {
		process(root, new ArrayList<>(), processor);
	}
	
    private void process(VisualElement item, List<VisualElement> stack, VisualElementRenderer processor) {
    	processor.start(item, stack);
    	processor.end(item, stack);
    }    
}
