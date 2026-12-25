package io.github.fhnaumann.funcs;

import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;

/**
 * @author Felix Naumann
 */
public class SpecialChecker {

    public static SpecialCheckResult checkForSpecialUnitInTerm(UCUMExpression.Term term, SpecialCheckResult result) {
        // special units may only be multiplied with scalar values (integers and dimensionless units), see UCUM §22
        return switch(term) {
            case null -> SpecialCheckResult.NO_SPECIAL_UNIT_PRESENT;
            case UCUMExpression.ComponentTerm compTerm -> checkCompTermForSpecialUnitWithExponent(compTerm, result);
            case UCUMExpression.AnnotTerm annotTerm -> checkForSpecialUnitInTerm(annotTerm.term(), result);
            case UCUMExpression.AnnotOnlyTerm annotOnlyTerm -> SpecialCheckResult.NO_SPECIAL_UNIT_PRESENT; // annot only terms don't have special units (only the unity 1)
            case UCUMExpression.ParenTerm parenTerm -> checkForSpecialUnitInTerm(parenTerm.term(), result);
            case UCUMExpression.UnaryDivTerm unaryDivTerm -> checkUnaryDivTermForSpecialUnit(unaryDivTerm, result);
            case UCUMExpression.BinaryTerm binaryTerm -> checkBinaryTermForSpecialUnit(binaryTerm, result);
        };
    }

    /**
     * @param containsDivision If the term contains a division.
     * @param containsExponent If a unit in the term has an exponent.
     * @param containsSpecialUnit If the term contains at least one special unit.
     * @param containsOtherUnit If the term contains a unit that a special unit can't be multiplied with. That is any unit
     *                          that is not dimensionless (i.e. <code>m</code> in <code>Cel.m</code>) or a second special
     *                          unit (i.e. <code>Cel.[pH]</code>).
     */
    public record SpecialCheckResult(boolean containsDivision, boolean containsExponent, boolean containsSpecialUnit, boolean containsOtherUnit) {

        public static final SpecialCheckResult NO_SPECIAL_UNIT_PRESENT = new SpecialCheckResult(false, false, false, false);

        public boolean isValid() {
            if(!containsSpecialUnit) {
                return true;
            }
            return !containsExponent && !containsDivision && !containsOtherUnit;
        }
    }

    private static SpecialCheckResult checkBinaryTermForSpecialUnit(UCUMExpression.BinaryTerm binaryTerm, SpecialCheckResult result) {
        SpecialCheckResult leftSpecialCheckResult = checkForSpecialUnitInTerm(binaryTerm.left(), result);
        SpecialCheckResult rightSpecialCheckResult = checkForSpecialUnitInTerm(binaryTerm.right(), result);
        boolean eitherContainsDivision = leftSpecialCheckResult.containsDivision() || rightSpecialCheckResult.containsDivision();
        boolean eitherContainsExponent = leftSpecialCheckResult.containsExponent() || rightSpecialCheckResult.containsExponent();
        boolean eitherContainsSpecial = leftSpecialCheckResult.containsSpecialUnit() || rightSpecialCheckResult.containsSpecialUnit();
        boolean bothContainSpecial = leftSpecialCheckResult.containsSpecialUnit() && rightSpecialCheckResult.containsSpecialUnit();
        boolean containsOtherUnit = leftSpecialCheckResult.containsOtherUnit() || rightSpecialCheckResult.containsOtherUnit() || bothContainSpecial;
        return new SpecialCheckResult(eitherContainsDivision || binaryTerm.operator() == UCUMExpression.Operator.DIV, eitherContainsExponent, eitherContainsSpecial, containsOtherUnit);
    }

    private static SpecialCheckResult checkUnaryDivTermForSpecialUnit(UCUMExpression.UnaryDivTerm unaryDivTerm, SpecialCheckResult result) {
        SpecialCheckResult specialCheckResult = checkForSpecialUnitInTerm(unaryDivTerm.term(), result);
        return new SpecialCheckResult(true, specialCheckResult.containsExponent(), specialCheckResult.containsSpecialUnit(), specialCheckResult.containsOtherUnit());
    }

    private static SpecialCheckResult checkCompTermForSpecialUnitWithExponent(UCUMExpression.ComponentTerm compTerm, SpecialCheckResult result) {
        UCUMExpression.Unit unit = compTerm.component().unit();
        boolean containsExponent = compTerm.component() instanceof UCUMExpression.ComponentExponent componentExponent
                && (componentExponent.exponent().exponent() != 0
                || componentExponent.exponent().exponent() != 1);
        return switch(unit) {
            case null -> SpecialCheckResult.NO_SPECIAL_UNIT_PRESENT;
            case UCUMExpression.IntegerUnit integerUnit -> SpecialCheckResult.NO_SPECIAL_UNIT_PRESENT; // integer units are never special
            // if it's a special unit, make sure it has no exponent
            case UCUMExpression.SimpleUnit simpleUnit -> {
                boolean isSpecial = simpleUnit.ucumUnit() instanceof UCUMDefinition.SpecialUnit;
                boolean isDimensionless = simpleUnit.ucumUnit() instanceof UCUMDefinition.DimlessUnit;
                yield new SpecialCheckResult(result.containsDivision(), containsExponent, result.containsSpecialUnit() || isSpecial, !isSpecial && !isDimensionless);
            }
        };
    }
}
