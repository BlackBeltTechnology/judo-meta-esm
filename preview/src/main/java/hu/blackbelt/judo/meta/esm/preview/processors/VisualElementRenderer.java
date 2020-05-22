package hu.blackbelt.judo.meta.esm.preview.processors;

import java.util.List;

import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public interface VisualElementRenderer {
	public void start(VisualElement item, List<VisualElement> stack);
	public void end(VisualElement item, List<VisualElement> stack);		
}