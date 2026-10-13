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
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */
package hu.blackbelt.judo.meta.esm;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EsmDeleteCleanupTest {

    @Test
    void removesReferencesToElementsDetachedByTypedDelete() throws Exception {
        EsmTestFixture fixture = new EsmTestFixture();
        EntityType brand = EsmTestFixture.entity(fixture.core, "Brand");
        OneWayRelationMember orderBrand = EsmUtils.createOneWayRelation(fixture.order, brand);
        TransferObjectType orderInfo = EsmTestFixture.mappedTo(fixture.api, "OrderInfo", fixture.order);
        OneWayRelationMember orderInfoBrand = EsmUtils.createRelationBinding(orderInfo, orderBrand);

        EsmUtils.deleteAndCleanUp(brand);

        assertNull(orderBrand.eContainer());
        assertTrue(orderInfoBrand.eContainer() == null || orderInfoBrand.getBinding() != orderBrand);
        fixture.esmModel.getResource().save(new ByteArrayOutputStream(), Map.of());
    }

    @Test
    void existingDeleteKeepsItsPreviousBehavior() {
        EsmTestFixture fixture = new EsmTestFixture();
        EntityType brand = EsmTestFixture.entity(fixture.core, "Brand");
        OneWayRelationMember orderBrand = EsmUtils.createOneWayRelation(fixture.order, brand);
        TransferObjectType orderInfo = EsmTestFixture.mappedTo(fixture.api, "OrderInfo", fixture.order);
        OneWayRelationMember orderInfoBrand = EsmUtils.createRelationBinding(orderInfo, orderBrand);

        EsmUtils.delete(brand);

        assertNull(orderBrand.eContainer());
        assertSame(orderBrand, orderInfoBrand.getBinding());
    }
}
