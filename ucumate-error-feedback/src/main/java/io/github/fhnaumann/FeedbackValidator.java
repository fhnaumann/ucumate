package io.github.fhnaumann;

import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.funcs.SpecialChecker;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.util.UCUMRegistry;
import org.antlr.v4.runtime.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Felix Naumann
 */
public class FeedbackValidator implements ValidatorService {

    private UcumVersion ucumVersion;

    private final ValidatorService normalValidator;

    public FeedbackValidator() {
        this(ConfigurationRegistry.get().getUCUMVersionAsEnum());
    }

    public FeedbackValidator(UcumVersion ucumVersion) {
        this.ucumVersion = ucumVersion;
        this.normalValidator = new Validator(ucumVersion);
    }

    @Override
    public ValidationResult validate(String input) {
        return switch (normalValidator.validate(input)) {
            case Success success -> success;
            case Failure failure -> validateImpl(input);
        };
    }

    private static void addSpecialUnitErrors(UCUMExpression.Term term, List<String> errorMessages) {
        SpecialChecker.SpecialCheckResult result = SpecialChecker.checkForSpecialUnitInTerm(term, SpecialChecker.SpecialCheckResult.NO_SPECIAL_UNIT_PRESENT);
        if(result.isValid()) {
            return;
        }
        if(result.containsDivision()) {
            errorMessages.add(ErrorMessages.get("special_arithmetic_with_division"));
        }
        if(result.containsExponent()) {
            errorMessages.add(ErrorMessages.get("special_arithmetic_with_exponent"));
        }
        if(result.containsOtherUnit()) {
            errorMessages.add(ErrorMessages.get("special_arithmetic_with_other_unit"));
        }
    }

    private ValidationResult validateImpl(String input) {
        List<String> errorMessages = new ArrayList<>();
        try {
            ErrorFeedbackUCUMLexer lexer = new ErrorFeedbackUCUMLexer(CharStreams.fromString(input));
            lexer.removeErrorListeners();
            lexer.addErrorListener(new BaseErrorListener() {
                @Override
                public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
                    throw new Validator.LexerException("Lexical error at line " + line + ":" + charPositionInLine + ": " + msg);
                }
            });
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            SyntaxMatchHelper.checkWhiteSpace(tokens, errorMessages);

            ErrorFeedbackUCUMParser parser = new ErrorFeedbackUCUMParser(tokens);
            parser.removeErrorListeners();
            parser.addErrorListener(new BaseErrorListener() {
                @Override
                public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
                    throw new Validator.ParserException("Syntax error at line " + line + ":" + charPositionInLine + ": " + msg);
                }
            });
            ParserRuleContext tree = parser.mainTerm();

            SyntaxMatchHelper.searchForAnyUnbalancedParens(tokens, tree, errorMessages);

            MyFeedbackVisitor visitor = new MyFeedbackVisitor(ucumVersion, UCUMRegistry.getInstance(), new ArrayList<>());
            UCUMExpression.Term term = (UCUMExpression.Term) visitor.visit(tree);

            if(term != null) {
                addSpecialUnitErrors(term, errorMessages);
            }

            errorMessages.addAll(visitor.getErrorMessages());
            // not all errors throw an actual exceptions, some just add an error message
            if(errorMessages.isEmpty()) {
                /*
                The error-tolerant grammar is ambiguous for multiple parentheses (i.e. "(5.Cel).(2.[degF])") and may lose parts
                of the term. If it finds no error, then check the term from the normal grammar.
                 */
                addSpecialUnitErrors(Validator.parseByPassChecks(input, ucumVersion), errorMessages);
            }
            // The normal validator already rejected the input, so this is always a failure even if there is no message for it.
            return new Failure(errorMessages);
        } catch (ValidatorService.ParserException | LexerException e) {
            String analysedMessage = SyntaxMatchHelper.analyseUnitForErrorDetails(input, ucumVersion);
            if(analysedMessage != null) {
                errorMessages.add(analysedMessage);
            }
            else {
                if(e instanceof ParserException parserException) {
                    errorMessages.addAll(SyntaxMatchHelper.extractErrorMessagesFrom(parserException));
                }
                else {
                    LexerException lexerException = (LexerException) e;
                    errorMessages.addAll(SyntaxMatchHelper.extractErrorMessagesFrom(lexerException));

                }
            }
            return new Failure(errorMessages);
        }
    }

    @Override
    public UcumVersion getUCUMVersion() {
        return ucumVersion;
    }

    @Override
    public void setUCUMVersion(UcumVersion ucumVersion) {
        normalValidator.setUCUMVersion(ucumVersion);
        this.ucumVersion = ucumVersion;
    }
}
