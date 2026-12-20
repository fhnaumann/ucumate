package model

import (
	"math"
	"strconv"
)

type Number struct {
	f float64
}

func Parse(s string) (Number, error) {
	f, err := strconv.ParseFloat(s, 64)
	return Number{f}, err
}

func One() Number                    { return Number{1} }
func (a Number) Mul(b Number) Number { return Number{a.f * b.f} }
func (a Number) Quo(b Number) Number { return Number{a.f / b.f} }
func (a Number) Add(b Number) Number { return Number{a.f + b.f} }
func (a Number) Sub(b Number) Number { return Number{a.f - b.f} }
func (a Number) Pow(n int) Number    { return Number{math.Pow(a.f, float64(n))} }
func (a Number) Float64() float64    { return a.f } // for the special-unit math
func (a Number) String() string      { return strconv.FormatFloat(a.f, 'g', -1, 64) }

func (n *Number) UnmarshalText(b []byte) error {
	p, err := Parse(string(b))
	if err != nil {
		return err
	}
	*n = p
	return nil
}
