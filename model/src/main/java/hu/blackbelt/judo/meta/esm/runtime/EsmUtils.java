package hu.blackbelt.judo.meta.esm.runtime;

import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class EsmUtils {

    private static final Logger log = LoggerFactory.getLogger(EsmUtils.class);

    private boolean failOnError;

    private EsmModelResourceSupport esmModelResourceSupport;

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

    public static EObject getRoot(EObject element) {
        EObject previousElement = element;
        while (element != null) {
            previousElement = element;
            element = element.eContainer();
        }
        return previousElement;
    }

}
