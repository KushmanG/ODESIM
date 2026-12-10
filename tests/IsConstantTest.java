package tests;

import java.util.*;
import tokenizer.*;
import exceptions.parsingExceptions.ParseException;
import core.helperDataTypes.*;
import systemBuilder.*;

/*
    Tests for BuilderHelper.isConstant(lhs, rhs)
    Each case is the two halves of a line: what comes before '=' and what comes after.

    Run from the project root:
        javac -d out $(find . -name "*.java") && java -cp out systemBuilder.IsConstantTest

    yes(lhs, rhs, name, value)   must be a constant with this name and value
    no(lhs, rhs)                 must NOT be a constant (valid = false), and must never crash
                                 (a ParseException from the tokenizer or parser also counts as "not")
    decide(lhs, rhs, question)   not counted: prints today's answer to an open design question
*/
public class IsConstantTest {
    static int passed = 0, failed = 0;

    // Left side: drop the END token, like buildLine's subList does
    static List<Token> half(String latex) {
        List<Token> t = Tokenizer.tokenize(latex);
        return t.subList(0, t.size() - 1);
    }

    // Right side: keep the END token, the parser needs it (buildLine's rhs ends at tokens.size())
    static List<Token> full(String latex) {
        return Tokenizer.tokenize(latex);
    }

    static void yes(String lhs, String rhs, String name, double value) {
        String line = lhs + " = " + rhs;
        String want = "constant " + name + " = " + value;
        boolDoubleStrTriad r;
        try {
            r = BuilderHelper.isConstant(half(lhs), full(rhs));
        } catch (ParseException e) {
            report(false, line, want, "ParseException: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            report(false, line, want, "CRASH " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return;
        }
        boolean ok = r.valid() && name.equals(r.var()) && Math.abs(r.value() - value) < 1e-12;
        report(ok, line, want, show(r));
    }

    static void no(String lhs, String rhs) {
        String line = lhs + " = " + rhs;
        try {
            boolDoubleStrTriad r = BuilderHelper.isConstant(half(lhs), full(rhs));
            report(!r.valid(), line, "not a constant", show(r));
        } catch (ParseException e) {
            // rejected before or inside isConstant: fine too
            report(true, line, "not a constant", "rejected: " + e.getMessage());
        } catch (RuntimeException e) {
            report(false, line, "not a constant", "CRASH " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    // Not pass/fail: open questions, prints what happens today
    static void decide(String lhs, String rhs, String question) {
        String now;
        try {
            now = show(BuilderHelper.isConstant(half(lhs), full(rhs)));
        } catch (RuntimeException e) {
            now = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        String line = lhs + " = " + rhs;
        System.out.printf("DECIDE  %-26s now: %s%n        %-26s %s%n", line, now, "", question);
    }

    static String show(boolDoubleStrTriad r) {
        return (r.valid() ? "constant " : "not: ") + r.var() + " = " + r.value();
    }

    static void report(boolean ok, String line, String want, String got) {
        if (ok) passed++; else failed++;
        System.out.printf("%s  %-26s %s%n", ok ? "PASS" : "FAIL", line, ok ? got : "expected " + want + ", got " + got);
    }

    public static void main(String[] args) {
        System.out.println("--- common: what people actually type");
        yes("g", "9.81", "g", 9.81);                         // pendulum
        yes("L", "1", "L", 1);
        yes("k", "2", "k", 2);                               // spring
        yes("m", "0.5", "m", 0.5);
        yes("c", "0.1", "c", 0.1);                           // damping
        yes("\\omega", "3", "omega", 3);
        yes("\\omega_0", "2", "omega_0", 2);
        yes("\\sigma", "10", "sigma", 10);                   // Lorenz
        yes("\\rho", "28", "rho", 28);
        yes("\\beta", "\\frac{8}{3}", "beta", 8.0 / 3);
        yes("\\alpha", "0.1", "alpha", 0.1);
        yes("\\gamma", "0.4", "gamma", 0.4);                 // SIR
        yes("r", "0.5", "r", 0.5);                           // logistic
        yes("K", "100", "K", 100);
        yes("x_1", "4", "x_1", 4);
        yes("k_1", "1.5", "k_1", 1.5);
        yes("m_2", "3", "m_2", 3);

        System.out.println("\n--- right side: numbers written in different ways");
        yes("a", "0", "a", 0);
        yes("a", "-2", "a", -2);
        yes("a", "-0.5", "a", -0.5);
        yes("a", ".5", "a", 0.5);                            // '.5' is valid LaTeX
        yes("a", "007", "a", 7);
        yes("a", "\\frac{1}{2}", "a", 0.5);
        yes("a", "1/4", "a", 0.25);
        yes("a", "\\pi", "a", Math.PI);
        yes("a", "2\\pi", "a", 2 * Math.PI);                 // implicit multiplication
        yes("a", "2*\\pi", "a", 2 * Math.PI);
        yes("a", "2\\cdot\\pi", "a", 2 * Math.PI);
        yes("a", "\\frac{\\pi}{2}", "a", Math.PI / 2);
        yes("a", "\\sqrt{2}", "a", Math.sqrt(2));
        yes("a", "2^{10}", "a", 1024);
        yes("a", "2^{3^2}", "a", 512);                       // right-associative
        yes("a", "1+2*3", "a", 7);
        yes("a", "(1+2)*3", "a", 9);
        yes("a", "-(-3)", "a", 3);
        yes("a", "\\sin(0)", "a", 0);
        yes("a", "\\cos(0)", "a", 1);
        yes("a", "\\exp(1)", "a", Math.E);
        yes("a", "\\ln(1)", "a", 0);
        yes("a", "\\log(100)", "a", 2);                      // log is base 10
        yes("a", "\\sqrt{\\frac{9}{4}}", "a", 1.5);
        yes("a", "\\left(1+1\\right)", "a", 2);
        yes("a", "  3  ", "a", 3);                           // spaces
        yes("  a  ", "3", "a", 3);

        System.out.println("\n--- wild but valid");
        yes("\\Omega", "\\frac{2\\pi}{365.25}", "Omega", 2 * Math.PI / 365.25);
        yes("k_{12}", "1", "k_12", 1);                  // tokenizer drops the braces
        yes("x_{10}", "1", "x_10", 1);
        yes("a", "\\frac{\\frac{1}{2}}{\\frac{1}{4}}", "a", 2);
        yes("a", "1-1-1", "a", -1);                          // left-associative
        yes("a", "((((1))))", "a", 1);
        yes("a", "\\sin(\\pi/2)", "a", 1);
        yes("a", "\\exp(\\ln(5))", "a", 5);

        System.out.println("\n--- left side is not exactly one plain name");
        no("x'", "1");                                       // that's an equation
        no("x''", "1");
        no("\\dot x", "1");
        no("\\ddot x", "1");
        no("\\dot{x}", "1");
        no("x(0)", "1");                                     // that's an initial value
        no("2x", "1");
        no("-x", "1");
        no("x+y", "1");
        no("xy", "1");                                       // x times y
        no("x_1y", "1");
        no("x^2", "1");
        no("(x)", "1");
        no("{x}", "1");
        no("x_1'", "1");
        no("5", "1");
        no("0", "0");
        no("\\pi", "3");                                     // pi is a number, not a name
        no("\\sin", "1");
        no("\\sin x", "1");
        no("\\frac{x}{y}", "1");
        no("+", "1");
        no("x\\cdot y", "1");
        no("x y", "1");
        no("x,y", "1");

        System.out.println("\n--- empty or missing left side");
        no("", "1");                                         // '= 1'

        System.out.println("\n--- right side has a variable (so it is not a constant)");
        no("k", "x");
        no("k", "2x");
        no("k", "x+1");
        no("k", "\\sin(x)");
        no("k", "k");                                        // self reference
        no("k", "y_1");
        no("k", "\\theta");
        no("k", "\\omega_0");
        no("k", "e");                                        // plain e is a variable
        no("k", "t");                                        // t is time
        no("k", "1+x");
        no("k", "\\frac{1}{x}");
        no("k", "2^x");
        no("k", "x^2");
        no("k", "\\sqrt{x}");

        System.out.println("\n--- right side is not a finite number");
        no("a", "1/0");
        no("a", "-1/0");
        no("a", "0/0");
        no("a", "\\frac{1}{0}");
        no("a", "\\frac{0}{0}");
        no("a", "\\ln(0)");                                  // -infinity
        no("a", "\\ln(-1)");                                 // NaN
        no("a", "\\log(0)");
        no("a", "\\sqrt{-1}");                               // NaN
        no("a", "\\arcsin(2)");                              // NaN
        no("a", "\\arccos(2)");
        no("a", "10^{400}");                                 // overflow
        no("a", "\\exp(1000)");                              // overflow
        no("a", "\\cosh(1000)");
        no("a", "0^{-1}");

        System.out.println("\n--- right side is broken or empty");
        no("a", "");                                         // 'a ='
        no("a", "+");
        no("a", "1+");
        no("a", "*2");
        no("a", "(1");
        no("a", "1)");
        no("a", "()");
        no("a", "\\frac{1}{");
        no("a", "\\frac{1}");
        no("a", "\\sqrt");
        no("a", "\\sin");
        no("a", "\\foo");
        no("a", "=");
        no("a", "1.2.3");
        no("a", "#");

        System.out.println("\n--- time is reserved");
        no("t", "1");
        no("t", "0");
        no("t", "-5");
        no("t", "\\pi");

        System.out.println("\n--- DECIDE: open questions (not counted)");
        decide("e", "2", "plain e is a variable: allowed as a constant name? (shadows nothing, but \\exp(1) is the number)");
        decide("t_1", "1", "t with a subscript: allowed? (only plain t is time)");
        decide("a", "1 2", "two numbers side by side: 1*2 (implicit) or an error?");
        decide("a", "\\ln 2", "function without brackets: ln(2)?");
        decide("a", "\\sin 2x", "reads as sin(2)*x: has a variable, so should be rejected");
        decide("a", "\\frac12", "\\frac without braces");
        decide("a", "1e5", "scientific notation");
        decide("a", "\\tan(\\pi/2)", "finite but huge (1.6e16): accept?");
        decide("a", "10^{300}", "huge but finite: accept?");
        decide("a", "10^{-400}", "underflows to 0: accept?");
        decide("a", "-\\ln(0)", "+infinity");
        decide("θ", "1", "typed Unicode theta as a name");

        System.out.println("\n" + passed + " passed, " + failed + " failed");
    }
}
