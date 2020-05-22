package hu.blackbelt.judo.meta.esm.preview;

import java.util.function.Function;

import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.browser.BrowserFunction;

public class BrowserCallbackFunction extends BrowserFunction {

	private final Function<Void, Void> callback;
	Browser browser = null;
	String functionName = null;
	
	public BrowserCallbackFunction(Function<Void, Void> callback, Browser browser, String name) {
		super(browser, name);
		this.browser = browser;
		this.functionName = name;
		this.callback = callback;
	}
	
	public Object function (Object[] args) {
		callback.apply(null);
    	return null;
	}
}