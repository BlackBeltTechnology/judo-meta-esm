package hu.blackbelt.judo.meta.esm.runtime;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.UniqueEList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;

public class EsmUtils {

	private static final Logger log = LoggerFactory.getLogger(EsmUtils.class);

	private boolean failOnError;

	private EsmModelResourceSupport esmModelResourceSupport;

	public static final String NAMESPACE_SEPARATOR = "::";

	public EsmUtils(final ResourceSet resourceSet) {
		this(resourceSet, false);
	}

	public EsmUtils(final ResourceSet resourceSet, final boolean failOnError) {
		this.failOnError = failOnError;

		this.esmModelResourceSupport = EsmModelResourceSupport.esmModelResourceSupportBuilder().resourceSet(resourceSet)
				.build();

	}

	public void setFailOnError(final boolean failOnError) {
		this.failOnError = failOnError;
	}

	// Regex Check
	public static boolean isRegex(String regex) throws PatternSyntaxException {
		Boolean isValid = true;
		try {
			Pattern.compile(regex);
		} catch (PatternSyntaxException e) {
			isValid = false;
		}
		return isValid;
	}

	/**
	 * Get the fully qualified name of a namespace element.
	 *
	 * @param NamespaceElement namespaceElement
	 * @return fully qualified name
	 */
	public static String getNamespaceElementFQName(NamespaceElement namespaceElement) {
		String fqName = namespaceElement.getName();
		EObject container = namespaceElement.eContainer();

		while (container instanceof Package) {
			fqName = ((Package) container).getName() + NAMESPACE_SEPARATOR + fqName;
			container = container.eContainer();
		}

		fqName = ((Model) container).getName() + NAMESPACE_SEPARATOR + fqName;

		return fqName;
	}

	/**
	 * Get list of all super types of a given transfer object type. The given transfer object type is
	 * included in case of circular references.
	 *
	 * @param type class
	 * @return list of super types
	 */
	public static EList<hu.blackbelt.judo.meta.esm.structure.Class> getAllSuperTypes(final hu.blackbelt.judo.meta.esm.structure.Class type) {
		final EList<hu.blackbelt.judo.meta.esm.structure.Class> foundSuperTypes = new UniqueEList<>();
		addSuperTypes(type, foundSuperTypes);
		return foundSuperTypes;
	}

	/**
	 * Add super types of a given entity type recursively to a list.
	 *
	 * @param type      class
	 * @param foundSuperTypes list that super types added to
	 */
	private static void addSuperTypes(final hu.blackbelt.judo.meta.esm.structure.Class type, final EList<hu.blackbelt.judo.meta.esm.structure.Class> foundSuperTypes) {
		final Set<hu.blackbelt.judo.meta.esm.structure.Class> newSuperTypes = type.getGeneralizations().stream()
				.map(g -> (TransferObjectType) g.getTarget()).filter(s -> !foundSuperTypes.contains(s))
				.collect(Collectors.toSet());
		foundSuperTypes.addAll(newSuperTypes);
		newSuperTypes.forEach(s -> addSuperTypes(s, foundSuperTypes));
	}
}
