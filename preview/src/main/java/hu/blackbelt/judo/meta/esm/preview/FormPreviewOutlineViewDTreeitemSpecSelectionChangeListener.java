package hu.blackbelt.judo.meta.esm.preview;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.sirius.tree.DTreeItem;
import org.eclipse.sirius.tree.ui.tools.api.editor.DTreeEditor;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.IWorkbenchPart;

public final class FormPreviewOutlineViewDTreeitemSpecSelectionChangeListener implements ISelectionListener {

	EsmPreviewOutlineView formPreviewOutlineView;
	
	public FormPreviewOutlineViewDTreeitemSpecSelectionChangeListener(EsmPreviewOutlineView formPreviewOutlineView) {
		this.formPreviewOutlineView = formPreviewOutlineView;
	}
	
	@Override
	public void selectionChanged(IWorkbenchPart part, ISelection selection) {
		if (part instanceof DTreeEditor) {
			if (this.formPreviewOutlineView.isEsmTree((DTreeEditor) part)) {
				if (selection instanceof IStructuredSelection) {			
					IStructuredSelection s = (IStructuredSelection) selection;
					if (s.getFirstElement() != null && s.getFirstElement() instanceof DTreeItem) {
						// TODO: Check for UI package
						System.out.println(" Selected item: " + part.getClass().toString() + "  " + s.getFirstElement().toString());
						this.formPreviewOutlineView.setSelectedItem((DTreeEditor) part, (DTreeItem) s.getFirstElement());
					}
				}				
			}
		}
	}
}