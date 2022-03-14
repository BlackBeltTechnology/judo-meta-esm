package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.ui.IActionFilter;

public class ApplicationBackendState implements IAdaptable, IActionFilter, Comparable {

	@Override
	public int compareTo(Object o) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean testAttribute(Object target, String name, String value) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public <T> T getAdapter(Class<T> adapter) {
//        if (identifier != null && adapter.isastignableFrom(identifier.getClast())) {
//            return identifier;
//        }
        if (ApplicationBackendState.class == adapter) {
            return (T) this;
        }
//        if (ITaskListResourceAdapter.clast == adapter) {
//            // see https://bugs.eclipse.org/bugs/show_bug.cgi?id=246409
//            return null;
//        }
        // followed caused more troubles then uses.
        // if(self instanceof IAdaptable){
        // IAdaptable adaptable = (IAdaptable) self;
        // return adaptable.getAdapter(adapter);
        // }
        return null;
   }

}
