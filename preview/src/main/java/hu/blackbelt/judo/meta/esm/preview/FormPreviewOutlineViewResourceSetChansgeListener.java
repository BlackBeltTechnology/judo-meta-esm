package hu.blackbelt.judo.meta.esm.preview;

import java.util.Iterator;
import java.util.Set;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.ResourceSetChangeEvent;
import org.eclipse.emf.transaction.ResourceSetListenerImpl;

public final class FormPreviewOutlineViewResourceSetChansgeListener extends ResourceSetListenerImpl {

	EsmPreviewOutlineView formPreviewOutlineView;
	Set<Resource> checkedResources;
	
	public FormPreviewOutlineViewResourceSetChansgeListener(EsmPreviewOutlineView formPreviewOutlineView, Set<Resource> checkedResources) {
		this.formPreviewOutlineView = formPreviewOutlineView;
		this.checkedResources = checkedResources;
	}

    public boolean isPostcommitOnly() {
        return true;
    }
    
    public void resourceSetChanged(ResourceSetChangeEvent event) {
    	
    	boolean resourcecModified = false;
        
    	for (Iterator<?> iter = event.getNotifications().iterator(); iter.hasNext();) {
            Notification next = (Notification) iter.next();
            
            
            Resource r = null;

            if (next.getNotifier() instanceof EObject) {
            	r = ((EObject) next.getNotifier()).eResource();
            } else if (next.getNotifier() instanceof EAttribute) {
            	r = ((EAttribute) next.getNotifier()).eContainer().eResource();
            } else if (next.getNotifier() instanceof Resource) {
            	r = (Resource) next.getNotifier();
            }

            if (r == null) {
            	// System.out.println(" Unknown: " + next.getNotifier());
            } else if (checkedResources.contains(r)) {
            	resourcecModified = true;
            }

        }
    	
    	if (resourcecModified) {
        	System.out.println(" Content changed: " + event.toString());
    		this.formPreviewOutlineView.contentChanged();
    	}
    }
}