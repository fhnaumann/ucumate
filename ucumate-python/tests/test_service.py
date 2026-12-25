"""Integration tests for the Python ucumate bindings.

Run with:
    cd ucumate-python
    pip install -e ".[dev]"
    pytest tests/
"""

import pytest
from ucumate import (
    UCUMService,
    CanonicalizationSuccess,
    CanonicalizationFailedLimitExceeded,
    CanonicalizationFailedNotCalculable,
    CanonicalizationFailedParserError,
    ConversionSuccess,
    ConversionFailedBaseDimensionMismatch,
    ConversionFailedCanonicalization,
    ConversionFailedLimitExceeded,
    ConversionFailedParserError,
    PrintType,
    RelationFailure,
    RelationIsCommensurable,
    RelationIsEqual,
    RelationLimitExceeded,
    RelationNotCommensurable,
    RelationParserError,
    ValidationFailure,
    ValidationSuccess,
)


@pytest.fixture(scope="session")
def svc() -> UCUMService:
    return UCUMService()


# ── Validate ──────────────────────────────────────────────────────────────────

class TestValidate:
    def test_valid_unit(self, svc):
        result = svc.validate("mg/dL")
        assert isinstance(result, ValidationSuccess)

    def test_invalid_unit(self, svc):
        result = svc.validate("not_a_unit!!!")
        assert isinstance(result, ValidationFailure)
        assert result.messages  # at least one error message

    def test_validate_to_bool_true(self, svc):
        assert svc.validate_to_bool("kg")

    def test_validate_to_bool_false(self, svc):
        assert not svc.validate_to_bool("???")

    def test_dimensionless_unity(self, svc):
        result = svc.validate("1")
        assert isinstance(result, ValidationSuccess)


# ── Canonicalize ──────────────────────────────────────────────────────────────

class TestCanonicalize:
    def test_simple(self, svc):
        result = svc.canonicalize("m/s2")
        assert isinstance(result, CanonicalizationSuccess)
        assert "m" in result.canonical_term
        assert result.magnitude == "1"

    def test_with_factor(self, svc):
        result = svc.canonicalize("kg", factor="1000")
        assert isinstance(result, CanonicalizationSuccess)

    def test_invalid_input(self, svc):
        result = svc.canonicalize("!!!invalid!!!")
        assert isinstance(result, CanonicalizationFailedParserError)

    def test_cancellation(self, svc):
        # m/(s.m) should simplify to s-1
        result = svc.canonicalize("m/(s.m)")
        assert isinstance(result, CanonicalizationSuccess)
        assert "s" in result.canonical_term


# ── Convert ───────────────────────────────────────────────────────────────────

class TestConvert:
    def test_same_dimension(self, svc):
        result = svc.convert("g", "kg")
        assert isinstance(result, ConversionSuccess)
        assert result.conversion_factor == "0.001"

    def test_with_factor(self, svc):
        result = svc.convert("g", "kg", factor="500")
        assert isinstance(result, ConversionSuccess)
        assert result.conversion_factor == "0.5"

    def test_dimension_mismatch(self, svc):
        result = svc.convert("m", "s")
        assert isinstance(result, ConversionFailedBaseDimensionMismatch)

    def test_invalid_from(self, svc):
        result = svc.convert("!!!!", "kg")
        assert isinstance(result, ConversionFailedParserError)

    def test_invalid_to(self, svc):
        result = svc.convert("g", "!!!!")
        assert isinstance(result, ConversionFailedParserError)

    def test_temperature(self, svc):
        result = svc.convert("Cel", "K")
        assert isinstance(result, ConversionSuccess)

    def test_km_to_m(self, svc):
        result = svc.convert("km", "m")
        assert isinstance(result, ConversionSuccess)
        assert result.conversion_factor == "1000"


# ── Relation / Commensurability ───────────────────────────────────────────────

class TestRelation:
    def test_equal_terms(self, svc):
        result = svc.check_relation("m", "m")
        assert isinstance(result, RelationIsEqual)
        assert result.strict_equal

    def test_commensurable(self, svc):
        result = svc.check_relation("m", "km")
        assert isinstance(result, RelationIsCommensurable)

    def test_not_commensurable(self, svc):
        result = svc.check_commensurable("m", "s")
        assert isinstance(result, RelationNotCommensurable)
        assert result.diff  # non-empty diff map

    def test_commensurable_check(self, svc):
        result = svc.check_commensurable("g", "kg")
        assert isinstance(result, RelationIsCommensurable)

    def test_parser_error(self, svc):
        result = svc.check_commensurable("!!!!", "kg")
        assert isinstance(result, RelationParserError)


# ── Limits ────────────────────────────────────────────────────────────────────

# Each exceeds one of the default limits: unit length 1000, total exponent 300, value digits 1000.
TOO_LONG = ".".join(["m"] * 600)
TOO_LARGE_EXPONENT = "m301"
TOO_MANY_DIGITS = "1" * 1001


class TestLimits:
    def test_validate(self, svc):
        result = svc.validate(TOO_LONG)
        assert isinstance(result, ValidationFailure)
        assert "limit" in result.messages[0]

    @pytest.mark.parametrize("kwargs", [
        {"term": TOO_LONG},
        {"term": TOO_LARGE_EXPONENT},
        {"term": "m", "factor": TOO_MANY_DIGITS},
        {"term": TOO_LONG, "substance_molar_mass": "18"},
    ])
    def test_canonicalize(self, svc, kwargs):
        result = svc.canonicalize(**kwargs)
        assert isinstance(result, CanonicalizationFailedLimitExceeded)
        assert "limit" in result.reason

    @pytest.mark.parametrize("kwargs", [
        {"from_term": TOO_LONG, "to_term": "m"},
        {"from_term": "m", "to_term": TOO_LARGE_EXPONENT},
        {"from_term": "m", "to_term": "m", "factor": TOO_MANY_DIGITS},
        {"from_term": TOO_LONG, "to_term": "m", "substance_molar_mass": "18"},
    ])
    def test_convert(self, svc, kwargs):
        result = svc.convert(**kwargs)
        assert isinstance(result, ConversionFailedLimitExceeded)
        assert "limit" in result.reason

    @pytest.mark.parametrize("term", [TOO_LONG, TOO_LARGE_EXPONENT])
    def test_check_relation(self, svc, term):
        result = svc.check_relation(term, "m")
        assert isinstance(result, RelationLimitExceeded)
        assert "limit" in result.reason

    @pytest.mark.parametrize("term", [TOO_LONG, TOO_LARGE_EXPONENT])
    def test_check_commensurable(self, svc, term):
        result = svc.check_commensurable("m", term)
        assert isinstance(result, RelationLimitExceeded)
        assert "limit" in result.reason


# ── Units without a result ────────────────────────────────────────────────────

class TestNotCalculable:
    @pytest.mark.parametrize("term", ["m/0", "/0", "kB", "GB"])
    def test_canonicalize(self, svc, term):
        result = svc.canonicalize(term)
        assert isinstance(result, CanonicalizationFailedNotCalculable)
        assert result.reason

    @pytest.mark.parametrize("factor, from_term, to_term", [
        ("0", "mol/l", "[pH]"),
        ("1", "m/0", "m"),
        ("1", "m", "0.m"),
    ])
    def test_convert(self, svc, factor, from_term, to_term):
        result = svc.convert(from_term, to_term, factor=factor)
        assert isinstance(result, ConversionFailedCanonicalization)

    def test_check_relation(self, svc):
        assert isinstance(svc.check_relation("m/0", "m"), RelationFailure)

    def test_large_units_are_commensurable(self, svc):
        assert isinstance(svc.check_commensurable("kB", "B"), RelationIsCommensurable)


# ── Print ─────────────────────────────────────────────────────────────────────

class TestPrint:
    def test_ucum_syntax(self, svc):
        rendered = svc.print("m/s2")
        assert isinstance(rendered, str)
        assert rendered  # non-empty

    def test_latex(self, svc):
        rendered = svc.print("m/s2", PrintType.LATEX_SYNTAX)
        assert isinstance(rendered, str)

    def test_common_math(self, svc):
        rendered = svc.print("kg.m/s2", PrintType.COMMON_MATH_SYNTAX)
        assert isinstance(rendered, str)
