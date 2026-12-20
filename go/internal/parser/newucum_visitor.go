// Code generated from ../../../ucumate-port-parity/grammar/NewUCUM.g4 by ANTLR 4.13.2. DO NOT EDIT.

package parser // NewUCUM
import "github.com/antlr4-go/antlr/v4"

// A complete Visitor for a parse tree produced by NewUCUMParser.
type NewUCUMVisitor interface {
	antlr.ParseTreeVisitor

	// Visit a parse tree produced by NewUCUMParser#completeMainTerm.
	VisitCompleteMainTerm(ctx *CompleteMainTermContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#unaryDivTerm.
	VisitUnaryDivTerm(ctx *UnaryDivTermContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#termOnly.
	VisitTermOnly(ctx *TermOnlyContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#parenthesisedTerm.
	VisitParenthesisedTerm(ctx *ParenthesisedTermContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#annotationOnly.
	VisitAnnotationOnly(ctx *AnnotationOnlyContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#termWithAnnotation.
	VisitTermWithAnnotation(ctx *TermWithAnnotationContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#binaryMulTerm.
	VisitBinaryMulTerm(ctx *BinaryMulTermContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#binaryDivTerm.
	VisitBinaryDivTerm(ctx *BinaryDivTermContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#unaryDivComponent.
	VisitUnaryDivComponent(ctx *UnaryDivComponentContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#unaryDivAnnotationOnly.
	VisitUnaryDivAnnotationOnly(ctx *UnaryDivAnnotationOnlyContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#unaryDivParenthesised.
	VisitUnaryDivParenthesised(ctx *UnaryDivParenthesisedContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#componentOnly.
	VisitComponentOnly(ctx *ComponentOnlyContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#componentWithExponent.
	VisitComponentWithExponent(ctx *ComponentWithExponentContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#annotation.
	VisitAnnotation(ctx *AnnotationContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#dimlessUnit.
	VisitDimlessUnit(ctx *DimlessUnitContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#terminalSymbolUnit.
	VisitTerminalSymbolUnit(ctx *TerminalSymbolUnitContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#numberUnit.
	VisitNumberUnit(ctx *NumberUnitContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#maybeAPrefixSymbolUnit.
	VisitMaybeAPrefixSymbolUnit(ctx *MaybeAPrefixSymbolUnitContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#stigmatizedSymbolUnit.
	VisitStigmatizedSymbolUnit(ctx *StigmatizedSymbolUnitContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#maybeAPrefix.
	VisitMaybeAPrefix(ctx *MaybeAPrefixContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#maybePrefixSymbolUnit.
	VisitMaybePrefixSymbolUnit(ctx *MaybePrefixSymbolUnitContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#exponentWithExplicitSign.
	VisitExponentWithExplicitSign(ctx *ExponentWithExplicitSignContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#exponentWithoutSign.
	VisitExponentWithoutSign(ctx *ExponentWithoutSignContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#digitSymbols.
	VisitDigitSymbols(ctx *DigitSymbolsContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#withinSbSymbol.
	VisitWithinSbSymbol(ctx *WithinSbSymbolContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#withinCbSymbol.
	VisitWithinCbSymbol(ctx *WithinCbSymbolContext) interface{}

	// Visit a parse tree produced by NewUCUMParser#withinCbOrSbSymbol.
	VisitWithinCbOrSbSymbol(ctx *WithinCbOrSbSymbolContext) interface{}
}
