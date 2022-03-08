package hu.blackbelt.judo.meta.esm.desginer.eclipse.runtime;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.core.filesystem.EFS;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IRegion;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.browser.IWebBrowser;
import org.eclipse.ui.console.IHyperlink;
import org.eclipse.ui.console.IPatternMatchListenerDelegate;
import org.eclipse.ui.console.PatternMatchEvent;
import org.eclipse.ui.console.TextConsole;
import org.eclipse.ui.ide.IDE;
import org.eclipse.ui.texteditor.ITextEditor;

public class ConsoleApplicationLinkPatternMatchListenerDelegate implements IPatternMatchListenerDelegate {

	// Derived from: https://github.com/mjwach/ErrorLinkyThing/blob/master/source/errorlinkything/ErrorLinkyPatternMatchListenerDelegate.java
	
	private TextConsole console;

	@Override
	public void connect(TextConsole console) {
		this.console = console;
	}

	@Override
	public void disconnect() {
		console = null;
	}

	@Override
	public void matchFound(PatternMatchEvent event) {
		try {
			String applicationReferenceText = console.getDocument().get(event.getOffset(), event.getLength());
			if (applicationReferenceText.startsWith("http://")) {
				IHyperlink hyperlink = makeHyperlink(applicationReferenceText);				
				console.addHyperlink(hyperlink, event.getOffset(), event.getLength());
			}
			
		}
		catch (Exception exception)
		{
			throw new RuntimeException(exception);
		}
	}

	private static IHyperlink makeHyperlink(String httpUrl) {
		return new IHyperlink() {

			@Override
			public void linkExited() {
			}

			@Override
			public void linkEntered() {
			}

			@Override
			public void linkActivated() {
				IWebBrowser browser;
				try {
					browser = PlatformUI.getWorkbench().getBrowserSupport().getExternalBrowser();
					browser.openURL(new URL(httpUrl));
				} catch (PartInitException | MalformedURLException e) {
					EclipseRuntimePlugin.log("Models url cannot be open");
					EclipseRuntimePlugin.log(e);
				}
			}
		};		
	}
}
