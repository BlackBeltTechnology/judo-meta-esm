package hu.blackbelt.judo.meta.esm.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model :: Eclipse plugin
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

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;

public class EsmResourceImpl extends XMIResourceImpl {

    public EsmResourceImpl(URI uri) {
        super(uri);
//        getDefaultLoadOptions().put(XMLResource.OPTION_DEFER_IDREF_RESOLUTION, Boolean.TRUE);
//        getDefaultLoadOptions().put(XMLResource.OPTION_LAX_FEATURE_PROCESSING, Boolean.TRUE);
//        getDefaultLoadOptions().put(XMLResource.OPTION_PROCESS_DANGLING_HREF, XMLResource.OPTION_PROCESS_DANGLING_HREF_DISCARD);
//
        getDefaultSaveOptions().put(XMLResource.OPTION_DECLARE_XML, Boolean.TRUE);
//        getDefaultSaveOptions().put(XMLResource.OPTION_PROCESS_DANGLING_HREF, XMLResource.OPTION_PROCESS_DANGLING_HREF_DISCARD);
//        getDefaultSaveOptions().put(XMLResource.OPTION_URI_HANDLER, new URIHandlerImpl() {
//                public URI deresolve(URI uri) {
//                    return uri.hasFragment()
//                            && uri.hasOpaquePart()
//                            && this.baseURI.hasOpaquePart()
//                            && uri.opaquePart().equals(this.baseURI.opaquePart())
//                                ? URI.createURI("#" + uri.fragment())
//                                : super.deresolve(uri);
//                }
//        });
//        getDefaultSaveOptions().put(XMLResource.OPTION_SCHEMA_LOCATION, Boolean.TRUE);
//        getDefaultSaveOptions().put(XMLResource.OPTION_DEFER_IDREF_RESOLUTION, Boolean.TRUE);
//        getDefaultSaveOptions().put(XMLResource.OPTION_SKIP_ESCAPE_URI, Boolean.FALSE);
        getDefaultSaveOptions().put(XMLResource.OPTION_ENCODING, "UTF-8");
        getDefaultSaveOptions().put(XMLResource.OPTION_KEEP_DEFAULT_CONTENT, Boolean.TRUE);
    }

    @Override
    protected boolean useUUIDs() {
        return true;
    }

}
