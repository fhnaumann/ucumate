package model

import "fmt"

type UcumEssence struct {
	Version      string        `xml:"version,attr"`
	RevisionDate string        `xml:"revision-date,attr"`
	Prefixes     []Prefix      `xml:"prefix"`
	BaseUnits    []BaseUnit    `xml:"base-unit"`
	DefinedUnits []DefinedUnit `xml:"defined-unit"`
}
type essenceXML struct {
	Version      string     `xml:"version,attr"`
	RevisionDate string     `xml:"revision-date,attr"`
	Prefixes     []Prefix   `xml:"prefix"`
	BaseUnits    []BaseUnit `xml:"base-unit"`
	Units        []unitXML  `xml:"unit"`
}
type Concept interface {
	Expression
	isConcept()
	Info() ConceptInfo
}
type ConceptInfo struct {
	Code                string   `xml:"Code,attr"`
	CodeCaseInsensitive string   `xml:"CODE,attr"`
	Names               []string `xml:"name"`
	PrintSymbol         string   `xml:"printSymbol"`
}

func (c ConceptInfo) Info() ConceptInfo { return c }

type UnitInfo struct {
	ConceptInfo
	Property string `xml:"property"`
}

// DefinedUnitInfo holds the fields shared by all defined units. The
// conversion data differs per variant: non-special units carry a Factor,
// special units carry a Function instead.
type DefinedUnitInfo struct {
	UnitInfo
	IsMetric     bool
	Class        string
	ValueUnit    string // e.g. "cm", or "cel(1 K)" for special units
	ValueUnitAlt string
}

type Unit interface {
	Concept
	isUnit()
}
type DefinedUnit interface {
	Unit
	isDefinedUnit()
}
type BaseUnit struct {
	UnitInfo
	Dim string `xml:"dim,attr"`
}

func (BaseUnit) isExpression() {}
func (BaseUnit) isConcept()    {}
func (BaseUnit) isUnit()       {}

type DerivedUnit struct {
	DefinedUnitInfo
	Factor Number
}

func (d DerivedUnit) isExpression()  {}
func (d DerivedUnit) isConcept()     {}
func (d DerivedUnit) isUnit()        {}
func (d DerivedUnit) isDefinedUnit() {}

type DimlessUnit struct {
	DefinedUnitInfo
	Factor Number
}

func (d DimlessUnit) isExpression()  {}
func (d DimlessUnit) isConcept()     {}
func (d DimlessUnit) isUnit()        {}
func (d DimlessUnit) isDefinedUnit() {}

// SpecialUnit is converted via a Function, it has no plain Factor.
type SpecialUnit struct {
	DefinedUnitInfo
	Function Function
}

func (SpecialUnit) isExpression()  {}
func (SpecialUnit) isConcept()     {}
func (SpecialUnit) isUnit()        {}
func (SpecialUnit) isDefinedUnit() {}

type ArbitraryUnit struct {
	DefinedUnitInfo
	Factor Number
}

func (a ArbitraryUnit) isExpression()  {}
func (a ArbitraryUnit) isConcept()     {}
func (a ArbitraryUnit) isUnit()        {}
func (a ArbitraryUnit) isDefinedUnit() {}

type Prefix struct {
	ConceptInfo
	Factor Number
}
type Function struct {
	Name  string `xml:"name,attr"`
	Value Number `xml:"value,attr"`
	Unit  string `xml:"Unit,attr"`
}

// only exists so the raw xml can be parsed and then transformed into the clean model structs
// necessary because of the way the essence file stores these information
type unitXML struct {
	UnitInfo             // Code, CODE, names, printSymbol, property
	IsMetric    string   `xml:"isMetric,attr"`
	IsSpecial   string   `xml:"isSpecial,attr"`
	IsArbitrary string   `xml:"isArbitrary,attr"`
	Class       string   `xml:"class,attr"`
	Value       valueXML `xml:"value"`
}

// valueXML is the raw <value> element. Optional parts are pointers so that
// "absent in the XML" (nil) can be told apart from a zero value.
type valueXML struct {
	Unit     string    `xml:"Unit,attr"`
	UnitAlt  string    `xml:"UNIT,attr"`
	Value    *Number   `xml:"value,attr"` // set for non-special units
	Function *Function `xml:"function"`   // set for special units
}

func (x unitXML) toDefinedUnit() (DefinedUnit, error) {
	info := DefinedUnitInfo{
		UnitInfo:     x.UnitInfo,
		IsMetric:     x.IsMetric == "yes",
		Class:        x.Class,
		ValueUnit:    x.Value.Unit,
		ValueUnitAlt: x.Value.UnitAlt,
	}

	if x.IsSpecial == "yes" {
		if x.Value.Function == nil {
			return nil, fmt.Errorf("unit %q: special unit without <function>", x.Code)
		}
		return SpecialUnit{info, *x.Value.Function}, nil
	}
	if x.Value.Function != nil {
		return nil, fmt.Errorf("unit %q: <function> on non-special unit", x.Code)
	}
	if x.Value.Value == nil {
		return nil, fmt.Errorf("unit %q: missing value attribute", x.Code)
	}
	factor := *x.Value.Value
	switch {
	case x.IsArbitrary == "yes":
		return ArbitraryUnit{info, factor}, nil
	case x.Class == "dimless":
		return DimlessUnit{info, factor}, nil
	default:
		return DerivedUnit{info, factor}, nil
	}
}
