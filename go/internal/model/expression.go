package model

type Expression interface {
	isExpression() // unexported: no type outside this package can implement it
}
type Term interface {
	Expression
	isTerm()
}

type ComponentTerm struct{ Component Component }
type AnnotTerm struct {
	Term       Term
	Annotation string
}
type ParenTerm struct{ Term Term }
type BinaryTerm struct {
	Left  Term
	Op    Operator
	Right Term
}
type UnaryDivTerm struct{ Term Term }
type AnnotOnlyTerm struct{ Annotation string }

type Component struct {
	Unit        UnitExpr
	Exponent    int
	HasExponent bool // "m" vs "m1"
}
type UnitExpr interface {
	isUnitExpr()
}
type PrefixUnit struct {
	Prefix Prefix
	Atom   Unit
}
type NoPrefixUnit struct {
	Atom Unit
}
type IntegerUnit struct {
	Value int
}

type Operator int

const (
	Mul Operator = iota
	Div
)
