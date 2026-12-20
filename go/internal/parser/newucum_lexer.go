// Code generated from ../../../ucumate-port-parity/grammar/NewUCUM.g4 by ANTLR 4.13.2. DO NOT EDIT.

package parser

import (
	"fmt"
	"github.com/antlr4-go/antlr/v4"
	"sync"
	"unicode"
)

// Suppress unused import error
var _ = fmt.Printf
var _ = sync.Once{}
var _ = unicode.IsLetter

type NewUCUMLexer struct {
	*antlr.BaseLexer
	channelNames []string
	modeNames    []string
	// TODO: EOF string
}

var NewUCUMLexerLexerStaticData struct {
	once                   sync.Once
	serializedATN          []int32
	ChannelNames           []string
	ModeNames              []string
	LiteralNames           []string
	SymbolicNames          []string
	RuleNames              []string
	PredictionContextCache *antlr.PredictionContextCache
	atn                    *antlr.ATN
	decisionToDFA          []*antlr.DFA
}

func newucumlexerLexerInit() {
	staticData := &NewUCUMLexerLexerStaticData
	staticData.ChannelNames = []string{
		"DEFAULT_TOKEN_CHANNEL", "HIDDEN",
	}
	staticData.ModeNames = []string{
		"DEFAULT_MODE",
	}
	staticData.LiteralNames = []string{
		"", "'('", "')'", "'/'", "'.'", "'{'", "'}'", "'10*'", "'10^'", "'[pi]'",
		"'%'", "'[ppth]'", "'[ppm]'", "'[ppb]'", "'[pptr]'", "'['", "']'", "'g%'",
		"'%[slope]'", "'+'", "'-'", "' '", "'\"'", "'='",
	}
	staticData.SymbolicNames = []string{
		"", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "",
		"", "", "", "", "", "", "", "NON_DIGIT_TERMINAL_UNIT_SYMBOL", "DIGIT_SYMBOL",
	}
	staticData.RuleNames = []string{
		"T__0", "T__1", "T__2", "T__3", "T__4", "T__5", "T__6", "T__7", "T__8",
		"T__9", "T__10", "T__11", "T__12", "T__13", "T__14", "T__15", "T__16",
		"T__17", "T__18", "T__19", "T__20", "T__21", "T__22", "NON_DIGIT_TERMINAL_UNIT_SYMBOL",
		"DIGIT_SYMBOL",
	}
	staticData.PredictionContextCache = antlr.NewPredictionContextCache()
	staticData.serializedATN = []int32{
		4, 0, 25, 134, 6, -1, 2, 0, 7, 0, 2, 1, 7, 1, 2, 2, 7, 2, 2, 3, 7, 3, 2,
		4, 7, 4, 2, 5, 7, 5, 2, 6, 7, 6, 2, 7, 7, 7, 2, 8, 7, 8, 2, 9, 7, 9, 2,
		10, 7, 10, 2, 11, 7, 11, 2, 12, 7, 12, 2, 13, 7, 13, 2, 14, 7, 14, 2, 15,
		7, 15, 2, 16, 7, 16, 2, 17, 7, 17, 2, 18, 7, 18, 2, 19, 7, 19, 2, 20, 7,
		20, 2, 21, 7, 21, 2, 22, 7, 22, 2, 23, 7, 23, 2, 24, 7, 24, 1, 0, 1, 0,
		1, 1, 1, 1, 1, 2, 1, 2, 1, 3, 1, 3, 1, 4, 1, 4, 1, 5, 1, 5, 1, 6, 1, 6,
		1, 6, 1, 6, 1, 7, 1, 7, 1, 7, 1, 7, 1, 8, 1, 8, 1, 8, 1, 8, 1, 8, 1, 9,
		1, 9, 1, 10, 1, 10, 1, 10, 1, 10, 1, 10, 1, 10, 1, 10, 1, 11, 1, 11, 1,
		11, 1, 11, 1, 11, 1, 11, 1, 12, 1, 12, 1, 12, 1, 12, 1, 12, 1, 12, 1, 13,
		1, 13, 1, 13, 1, 13, 1, 13, 1, 13, 1, 13, 1, 14, 1, 14, 1, 15, 1, 15, 1,
		16, 1, 16, 1, 16, 1, 17, 1, 17, 1, 17, 1, 17, 1, 17, 1, 17, 1, 17, 1, 17,
		1, 17, 1, 18, 1, 18, 1, 19, 1, 19, 1, 20, 1, 20, 1, 21, 1, 21, 1, 22, 1,
		22, 1, 23, 1, 23, 1, 24, 1, 24, 0, 0, 25, 1, 1, 3, 2, 5, 3, 7, 4, 9, 5,
		11, 6, 13, 7, 15, 8, 17, 9, 19, 10, 21, 11, 23, 12, 25, 13, 27, 14, 29,
		15, 31, 16, 33, 17, 35, 18, 37, 19, 39, 20, 41, 21, 43, 22, 45, 23, 47,
		24, 49, 25, 1, 0, 1, 10, 0, 33, 33, 35, 39, 42, 42, 44, 44, 58, 60, 62,
		90, 92, 92, 94, 122, 124, 124, 126, 126, 133, 0, 1, 1, 0, 0, 0, 0, 3, 1,
		0, 0, 0, 0, 5, 1, 0, 0, 0, 0, 7, 1, 0, 0, 0, 0, 9, 1, 0, 0, 0, 0, 11, 1,
		0, 0, 0, 0, 13, 1, 0, 0, 0, 0, 15, 1, 0, 0, 0, 0, 17, 1, 0, 0, 0, 0, 19,
		1, 0, 0, 0, 0, 21, 1, 0, 0, 0, 0, 23, 1, 0, 0, 0, 0, 25, 1, 0, 0, 0, 0,
		27, 1, 0, 0, 0, 0, 29, 1, 0, 0, 0, 0, 31, 1, 0, 0, 0, 0, 33, 1, 0, 0, 0,
		0, 35, 1, 0, 0, 0, 0, 37, 1, 0, 0, 0, 0, 39, 1, 0, 0, 0, 0, 41, 1, 0, 0,
		0, 0, 43, 1, 0, 0, 0, 0, 45, 1, 0, 0, 0, 0, 47, 1, 0, 0, 0, 0, 49, 1, 0,
		0, 0, 1, 51, 1, 0, 0, 0, 3, 53, 1, 0, 0, 0, 5, 55, 1, 0, 0, 0, 7, 57, 1,
		0, 0, 0, 9, 59, 1, 0, 0, 0, 11, 61, 1, 0, 0, 0, 13, 63, 1, 0, 0, 0, 15,
		67, 1, 0, 0, 0, 17, 71, 1, 0, 0, 0, 19, 76, 1, 0, 0, 0, 21, 78, 1, 0, 0,
		0, 23, 85, 1, 0, 0, 0, 25, 91, 1, 0, 0, 0, 27, 97, 1, 0, 0, 0, 29, 104,
		1, 0, 0, 0, 31, 106, 1, 0, 0, 0, 33, 108, 1, 0, 0, 0, 35, 111, 1, 0, 0,
		0, 37, 120, 1, 0, 0, 0, 39, 122, 1, 0, 0, 0, 41, 124, 1, 0, 0, 0, 43, 126,
		1, 0, 0, 0, 45, 128, 1, 0, 0, 0, 47, 130, 1, 0, 0, 0, 49, 132, 1, 0, 0,
		0, 51, 52, 5, 40, 0, 0, 52, 2, 1, 0, 0, 0, 53, 54, 5, 41, 0, 0, 54, 4,
		1, 0, 0, 0, 55, 56, 5, 47, 0, 0, 56, 6, 1, 0, 0, 0, 57, 58, 5, 46, 0, 0,
		58, 8, 1, 0, 0, 0, 59, 60, 5, 123, 0, 0, 60, 10, 1, 0, 0, 0, 61, 62, 5,
		125, 0, 0, 62, 12, 1, 0, 0, 0, 63, 64, 5, 49, 0, 0, 64, 65, 5, 48, 0, 0,
		65, 66, 5, 42, 0, 0, 66, 14, 1, 0, 0, 0, 67, 68, 5, 49, 0, 0, 68, 69, 5,
		48, 0, 0, 69, 70, 5, 94, 0, 0, 70, 16, 1, 0, 0, 0, 71, 72, 5, 91, 0, 0,
		72, 73, 5, 112, 0, 0, 73, 74, 5, 105, 0, 0, 74, 75, 5, 93, 0, 0, 75, 18,
		1, 0, 0, 0, 76, 77, 5, 37, 0, 0, 77, 20, 1, 0, 0, 0, 78, 79, 5, 91, 0,
		0, 79, 80, 5, 112, 0, 0, 80, 81, 5, 112, 0, 0, 81, 82, 5, 116, 0, 0, 82,
		83, 5, 104, 0, 0, 83, 84, 5, 93, 0, 0, 84, 22, 1, 0, 0, 0, 85, 86, 5, 91,
		0, 0, 86, 87, 5, 112, 0, 0, 87, 88, 5, 112, 0, 0, 88, 89, 5, 109, 0, 0,
		89, 90, 5, 93, 0, 0, 90, 24, 1, 0, 0, 0, 91, 92, 5, 91, 0, 0, 92, 93, 5,
		112, 0, 0, 93, 94, 5, 112, 0, 0, 94, 95, 5, 98, 0, 0, 95, 96, 5, 93, 0,
		0, 96, 26, 1, 0, 0, 0, 97, 98, 5, 91, 0, 0, 98, 99, 5, 112, 0, 0, 99, 100,
		5, 112, 0, 0, 100, 101, 5, 116, 0, 0, 101, 102, 5, 114, 0, 0, 102, 103,
		5, 93, 0, 0, 103, 28, 1, 0, 0, 0, 104, 105, 5, 91, 0, 0, 105, 30, 1, 0,
		0, 0, 106, 107, 5, 93, 0, 0, 107, 32, 1, 0, 0, 0, 108, 109, 5, 103, 0,
		0, 109, 110, 5, 37, 0, 0, 110, 34, 1, 0, 0, 0, 111, 112, 5, 37, 0, 0, 112,
		113, 5, 91, 0, 0, 113, 114, 5, 115, 0, 0, 114, 115, 5, 108, 0, 0, 115,
		116, 5, 111, 0, 0, 116, 117, 5, 112, 0, 0, 117, 118, 5, 101, 0, 0, 118,
		119, 5, 93, 0, 0, 119, 36, 1, 0, 0, 0, 120, 121, 5, 43, 0, 0, 121, 38,
		1, 0, 0, 0, 122, 123, 5, 45, 0, 0, 123, 40, 1, 0, 0, 0, 124, 125, 5, 32,
		0, 0, 125, 42, 1, 0, 0, 0, 126, 127, 5, 34, 0, 0, 127, 44, 1, 0, 0, 0,
		128, 129, 5, 61, 0, 0, 129, 46, 1, 0, 0, 0, 130, 131, 7, 0, 0, 0, 131,
		48, 1, 0, 0, 0, 132, 133, 2, 48, 57, 0, 133, 50, 1, 0, 0, 0, 1, 0, 0,
	}
	deserializer := antlr.NewATNDeserializer(nil)
	staticData.atn = deserializer.Deserialize(staticData.serializedATN)
	atn := staticData.atn
	staticData.decisionToDFA = make([]*antlr.DFA, len(atn.DecisionToState))
	decisionToDFA := staticData.decisionToDFA
	for index, state := range atn.DecisionToState {
		decisionToDFA[index] = antlr.NewDFA(state, index)
	}
}

// NewUCUMLexerInit initializes any static state used to implement NewUCUMLexer. By default the
// static state used to implement the lexer is lazily initialized during the first call to
// NewNewUCUMLexer(). You can call this function if you wish to initialize the static state ahead
// of time.
func NewUCUMLexerInit() {
	staticData := &NewUCUMLexerLexerStaticData
	staticData.once.Do(newucumlexerLexerInit)
}

// NewNewUCUMLexer produces a new lexer instance for the optional input antlr.CharStream.
func NewNewUCUMLexer(input antlr.CharStream) *NewUCUMLexer {
	NewUCUMLexerInit()
	l := new(NewUCUMLexer)
	l.BaseLexer = antlr.NewBaseLexer(input)
	staticData := &NewUCUMLexerLexerStaticData
	l.Interpreter = antlr.NewLexerATNSimulator(l, staticData.atn, staticData.decisionToDFA, staticData.PredictionContextCache)
	l.channelNames = staticData.ChannelNames
	l.modeNames = staticData.ModeNames
	l.RuleNames = staticData.RuleNames
	l.LiteralNames = staticData.LiteralNames
	l.SymbolicNames = staticData.SymbolicNames
	l.GrammarFileName = "NewUCUM.g4"
	// TODO: l.EOF = antlr.TokenEOF

	return l
}

// NewUCUMLexer tokens.
const (
	NewUCUMLexerT__0                           = 1
	NewUCUMLexerT__1                           = 2
	NewUCUMLexerT__2                           = 3
	NewUCUMLexerT__3                           = 4
	NewUCUMLexerT__4                           = 5
	NewUCUMLexerT__5                           = 6
	NewUCUMLexerT__6                           = 7
	NewUCUMLexerT__7                           = 8
	NewUCUMLexerT__8                           = 9
	NewUCUMLexerT__9                           = 10
	NewUCUMLexerT__10                          = 11
	NewUCUMLexerT__11                          = 12
	NewUCUMLexerT__12                          = 13
	NewUCUMLexerT__13                          = 14
	NewUCUMLexerT__14                          = 15
	NewUCUMLexerT__15                          = 16
	NewUCUMLexerT__16                          = 17
	NewUCUMLexerT__17                          = 18
	NewUCUMLexerT__18                          = 19
	NewUCUMLexerT__19                          = 20
	NewUCUMLexerT__20                          = 21
	NewUCUMLexerT__21                          = 22
	NewUCUMLexerT__22                          = 23
	NewUCUMLexerNON_DIGIT_TERMINAL_UNIT_SYMBOL = 24
	NewUCUMLexerDIGIT_SYMBOL                   = 25
)
