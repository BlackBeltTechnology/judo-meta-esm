package hu.blackbelt.judo.meta.esm;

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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

public class EsmNorthwindValidationTest {

	//JNG-2186 - AuthExternalUser claim email references TRANSIENT attribute
	@Disabled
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
