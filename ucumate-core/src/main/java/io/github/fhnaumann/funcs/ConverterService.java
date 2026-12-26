package io.github.fhnaumann.funcs;

import io.github.fhnaumann.compounds.CompoundUtil;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.util.PreciseDecimal;

/**
 * @author Felix Naumann
 */
public interface ConverterService extends UcumVersioning, QuickParse {

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>factor * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param factor The factor for the <code>from</code> term.
     * @param from The term that is converted from as a string. Will be validated first.
     * @param to The term that is converted to as a string. Will be validated first.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     *
     * @see Converter.ConversionResult
     * @see UCUMService#convert(PreciseDecimal, UCUMExpression.Term, UCUMExpression.Term)
     * @see UCUMService#convert(String, String, String)
     * @see UCUMService#convert(PreciseDecimal, UCUMExpression.Term, UCUMExpression.Term)
     * @see UCUMService#convert(UCUMExpression.Term, UCUMExpression.Term)
     */
    public default ConverterService.ConversionResult convert(PreciseDecimal factor, String from, String to) {
        try {
            return convert(factor, parseOrError(from), parseOrError(to));
        } catch (ValidatorService.LimitExceededException e) {
            return new ValidatorService.LimitExceeded(e.getMessage());
        } catch (Validator.ParserException e) {
            return new Validator.ParserError();
        }
    }

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>factor * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param factor The factor for the <code>from</code> term as a string. Will be converted to a {@link PreciseDecimal}.
     * @param from The term that is converted from as a string. Will be validated first.
     * @param to The term that is converted to as a string. Will be validated first.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     * @throws IllegalArgumentException If the factor is blank or not a number (i.e. <code>1,5</code>).
     *
     * @see Converter.ConversionResult
     * @see UCUMService#convert(PreciseDecimal, UCUMExpression.Term, UCUMExpression.Term)
     * @see UCUMService#convert(String, String)
     * @see UCUMService#convert(PreciseDecimal, String, String)
     * @see UCUMService#convert(UCUMExpression.Term, UCUMExpression.Term)
     */
    public default ConverterService.ConversionResult convert(String factor, String from, String to) {
        return convert(new PreciseDecimal(factor), from, to);
    }

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>1 * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param from The term that is converted from as a string. Will be validated first.
     * @param to The term that is converted to as a string. Will be validated first.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     *
     * @see Converter.ConversionResult
     * @see UCUMService#convert(PreciseDecimal, UCUMExpression.Term, UCUMExpression.Term)
     * @see UCUMService#convert(String, String, String)
     * @see UCUMService#convert(PreciseDecimal, String, String)
     * @see UCUMService#convert(UCUMExpression.Term, UCUMExpression.Term)
     */
    public default ConverterService.ConversionResult convert(String from, String to) {
        return convert(PreciseDecimal.ONE, from, to);
    }

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>1 * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param from The term that is converted from.
     * @param to The term that is converted to.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     * @throws IllegalArgumentException If a term contains a unit that is defined differently in the UCUM version of this service,
     *                                  i.e. because it was parsed by a service with another version. Use strings to mix versions.
     *
     * @see Converter.ConversionResult
     * @see UCUMService#convert(String, String)
     * @see UCUMService#convert(String, String, String)
     * @see UCUMService#convert(PreciseDecimal, String, String)
     * @see UCUMService#convert(PreciseDecimal, UCUMExpression.Term, UCUMExpression.Term)
     */
    public default ConverterService.ConversionResult convert(UCUMExpression.Term from, UCUMExpression.Term to) {
        return convert(PreciseDecimal.ONE, from, to);
    }

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>factor * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param factor The factor for the <code>from</code> term.
     * @param from The term that is converted from.
     * @param to The term that is converted to.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     * @throws IllegalArgumentException If a term contains a unit that is defined differently in the UCUM version of this service,
     *                                  i.e. because it was parsed by a service with another version. Use strings to mix versions.
     *
     * @see Converter.ConversionResult
     * @see UCUMService#convert(String, String)
     * @see UCUMService#convert(String, String, String)
     * @see UCUMService#convert(PreciseDecimal, String, String)
     * @see UCUMService#convert(UCUMExpression.Term, UCUMExpression.Term)
     */
    public default ConverterService.ConversionResult convert(PreciseDecimal factor, UCUMExpression.Term from, UCUMExpression.Term to) {
        return convert(factor, from, to, null);
    }

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>1 * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param factor The factor for the <code>from</code> term.
     * @param from The term that is converted from as a string. Will be validated first.
     * @param to The term that is converted to as a string. Will be validated first.
     * @param substanceMolMassCoeff The additional substance's molar mass coefficient. If not null (and globally enabled), then it will convert mole to a mass unit.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     * @throws IllegalArgumentException If the factor is blank or not a number (i.e. <code>1,5</code>).
     */
    public default ConverterService.ConversionResult convert(String factor, String from, String to, String substanceMolMassCoeff) {
        /*
        The string may optionally be something other than a number. In this case the current CompoundProvider is asked for a mapping to a number.
         */
        substanceMolMassCoeff = CompoundUtil.resolveMolarMass(substanceMolMassCoeff);
        try {
            return convert(new PreciseDecimal(factor), parseOrError(from), parseOrError(to), substanceMolMassCoeff != null ? new PreciseDecimal(substanceMolMassCoeff) : null);
        } catch (ValidatorService.LimitExceededException e) {
            return new ValidatorService.LimitExceeded(e.getMessage());
        } catch (Validator.ParserException e) {
            return new Validator.ParserError();
        }

    }

    /**
     * Convert a UCUMTerm to another UCUMTerm.
     * Essentially solves
     * <code>1 * from = x * to</code> and returns <code>x</code>. Or it fails with additional information provided in the return object.
     *
     * @param factor The factor for the <code>from</code> term.
     * @param from The term that is converted from as a string. Will be validated first.
     * @param to The term that is converted to as a string. Will be validated first.
     * @param substanceMolMassCoeff The additional substance's molar mass coefficient. If not null (and globally enabled), then it will convert mole to a mass unit.
     * @return A ConversionResult either containing the resulting conversion factor or an error with more details.
     * @throws IllegalArgumentException If a term contains a unit that is defined differently in the UCUM version of this service,
     *                                  i.e. because it was parsed by a service with another version. Use strings to mix versions.
     */
    public ConverterService.ConversionResult convert(PreciseDecimal factor, UCUMExpression.Term from, UCUMExpression.Term to, PreciseDecimal substanceMolMassCoeff);

    /**
     * Contains information about the conversion.
     */
    sealed interface ConversionResult {}

    /**
     * Represents a failed conversion. The subclasses provide more details.
     */
    sealed interface FailedConversion extends ConversionResult permits ConverterService.BaseDimensionMismatch, ConverterService.FailedCanonicalization, ValidatorService.ParserError, ValidatorService.LimitExceeded {}

    /**
     * The conversion was successful.
     * @param conversionFactor The resulting conversion factor. I.e. <code>x</code> in <code>factor * from = x * to</code>.
     */
    record Success(PreciseDecimal conversionFactor) implements ConversionResult {}

    /**
     * The conversion failed because the two terms don't share the same base dimensions.
     * <br>
     * I.e. if <code>from='m'</code> and <code>to='s'</code> then they can't be converted because they are in different dimensions.
     * Each arbitrary unit is treated as its own dimension, so this also occurs if only one of the terms contains an
     * arbitrary unit (i.e. <code>[IU]</code> and <code>1</code>) or if they contain different arbitrary units
     * (i.e. <code>[IU]</code> and <code>[arb'U]</code>).
     * @param failure More details about the dimension failure.
     */
    record BaseDimensionMismatch(DimensionAnalyzer.Failure failure) implements FailedConversion {}

    /**
     * The conversion failed because one or both terms failed the canonicalization.
     * Terms containing arbitrary units do not cause this failure: They are converted if both terms contain the same
     * arbitrary units and otherwise fail with a {@link BaseDimensionMismatch} (see {@link CanonicalizerService.TermHasArbitraryUnit}).
     * @param failedCanonicalization More details about the canonicalization failure.
     */
    record FailedCanonicalization(CanonicalizerService.FailedCanonicalization failedCanonicalization) implements FailedConversion {}
}
