package io.github.fhnaumann.funcs;

import io.github.fhnaumann.model.UcumVersion;

/**
 * @author Felix Naumann
 */
public interface UcumVersioning {

    /**
     * @return The UCUM version of this service. It can't be changed, create another service to use another version.
     */
    public UcumVersion getUCUMVersion();
}
