package hu.blackbelt.judo.meta.esm.preview;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeEditor;
import org.eclipse.sirius.ui.business.api.session.SessionEditorInput;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.IWorkbenchPart;

public final class FormPreviewOutlineViewDTreeitemSpecSelectionChangeListener implements ISelectionListener {

	EsmPreviewOutlineView formPreviewOutlineView;
	
	public FormPreviewOutlineViewDTreeitemSpecSelectionChangeListener(EsmPreviewOutlineView formPreviewOutlineView) {
		this.formPreviewOutlineView = formPreviewOutlineView;
	}
	
	@Override
	public void selectionChanged(IWorkbenchPart part, ISelection selection) {
		if (DTreeEditor.class.getName().equals(part.getClass().getName())) {
			if (selection instanceof IStructuredSelection) {			
				IStructuredSelection s = (IStructuredSelection) selection;
				if (s.getFirstElement() != null && s.getFirstElement() instanceof DTreeItemSpec) {
					// System.out.println(part.getClass().toString() + "  " + s.getFirstElement().toString());
					this.formPreviewOutlineView.setSelectedItem((DTreeEditor) part, (DTreeItemSpec) s.getFirstElement());
				}
			}
		}
	}
}