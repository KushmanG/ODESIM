package systemBuilder;
import java.util.*;
import tokenizer.*;
import exceptions.parsingExceptions.*;
import core.helperDataTypes.*;
import parser.*;
import expressions.*;

public class LineBuilder {
    
    public static Line buildLine(List<Token> tokens) {
        int eqCount = 0;
        int eqPosition = -1;
        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            if (t.kind().equals(TokenKind.EQ)) {
                eqCount++;
                if (eqCount > 1) throw new ParseException(t.pos(), "More than one '=' in the equation");
                eqPosition = i;
            }
        }

        if (eqPosition == -1) throw new ParseException(tokens.size()-1, "No '=' found in the equation");

        List<Token> lhs = tokens.subList(0, eqPosition);
        List<Token> rhs = tokens.subList(eqPosition+1, tokens.size());

        // Now we classify the Line on the basis of LHS and RHS
        /*
            1. Equation:
                It has a fixed format in order:
                    1. /dot or /ddot commands (may or may not be present)
                    2. Braces (may or may not be there)
                    3. Exactly one variable with no operations
                    4. PRIME tokens

                So we iterate through the LHS:
                    1. Check if the first token is CMD with text == dot/ddot, if yes keep a boolean
                    1a. if boolean is true Check if the 2nd token is an LBRACE, if yes keep a boolean
                        1aa. If that boolean is true 3rd must have a var and 4th must have RBRACE and 5th token onwards there could be primes and nothing else
                        1ab. If that boolean is false 2nd must have a var and 3rd onwards there could be primes and nothing else
                    1b. If boolean is false check if the 1st token has a var and 2nd token onwards there could be primes and nothing else

                Return an int for the isEquation() function equal to the order
        
        */ 
        
        // [25/12/26] Moved the constant check above so that zero order equation check doesn't clash wth it
        boolDoubleStrTriad constant = BuilderHelper.isConstant(lhs, rhs);
        if (constant.valid()) {
            String varName = constant.var();
            double val = constant.value();
            try {return new Constant(varName, val);}
            catch (IllegalArgumentException e) {System.out.println(e.getMessage());}
        }

        intStrBoolStrQuad equation = BuilderHelper.isEquation(lhs);
        if (equation.valid()) {
            int order = equation.order();
            String varName = equation.var();
            Parser rhsParser = new Parser(rhs);
            Node rhsTree = rhsParser.parse();
            try {return new Equation(varName, order, rhsTree);}
            catch (IllegalArgumentException e) {System.out.println(e.getMessage());}
        }  


        intStrDoubleBoolQuad initial = BuilderHelper.isInitial(lhs, rhs);
        if (initial.valid()) {
            int order = initial.order();
            String variable = initial.variable();
            double value = initial.value();
            try {return new Initial(variable, order, value);}
            catch (IllegalArgumentException e) {System.out.println(e.getMessage());}
        }
        
        // If it is none of the above types then throw a ParseException
        throw new ParseException(0, "Invalid Expression, check ExpressionLimitations.md");
    }
}
