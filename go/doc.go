// Package ucumate is the Go port of ucumate, a library for working with
// UCUM units of measure. It is a work in progress; see README.md.
package main

import (
	"bytes"
	"fmt"
	"os"

	"github.com/fhnaumann/ucumate/go/internal/model"
)

func check(e error) {
	if e != nil {
		panic(e)
	}
}

func main() {
	dat, err := os.ReadFile("../ucumate-port-parity/ucum-essence/ucum-essence-2_2.xml")
	check(err)
	fmt.Print(string(dat))
	reader := bytes.NewReader(dat)
	v, err := model.ParseEssence(reader)
	check(err)
	fmt.Printf("Version %+v\n", v.Version)

}
