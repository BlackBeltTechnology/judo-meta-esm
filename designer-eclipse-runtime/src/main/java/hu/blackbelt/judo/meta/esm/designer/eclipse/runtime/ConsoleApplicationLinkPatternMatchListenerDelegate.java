package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model :: Designer eclipse runtime plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.browser.IWebBrowser;
import org.eclipse.ui.console.IHyperlink;
import org.eclipse.ui.console.IPatternMatchListenerDelegate;
import org.eclipse.ui.console.PatternMatchEvent;
import org.eclipse.ui.console.TextConsole;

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
