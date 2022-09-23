package hu.blackbelt.judo.meta.esm;

/*-
 * #%L
 * Judo :: Esm :: Model :: Test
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

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Test;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

public class EsmNorthwindValidationTest {

    @Test
    public void testExposedFeatures() throws Exception {
        EsmModel northwindEsmModel = NorthwindEsmModel.fullDemo();
        EsmModelResourceSupport esmModelResourceSupport = EsmModelResourceSupport
                .esmModelResourceSupportBuilder().resourceSet(northwindEsmModel.getResourceSet())
                .uri(URI.createURI("test")).build();

        TransferObjectType ap = esmModelResourceSupport.getStreamOfEsmStructureTransferObjectType()
                .filter(t -> t.getName().equals("AuthInternalAP") && t.isAccesspoint()).findFirst().get();
        
        Map<RelationFeature, Set<RelationFeature>> relationFeatureSetMap = EsmUtils.getAllRelationFeaturesExposedByAccessPointRelations(ap);
        Collection<String> dd = relationFeatureSetMap.values().stream().flatMap(r -> r.stream()).collect(Collectors.toList()).stream().map(r -> ((TransferObjectType) r.eContainer()).getFQName()  + "/" + r.getName()).collect(Collectors.toList());

    	assertTrue(true);
    }
}
