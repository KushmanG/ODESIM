package tests;

import java.util.*;
import tokenizer.*;
import exceptions.parsingExceptions.ParseException;
import core.helperDataTypes.*;
import systemBuilder.*;

/*
    Tests for BuilderHelper.isInitial(lhs, rhs)
    Each case is the two halves of a line: what comes before '=' and what comes after.
    An initial value looks like  x(0) = 1  or  \dot\theta(0) = 0.

    Run from the project root:
        javac -d out $(find . -name "*.java") && java -cp out systemBuilder.IsInitialTest

    yes(lhs, rhs, var, order, value)   must be an initial value with this variable, order and value
    no(lhs, rhs)                       must NOT be an initial value (valid = false), and must never crash
                                       (a ParseException from the tokenizer or parser also counts as "not")
    decide(lhs, rhs, question)         not counted: prints today's answer to an open design question
*/
public class IsInitialTest {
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

    static void yes(String lhs, String rhs, String var, int order, double value) {
        String line = lhs + " = " + rhs;
        String want = "initial " + var + ", order " + order + ", value " + value;
        intStrDoubleBoolQuad r;
        try {
            r = BuilderHelper.isInitial(half(lhs), full(rhs));
        } catch (ParseException e) {
            report(false, line, want, "ParseException: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            report(false, line, want, "CRASH " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return;
        }
        boolean ok = r.valid() && var.equals(r.variable()) && r.order() == order
                  && Math.abs(r.value() - value) < 1e-12;
        report(ok, line, want, show(r));
    }

    static void no(String lhs, String rhs) {
        String line = lhs + " = " + rhs;
        try {
            intStrDoubleBoolQuad r = BuilderHelper.isInitial(half(lhs), full(rhs));
            report(!r.valid(), line, "not an initial value", show(r));
        } catch (ParseException e) {
            // rejected before or inside isInitial: fine too
            report(true, line, "not an initial value", "rejected: " + e.getMessage());
        } catch (RuntimeException e) {
            report(false, line, "not an initial value", "CRASH " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    // Not pass/fail: open questions, prints what happens today
    static void decide(String lhs, String rhs, String question) {
        String now;
        try {
            now = show(BuilderHelper.isInitial(half(lhs), full(rhs)));
        } catch (RuntimeException e) {
            now = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        String line = lhs + " = " + rhs;
        System.out.printf("DECIDE  %-28s now: %s%n        %-28s %s%n", line, now, "", question);
    }

    static String show(intStrDoubleBoolQuad r) {
        return (r.valid() ? "initial " : "not: ") + r.variable() + ", order " + r.order() + ", value " + r.value();
    }

    static void report(boolean ok, String line, String want, String got) {
        if (ok) passed++; else failed++;
        System.out.printf("%s  %-28s %s%n", ok ? "PASS" : "FAIL", line, ok ? got : "expected " + want + ", got " + got);
    }

    public static void main(String[] args) {
        System.out.println("--- common: what people actually type");
        yes("x(0)", "1", "x", 0, 1);                         // position
        yes("y(0)", "0", "y", 0, 0);
        yes("z(0)", "1", "z", 0, 1);                         // Lorenz
        yes("x'(0)", "0", "x", 1, 0);                        // velocity, maths-class notation
        yes("\\dot x(0)", "0", "x", 1, 0);                   // velocity, physics notation
        yes("\\dot{x}(0)", "0", "x", 1, 0);
        yes("\\theta(0)", "1", "theta", 0, 1);               // pendulum
        yes("\\dot\\theta(0)", "0", "theta", 1, 0);
        yes("\\dot{\\theta}(0)", "0", "theta", 1, 0);
        yes("\\omega(0)", "2", "omega", 0, 2);
        yes("\\dot\\omega(0)", "0", "omega", 1, 0);
        yes("N(0)", "10", "N", 0, 10);                       // population
        yes("P(0)", "5", "P", 0, 5);
        yes("S(0)", "990", "S", 0, 990);                     // SIR
        yes("I(0)", "10", "I", 0, 10);
        yes("R(0)", "0", "R", 0, 0);
        yes("Q(0)", "0", "Q", 0, 0);                         // RC circuit
        yes("v(0)", "3", "v", 0, 3);
        yes("x''(0)", "0", "x", 2, 0);                       // second derivative
        yes("\\ddot x(0)", "0", "x", 2, 0);
        yes("\\ddot{x}(0)", "0", "x", 2, 0);
        yes("\\theta_1(0)", "1", "theta_1", 0, 1);           // double pendulum
        yes("\\theta_2(0)", "-1", "theta_2", 0, -1);
        yes("\\dot\\theta_1(0)", "0", "theta_1", 1, 0);
        yes("x_1(0)", "4", "x_1", 0, 4);                     // coupled oscillators
        yes("x_2'(0)", "0", "x_2", 1, 0);

        System.out.println("\n--- right side: numbers written in different ways");
        yes("x(0)", "0", "x", 0, 0);
        yes("x(0)", "-2", "x", 0, -2);
        yes("x(0)", "-0.5", "x", 0, -0.5);
        yes("x(0)", ".5", "x", 0, 0.5);
        yes("x(0)", "\\frac{1}{2}", "x", 0, 0.5);
        yes("x(0)", "1/4", "x", 0, 0.25);
        yes("x(0)", "\\pi", "x", 0, Math.PI);
        yes("x(0)", "\\frac{\\pi}{4}", "x", 0, Math.PI / 4);   // typical pendulum start angle
        yes("x(0)", "2\\pi", "x", 0, 2 * Math.PI);
        yes("x(0)", "\\sqrt{2}", "x", 0, Math.sqrt(2));
        yes("x(0)", "1+2*3", "x", 0, 7);
        yes("x(0)", "\\sin(0)", "x", 0, 0);
        yes("x(0)", "\\exp(1)", "x", 0, Math.E);
        yes("x(0)", "  3  ", "x", 0, 3);
        yes("  x(0)  ", "3", "x", 0, 3);
        yes("x(0)", "-(-3)", "x", 0, 3);

        System.out.println("\n--- wild but valid");
        yes("x\\left(0\\right)", "1", "x", 0, 1);            // \left( \right) become plain brackets
        yes("{x}(0)", "1", "x", 0, 1);
        yes("{x'}(0)", "1", "x", 1, 1);                      // braces without a dot
        yes("{x}'(0)", "1", "x", 1, 1);
        yes("\\dot{x}'(0)", "1", "x", 2, 1);                 // dots and primes add up
        yes("\\dot x'(0)", "1", "x", 2, 1);
        yes("\\ddot{x}'(0)", "1", "x", 3, 1);
        yes("x_{10}(0)", "1", "x_10", 0, 1);
        yes("\\omega_0(0)", "1", "omega_0", 0, 1);
        yes("x'''(0)", "1", "x", 3, 1);
        yes("x(0)", "\\frac{\\frac{1}{2}}{\\frac{1}{4}}", "x", 0, 2);

        System.out.println("\n--- not at t = 0");
        no("x(1)", "1");
        no("x(2)", "1");
        no("x(-1)", "1");
        no("x(0.5)", "1");
        no("x(10)", "1");
        no("x(1)", "0");
        no("\\dot x(1)", "0");
        no("x'(2)", "0");
        no("x(00.1)", "1");
        no("x(0.0001)", "1");
        no("x(\\pi)", "1");
        no("x(t)", "1");                                     // a function of time, not a value
        no("x(a)", "1");
        no("x(0+0)", "1");                                   // only a plain 0
        no("x(1-1)", "1");
        no("x(\\sin 0)", "1");

        System.out.println("\n--- broken brackets");
        no("x(0", "1");
        no("x0)", "1");
        no("x(0))", "1");
        no("x((0)", "1");
        no("x((0))", "1");
        no("x()", "1");
        no("x(", "1");
        no("x)", "1");
        no("x(0,0)", "1");
        no("x(0)(0)", "1");
        no("x(0)(1)", "1");
        no("x(0)'", "1");                                    // prime after the bracket
        no("x(0)''", "1");
        no("x[0]", "1");
        no("x{0}", "1");
        no("(0)", "1");                                      // no variable
        no("()", "1");
        no("(", "1");

        System.out.println("\n--- no variable, or not a plain variable");
        no("(0)", "0");
        no("0(0)", "1");
        no("5(0)", "1");
        no("\\pi(0)", "1");
        no("\\dot(0)", "1");
        no("\\ddot(0)", "1");
        no("\\dot{}(0)", "1");
        no("\\dot 5(0)", "1");
        no("\\dot{5}(0)", "1");
        no("\\dot\\dot x(0)", "1");
        no("\\dot{\\dot x}(0)", "1");
        no("\\dot{x+y}(0)", "1");
        no("{x+y}(0)", "1");
        no("{}(0)", "1");
        no("\\dot{x}{y}(0)", "1");
        no("\\sin(0)", "1");
        no("\\sin x(0)", "1");
        no("\\frac{x}{y}(0)", "1");
        no("\\sqrt{x}(0)", "1");

        System.out.println("\n--- something before or after the variable");
        no("2x(0)", "1");
        no("-x(0)", "1");
        no("+x(0)", "1");
        no("x+1(0)", "1");
        no("x+y(0)", "1");
        no("xy(0)", "1");                                    // x times y(0)
        no("x'y(0)", "1");
        no("x\\cdot y(0)", "1");
        no("x^2(0)", "1");
        no("(x)(0)", "1");
        no("x y(0)", "1");
        no("x(0)+1", "1");
        no("x(0)y", "1");
        no("x(0)^2", "1");
        no("x(0)\\cdot 2", "1");
        no("\\dot x y(0)", "1");
        no("\\dot x+1(0)", "1");

        System.out.println("\n--- plain equations and constants are not initial values");
        no("x", "1");                                        // constant
        no("k", "2");
        no("\\theta", "1");
        no("x'", "1");                                       // equation
        no("\\dot x", "1");
        no("\\ddot x", "1");
        no("x''", "1");
        no("", "1");                                         // '= 1'
        no("x", "x(0)");

        System.out.println("\n--- right side has a variable (not a number)");
        no("x(0)", "y");
        no("x(0)", "x");
        no("x(0)", "x(0)");
        no("x(0)", "2y");
        no("x(0)", "y+1");
        no("x(0)", "\\sin(y)");
        no("x(0)", "\\theta");
        no("x(0)", "\\omega_0");
        no("x(0)", "e");                                     // plain e is a variable
        no("x(0)", "t");                                     // t is time
        no("x(0)", "k");                                     // a constant: is it allowed? see DECIDE
        no("x(0)", "1+y");
        no("x(0)", "\\frac{1}{y}");

        System.out.println("\n--- right side is not a finite number");
        no("x(0)", "1/0");
        no("x(0)", "-1/0");
        no("x(0)", "0/0");
        no("x(0)", "\\frac{1}{0}");
        no("x(0)", "\\ln(0)");
        no("x(0)", "\\ln(-1)");
        no("x(0)", "\\sqrt{-1}");
        no("x(0)", "\\arcsin(2)");
        no("x(0)", "10^{400}");
        no("x(0)", "\\exp(1000)");
        no("x(0)", "0^{-1}");

        System.out.println("\n--- right side is broken or empty");
        no("x(0)", "");                                      // 'x(0) ='
        no("x(0)", "+");
        no("x(0)", "1+");
        no("x(0)", "(1");
        no("x(0)", "1)");
        no("x(0)", "()");
        no("x(0)", "\\frac{1}{");
        no("x(0)", "\\sqrt");
        no("x(0)", "\\foo");
        no("x(0)", "=");
        no("x(0)", "1.2.3");
        no("x(0)", "#");

        System.out.println("\n--- DECIDE: open questions (not counted)");
        decide("x(0.0)", "1", "0.0 is zero: allowed?");
        decide("x(00)", "1", "00 is zero: allowed?");
        decide("x(.0)", "1", ".0 is zero: allowed?");
        decide("x(-0)", "1", "minus zero: allowed?");
        decide("x(0)", "k", "a constant on the right (x(0) = k): needs Part 3 to look it up. Reject here?");
        decide("x(0)", "\\ln 2", "function without brackets: ln(2)?");
        decide("x (0)", "1", "a space before the bracket: same as x(0)?");
        decide("x ( 0 )", "1", "spaces inside the brackets");
        decide("x(0)", "1e5", "scientific notation");
        decide("\\dot{x}_1(0)", "1", "physics books write this for d/dt of x_1: support it (see the \\dot{x}_1 decision)?");
        decide("x_1'(0)", "1", "prime on a subscripted name");
        decide("θ(0)", "1", "typed Unicode theta as a name");
        decide("x\\left(0)", "1", "\\left( closed by a plain ): the tokenizer treats both as plain brackets, so this passes");
        decide("\\dddot x(0)", "1", "third derivative with \\dddot: the tokenizer rejects it today");
        decide("t(0)", "1", "time has no initial value: reject the name t?");
        decide("x(0)", "\\infty", "infinity");

        System.out.println("\n" + passed + " passed, " + failed + " failed");
    }
}
