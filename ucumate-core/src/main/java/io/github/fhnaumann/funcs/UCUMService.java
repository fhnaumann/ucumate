package io.github.fhnaumann.funcs;

import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.configuration.Limits;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.funcs.printer.Printer.PrintType;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.util.LogUtil;
import io.github.fhnaumann.util.PreciseDecimal;
import io.github.fhnaumann.util.UCUMRegistry;
import io.github.fhnaumann.util.VersionSpecificUCUMRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.ServiceLoader;

/**
 * This class provides all the functionality of the ucumate library in a centralized place.
 * This includes validation, canonicalization, conversion, commensurability, and printing.
 * Each functionality is overloaded to take either a string or an already parsed input.
 * <br>
 * Inputs exceeding the {@link Limits} are rejected before they are processed, and results of special units exceeding them
 * are rejected before they are written out. The limits are taken from the
 * global configuration unless they are set for this instance with {@link #UCUMService(UcumVersion, Limits)}.
 * <br>
 * An instance always uses the same UCUM version and can be used by several threads. Create another instance to use another
 * version, they don't influence each other.
 *
 * @author Felix Naumann
 */
public class UCUMService implements IUCUMService {

    private static final ValidatorServiceFactory VALIDATOR_SERVICE_FACTORY = ServiceLoader.load(ValidatorServiceFactory.class)
            .findFirst()
            .orElse(Validator::new);
    private static final Logger log = LoggerFactory.getLogger(UCUMService.class);

    private final UcumVersion ucumVersion;
    private final CanonicalizerService canonicalizerService;
    private final ConverterService converterService;
    private final ValidatorService validatorService;
    private final RelationCheckerService relationCheckerService;
    private final PrinterService printerService;
    private final Limits limits;

    /**
     * Uses the UCUM version in the global configuration. Changing the configuration afterwards has no effect on the version of
     * this instance.
     */
    public UCUMService() {
        this(ConfigurationRegistry.get().getUCUMVersionAsEnum());
    }

    public UCUMService(String ucumVersion) {
        this(UcumVersion.fromVersionString(ucumVersion));
    }

    public UCUMService(UcumVersion ucumVersion) {
        this(ucumVersion, (Limits) null);
    }

    /**
     * @param ucumVersion The UCUM version.
     * @param limits The limits for this instance, overriding the ones in the global configuration.
     *                    Use {@link Limits#unlimited()} to process any input regardless of its cost, or null to use the ones
     *                    in the global configuration.
     */
    public UCUMService(UcumVersion ucumVersion, Limits limits) {
        this(ucumVersion, VALIDATOR_SERVICE_FACTORY.create(ucumVersion), limits);
    }

    private UCUMService(UcumVersion ucumVersion, ValidatorService validatorService, Limits limits) {
        this(ucumVersion, validatorService, new Printer(validatorService), limits);
    }

    private UCUMService(UcumVersion ucumVersion, ValidatorService validatorService, PrinterService printerService, Limits limits) {
        this(
                ucumVersion,
                new Canonicalizer(ucumVersion, printerService, validatorService),
                new Converter(ucumVersion, printerService, validatorService),
                validatorService,
                new RelationChecker(ucumVersion, printerService, validatorService),
                printerService,
                limits
        );
    }

    /**
     * Uses custom services with the limits in the global configuration.
     *
     * @see #UCUMService(UcumVersion, CanonicalizerService, ConverterService, ValidatorService, RelationCheckerService, PrinterService, Limits)
     */
    public UCUMService(UcumVersion ucumVersion, CanonicalizerService canonicalizerService, ConverterService converterService, ValidatorService validatorService, RelationCheckerService relationCheckerService, PrinterService printerService) {
        this(ucumVersion, canonicalizerService, converterService, validatorService, relationCheckerService, printerService, null);
    }

    /**
     * Uses custom services. All of them have to use the given UCUM version.
     *
     * @param limits The limits for this instance, or null to use the ones in the global configuration.
     */
    public UCUMService(UcumVersion ucumVersion, CanonicalizerService canonicalizerService, ConverterService converterService, ValidatorService validatorService, RelationCheckerService relationCheckerService, PrinterService printerService, Limits limits) {
        checkSameVersion(ucumVersion, canonicalizerService, converterService, validatorService, relationCheckerService);
        this.ucumVersion = ucumVersion;
        this.canonicalizerService = canonicalizerService;
        this.converterService = converterService;
        this.validatorService = validatorService;
        this.relationCheckerService = relationCheckerService;
        this.printerService = printerService;
        this.limits = limits;
    }

    private static void checkSameVersion(UcumVersion ucumVersion, UcumVersioning... services) {
        for(UcumVersioning service : services) {
            if(service.getUCUMVersion() != ucumVersion) {
                LogUtil.logAndThrow(log, "Cannot use service ({}) with a different version than the composite version ({}).", service.getUCUMVersion(), ucumVersion);
            }
        }
    }

    @Override
    public ValidationResult validate(String input) {
        Optional<String> exceeded = LimitChecker.checkUnit(input, getLimits());
        if(exceeded.isPresent()) {
            return new ValidatorService.Failure(exceeded.get());
        }
        ValidationResult result = validatorService.validate(input);
        if(result instanceof ValidatorService.Success success) {
            exceeded = LimitChecker.checkTerm(success.term(), getLimits());
            if(exceeded.isPresent()) {
                return new ValidatorService.Failure(exceeded.get());
            }
        }
        return result;
    }


    @Override
    public CanonicalizationResult canonicalize(PreciseDecimal factor, UCUMExpression.Term term, PreciseDecimal substanceMolarMassCoeff) {
        Optional<String> exceeded = firstExceeded(
                LimitChecker.checkValue(factor, getLimits()),
                LimitChecker.checkValue(substanceMolarMassCoeff, getLimits()),
                LimitChecker.checkTerm(term, getLimits())
        );
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return LimitsContext.callWith(getLimits(), () -> canonicalizerService.canonicalize(factor, term, substanceMolarMassCoeff));
    }

    @Override
    public CanonicalizationResult canonicalize(String factor, UCUMExpression.Term term) {
        Optional<String> exceeded = LimitChecker.checkValue(factor, getLimits());
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return IUCUMService.super.canonicalize(factor, term);
    }

    @Override
    public CanonicalizationResult canonicalize(String factor, String term) {
        Optional<String> exceeded = LimitChecker.checkValue(factor, getLimits());
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return IUCUMService.super.canonicalize(factor, term);
    }

    @Override
    public ConversionResult convert(PreciseDecimal factor, UCUMExpression.Term from, UCUMExpression.Term to, PreciseDecimal substanceMolMassCoeff) {
        Optional<String> exceeded = firstExceeded(
                LimitChecker.checkValue(factor, getLimits()),
                LimitChecker.checkValue(substanceMolMassCoeff, getLimits()),
                LimitChecker.checkTerm(from, getLimits()),
                LimitChecker.checkTerm(to, getLimits())
        );
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return LimitsContext.callWith(getLimits(), () -> converterService.convert(factor, from, to, substanceMolMassCoeff));
    }

    @Override
    public ConversionResult convert(String factor, String from, String to) {
        Optional<String> exceeded = LimitChecker.checkValue(factor, getLimits());
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return IUCUMService.super.convert(factor, from, to);
    }

    @Override
    public ConversionResult convert(String factor, String from, String to, String substanceMolMassCoeff) {
        Optional<String> exceeded = firstExceeded(
                LimitChecker.checkValue(factor, getLimits()),
                LimitChecker.checkValue(substanceMolMassCoeff, getLimits())
        );
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return IUCUMService.super.convert(factor, from, to, substanceMolMassCoeff);
    }

    @Override
    public String print(UCUMExpression ucumExpression, PrintType printType) {
        return printerService.print(ucumExpression, printType);
    }

    @Override
    public RelationCheckerService.RelationResult checkRelation(UCUMExpression.Term term1, UCUMExpression.Term term2) {
        Optional<String> exceeded = firstExceeded(
                LimitChecker.checkTerm(term1, getLimits()),
                LimitChecker.checkTerm(term2, getLimits())
        );
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return LimitsContext.callWith(getLimits(), () -> relationCheckerService.checkRelation(term1, term2));
    }

    @Override
    public RelationCheckerService.CommensurableResult checkCommensurable(UCUMExpression.Term term1, UCUMExpression.Term term2) {
        Optional<String> exceeded = firstExceeded(
                LimitChecker.checkTerm(term1, getLimits()),
                LimitChecker.checkTerm(term2, getLimits())
        );
        if(exceeded.isPresent()) {
            return new LimitExceeded(exceeded.get());
        }
        return LimitsContext.callWith(getLimits(), () -> relationCheckerService.checkCommensurable(term1, term2));
    }

    @Override
    public UCUMExpression.Term parseOrError(String input) {
        Optional<String> exceeded = LimitChecker.checkUnit(input, getLimits());
        if(exceeded.isPresent()) {
            throw new LimitExceededException(exceeded.get());
        }
        UCUMExpression.Term term = staticParseOrError(input, validatorService);
        exceeded = LimitChecker.checkTerm(term, getLimits());
        if(exceeded.isPresent()) {
            throw new LimitExceededException(exceeded.get());
        }
        return term;
    }

    @SafeVarargs
    private static Optional<String> firstExceeded(Optional<String>... checks) {
        for(Optional<String> check : checks) {
            if(check.isPresent()) {
                return check;
            }
        }
        return Optional.empty();
    }

    /**
     * @return The limits of this instance, or the ones of the global configuration if none are set.
     */
    public Limits getLimits() {
        return limits != null ? limits : ConfigurationRegistry.get().getLimits();
    }

    public static UCUMExpression.Term staticParseOrError(String input, ValidatorService validatorService) {
        return switch (validatorService.validate(input)) {
            case Validator.Success success -> success.term();
            case Validator.Failure failure -> throw new Validator.ParserException("Failed parsing input: %s".formatted(input));
        };
    }

    @Override
    public CanonicalizerService getCanonicalizerService() {
        return canonicalizerService;
    }

    @Override
    public ConverterService getConverterService() {
        return converterService;
    }

    @Override
    public ValidatorService getValidatorService() {
        return validatorService;
    }

    @Override
    public RelationCheckerService getRelationCheckerService() {
        return relationCheckerService;
    }

    @Override
    public UcumVersion getUCUMVersion() {
        return ucumVersion;
    }

    public PrinterService getPrinterService() {
        return printerService;
    }

    public VersionSpecificUCUMRegistry getUCUMRegistry() {
        return UCUMRegistry.getInstance().getVersionSpecificUCUMRegistry(getUCUMVersion());
    }
}
