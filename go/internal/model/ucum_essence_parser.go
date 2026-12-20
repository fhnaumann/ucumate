package model

import (
	"encoding/xml"
	"fmt"
	"io"
	"strings"
)

func ParseEssence(r io.Reader) (*UcumEssence, error) {
	dec := xml.NewDecoder(r)
	dec.CharsetReader = func(charset string, input io.Reader) (io.Reader, error) {
		if strings.EqualFold(charset, "ascii") || strings.EqualFold(charset, "us-ascii") {
			return input, nil // ASCII is valid UTF-8
		}
		return nil, fmt.Errorf("unsupported charset %q", charset)
	}
	var raw essenceXML
	if err := dec.Decode(&raw); err != nil {
		return nil, fmt.Errorf("decode ucum essence: %w", err)
	}
	units := make([]DefinedUnit, 0, len(raw.Units))
	for _, unit := range raw.Units {
		u, err := unit.toDefinedUnit()
		if err != nil {
			return nil, fmt.Errorf("decode ucum essence: %w", err)
		}
		units = append(units, u)
	}
	return &UcumEssence{
		Version:      raw.Version,
		RevisionDate: raw.RevisionDate,
		Prefixes:     raw.Prefixes,
		BaseUnits:    raw.BaseUnits,
		DefinedUnits: units,
	}, nil
}
