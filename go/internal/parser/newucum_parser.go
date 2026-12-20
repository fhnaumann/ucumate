// Code generated from ../../../ucumate-port-parity/grammar/NewUCUM.g4 by ANTLR 4.13.2. DO NOT EDIT.

package parser // NewUCUM
import (
	"fmt"
	"strconv"
	"sync"

	"github.com/antlr4-go/antlr/v4"
)

// Suppress unused import errors
var _ = fmt.Printf
var _ = strconv.Itoa
var _ = sync.Once{}

type NewUCUMParser struct {
	*antlr.BaseParser
}

var NewUCUMParserStaticData struct {
	once                   sync.Once
	serializedATN          []int32
	LiteralNames           []string
	SymbolicNames          []string
	RuleNames              []string
	PredictionContextCache *antlr.PredictionContextCache
	atn                    *antlr.ATN
	decisionToDFA          []*antlr.DFA
}

func newucumParserInit() {
	staticData := &NewUCUMParserStaticData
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
		"mainTerm", "term", "unaryDivOperand", "component", "annotation", "dimlessUnit",
		"terminalSymbolUnit", "simpleSymbolUnit", "maybeAPrefix", "maybePrefixSymbolUnit",
		"exponent", "digitSymbols", "withinSbSymbol", "withinCbSymbol", "withinCbOrSbSymbol",
	}
	staticData.PredictionContextCache = antlr.NewPredictionContextCache()
	staticData.serializedATN = []int32{
		4, 1, 25, 160, 2, 0, 7, 0, 2, 1, 7, 1, 2, 2, 7, 2, 2, 3, 7, 3, 2, 4, 7,
		4, 2, 5, 7, 5, 2, 6, 7, 6, 2, 7, 7, 7, 2, 8, 7, 8, 2, 9, 7, 9, 2, 10, 7,
		10, 2, 11, 7, 11, 2, 12, 7, 12, 2, 13, 7, 13, 2, 14, 7, 14, 1, 0, 1, 0,
		1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3, 1, 43, 8,
		1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 5, 1, 53, 8, 1, 10,
		1, 12, 1, 56, 9, 1, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 3, 2, 64, 8, 2,
		1, 3, 1, 3, 1, 3, 1, 3, 3, 3, 70, 8, 3, 1, 4, 1, 4, 5, 4, 74, 8, 4, 10,
		4, 12, 4, 77, 9, 4, 1, 4, 1, 4, 1, 5, 1, 5, 1, 6, 1, 6, 1, 7, 1, 7, 3,
		7, 87, 8, 7, 1, 7, 1, 7, 1, 7, 1, 7, 4, 7, 93, 8, 7, 11, 7, 12, 7, 94,
		1, 7, 1, 7, 1, 7, 1, 7, 1, 7, 4, 7, 102, 8, 7, 11, 7, 12, 7, 103, 1, 7,
		1, 7, 1, 7, 3, 7, 109, 8, 7, 1, 7, 1, 7, 3, 7, 113, 8, 7, 1, 7, 3, 7, 116,
		8, 7, 1, 8, 4, 8, 119, 8, 8, 11, 8, 12, 8, 120, 1, 9, 4, 9, 124, 8, 9,
		11, 9, 12, 9, 125, 1, 10, 1, 10, 1, 10, 3, 10, 131, 8, 10, 1, 11, 4, 11,
		134, 8, 11, 11, 11, 12, 11, 135, 1, 12, 1, 12, 1, 12, 3, 12, 141, 8, 12,
		1, 13, 1, 13, 1, 13, 1, 13, 3, 13, 147, 8, 13, 1, 14, 1, 14, 1, 14, 1,
		14, 1, 14, 1, 14, 1, 14, 1, 14, 1, 14, 3, 14, 158, 8, 14, 1, 14, 0, 1,
		2, 15, 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 0, 3, 1,
		0, 7, 14, 1, 0, 24, 25, 1, 0, 19, 20, 182, 0, 30, 1, 0, 0, 0, 2, 42, 1,
		0, 0, 0, 4, 63, 1, 0, 0, 0, 6, 69, 1, 0, 0, 0, 8, 71, 1, 0, 0, 0, 10, 80,
		1, 0, 0, 0, 12, 82, 1, 0, 0, 0, 14, 115, 1, 0, 0, 0, 16, 118, 1, 0, 0,
		0, 18, 123, 1, 0, 0, 0, 20, 130, 1, 0, 0, 0, 22, 133, 1, 0, 0, 0, 24, 140,
		1, 0, 0, 0, 26, 146, 1, 0, 0, 0, 28, 157, 1, 0, 0, 0, 30, 31, 3, 2, 1,
		0, 31, 32, 5, 0, 0, 1, 32, 1, 1, 0, 0, 0, 33, 34, 6, 1, -1, 0, 34, 43,
		3, 6, 3, 0, 35, 43, 3, 8, 4, 0, 36, 37, 5, 1, 0, 0, 37, 38, 3, 2, 1, 0,
		38, 39, 5, 2, 0, 0, 39, 43, 1, 0, 0, 0, 40, 41, 5, 3, 0, 0, 41, 43, 3,
		4, 2, 0, 42, 33, 1, 0, 0, 0, 42, 35, 1, 0, 0, 0, 42, 36, 1, 0, 0, 0, 42,
		40, 1, 0, 0, 0, 43, 54, 1, 0, 0, 0, 44, 45, 10, 2, 0, 0, 45, 46, 5, 3,
		0, 0, 46, 53, 3, 2, 1, 3, 47, 48, 10, 1, 0, 0, 48, 49, 5, 4, 0, 0, 49,
		53, 3, 2, 1, 2, 50, 51, 10, 6, 0, 0, 51, 53, 3, 8, 4, 0, 52, 44, 1, 0,
		0, 0, 52, 47, 1, 0, 0, 0, 52, 50, 1, 0, 0, 0, 53, 56, 1, 0, 0, 0, 54, 52,
		1, 0, 0, 0, 54, 55, 1, 0, 0, 0, 55, 3, 1, 0, 0, 0, 56, 54, 1, 0, 0, 0,
		57, 64, 3, 6, 3, 0, 58, 64, 3, 8, 4, 0, 59, 60, 5, 1, 0, 0, 60, 61, 3,
		2, 1, 0, 61, 62, 5, 2, 0, 0, 62, 64, 1, 0, 0, 0, 63, 57, 1, 0, 0, 0, 63,
		58, 1, 0, 0, 0, 63, 59, 1, 0, 0, 0, 64, 5, 1, 0, 0, 0, 65, 70, 3, 14, 7,
		0, 66, 67, 3, 14, 7, 0, 67, 68, 3, 20, 10, 0, 68, 70, 1, 0, 0, 0, 69, 65,
		1, 0, 0, 0, 69, 66, 1, 0, 0, 0, 70, 7, 1, 0, 0, 0, 71, 75, 5, 5, 0, 0,
		72, 74, 3, 26, 13, 0, 73, 72, 1, 0, 0, 0, 74, 77, 1, 0, 0, 0, 75, 73, 1,
		0, 0, 0, 75, 76, 1, 0, 0, 0, 76, 78, 1, 0, 0, 0, 77, 75, 1, 0, 0, 0, 78,
		79, 5, 6, 0, 0, 79, 9, 1, 0, 0, 0, 80, 81, 7, 0, 0, 0, 81, 11, 1, 0, 0,
		0, 82, 83, 7, 1, 0, 0, 83, 13, 1, 0, 0, 0, 84, 116, 3, 22, 11, 0, 85, 87,
		3, 16, 8, 0, 86, 85, 1, 0, 0, 0, 86, 87, 1, 0, 0, 0, 87, 88, 1, 0, 0, 0,
		88, 116, 3, 10, 5, 0, 89, 116, 3, 18, 9, 0, 90, 92, 5, 15, 0, 0, 91, 93,
		3, 24, 12, 0, 92, 91, 1, 0, 0, 0, 93, 94, 1, 0, 0, 0, 94, 92, 1, 0, 0,
		0, 94, 95, 1, 0, 0, 0, 95, 96, 1, 0, 0, 0, 96, 97, 5, 16, 0, 0, 97, 116,
		1, 0, 0, 0, 98, 99, 3, 16, 8, 0, 99, 101, 5, 15, 0, 0, 100, 102, 3, 24,
		12, 0, 101, 100, 1, 0, 0, 0, 102, 103, 1, 0, 0, 0, 103, 101, 1, 0, 0, 0,
		103, 104, 1, 0, 0, 0, 104, 105, 1, 0, 0, 0, 105, 106, 5, 16, 0, 0, 106,
		116, 1, 0, 0, 0, 107, 109, 3, 16, 8, 0, 108, 107, 1, 0, 0, 0, 108, 109,
		1, 0, 0, 0, 109, 110, 1, 0, 0, 0, 110, 116, 5, 17, 0, 0, 111, 113, 3, 16,
		8, 0, 112, 111, 1, 0, 0, 0, 112, 113, 1, 0, 0, 0, 113, 114, 1, 0, 0, 0,
		114, 116, 5, 18, 0, 0, 115, 84, 1, 0, 0, 0, 115, 86, 1, 0, 0, 0, 115, 89,
		1, 0, 0, 0, 115, 90, 1, 0, 0, 0, 115, 98, 1, 0, 0, 0, 115, 108, 1, 0, 0,
		0, 115, 112, 1, 0, 0, 0, 116, 15, 1, 0, 0, 0, 117, 119, 5, 24, 0, 0, 118,
		117, 1, 0, 0, 0, 119, 120, 1, 0, 0, 0, 120, 118, 1, 0, 0, 0, 120, 121,
		1, 0, 0, 0, 121, 17, 1, 0, 0, 0, 122, 124, 5, 24, 0, 0, 123, 122, 1, 0,
		0, 0, 124, 125, 1, 0, 0, 0, 125, 123, 1, 0, 0, 0, 125, 126, 1, 0, 0, 0,
		126, 19, 1, 0, 0, 0, 127, 128, 7, 2, 0, 0, 128, 131, 3, 22, 11, 0, 129,
		131, 3, 22, 11, 0, 130, 127, 1, 0, 0, 0, 130, 129, 1, 0, 0, 0, 131, 21,
		1, 0, 0, 0, 132, 134, 5, 25, 0, 0, 133, 132, 1, 0, 0, 0, 134, 135, 1, 0,
		0, 0, 135, 133, 1, 0, 0, 0, 135, 136, 1, 0, 0, 0, 136, 23, 1, 0, 0, 0,
		137, 141, 3, 28, 14, 0, 138, 141, 5, 5, 0, 0, 139, 141, 5, 6, 0, 0, 140,
		137, 1, 0, 0, 0, 140, 138, 1, 0, 0, 0, 140, 139, 1, 0, 0, 0, 141, 25, 1,
		0, 0, 0, 142, 147, 3, 28, 14, 0, 143, 147, 5, 21, 0, 0, 144, 147, 5, 15,
		0, 0, 145, 147, 5, 16, 0, 0, 146, 142, 1, 0, 0, 0, 146, 143, 1, 0, 0, 0,
		146, 144, 1, 0, 0, 0, 146, 145, 1, 0, 0, 0, 147, 27, 1, 0, 0, 0, 148, 158,
		3, 12, 6, 0, 149, 158, 5, 22, 0, 0, 150, 158, 5, 1, 0, 0, 151, 158, 5,
		2, 0, 0, 152, 158, 5, 19, 0, 0, 153, 158, 5, 20, 0, 0, 154, 158, 5, 4,
		0, 0, 155, 158, 5, 3, 0, 0, 156, 158, 5, 23, 0, 0, 157, 148, 1, 0, 0, 0,
		157, 149, 1, 0, 0, 0, 157, 150, 1, 0, 0, 0, 157, 151, 1, 0, 0, 0, 157,
		152, 1, 0, 0, 0, 157, 153, 1, 0, 0, 0, 157, 154, 1, 0, 0, 0, 157, 155,
		1, 0, 0, 0, 157, 156, 1, 0, 0, 0, 158, 29, 1, 0, 0, 0, 19, 42, 52, 54,
		63, 69, 75, 86, 94, 103, 108, 112, 115, 120, 125, 130, 135, 140, 146, 157,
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

// NewUCUMParserInit initializes any static state used to implement NewUCUMParser. By default the
// static state used to implement the parser is lazily initialized during the first call to
// NewNewUCUMParser(). You can call this function if you wish to initialize the static state ahead
// of time.
func NewUCUMParserInit() {
	staticData := &NewUCUMParserStaticData
	staticData.once.Do(newucumParserInit)
}

// NewNewUCUMParser produces a new parser instance for the optional input antlr.TokenStream.
func NewNewUCUMParser(input antlr.TokenStream) *NewUCUMParser {
	NewUCUMParserInit()
	this := new(NewUCUMParser)
	this.BaseParser = antlr.NewBaseParser(input)
	staticData := &NewUCUMParserStaticData
	this.Interpreter = antlr.NewParserATNSimulator(this, staticData.atn, staticData.decisionToDFA, staticData.PredictionContextCache)
	this.RuleNames = staticData.RuleNames
	this.LiteralNames = staticData.LiteralNames
	this.SymbolicNames = staticData.SymbolicNames
	this.GrammarFileName = "NewUCUM.g4"

	return this
}

// NewUCUMParser tokens.
const (
	NewUCUMParserEOF                            = antlr.TokenEOF
	NewUCUMParserT__0                           = 1
	NewUCUMParserT__1                           = 2
	NewUCUMParserT__2                           = 3
	NewUCUMParserT__3                           = 4
	NewUCUMParserT__4                           = 5
	NewUCUMParserT__5                           = 6
	NewUCUMParserT__6                           = 7
	NewUCUMParserT__7                           = 8
	NewUCUMParserT__8                           = 9
	NewUCUMParserT__9                           = 10
	NewUCUMParserT__10                          = 11
	NewUCUMParserT__11                          = 12
	NewUCUMParserT__12                          = 13
	NewUCUMParserT__13                          = 14
	NewUCUMParserT__14                          = 15
	NewUCUMParserT__15                          = 16
	NewUCUMParserT__16                          = 17
	NewUCUMParserT__17                          = 18
	NewUCUMParserT__18                          = 19
	NewUCUMParserT__19                          = 20
	NewUCUMParserT__20                          = 21
	NewUCUMParserT__21                          = 22
	NewUCUMParserT__22                          = 23
	NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL = 24
	NewUCUMParserDIGIT_SYMBOL                   = 25
)

// NewUCUMParser rules.
const (
	NewUCUMParserRULE_mainTerm              = 0
	NewUCUMParserRULE_term                  = 1
	NewUCUMParserRULE_unaryDivOperand       = 2
	NewUCUMParserRULE_component             = 3
	NewUCUMParserRULE_annotation            = 4
	NewUCUMParserRULE_dimlessUnit           = 5
	NewUCUMParserRULE_terminalSymbolUnit    = 6
	NewUCUMParserRULE_simpleSymbolUnit      = 7
	NewUCUMParserRULE_maybeAPrefix          = 8
	NewUCUMParserRULE_maybePrefixSymbolUnit = 9
	NewUCUMParserRULE_exponent              = 10
	NewUCUMParserRULE_digitSymbols          = 11
	NewUCUMParserRULE_withinSbSymbol        = 12
	NewUCUMParserRULE_withinCbSymbol        = 13
	NewUCUMParserRULE_withinCbOrSbSymbol    = 14
)

// IMainTermContext is an interface to support dynamic dispatch.
type IMainTermContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsMainTermContext differentiates from other interfaces.
	IsMainTermContext()
}

type MainTermContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyMainTermContext() *MainTermContext {
	var p = new(MainTermContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_mainTerm
	return p
}

func InitEmptyMainTermContext(p *MainTermContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_mainTerm
}

func (*MainTermContext) IsMainTermContext() {}

func NewMainTermContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *MainTermContext {
	var p = new(MainTermContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_mainTerm

	return p
}

func (s *MainTermContext) GetParser() antlr.Parser { return s.parser }

func (s *MainTermContext) CopyAll(ctx *MainTermContext) {
	s.CopyFrom(&ctx.BaseParserRuleContext)
}

func (s *MainTermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *MainTermContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

type CompleteMainTermContext struct {
	MainTermContext
}

func NewCompleteMainTermContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *CompleteMainTermContext {
	var p = new(CompleteMainTermContext)

	InitEmptyMainTermContext(&p.MainTermContext)
	p.parser = parser
	p.CopyAll(ctx.(*MainTermContext))

	return p
}

func (s *CompleteMainTermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *CompleteMainTermContext) Term() ITermContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITermContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITermContext)
}

func (s *CompleteMainTermContext) EOF() antlr.TerminalNode {
	return s.GetToken(NewUCUMParserEOF, 0)
}

func (s *CompleteMainTermContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitCompleteMainTerm(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) MainTerm() (localctx IMainTermContext) {
	localctx = NewMainTermContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 0, NewUCUMParserRULE_mainTerm)
	localctx = NewCompleteMainTermContext(p, localctx)
	p.EnterOuterAlt(localctx, 1)
	{
		p.SetState(30)
		p.term(0)
	}
	{
		p.SetState(31)
		p.Match(NewUCUMParserEOF)
		if p.HasError() {
			// Recognition error - abort rule
			goto errorExit
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// ITermContext is an interface to support dynamic dispatch.
type ITermContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsTermContext differentiates from other interfaces.
	IsTermContext()
}

type TermContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyTermContext() *TermContext {
	var p = new(TermContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_term
	return p
}

func InitEmptyTermContext(p *TermContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_term
}

func (*TermContext) IsTermContext() {}

func NewTermContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *TermContext {
	var p = new(TermContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_term

	return p
}

func (s *TermContext) GetParser() antlr.Parser { return s.parser }

func (s *TermContext) CopyAll(ctx *TermContext) {
	s.CopyFrom(&ctx.BaseParserRuleContext)
}

func (s *TermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *TermContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

type UnaryDivTermContext struct {
	TermContext
}

func NewUnaryDivTermContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *UnaryDivTermContext {
	var p = new(UnaryDivTermContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *UnaryDivTermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *UnaryDivTermContext) UnaryDivOperand() IUnaryDivOperandContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IUnaryDivOperandContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IUnaryDivOperandContext)
}

func (s *UnaryDivTermContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitUnaryDivTerm(s)

	default:
		return t.VisitChildren(s)
	}
}

type TermOnlyContext struct {
	TermContext
}

func NewTermOnlyContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *TermOnlyContext {
	var p = new(TermOnlyContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *TermOnlyContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *TermOnlyContext) Component() IComponentContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IComponentContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IComponentContext)
}

func (s *TermOnlyContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitTermOnly(s)

	default:
		return t.VisitChildren(s)
	}
}

type ParenthesisedTermContext struct {
	TermContext
}

func NewParenthesisedTermContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *ParenthesisedTermContext {
	var p = new(ParenthesisedTermContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *ParenthesisedTermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ParenthesisedTermContext) Term() ITermContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITermContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITermContext)
}

func (s *ParenthesisedTermContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitParenthesisedTerm(s)

	default:
		return t.VisitChildren(s)
	}
}

type AnnotationOnlyContext struct {
	TermContext
}

func NewAnnotationOnlyContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *AnnotationOnlyContext {
	var p = new(AnnotationOnlyContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *AnnotationOnlyContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *AnnotationOnlyContext) Annotation() IAnnotationContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IAnnotationContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IAnnotationContext)
}

func (s *AnnotationOnlyContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitAnnotationOnly(s)

	default:
		return t.VisitChildren(s)
	}
}

type TermWithAnnotationContext struct {
	TermContext
}

func NewTermWithAnnotationContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *TermWithAnnotationContext {
	var p = new(TermWithAnnotationContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *TermWithAnnotationContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *TermWithAnnotationContext) Term() ITermContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITermContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITermContext)
}

func (s *TermWithAnnotationContext) Annotation() IAnnotationContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IAnnotationContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IAnnotationContext)
}

func (s *TermWithAnnotationContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitTermWithAnnotation(s)

	default:
		return t.VisitChildren(s)
	}
}

type BinaryMulTermContext struct {
	TermContext
}

func NewBinaryMulTermContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *BinaryMulTermContext {
	var p = new(BinaryMulTermContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *BinaryMulTermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *BinaryMulTermContext) AllTerm() []ITermContext {
	children := s.GetChildren()
	len := 0
	for _, ctx := range children {
		if _, ok := ctx.(ITermContext); ok {
			len++
		}
	}

	tst := make([]ITermContext, len)
	i := 0
	for _, ctx := range children {
		if t, ok := ctx.(ITermContext); ok {
			tst[i] = t.(ITermContext)
			i++
		}
	}

	return tst
}

func (s *BinaryMulTermContext) Term(i int) ITermContext {
	var t antlr.RuleContext
	j := 0
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITermContext); ok {
			if j == i {
				t = ctx.(antlr.RuleContext)
				break
			}
			j++
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITermContext)
}

func (s *BinaryMulTermContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitBinaryMulTerm(s)

	default:
		return t.VisitChildren(s)
	}
}

type BinaryDivTermContext struct {
	TermContext
}

func NewBinaryDivTermContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *BinaryDivTermContext {
	var p = new(BinaryDivTermContext)

	InitEmptyTermContext(&p.TermContext)
	p.parser = parser
	p.CopyAll(ctx.(*TermContext))

	return p
}

func (s *BinaryDivTermContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *BinaryDivTermContext) AllTerm() []ITermContext {
	children := s.GetChildren()
	len := 0
	for _, ctx := range children {
		if _, ok := ctx.(ITermContext); ok {
			len++
		}
	}

	tst := make([]ITermContext, len)
	i := 0
	for _, ctx := range children {
		if t, ok := ctx.(ITermContext); ok {
			tst[i] = t.(ITermContext)
			i++
		}
	}

	return tst
}

func (s *BinaryDivTermContext) Term(i int) ITermContext {
	var t antlr.RuleContext
	j := 0
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITermContext); ok {
			if j == i {
				t = ctx.(antlr.RuleContext)
				break
			}
			j++
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITermContext)
}

func (s *BinaryDivTermContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitBinaryDivTerm(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) Term() (localctx ITermContext) {
	return p.term(0)
}

func (p *NewUCUMParser) term(_p int) (localctx ITermContext) {
	var _parentctx antlr.ParserRuleContext = p.GetParserRuleContext()

	_parentState := p.GetState()
	localctx = NewTermContext(p, p.GetParserRuleContext(), _parentState)
	var _prevctx ITermContext = localctx
	var _ antlr.ParserRuleContext = _prevctx // TODO: To prevent unused variable warning.
	_startState := 2
	p.EnterRecursionRule(localctx, 2, NewUCUMParserRULE_term, _p)
	var _alt int

	p.EnterOuterAlt(localctx, 1)
	p.SetState(42)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetTokenStream().LA(1) {
	case NewUCUMParserT__6, NewUCUMParserT__7, NewUCUMParserT__8, NewUCUMParserT__9, NewUCUMParserT__10, NewUCUMParserT__11, NewUCUMParserT__12, NewUCUMParserT__13, NewUCUMParserT__14, NewUCUMParserT__16, NewUCUMParserT__17, NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, NewUCUMParserDIGIT_SYMBOL:
		localctx = NewTermOnlyContext(p, localctx)
		p.SetParserRuleContext(localctx)
		_prevctx = localctx

		{
			p.SetState(34)
			p.Component()
		}

	case NewUCUMParserT__4:
		localctx = NewAnnotationOnlyContext(p, localctx)
		p.SetParserRuleContext(localctx)
		_prevctx = localctx
		{
			p.SetState(35)
			p.Annotation()
		}

	case NewUCUMParserT__0:
		localctx = NewParenthesisedTermContext(p, localctx)
		p.SetParserRuleContext(localctx)
		_prevctx = localctx
		{
			p.SetState(36)
			p.Match(NewUCUMParserT__0)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}
		{
			p.SetState(37)
			p.term(0)
		}
		{
			p.SetState(38)
			p.Match(NewUCUMParserT__1)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__2:
		localctx = NewUnaryDivTermContext(p, localctx)
		p.SetParserRuleContext(localctx)
		_prevctx = localctx
		{
			p.SetState(40)
			p.Match(NewUCUMParserT__2)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}
		{
			p.SetState(41)
			p.UnaryDivOperand()
		}

	default:
		p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
		goto errorExit
	}
	p.GetParserRuleContext().SetStop(p.GetTokenStream().LT(-1))
	p.SetState(54)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}
	_alt = p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 2, p.GetParserRuleContext())
	if p.HasError() {
		goto errorExit
	}
	for _alt != 2 && _alt != antlr.ATNInvalidAltNumber {
		if _alt == 1 {
			if p.GetParseListeners() != nil {
				p.TriggerExitRuleEvent()
			}
			_prevctx = localctx
			p.SetState(52)
			p.GetErrorHandler().Sync(p)
			if p.HasError() {
				goto errorExit
			}

			switch p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 1, p.GetParserRuleContext()) {
			case 1:
				localctx = NewBinaryDivTermContext(p, NewTermContext(p, _parentctx, _parentState))
				p.PushNewRecursionContext(localctx, _startState, NewUCUMParserRULE_term)
				p.SetState(44)

				if !(p.Precpred(p.GetParserRuleContext(), 2)) {
					p.SetError(antlr.NewFailedPredicateException(p, "p.Precpred(p.GetParserRuleContext(), 2)", ""))
					goto errorExit
				}
				{
					p.SetState(45)
					p.Match(NewUCUMParserT__2)
					if p.HasError() {
						// Recognition error - abort rule
						goto errorExit
					}
				}
				{
					p.SetState(46)
					p.term(3)
				}

			case 2:
				localctx = NewBinaryMulTermContext(p, NewTermContext(p, _parentctx, _parentState))
				p.PushNewRecursionContext(localctx, _startState, NewUCUMParserRULE_term)
				p.SetState(47)

				if !(p.Precpred(p.GetParserRuleContext(), 1)) {
					p.SetError(antlr.NewFailedPredicateException(p, "p.Precpred(p.GetParserRuleContext(), 1)", ""))
					goto errorExit
				}
				{
					p.SetState(48)
					p.Match(NewUCUMParserT__3)
					if p.HasError() {
						// Recognition error - abort rule
						goto errorExit
					}
				}
				{
					p.SetState(49)
					p.term(2)
				}

			case 3:
				localctx = NewTermWithAnnotationContext(p, NewTermContext(p, _parentctx, _parentState))
				p.PushNewRecursionContext(localctx, _startState, NewUCUMParserRULE_term)
				p.SetState(50)

				if !(p.Precpred(p.GetParserRuleContext(), 6)) {
					p.SetError(antlr.NewFailedPredicateException(p, "p.Precpred(p.GetParserRuleContext(), 6)", ""))
					goto errorExit
				}
				{
					p.SetState(51)
					p.Annotation()
				}

			case antlr.ATNInvalidAltNumber:
				goto errorExit
			}

		}
		p.SetState(56)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_alt = p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 2, p.GetParserRuleContext())
		if p.HasError() {
			goto errorExit
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.UnrollRecursionContexts(_parentctx)
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IUnaryDivOperandContext is an interface to support dynamic dispatch.
type IUnaryDivOperandContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsUnaryDivOperandContext differentiates from other interfaces.
	IsUnaryDivOperandContext()
}

type UnaryDivOperandContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyUnaryDivOperandContext() *UnaryDivOperandContext {
	var p = new(UnaryDivOperandContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_unaryDivOperand
	return p
}

func InitEmptyUnaryDivOperandContext(p *UnaryDivOperandContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_unaryDivOperand
}

func (*UnaryDivOperandContext) IsUnaryDivOperandContext() {}

func NewUnaryDivOperandContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *UnaryDivOperandContext {
	var p = new(UnaryDivOperandContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_unaryDivOperand

	return p
}

func (s *UnaryDivOperandContext) GetParser() antlr.Parser { return s.parser }

func (s *UnaryDivOperandContext) CopyAll(ctx *UnaryDivOperandContext) {
	s.CopyFrom(&ctx.BaseParserRuleContext)
}

func (s *UnaryDivOperandContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *UnaryDivOperandContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

type UnaryDivAnnotationOnlyContext struct {
	UnaryDivOperandContext
}

func NewUnaryDivAnnotationOnlyContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *UnaryDivAnnotationOnlyContext {
	var p = new(UnaryDivAnnotationOnlyContext)

	InitEmptyUnaryDivOperandContext(&p.UnaryDivOperandContext)
	p.parser = parser
	p.CopyAll(ctx.(*UnaryDivOperandContext))

	return p
}

func (s *UnaryDivAnnotationOnlyContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *UnaryDivAnnotationOnlyContext) Annotation() IAnnotationContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IAnnotationContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IAnnotationContext)
}

func (s *UnaryDivAnnotationOnlyContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitUnaryDivAnnotationOnly(s)

	default:
		return t.VisitChildren(s)
	}
}

type UnaryDivComponentContext struct {
	UnaryDivOperandContext
}

func NewUnaryDivComponentContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *UnaryDivComponentContext {
	var p = new(UnaryDivComponentContext)

	InitEmptyUnaryDivOperandContext(&p.UnaryDivOperandContext)
	p.parser = parser
	p.CopyAll(ctx.(*UnaryDivOperandContext))

	return p
}

func (s *UnaryDivComponentContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *UnaryDivComponentContext) Component() IComponentContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IComponentContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IComponentContext)
}

func (s *UnaryDivComponentContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitUnaryDivComponent(s)

	default:
		return t.VisitChildren(s)
	}
}

type UnaryDivParenthesisedContext struct {
	UnaryDivOperandContext
}

func NewUnaryDivParenthesisedContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *UnaryDivParenthesisedContext {
	var p = new(UnaryDivParenthesisedContext)

	InitEmptyUnaryDivOperandContext(&p.UnaryDivOperandContext)
	p.parser = parser
	p.CopyAll(ctx.(*UnaryDivOperandContext))

	return p
}

func (s *UnaryDivParenthesisedContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *UnaryDivParenthesisedContext) Term() ITermContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITermContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITermContext)
}

func (s *UnaryDivParenthesisedContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitUnaryDivParenthesised(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) UnaryDivOperand() (localctx IUnaryDivOperandContext) {
	localctx = NewUnaryDivOperandContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 4, NewUCUMParserRULE_unaryDivOperand)
	p.SetState(63)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetTokenStream().LA(1) {
	case NewUCUMParserT__6, NewUCUMParserT__7, NewUCUMParserT__8, NewUCUMParserT__9, NewUCUMParserT__10, NewUCUMParserT__11, NewUCUMParserT__12, NewUCUMParserT__13, NewUCUMParserT__14, NewUCUMParserT__16, NewUCUMParserT__17, NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, NewUCUMParserDIGIT_SYMBOL:
		localctx = NewUnaryDivComponentContext(p, localctx)
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(57)
			p.Component()
		}

	case NewUCUMParserT__4:
		localctx = NewUnaryDivAnnotationOnlyContext(p, localctx)
		p.EnterOuterAlt(localctx, 2)
		{
			p.SetState(58)
			p.Annotation()
		}

	case NewUCUMParserT__0:
		localctx = NewUnaryDivParenthesisedContext(p, localctx)
		p.EnterOuterAlt(localctx, 3)
		{
			p.SetState(59)
			p.Match(NewUCUMParserT__0)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}
		{
			p.SetState(60)
			p.term(0)
		}
		{
			p.SetState(61)
			p.Match(NewUCUMParserT__1)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	default:
		p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IComponentContext is an interface to support dynamic dispatch.
type IComponentContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsComponentContext differentiates from other interfaces.
	IsComponentContext()
}

type ComponentContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyComponentContext() *ComponentContext {
	var p = new(ComponentContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_component
	return p
}

func InitEmptyComponentContext(p *ComponentContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_component
}

func (*ComponentContext) IsComponentContext() {}

func NewComponentContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *ComponentContext {
	var p = new(ComponentContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_component

	return p
}

func (s *ComponentContext) GetParser() antlr.Parser { return s.parser }

func (s *ComponentContext) CopyAll(ctx *ComponentContext) {
	s.CopyFrom(&ctx.BaseParserRuleContext)
}

func (s *ComponentContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ComponentContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

type ComponentOnlyContext struct {
	ComponentContext
}

func NewComponentOnlyContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *ComponentOnlyContext {
	var p = new(ComponentOnlyContext)

	InitEmptyComponentContext(&p.ComponentContext)
	p.parser = parser
	p.CopyAll(ctx.(*ComponentContext))

	return p
}

func (s *ComponentOnlyContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ComponentOnlyContext) SimpleSymbolUnit() ISimpleSymbolUnitContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ISimpleSymbolUnitContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ISimpleSymbolUnitContext)
}

func (s *ComponentOnlyContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitComponentOnly(s)

	default:
		return t.VisitChildren(s)
	}
}

type ComponentWithExponentContext struct {
	ComponentContext
}

func NewComponentWithExponentContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *ComponentWithExponentContext {
	var p = new(ComponentWithExponentContext)

	InitEmptyComponentContext(&p.ComponentContext)
	p.parser = parser
	p.CopyAll(ctx.(*ComponentContext))

	return p
}

func (s *ComponentWithExponentContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ComponentWithExponentContext) SimpleSymbolUnit() ISimpleSymbolUnitContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ISimpleSymbolUnitContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ISimpleSymbolUnitContext)
}

func (s *ComponentWithExponentContext) Exponent() IExponentContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IExponentContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IExponentContext)
}

func (s *ComponentWithExponentContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitComponentWithExponent(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) Component() (localctx IComponentContext) {
	localctx = NewComponentContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 6, NewUCUMParserRULE_component)
	p.SetState(69)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 4, p.GetParserRuleContext()) {
	case 1:
		localctx = NewComponentOnlyContext(p, localctx)
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(65)
			p.SimpleSymbolUnit()
		}

	case 2:
		localctx = NewComponentWithExponentContext(p, localctx)
		p.EnterOuterAlt(localctx, 2)
		{
			p.SetState(66)
			p.SimpleSymbolUnit()
		}
		{
			p.SetState(67)
			p.Exponent()
		}

	case antlr.ATNInvalidAltNumber:
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IAnnotationContext is an interface to support dynamic dispatch.
type IAnnotationContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	AllWithinCbSymbol() []IWithinCbSymbolContext
	WithinCbSymbol(i int) IWithinCbSymbolContext

	// IsAnnotationContext differentiates from other interfaces.
	IsAnnotationContext()
}

type AnnotationContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyAnnotationContext() *AnnotationContext {
	var p = new(AnnotationContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_annotation
	return p
}

func InitEmptyAnnotationContext(p *AnnotationContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_annotation
}

func (*AnnotationContext) IsAnnotationContext() {}

func NewAnnotationContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *AnnotationContext {
	var p = new(AnnotationContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_annotation

	return p
}

func (s *AnnotationContext) GetParser() antlr.Parser { return s.parser }

func (s *AnnotationContext) AllWithinCbSymbol() []IWithinCbSymbolContext {
	children := s.GetChildren()
	len := 0
	for _, ctx := range children {
		if _, ok := ctx.(IWithinCbSymbolContext); ok {
			len++
		}
	}

	tst := make([]IWithinCbSymbolContext, len)
	i := 0
	for _, ctx := range children {
		if t, ok := ctx.(IWithinCbSymbolContext); ok {
			tst[i] = t.(IWithinCbSymbolContext)
			i++
		}
	}

	return tst
}

func (s *AnnotationContext) WithinCbSymbol(i int) IWithinCbSymbolContext {
	var t antlr.RuleContext
	j := 0
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IWithinCbSymbolContext); ok {
			if j == i {
				t = ctx.(antlr.RuleContext)
				break
			}
			j++
		}
	}

	if t == nil {
		return nil
	}

	return t.(IWithinCbSymbolContext)
}

func (s *AnnotationContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *AnnotationContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *AnnotationContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitAnnotation(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) Annotation() (localctx IAnnotationContext) {
	localctx = NewAnnotationContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 8, NewUCUMParserRULE_annotation)
	var _la int

	p.EnterOuterAlt(localctx, 1)
	{
		p.SetState(71)
		p.Match(NewUCUMParserT__4)
		if p.HasError() {
			// Recognition error - abort rule
			goto errorExit
		}
	}
	p.SetState(75)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}
	_la = p.GetTokenStream().LA(1)

	for (int64(_la) & ^0x3f) == 0 && ((int64(1)<<_la)&66682910) != 0 {
		{
			p.SetState(72)
			p.WithinCbSymbol()
		}

		p.SetState(77)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)
	}
	{
		p.SetState(78)
		p.Match(NewUCUMParserT__5)
		if p.HasError() {
			// Recognition error - abort rule
			goto errorExit
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IDimlessUnitContext is an interface to support dynamic dispatch.
type IDimlessUnitContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsDimlessUnitContext differentiates from other interfaces.
	IsDimlessUnitContext()
}

type DimlessUnitContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyDimlessUnitContext() *DimlessUnitContext {
	var p = new(DimlessUnitContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_dimlessUnit
	return p
}

func InitEmptyDimlessUnitContext(p *DimlessUnitContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_dimlessUnit
}

func (*DimlessUnitContext) IsDimlessUnitContext() {}

func NewDimlessUnitContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *DimlessUnitContext {
	var p = new(DimlessUnitContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_dimlessUnit

	return p
}

func (s *DimlessUnitContext) GetParser() antlr.Parser { return s.parser }
func (s *DimlessUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *DimlessUnitContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *DimlessUnitContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitDimlessUnit(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) DimlessUnit() (localctx IDimlessUnitContext) {
	localctx = NewDimlessUnitContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 10, NewUCUMParserRULE_dimlessUnit)
	var _la int

	p.EnterOuterAlt(localctx, 1)
	{
		p.SetState(80)
		_la = p.GetTokenStream().LA(1)

		if !((int64(_la) & ^0x3f) == 0 && ((int64(1)<<_la)&32640) != 0) {
			p.GetErrorHandler().RecoverInline(p)
		} else {
			p.GetErrorHandler().ReportMatch(p)
			p.Consume()
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// ITerminalSymbolUnitContext is an interface to support dynamic dispatch.
type ITerminalSymbolUnitContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	NON_DIGIT_TERMINAL_UNIT_SYMBOL() antlr.TerminalNode
	DIGIT_SYMBOL() antlr.TerminalNode

	// IsTerminalSymbolUnitContext differentiates from other interfaces.
	IsTerminalSymbolUnitContext()
}

type TerminalSymbolUnitContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyTerminalSymbolUnitContext() *TerminalSymbolUnitContext {
	var p = new(TerminalSymbolUnitContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_terminalSymbolUnit
	return p
}

func InitEmptyTerminalSymbolUnitContext(p *TerminalSymbolUnitContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_terminalSymbolUnit
}

func (*TerminalSymbolUnitContext) IsTerminalSymbolUnitContext() {}

func NewTerminalSymbolUnitContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *TerminalSymbolUnitContext {
	var p = new(TerminalSymbolUnitContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_terminalSymbolUnit

	return p
}

func (s *TerminalSymbolUnitContext) GetParser() antlr.Parser { return s.parser }

func (s *TerminalSymbolUnitContext) NON_DIGIT_TERMINAL_UNIT_SYMBOL() antlr.TerminalNode {
	return s.GetToken(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, 0)
}

func (s *TerminalSymbolUnitContext) DIGIT_SYMBOL() antlr.TerminalNode {
	return s.GetToken(NewUCUMParserDIGIT_SYMBOL, 0)
}

func (s *TerminalSymbolUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *TerminalSymbolUnitContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *TerminalSymbolUnitContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitTerminalSymbolUnit(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) TerminalSymbolUnit() (localctx ITerminalSymbolUnitContext) {
	localctx = NewTerminalSymbolUnitContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 12, NewUCUMParserRULE_terminalSymbolUnit)
	var _la int

	p.EnterOuterAlt(localctx, 1)
	{
		p.SetState(82)
		_la = p.GetTokenStream().LA(1)

		if !(_la == NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL || _la == NewUCUMParserDIGIT_SYMBOL) {
			p.GetErrorHandler().RecoverInline(p)
		} else {
			p.GetErrorHandler().ReportMatch(p)
			p.Consume()
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// ISimpleSymbolUnitContext is an interface to support dynamic dispatch.
type ISimpleSymbolUnitContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsSimpleSymbolUnitContext differentiates from other interfaces.
	IsSimpleSymbolUnitContext()
}

type SimpleSymbolUnitContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptySimpleSymbolUnitContext() *SimpleSymbolUnitContext {
	var p = new(SimpleSymbolUnitContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_simpleSymbolUnit
	return p
}

func InitEmptySimpleSymbolUnitContext(p *SimpleSymbolUnitContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_simpleSymbolUnit
}

func (*SimpleSymbolUnitContext) IsSimpleSymbolUnitContext() {}

func NewSimpleSymbolUnitContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *SimpleSymbolUnitContext {
	var p = new(SimpleSymbolUnitContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_simpleSymbolUnit

	return p
}

func (s *SimpleSymbolUnitContext) GetParser() antlr.Parser { return s.parser }

func (s *SimpleSymbolUnitContext) CopyAll(ctx *SimpleSymbolUnitContext) {
	s.CopyFrom(&ctx.BaseParserRuleContext)
}

func (s *SimpleSymbolUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *SimpleSymbolUnitContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

type StigmatizedSymbolUnitContext struct {
	SimpleSymbolUnitContext
}

func NewStigmatizedSymbolUnitContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *StigmatizedSymbolUnitContext {
	var p = new(StigmatizedSymbolUnitContext)

	InitEmptySimpleSymbolUnitContext(&p.SimpleSymbolUnitContext)
	p.parser = parser
	p.CopyAll(ctx.(*SimpleSymbolUnitContext))

	return p
}

func (s *StigmatizedSymbolUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *StigmatizedSymbolUnitContext) AllWithinSbSymbol() []IWithinSbSymbolContext {
	children := s.GetChildren()
	len := 0
	for _, ctx := range children {
		if _, ok := ctx.(IWithinSbSymbolContext); ok {
			len++
		}
	}

	tst := make([]IWithinSbSymbolContext, len)
	i := 0
	for _, ctx := range children {
		if t, ok := ctx.(IWithinSbSymbolContext); ok {
			tst[i] = t.(IWithinSbSymbolContext)
			i++
		}
	}

	return tst
}

func (s *StigmatizedSymbolUnitContext) WithinSbSymbol(i int) IWithinSbSymbolContext {
	var t antlr.RuleContext
	j := 0
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IWithinSbSymbolContext); ok {
			if j == i {
				t = ctx.(antlr.RuleContext)
				break
			}
			j++
		}
	}

	if t == nil {
		return nil
	}

	return t.(IWithinSbSymbolContext)
}

func (s *StigmatizedSymbolUnitContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitStigmatizedSymbolUnit(s)

	default:
		return t.VisitChildren(s)
	}
}

type MaybeAPrefixSymbolUnitContext struct {
	SimpleSymbolUnitContext
}

func NewMaybeAPrefixSymbolUnitContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *MaybeAPrefixSymbolUnitContext {
	var p = new(MaybeAPrefixSymbolUnitContext)

	InitEmptySimpleSymbolUnitContext(&p.SimpleSymbolUnitContext)
	p.parser = parser
	p.CopyAll(ctx.(*SimpleSymbolUnitContext))

	return p
}

func (s *MaybeAPrefixSymbolUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *MaybeAPrefixSymbolUnitContext) DimlessUnit() IDimlessUnitContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IDimlessUnitContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IDimlessUnitContext)
}

func (s *MaybeAPrefixSymbolUnitContext) MaybeAPrefix() IMaybeAPrefixContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IMaybeAPrefixContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IMaybeAPrefixContext)
}

func (s *MaybeAPrefixSymbolUnitContext) MaybePrefixSymbolUnit() IMaybePrefixSymbolUnitContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IMaybePrefixSymbolUnitContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IMaybePrefixSymbolUnitContext)
}

func (s *MaybeAPrefixSymbolUnitContext) AllWithinSbSymbol() []IWithinSbSymbolContext {
	children := s.GetChildren()
	len := 0
	for _, ctx := range children {
		if _, ok := ctx.(IWithinSbSymbolContext); ok {
			len++
		}
	}

	tst := make([]IWithinSbSymbolContext, len)
	i := 0
	for _, ctx := range children {
		if t, ok := ctx.(IWithinSbSymbolContext); ok {
			tst[i] = t.(IWithinSbSymbolContext)
			i++
		}
	}

	return tst
}

func (s *MaybeAPrefixSymbolUnitContext) WithinSbSymbol(i int) IWithinSbSymbolContext {
	var t antlr.RuleContext
	j := 0
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IWithinSbSymbolContext); ok {
			if j == i {
				t = ctx.(antlr.RuleContext)
				break
			}
			j++
		}
	}

	if t == nil {
		return nil
	}

	return t.(IWithinSbSymbolContext)
}

func (s *MaybeAPrefixSymbolUnitContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitMaybeAPrefixSymbolUnit(s)

	default:
		return t.VisitChildren(s)
	}
}

type NumberUnitContext struct {
	SimpleSymbolUnitContext
}

func NewNumberUnitContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *NumberUnitContext {
	var p = new(NumberUnitContext)

	InitEmptySimpleSymbolUnitContext(&p.SimpleSymbolUnitContext)
	p.parser = parser
	p.CopyAll(ctx.(*SimpleSymbolUnitContext))

	return p
}

func (s *NumberUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *NumberUnitContext) DigitSymbols() IDigitSymbolsContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IDigitSymbolsContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IDigitSymbolsContext)
}

func (s *NumberUnitContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitNumberUnit(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) SimpleSymbolUnit() (localctx ISimpleSymbolUnitContext) {
	localctx = NewSimpleSymbolUnitContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 14, NewUCUMParserRULE_simpleSymbolUnit)
	var _la int

	p.SetState(115)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 11, p.GetParserRuleContext()) {
	case 1:
		localctx = NewNumberUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(84)
			p.DigitSymbols()
		}

	case 2:
		localctx = NewMaybeAPrefixSymbolUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 2)
		p.SetState(86)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)

		if _la == NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL {
			{
				p.SetState(85)
				p.MaybeAPrefix()
			}

		}
		{
			p.SetState(88)
			p.DimlessUnit()
		}

	case 3:
		localctx = NewMaybeAPrefixSymbolUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 3)
		{
			p.SetState(89)
			p.MaybePrefixSymbolUnit()
		}

	case 4:
		localctx = NewStigmatizedSymbolUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 4)
		{
			p.SetState(90)
			p.Match(NewUCUMParserT__14)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}
		p.SetState(92)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)

		for ok := true; ok; ok = ((int64(_la) & ^0x3f) == 0 && ((int64(1)<<_la)&64487550) != 0) {
			{
				p.SetState(91)
				p.WithinSbSymbol()
			}

			p.SetState(94)
			p.GetErrorHandler().Sync(p)
			if p.HasError() {
				goto errorExit
			}
			_la = p.GetTokenStream().LA(1)
		}
		{
			p.SetState(96)
			p.Match(NewUCUMParserT__15)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case 5:
		localctx = NewMaybeAPrefixSymbolUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 5)
		{
			p.SetState(98)
			p.MaybeAPrefix()
		}
		{
			p.SetState(99)
			p.Match(NewUCUMParserT__14)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}
		p.SetState(101)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)

		for ok := true; ok; ok = ((int64(_la) & ^0x3f) == 0 && ((int64(1)<<_la)&64487550) != 0) {
			{
				p.SetState(100)
				p.WithinSbSymbol()
			}

			p.SetState(103)
			p.GetErrorHandler().Sync(p)
			if p.HasError() {
				goto errorExit
			}
			_la = p.GetTokenStream().LA(1)
		}
		{
			p.SetState(105)
			p.Match(NewUCUMParserT__15)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case 6:
		localctx = NewMaybeAPrefixSymbolUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 6)
		p.SetState(108)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)

		if _la == NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL {
			{
				p.SetState(107)
				p.MaybeAPrefix()
			}

		}
		{
			p.SetState(110)
			p.Match(NewUCUMParserT__16)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case 7:
		localctx = NewMaybeAPrefixSymbolUnitContext(p, localctx)
		p.EnterOuterAlt(localctx, 7)
		p.SetState(112)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)

		if _la == NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL {
			{
				p.SetState(111)
				p.MaybeAPrefix()
			}

		}
		{
			p.SetState(114)
			p.Match(NewUCUMParserT__17)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case antlr.ATNInvalidAltNumber:
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IMaybeAPrefixContext is an interface to support dynamic dispatch.
type IMaybeAPrefixContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	AllNON_DIGIT_TERMINAL_UNIT_SYMBOL() []antlr.TerminalNode
	NON_DIGIT_TERMINAL_UNIT_SYMBOL(i int) antlr.TerminalNode

	// IsMaybeAPrefixContext differentiates from other interfaces.
	IsMaybeAPrefixContext()
}

type MaybeAPrefixContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyMaybeAPrefixContext() *MaybeAPrefixContext {
	var p = new(MaybeAPrefixContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_maybeAPrefix
	return p
}

func InitEmptyMaybeAPrefixContext(p *MaybeAPrefixContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_maybeAPrefix
}

func (*MaybeAPrefixContext) IsMaybeAPrefixContext() {}

func NewMaybeAPrefixContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *MaybeAPrefixContext {
	var p = new(MaybeAPrefixContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_maybeAPrefix

	return p
}

func (s *MaybeAPrefixContext) GetParser() antlr.Parser { return s.parser }

func (s *MaybeAPrefixContext) AllNON_DIGIT_TERMINAL_UNIT_SYMBOL() []antlr.TerminalNode {
	return s.GetTokens(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL)
}

func (s *MaybeAPrefixContext) NON_DIGIT_TERMINAL_UNIT_SYMBOL(i int) antlr.TerminalNode {
	return s.GetToken(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, i)
}

func (s *MaybeAPrefixContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *MaybeAPrefixContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *MaybeAPrefixContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitMaybeAPrefix(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) MaybeAPrefix() (localctx IMaybeAPrefixContext) {
	localctx = NewMaybeAPrefixContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 16, NewUCUMParserRULE_maybeAPrefix)
	var _la int

	p.EnterOuterAlt(localctx, 1)
	p.SetState(118)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}
	_la = p.GetTokenStream().LA(1)

	for ok := true; ok; ok = _la == NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL {
		{
			p.SetState(117)
			p.Match(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

		p.SetState(120)
		p.GetErrorHandler().Sync(p)
		if p.HasError() {
			goto errorExit
		}
		_la = p.GetTokenStream().LA(1)
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IMaybePrefixSymbolUnitContext is an interface to support dynamic dispatch.
type IMaybePrefixSymbolUnitContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	AllNON_DIGIT_TERMINAL_UNIT_SYMBOL() []antlr.TerminalNode
	NON_DIGIT_TERMINAL_UNIT_SYMBOL(i int) antlr.TerminalNode

	// IsMaybePrefixSymbolUnitContext differentiates from other interfaces.
	IsMaybePrefixSymbolUnitContext()
}

type MaybePrefixSymbolUnitContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyMaybePrefixSymbolUnitContext() *MaybePrefixSymbolUnitContext {
	var p = new(MaybePrefixSymbolUnitContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_maybePrefixSymbolUnit
	return p
}

func InitEmptyMaybePrefixSymbolUnitContext(p *MaybePrefixSymbolUnitContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_maybePrefixSymbolUnit
}

func (*MaybePrefixSymbolUnitContext) IsMaybePrefixSymbolUnitContext() {}

func NewMaybePrefixSymbolUnitContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *MaybePrefixSymbolUnitContext {
	var p = new(MaybePrefixSymbolUnitContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_maybePrefixSymbolUnit

	return p
}

func (s *MaybePrefixSymbolUnitContext) GetParser() antlr.Parser { return s.parser }

func (s *MaybePrefixSymbolUnitContext) AllNON_DIGIT_TERMINAL_UNIT_SYMBOL() []antlr.TerminalNode {
	return s.GetTokens(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL)
}

func (s *MaybePrefixSymbolUnitContext) NON_DIGIT_TERMINAL_UNIT_SYMBOL(i int) antlr.TerminalNode {
	return s.GetToken(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, i)
}

func (s *MaybePrefixSymbolUnitContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *MaybePrefixSymbolUnitContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *MaybePrefixSymbolUnitContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitMaybePrefixSymbolUnit(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) MaybePrefixSymbolUnit() (localctx IMaybePrefixSymbolUnitContext) {
	localctx = NewMaybePrefixSymbolUnitContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 18, NewUCUMParserRULE_maybePrefixSymbolUnit)
	var _alt int

	p.EnterOuterAlt(localctx, 1)
	p.SetState(123)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}
	_alt = 1
	for ok := true; ok; ok = _alt != 2 && _alt != antlr.ATNInvalidAltNumber {
		switch _alt {
		case 1:
			{
				p.SetState(122)
				p.Match(NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL)
				if p.HasError() {
					// Recognition error - abort rule
					goto errorExit
				}
			}

		default:
			p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
			goto errorExit
		}

		p.SetState(125)
		p.GetErrorHandler().Sync(p)
		_alt = p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 13, p.GetParserRuleContext())
		if p.HasError() {
			goto errorExit
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IExponentContext is an interface to support dynamic dispatch.
type IExponentContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser
	// IsExponentContext differentiates from other interfaces.
	IsExponentContext()
}

type ExponentContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyExponentContext() *ExponentContext {
	var p = new(ExponentContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_exponent
	return p
}

func InitEmptyExponentContext(p *ExponentContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_exponent
}

func (*ExponentContext) IsExponentContext() {}

func NewExponentContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *ExponentContext {
	var p = new(ExponentContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_exponent

	return p
}

func (s *ExponentContext) GetParser() antlr.Parser { return s.parser }

func (s *ExponentContext) CopyAll(ctx *ExponentContext) {
	s.CopyFrom(&ctx.BaseParserRuleContext)
}

func (s *ExponentContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ExponentContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

type ExponentWithExplicitSignContext struct {
	ExponentContext
}

func NewExponentWithExplicitSignContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *ExponentWithExplicitSignContext {
	var p = new(ExponentWithExplicitSignContext)

	InitEmptyExponentContext(&p.ExponentContext)
	p.parser = parser
	p.CopyAll(ctx.(*ExponentContext))

	return p
}

func (s *ExponentWithExplicitSignContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ExponentWithExplicitSignContext) DigitSymbols() IDigitSymbolsContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IDigitSymbolsContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IDigitSymbolsContext)
}

func (s *ExponentWithExplicitSignContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitExponentWithExplicitSign(s)

	default:
		return t.VisitChildren(s)
	}
}

type ExponentWithoutSignContext struct {
	ExponentContext
}

func NewExponentWithoutSignContext(parser antlr.Parser, ctx antlr.ParserRuleContext) *ExponentWithoutSignContext {
	var p = new(ExponentWithoutSignContext)

	InitEmptyExponentContext(&p.ExponentContext)
	p.parser = parser
	p.CopyAll(ctx.(*ExponentContext))

	return p
}

func (s *ExponentWithoutSignContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *ExponentWithoutSignContext) DigitSymbols() IDigitSymbolsContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IDigitSymbolsContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IDigitSymbolsContext)
}

func (s *ExponentWithoutSignContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitExponentWithoutSign(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) Exponent() (localctx IExponentContext) {
	localctx = NewExponentContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 20, NewUCUMParserRULE_exponent)
	var _la int

	p.SetState(130)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetTokenStream().LA(1) {
	case NewUCUMParserT__18, NewUCUMParserT__19:
		localctx = NewExponentWithExplicitSignContext(p, localctx)
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(127)
			_la = p.GetTokenStream().LA(1)

			if !(_la == NewUCUMParserT__18 || _la == NewUCUMParserT__19) {
				p.GetErrorHandler().RecoverInline(p)
			} else {
				p.GetErrorHandler().ReportMatch(p)
				p.Consume()
			}
		}
		{
			p.SetState(128)
			p.DigitSymbols()
		}

	case NewUCUMParserDIGIT_SYMBOL:
		localctx = NewExponentWithoutSignContext(p, localctx)
		p.EnterOuterAlt(localctx, 2)
		{
			p.SetState(129)
			p.DigitSymbols()
		}

	default:
		p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IDigitSymbolsContext is an interface to support dynamic dispatch.
type IDigitSymbolsContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	AllDIGIT_SYMBOL() []antlr.TerminalNode
	DIGIT_SYMBOL(i int) antlr.TerminalNode

	// IsDigitSymbolsContext differentiates from other interfaces.
	IsDigitSymbolsContext()
}

type DigitSymbolsContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyDigitSymbolsContext() *DigitSymbolsContext {
	var p = new(DigitSymbolsContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_digitSymbols
	return p
}

func InitEmptyDigitSymbolsContext(p *DigitSymbolsContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_digitSymbols
}

func (*DigitSymbolsContext) IsDigitSymbolsContext() {}

func NewDigitSymbolsContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *DigitSymbolsContext {
	var p = new(DigitSymbolsContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_digitSymbols

	return p
}

func (s *DigitSymbolsContext) GetParser() antlr.Parser { return s.parser }

func (s *DigitSymbolsContext) AllDIGIT_SYMBOL() []antlr.TerminalNode {
	return s.GetTokens(NewUCUMParserDIGIT_SYMBOL)
}

func (s *DigitSymbolsContext) DIGIT_SYMBOL(i int) antlr.TerminalNode {
	return s.GetToken(NewUCUMParserDIGIT_SYMBOL, i)
}

func (s *DigitSymbolsContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *DigitSymbolsContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *DigitSymbolsContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitDigitSymbols(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) DigitSymbols() (localctx IDigitSymbolsContext) {
	localctx = NewDigitSymbolsContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 22, NewUCUMParserRULE_digitSymbols)
	var _alt int

	p.EnterOuterAlt(localctx, 1)
	p.SetState(133)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}
	_alt = 1
	for ok := true; ok; ok = _alt != 2 && _alt != antlr.ATNInvalidAltNumber {
		switch _alt {
		case 1:
			{
				p.SetState(132)
				p.Match(NewUCUMParserDIGIT_SYMBOL)
				if p.HasError() {
					// Recognition error - abort rule
					goto errorExit
				}
			}

		default:
			p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
			goto errorExit
		}

		p.SetState(135)
		p.GetErrorHandler().Sync(p)
		_alt = p.GetInterpreter().AdaptivePredict(p.BaseParser, p.GetTokenStream(), 15, p.GetParserRuleContext())
		if p.HasError() {
			goto errorExit
		}
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IWithinSbSymbolContext is an interface to support dynamic dispatch.
type IWithinSbSymbolContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	WithinCbOrSbSymbol() IWithinCbOrSbSymbolContext

	// IsWithinSbSymbolContext differentiates from other interfaces.
	IsWithinSbSymbolContext()
}

type WithinSbSymbolContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyWithinSbSymbolContext() *WithinSbSymbolContext {
	var p = new(WithinSbSymbolContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_withinSbSymbol
	return p
}

func InitEmptyWithinSbSymbolContext(p *WithinSbSymbolContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_withinSbSymbol
}

func (*WithinSbSymbolContext) IsWithinSbSymbolContext() {}

func NewWithinSbSymbolContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *WithinSbSymbolContext {
	var p = new(WithinSbSymbolContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_withinSbSymbol

	return p
}

func (s *WithinSbSymbolContext) GetParser() antlr.Parser { return s.parser }

func (s *WithinSbSymbolContext) WithinCbOrSbSymbol() IWithinCbOrSbSymbolContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IWithinCbOrSbSymbolContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IWithinCbOrSbSymbolContext)
}

func (s *WithinSbSymbolContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *WithinSbSymbolContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *WithinSbSymbolContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitWithinSbSymbol(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) WithinSbSymbol() (localctx IWithinSbSymbolContext) {
	localctx = NewWithinSbSymbolContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 24, NewUCUMParserRULE_withinSbSymbol)
	p.SetState(140)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetTokenStream().LA(1) {
	case NewUCUMParserT__0, NewUCUMParserT__1, NewUCUMParserT__2, NewUCUMParserT__3, NewUCUMParserT__18, NewUCUMParserT__19, NewUCUMParserT__21, NewUCUMParserT__22, NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, NewUCUMParserDIGIT_SYMBOL:
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(137)
			p.WithinCbOrSbSymbol()
		}

	case NewUCUMParserT__4:
		p.EnterOuterAlt(localctx, 2)
		{
			p.SetState(138)
			p.Match(NewUCUMParserT__4)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__5:
		p.EnterOuterAlt(localctx, 3)
		{
			p.SetState(139)
			p.Match(NewUCUMParserT__5)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	default:
		p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IWithinCbSymbolContext is an interface to support dynamic dispatch.
type IWithinCbSymbolContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	WithinCbOrSbSymbol() IWithinCbOrSbSymbolContext

	// IsWithinCbSymbolContext differentiates from other interfaces.
	IsWithinCbSymbolContext()
}

type WithinCbSymbolContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyWithinCbSymbolContext() *WithinCbSymbolContext {
	var p = new(WithinCbSymbolContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_withinCbSymbol
	return p
}

func InitEmptyWithinCbSymbolContext(p *WithinCbSymbolContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_withinCbSymbol
}

func (*WithinCbSymbolContext) IsWithinCbSymbolContext() {}

func NewWithinCbSymbolContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *WithinCbSymbolContext {
	var p = new(WithinCbSymbolContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_withinCbSymbol

	return p
}

func (s *WithinCbSymbolContext) GetParser() antlr.Parser { return s.parser }

func (s *WithinCbSymbolContext) WithinCbOrSbSymbol() IWithinCbOrSbSymbolContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(IWithinCbOrSbSymbolContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(IWithinCbOrSbSymbolContext)
}

func (s *WithinCbSymbolContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *WithinCbSymbolContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *WithinCbSymbolContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitWithinCbSymbol(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) WithinCbSymbol() (localctx IWithinCbSymbolContext) {
	localctx = NewWithinCbSymbolContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 26, NewUCUMParserRULE_withinCbSymbol)
	p.SetState(146)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetTokenStream().LA(1) {
	case NewUCUMParserT__0, NewUCUMParserT__1, NewUCUMParserT__2, NewUCUMParserT__3, NewUCUMParserT__18, NewUCUMParserT__19, NewUCUMParserT__21, NewUCUMParserT__22, NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, NewUCUMParserDIGIT_SYMBOL:
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(142)
			p.WithinCbOrSbSymbol()
		}

	case NewUCUMParserT__20:
		p.EnterOuterAlt(localctx, 2)
		{
			p.SetState(143)
			p.Match(NewUCUMParserT__20)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__14:
		p.EnterOuterAlt(localctx, 3)
		{
			p.SetState(144)
			p.Match(NewUCUMParserT__14)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__15:
		p.EnterOuterAlt(localctx, 4)
		{
			p.SetState(145)
			p.Match(NewUCUMParserT__15)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	default:
		p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

// IWithinCbOrSbSymbolContext is an interface to support dynamic dispatch.
type IWithinCbOrSbSymbolContext interface {
	antlr.ParserRuleContext

	// GetParser returns the parser.
	GetParser() antlr.Parser

	// Getter signatures
	TerminalSymbolUnit() ITerminalSymbolUnitContext

	// IsWithinCbOrSbSymbolContext differentiates from other interfaces.
	IsWithinCbOrSbSymbolContext()
}

type WithinCbOrSbSymbolContext struct {
	antlr.BaseParserRuleContext
	parser antlr.Parser
}

func NewEmptyWithinCbOrSbSymbolContext() *WithinCbOrSbSymbolContext {
	var p = new(WithinCbOrSbSymbolContext)
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_withinCbOrSbSymbol
	return p
}

func InitEmptyWithinCbOrSbSymbolContext(p *WithinCbOrSbSymbolContext) {
	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, nil, -1)
	p.RuleIndex = NewUCUMParserRULE_withinCbOrSbSymbol
}

func (*WithinCbOrSbSymbolContext) IsWithinCbOrSbSymbolContext() {}

func NewWithinCbOrSbSymbolContext(parser antlr.Parser, parent antlr.ParserRuleContext, invokingState int) *WithinCbOrSbSymbolContext {
	var p = new(WithinCbOrSbSymbolContext)

	antlr.InitBaseParserRuleContext(&p.BaseParserRuleContext, parent, invokingState)

	p.parser = parser
	p.RuleIndex = NewUCUMParserRULE_withinCbOrSbSymbol

	return p
}

func (s *WithinCbOrSbSymbolContext) GetParser() antlr.Parser { return s.parser }

func (s *WithinCbOrSbSymbolContext) TerminalSymbolUnit() ITerminalSymbolUnitContext {
	var t antlr.RuleContext
	for _, ctx := range s.GetChildren() {
		if _, ok := ctx.(ITerminalSymbolUnitContext); ok {
			t = ctx.(antlr.RuleContext)
			break
		}
	}

	if t == nil {
		return nil
	}

	return t.(ITerminalSymbolUnitContext)
}

func (s *WithinCbOrSbSymbolContext) GetRuleContext() antlr.RuleContext {
	return s
}

func (s *WithinCbOrSbSymbolContext) ToStringTree(ruleNames []string, recog antlr.Recognizer) string {
	return antlr.TreesStringTree(s, ruleNames, recog)
}

func (s *WithinCbOrSbSymbolContext) Accept(visitor antlr.ParseTreeVisitor) interface{} {
	switch t := visitor.(type) {
	case NewUCUMVisitor:
		return t.VisitWithinCbOrSbSymbol(s)

	default:
		return t.VisitChildren(s)
	}
}

func (p *NewUCUMParser) WithinCbOrSbSymbol() (localctx IWithinCbOrSbSymbolContext) {
	localctx = NewWithinCbOrSbSymbolContext(p, p.GetParserRuleContext(), p.GetState())
	p.EnterRule(localctx, 28, NewUCUMParserRULE_withinCbOrSbSymbol)
	p.SetState(157)
	p.GetErrorHandler().Sync(p)
	if p.HasError() {
		goto errorExit
	}

	switch p.GetTokenStream().LA(1) {
	case NewUCUMParserNON_DIGIT_TERMINAL_UNIT_SYMBOL, NewUCUMParserDIGIT_SYMBOL:
		p.EnterOuterAlt(localctx, 1)
		{
			p.SetState(148)
			p.TerminalSymbolUnit()
		}

	case NewUCUMParserT__21:
		p.EnterOuterAlt(localctx, 2)
		{
			p.SetState(149)
			p.Match(NewUCUMParserT__21)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__0:
		p.EnterOuterAlt(localctx, 3)
		{
			p.SetState(150)
			p.Match(NewUCUMParserT__0)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__1:
		p.EnterOuterAlt(localctx, 4)
		{
			p.SetState(151)
			p.Match(NewUCUMParserT__1)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__18:
		p.EnterOuterAlt(localctx, 5)
		{
			p.SetState(152)
			p.Match(NewUCUMParserT__18)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__19:
		p.EnterOuterAlt(localctx, 6)
		{
			p.SetState(153)
			p.Match(NewUCUMParserT__19)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__3:
		p.EnterOuterAlt(localctx, 7)
		{
			p.SetState(154)
			p.Match(NewUCUMParserT__3)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__2:
		p.EnterOuterAlt(localctx, 8)
		{
			p.SetState(155)
			p.Match(NewUCUMParserT__2)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	case NewUCUMParserT__22:
		p.EnterOuterAlt(localctx, 9)
		{
			p.SetState(156)
			p.Match(NewUCUMParserT__22)
			if p.HasError() {
				// Recognition error - abort rule
				goto errorExit
			}
		}

	default:
		p.SetError(antlr.NewNoViableAltException(p, nil, nil, nil, nil, nil))
		goto errorExit
	}

errorExit:
	if p.HasError() {
		v := p.GetError()
		localctx.SetException(v)
		p.GetErrorHandler().ReportError(p, v)
		p.GetErrorHandler().Recover(p, v)
		p.SetError(nil)
	}
	p.ExitRule()
	return localctx
	goto errorExit // Trick to prevent compiler error if the label is not used
}

func (p *NewUCUMParser) Sempred(localctx antlr.RuleContext, ruleIndex, predIndex int) bool {
	switch ruleIndex {
	case 1:
		var t *TermContext = nil
		if localctx != nil {
			t = localctx.(*TermContext)
		}
		return p.Term_Sempred(t, predIndex)

	default:
		panic("No predicate with index: " + fmt.Sprint(ruleIndex))
	}
}

func (p *NewUCUMParser) Term_Sempred(localctx antlr.RuleContext, predIndex int) bool {
	switch predIndex {
	case 0:
		return p.Precpred(p.GetParserRuleContext(), 2)

	case 1:
		return p.Precpred(p.GetParserRuleContext(), 1)

	case 2:
		return p.Precpred(p.GetParserRuleContext(), 6)

	default:
		panic("No predicate with index: " + fmt.Sprint(predIndex))
	}
}
