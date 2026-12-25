package io.github.fhnaumann.funcs;

/**
 * @author Felix Naumann
 */
public interface IUCUMService extends ValidatorService, CanonicalizerService, ConverterService, RelationCheckerService, PrinterService {

    public CanonicalizerService getCanonicalizerService();
    public ConverterService getConverterService();
    public ValidatorService getValidatorService();
    public RelationCheckerService getRelationCheckerService();
}
