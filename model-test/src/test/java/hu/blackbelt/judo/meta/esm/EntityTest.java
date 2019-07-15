package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.data.EntityType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.extension.Entity;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import static hu.blackbelt.judo.meta.esm.data.util.builder.DataBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;

public class EntityTest {

    private static final Logger log = LoggerFactory.getLogger(EntityTest.class);
    private EsmUtils esmUtils;

    private EntityType a;
    private EntityType b;
    private EntityType c;
    private EntityType d;
    private EntityType e;
    private EntityType f;
    private EntityType g;
    private EntityType h;

    @BeforeEach
    public void setUp() {
        String createdSourceModelName = "urn:esm.judo-meta-esm";

        EsmModelResourceSupport esmModelSupport = esmModelResourceSupportBuilder().build();
        Resource esmResource = esmModelSupport.getResourceSet().createResource(
                URI.createFileURI(createdSourceModelName));


        g = newEntityTypeBuilder().withName("G").build();
        c = newEntityTypeBuilder().withName("C").build();
        d = newEntityTypeBuilder().withName("D").withSuperEntityTypes(ImmutableList.of(g)).build();
        a = newEntityTypeBuilder().withName("A").withSuperEntityTypes(ImmutableList.of(c, d)).build();
        b = newEntityTypeBuilder().withName("B").withSuperEntityTypes(ImmutableList.of(a)).build();
        e = newEntityTypeBuilder().withName("E").withSuperEntityTypes(ImmutableList.of(b)).build();
        f = newEntityTypeBuilder().withName("F").withSuperEntityTypes(ImmutableList.of(b, d)).build();
        h = newEntityTypeBuilder().withName("H").withSuperEntityTypes(ImmutableList.of(f)).build();

        final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(a, b, c, d, e, f, g, h))
                .build();

        esmResource.getContents().add(model);

        esmUtils = new EsmUtils(esmResource.getResourceSet(), true);
    }

    @AfterEach
    public void tearDown() {
        esmUtils = null;
    }

    @Test
    public void testAddAndRemoveSuperTypeOfEntityType() {
        final Entity aEntity = esmUtils.getEntity(a);
        final Entity bEntity = esmUtils.getEntity(b);
        final Entity cEntity = esmUtils.getEntity(c);
        final Entity dEntity = esmUtils.getEntity(d);
        final Entity eEntity = esmUtils.getEntity(e);
        final Entity fEntity = esmUtils.getEntity(f);
        final Entity gEntity = esmUtils.getEntity(g);
        final Entity hEntity = esmUtils.getEntity(h);

        log.debug("Checking initial ESM model");
        checkIncludesAndDependencies(aEntity, Arrays.asList("C", "D", "G"), Arrays.asList("B", "E", "F", "H"));
        checkIncludesAndDependencies(bEntity, Arrays.asList("A", "C", "D", "G"), Arrays.asList("E", "F", "H"));
        checkIncludesAndDependencies(cEntity, Arrays.asList(), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(dEntity, Arrays.asList("G"), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(eEntity, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList());
        checkIncludesAndDependencies(fEntity, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList("H"));
        checkIncludesAndDependencies(gEntity, Arrays.asList(), Arrays.asList("A", "B", "D", "E", "F", "H"));
        checkIncludesAndDependencies(hEntity, Arrays.asList("A", "B", "C", "D", "F", "G"), Arrays.asList());

        log.debug("Removing A from entity type B");
        try {
            esmUtils.removeFromEntity(b, a);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        checkIncludesAndDependencies(aEntity, Arrays.asList("C", "D", "G"), Arrays.asList());
        checkIncludesAndDependencies(bEntity, Arrays.asList(), Arrays.asList("E", "F", "H"));
        checkIncludesAndDependencies(cEntity, Arrays.asList(), Arrays.asList("A"));
        checkIncludesAndDependencies(dEntity, Arrays.asList("G"), Arrays.asList("A", "F", "H"));
        checkIncludesAndDependencies(eEntity, Arrays.asList("B"), Arrays.asList());
        checkIncludesAndDependencies(fEntity, Arrays.asList("B", "D", "G"), Arrays.asList("H"));
        checkIncludesAndDependencies(gEntity, Arrays.asList(), Arrays.asList("A", "D", "F", "H"));
        checkIncludesAndDependencies(hEntity, Arrays.asList("B", "D", "F", "G"), Arrays.asList());

        log.debug("Adding A to entity type B");
        esmUtils.addToEntity(b, a);

        checkIncludesAndDependencies(aEntity, Arrays.asList("C", "D", "G"), Arrays.asList("B", "E", "F", "H"));
        checkIncludesAndDependencies(bEntity, Arrays.asList("A", "C", "D", "G"), Arrays.asList("E", "F", "H"));
        checkIncludesAndDependencies(cEntity, Arrays.asList(), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(dEntity, Arrays.asList("G"), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(eEntity, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList());
        checkIncludesAndDependencies(fEntity, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList("H"));
        checkIncludesAndDependencies(gEntity, Arrays.asList(), Arrays.asList("A", "B", "D", "E", "F", "H"));
        checkIncludesAndDependencies(hEntity, Arrays.asList("A", "B", "C", "D", "F", "G"), Arrays.asList());
    }

    @Test
    public void testCircularDependencyOfEntityTypes() {
        log.debug("Adding B to entity type D");
        Assertions.assertThrows(IllegalStateException.class, () -> esmUtils.addToEntity(d, b));
    }

    private void checkIncludesAndDependencies(final Entity entity, final Collection<String> expectedIncludes, final Collection<String> expectedDependencies) {
        log.debug("  - checking includes and dependencies of entity type {}", entity);

        Assertions.assertEquals(new TreeSet<>(expectedIncludes), entity.getSuperTypes().stream().map(i -> i.getName()).collect(Collectors.toSet()));
        Assertions.assertEquals(new TreeSet<>(expectedDependencies), entity.getDependencies().stream().map(i -> i.getName()).collect(Collectors.toSet()));
    }
}
