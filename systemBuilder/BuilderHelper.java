package systemBuilder;

import java.util.*;
import tokenizer.*;
import exceptions.parsingExceptions.*;
import core.helperDataTypes.*;
import parser.*;
import expressions.*;
import exceptions.evaluationExceptions.*;

// I want isEquation() to return these 4 things so I made a new public records in core/helperDataTypes
// cz they might be useful in other files asw

public class BuilderHelper {

    private static TokenKind kindAt(List<Token> lhs, int i) {
        return i < lhs.size() ? lhs.get(i).kind() : null;
    }

    private static String textAt(List<Token> lhs, int i) {
        return i < lhs.size() ? lhs.get(i).text() : null;
    }

    private static intStrPair block1(int initialOrder, String text) {
        int additionalOrder = 0;
        char[] charr = text.toCharArray();
        String var = text.replace("\'","");

        for (char c : charr) if (c == '\'') additionalOrder++;

        int order = initialOrder + additionalOrder;
        if (var.isEmpty()) throw new ParseException(1,"");
        return new intStrPair(order, var);
    }

    
    public static intStrBoolStrQuad isEquation(List<Token> lhs) {
        // Global counters
        int order = 0;
        int i = 0; // position in the List

        String varName = null;
        boolean hasVar = false;

        // Defo at i = 0
        if (kindAt(lhs,i) == TokenKind.CMD) {
            if (textAt(lhs,i).equals("dot")) {
                order++;
                i++;
            }
            else if (textAt(lhs,i).equals("ddot")) {
                order += 2;
                i++;
            }
        }

        // Might be at 1 or 0
        boolean through = false;
        if (kindAt(lhs,i) == TokenKind.LBRACE) {
            if (kindAt(lhs,i+1) == TokenKind.NAME && kindAt(lhs,i+2) == TokenKind.RBRACE) {
                intStrPair pair = block1(order, textAt(lhs,i+1));
                order = pair.order();
                varName = pair.var();
                through = true;
                i+=3; // Go to i+3

                hasVar = true;
            }

            else return new intStrBoolStrQuad(order,varName,false, "Brace contains more than 1 variable or has operations");; //Fill in this exception asw
        }

        else if (kindAt(lhs,i) == TokenKind.NAME) {
            intStrPair pair = block1(order, textAt(lhs,i));
            order = pair.order();
            varName = pair.var();
            i++;    // Go to i+1
            through = false; // Wrote this for clarity 
            hasVar = true;
        }

        // Now we are at 4 (/ddot{x'}) or 3 ({x'}) or 1 (x')
        if (through) {
            // If it not a Prime then invalid syntax
            if (kindAt(lhs,i) != TokenKind.PRIME && i != lhs.size()) return new intStrBoolStrQuad(order,varName,false, "Variable followed by some token != PRIME");
            while (kindAt(lhs,i) == TokenKind.PRIME) {
                order++;
                i++;
            }
        } 

        // Now check if the entire LHS is used up
        // [25/12/26] Removed order > 0 check in the following control flow statement
        // to let the class constructor exception be handled instead of giving a trivial exception message
        if (i == lhs.size() && hasVar) return new intStrBoolStrQuad(order,varName,true, "True"); 
        else return new intStrBoolStrQuad(order,varName,false, "Not an Equation");
    }

    public static boolDoubleStrTriad isConstant(List<Token> lhs, List<Token> rhs) {
        boolean lhsValid = false;

        // LHS must be exactly 1 token AND it must be of TokenKind NAME
        String name = textAt(lhs,0);

        /* 
        LHS is considered VALID iff:
            - Token List must be of size exactly equal to 1 [sizeCheck]
            - Token list is not empty (name != null) [Special check since we get a NullPtrException otherwise]
            - The first and only element of the List must be of TokenKind NAME 
            - It must NOT have primes (') and the var name must not be "t" since that is reserved for time

            - Now I am not reserving e for 2.718, it is the default value but can be overwritten
            (/pi is treated as a cmd so it isn't overwritten, all greek alphabets and subscripts are handled)
        */
        
        // I am writing these booleans for code readability and.. writing em INSIDE this if statement to
        // prevent NullPtrException

        if (name != null){
            boolean sizeIsExactly1 = lhs.size() == 1;
            boolean firstAndOnlyElementIsNAME = kindAt(lhs,0) == TokenKind.NAME;
            boolean noPrimes = !name.contains("\'");
            boolean varNameNot_t = !name.equals("t");

            if (sizeIsExactly1 && firstAndOnlyElementIsNAME && noPrimes && varNameNot_t) lhsValid = true;
        } 

        boolean rhsValid = false;
        Parser rhsParser = new Parser(rhs);
        Node rhsTree = rhsParser.parse();

        // If we eval() rhsTree with an empty lookup table it will throw a
        Map<String, Double> emptyLookupTable = new HashMap<>(); 
        double output = -1;
        try {
            output = rhsTree.eval(emptyLookupTable); 
            // If it throws exception we jump to catch block otherwise, the value is none of our use anyway
            rhsValid = true;
        }

        catch (EvalException e) {
            rhsValid = false; // Just for clarity again
        }

        return new boolDoubleStrTriad(name, output, lhsValid && rhsValid && Double.isFinite(output));
    }

    public static intStrDoubleBoolQuad isInitial(List<Token> lhs, List<Token> rhs) {
        // For this I am reusing code from the previous 2 functions 
            // [MAKE SURE TO COPY PASTE ANY CORRECTED CODE ABOVE HERE ASW]
        // The rhs must be just a constant, check that using the same logic in isConstant
        boolean rhsValid = false;
        Parser rhsParser = new Parser(rhs);
        Node rhsTree = rhsParser.parse();

        // If we eval() rhsTree with an empty lookup table it will throw a
        Map<String, Double> emptyLookupTable = new HashMap<>(); 
        double output = -1;
        try {
            output = rhsTree.eval(emptyLookupTable); 
            // If it throws exception we jump to catch block otherwise, the value is none of our use anyway
            rhsValid = true;
        }

        catch (EvalException e) {
            rhsValid = false; // Just for clarity again
        }

        rhsValid = rhsValid && Double.isFinite(output);

        // Now first we check if the last 3 tokens of lhs are of the form [LPAREN, NUM(0), RPAREN] exactly
        // And then we check if the rest of lhs is of var derivative form, for which we use
        // isEquation's code till before the order check
        // So for this we split lhs into 2 subgroups
        boolean valid = false;
        boolean finalThreeValid = false;

        if (lhs.size() < 4) return new intStrDoubleBoolQuad(0, "", 0, false);

        List<Token> finalThree = lhs.subList(lhs.size()-3, lhs.size());
        List<Token> rest = lhs.subList(0, lhs.size() - 3);
        if (kindAt(finalThree,0) == TokenKind.LPAREN && (kindAt(finalThree,1) == TokenKind.NUM && Double.parseDouble(textAt(finalThree,1)) == 0) && kindAt(finalThree,2) == TokenKind.RPAREN) {
            finalThreeValid = true; // Will be switch off if the next test doesn't pass dw
        }

        int order = 0;
        int i = 0; // position in the List

        String varName = null;
        boolean hasVar = false;

        // Defo at i = 0
        if (kindAt(rest,i) == TokenKind.CMD) {
            if (textAt(rest,i).equals("dot")) {
                order++;
                i++;
            }
            else if (textAt(rest,i).equals("ddot")) {
                order += 2;
                i++;
            }
        }

        // Might be at 1 or 0
        boolean through = false;
        if (kindAt(rest,i) == TokenKind.LBRACE) {
            if (kindAt(rest,i+1) == TokenKind.NAME && kindAt(rest,i+2) == TokenKind.RBRACE) {
                intStrPair pair = block1(order, textAt(rest,i+1));
                order = pair.order();
                varName = pair.var();
                through = true;
                i+=3; // Go to i+3

                hasVar = true;
            }
        }

        else if (kindAt(rest,i) == TokenKind.NAME) {
            intStrPair pair = block1(order, textAt(rest,i));
            order = pair.order();
            varName = pair.var();
            i++;    // Go to i+1
            through = false; // Wrote this for clarity 
            hasVar = true;
        }

        // Now we are at 4 (/ddot{x'}) or 3 ({x'}) or 1 (x')
        if (through) {
            // If it not a Prime then invalid syntax
            while (kindAt(rest,i) == TokenKind.PRIME) {
                order++;
                i++;
            }
        } 

        if (i == rest.size() && hasVar) valid = true; 

        boolean lhsValid = valid && finalThreeValid;

        return new intStrDoubleBoolQuad(order, varName, output, lhsValid && rhsValid);
    }
}
