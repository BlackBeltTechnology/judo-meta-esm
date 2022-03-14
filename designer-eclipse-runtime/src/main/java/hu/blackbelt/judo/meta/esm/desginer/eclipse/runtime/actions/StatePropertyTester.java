package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime.actions;

import org.eclipse.core.expressions.PropertyTester;

public class StatePropertyTester extends PropertyTester {
	

	public StatePropertyTester() {
		super();
	}
	
	@Override
	public boolean test(Object receiver, String property, Object[] args, Object expectedValue) {
		/*
        if ("type".equals(property) && receiver instanceof BugGroup && expectedValue instanceof String) {
            BugGroup group = (BugGroup) receiver;
            return group.testAttribute(group, property, (String) expectedValue);
        }
		 */
		
		return false;
	}

}
