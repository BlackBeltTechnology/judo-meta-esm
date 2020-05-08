package hu.blackbelt.model.northwind.esm;

import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

@Slf4j
public class NorthwindEsmModelTest {

    @Test
    public void testModelIsValid() throws Exception {
    	EsmModel esmModel = NorthwindEsmModel.fullDemo();
        EsmEpsilonValidator.validateEsm(new Slf4jLog(log), esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
    }
}
