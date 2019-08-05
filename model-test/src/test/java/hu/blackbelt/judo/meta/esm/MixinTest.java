package hu.blackbelt.judo.meta.esm;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.facade.TransferObjectType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.runtime.extension.Mixin;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.facade.util.builder.FacadeBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport.esmModelResourceSupportBuilder;

public class MixinTest {

    private static final Logger log = LoggerFactory.getLogger(MixinTest.class);
    private EsmUtils esmUtils;

    private TransferObjectType a;
    private TransferObjectType b;
    private TransferObjectType c;
    private TransferObjectType d;
    private TransferObjectType e;
    private TransferObjectType f;
    private TransferObjectType g;
    private TransferObjectType h;

    @BeforeEach
    public void setUp() {
        final String createdSourceModelName = "urn:esm.judo-meta-esm";

        EsmModelResourceSupport esmModelSupport = esmModelResourceSupportBuilder()
                .uri(URI.createURI(createdSourceModelName))
                .build();

        final Resource esmResource = esmModelSupport.getResource();

        g = newTransferObjectTypeBuilder().withName("G").build();
        c = newTransferObjectTypeBuilder().withName("C").build();
        d = newTransferObjectTypeBuilder().withName("D").withMixins(ImmutableList.of(g)).build();
        a = newTransferObjectTypeBuilder().withName("A").withMixins(ImmutableList.of(c, d)).build();
        b = newTransferObjectTypeBuilder().withName("B").withMixins(ImmutableList.of(a)).build();
        e = newTransferObjectTypeBuilder().withName("E").withMixins(ImmutableList.of(b)).build();
        f = newTransferObjectTypeBuilder().withName("F").withMixins(ImmutableList.of(b, d)).build();
        h = newTransferObjectTypeBuilder().withName("H").withMixins(ImmutableList.of(f)).build();

        final Model model = newModelBuilder()
                .withName("Model")
                .withElements(ImmutableList.of(a, b, c, d, e, f, g, h))
                .build();

        esmModelSupport.addContent(model);

        esmUtils = new EsmUtils(esmResource.getResourceSet(), true);
    }

    @AfterEach
    public void tearDown() {
        esmUtils = null;
    }

    @Test
    public void testAddAndRemoveIncludeOfMixin() {
        final Mixin aMixin = esmUtils.getMixin(a);
        final Mixin bMixin = esmUtils.getMixin(b);
        final Mixin cMixin = esmUtils.getMixin(c);
        final Mixin dMixin = esmUtils.getMixin(d);
        final Mixin eMixin = esmUtils.getMixin(e);
        final Mixin fMixin = esmUtils.getMixin(f);
        final Mixin gMixin = esmUtils.getMixin(g);
        final Mixin hMixin = esmUtils.getMixin(h);

        log.debug("Checking initial ESM model");
        checkIncludesAndDependencies(aMixin, Arrays.asList("C", "D", "G"), Arrays.asList("B", "E", "F", "H"));
        checkIncludesAndDependencies(bMixin, Arrays.asList("A", "C", "D", "G"), Arrays.asList("E", "F", "H"));
        checkIncludesAndDependencies(cMixin, Arrays.asList(), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(dMixin, Arrays.asList("G"), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(eMixin, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList());
        checkIncludesAndDependencies(fMixin, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList("H"));
        checkIncludesAndDependencies(gMixin, Arrays.asList(), Arrays.asList("A", "B", "D", "E", "F", "H"));
        checkIncludesAndDependencies(hMixin, Arrays.asList("A", "B", "C", "D", "F", "G"), Arrays.asList());

        log.debug("Removing A from mixin B");
        esmUtils.removeFromMixin(b, a);

        checkIncludesAndDependencies(aMixin, Arrays.asList("C", "D", "G"), Arrays.asList());
        checkIncludesAndDependencies(bMixin, Arrays.asList(), Arrays.asList("E", "F", "H"));
        checkIncludesAndDependencies(cMixin, Arrays.asList(), Arrays.asList("A"));
        checkIncludesAndDependencies(dMixin, Arrays.asList("G"), Arrays.asList("A", "F", "H"));
        checkIncludesAndDependencies(eMixin, Arrays.asList("B"), Arrays.asList());
        checkIncludesAndDependencies(fMixin, Arrays.asList("B", "D", "G"), Arrays.asList("H"));
        checkIncludesAndDependencies(gMixin, Arrays.asList(), Arrays.asList("A", "D", "F", "H"));
        checkIncludesAndDependencies(hMixin, Arrays.asList("B", "D", "F", "G"), Arrays.asList());

        log.debug("Adding A to mixin B");
        esmUtils.addToMixin(b, a);

        checkIncludesAndDependencies(aMixin, Arrays.asList("C", "D", "G"), Arrays.asList("B", "E", "F", "H"));
        checkIncludesAndDependencies(bMixin, Arrays.asList("A", "C", "D", "G"), Arrays.asList("E", "F", "H"));
        checkIncludesAndDependencies(cMixin, Arrays.asList(), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(dMixin, Arrays.asList("G"), Arrays.asList("A", "B", "E", "F", "H"));
        checkIncludesAndDependencies(eMixin, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList());
        checkIncludesAndDependencies(fMixin, Arrays.asList("A", "B", "C", "D", "G"), Arrays.asList("H"));
        checkIncludesAndDependencies(gMixin, Arrays.asList(), Arrays.asList("A", "B", "D", "E", "F", "H"));
        checkIncludesAndDependencies(hMixin, Arrays.asList("A", "B", "C", "D", "F", "G"), Arrays.asList());
    }

    @Test
    public void testCircularDependencyOfMixin() {
        log.debug("Adding B to mixin D");
        Assertions.assertThrows(IllegalStateException.class, () -> esmUtils.addToMixin(d, b));
    }

    private void checkIncludesAndDependencies(final Mixin mixin, final Collection<String> expectedIncludes, final Collection<String> expectedDependencies) {
        log.debug("  - checking includes and dependencies of mixin {}", mixin);

        Assertions.assertEquals(new TreeSet<>(expectedIncludes), mixin.getIncludes().stream().map(i -> i.getName()).collect(Collectors.toSet()));
        Assertions.assertEquals(new TreeSet<>(expectedDependencies), mixin.getDependencies().stream().map(i -> i.getName()).collect(Collectors.toSet()));
    }
}
