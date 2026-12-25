package io.github.fhnaumann.funcs;

import io.github.fhnaumann.model.UcumVersion;

import java.util.ServiceLoader;

/**
 * Creates the {@link ValidatorService} of a {@link UCUMService}. Register an implementation with the {@link ServiceLoader} to
 * replace the default {@link Validator}.
 *
 * @author Felix Naumann
 */
@FunctionalInterface
public interface ValidatorServiceFactory {

    /**
     * @param ucumVersion The UCUM version of the {@link UCUMService} that is being created.
     * @return A validator for exactly this version.
     */
    ValidatorService create(UcumVersion ucumVersion);
}
