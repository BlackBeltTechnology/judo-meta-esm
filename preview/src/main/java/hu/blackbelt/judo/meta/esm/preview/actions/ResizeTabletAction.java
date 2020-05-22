package hu.blackbelt.judo.meta.esm.preview.actions;

import org.eclipse.jface.action.IAction;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.ui.IViewActionDelegate;
import org.eclipse.ui.IViewPart;

import hu.blackbelt.judo.meta.esm.preview.EsmPreviewOutlineView;

public class ResizeTabletAction implements IViewActionDelegate  {

	EsmPreviewOutlineView view;
	
	@Override
	public void run(IAction action) {
		if (view == null) {
			return;
		}
		view.resizeTablet();
	}

	@Override
	public void selectionChanged(IAction action, ISelection selection) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void init(IViewPart view) {
		if (view instanceof EsmPreviewOutlineView) {
			this.view = (EsmPreviewOutlineView) view;
		}
	}

}
