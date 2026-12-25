package io.github.fhnaumann;

import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.funcs.ValidatorServiceFactory;
import io.github.fhnaumann.model.UcumVersion;

/**
 * Makes every {@link io.github.fhnaumann.funcs.UCUMService} use the {@link FeedbackValidator} if this module is on the classpath.
 *
 * @author Felix Naumann
 */
public class FeedbackValidatorFactory implements ValidatorServiceFactory {

    @Override
    public ValidatorService create(UcumVersion ucumVersion) {
        return new FeedbackValidator(ucumVersion);
    }
}
