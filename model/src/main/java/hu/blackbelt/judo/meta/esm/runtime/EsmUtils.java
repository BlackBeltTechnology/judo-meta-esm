package hu.blackbelt.judo.meta.esm.runtime;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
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

        this.esmModelResourceSupport = EsmModelResourceSupport.esmModelResourceSupportBuilder()
        		.resourceSet(resourceSet)
        		.build();

    }

    public void setFailOnError(final boolean failOnError) {
        this.failOnError = failOnError;
    }
    
  //Regex Check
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
    		fqName = ((Package)container).getName() + NAMESPACE_SEPARATOR + fqName;
    		container = container.eContainer();
    	}
    	
    	fqName = ((Model)container).getName() + NAMESPACE_SEPARATOR + fqName;
    	
    	return fqName;
    }
}
