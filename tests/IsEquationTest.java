package tests;

import java.util.*;
import tokenizer.*;
import exceptions.parsingExceptions.ParseException;
import core.helperDataTypes.*;
import systemBuilder.*;

/*
    Tests for BuilderHelper.isEquation(lhs)
    Each input is just the LEFT side of a line (what comes before '=').

    Run from the project root:
        javac -d out $(find . -name "*.java") && java -cp out systemBuilder.IsEquationTest

    yes(lhs, var, order)   must be an equation with this variable and order
    no(lhs)                must NOT be an equation (valid = false), and must never crash
                           (a ParseException from the tokenizer also counts as "not")
    decide(lhs, question)  not counted: prints today's answer to an open design question
*/
public class IsEquationTest {
    static int passed = 0, failed = 0;

    // Tokenize the left side and drop the END token, like buildLine's subList does
    static List<Token> lhs(String latex) {
        List<Token> t = Tokenizer.tokenize(latex);
        return t.subList(0, t.size() - 1);
    }

    static void yes(String latex, String var, int order) {
        String want = "equation " + var + ", order " + order;
        List<Token> tokens;
        try {
            tokens = lhs(latex);
        } catch (ParseException e) {
            report(false, latex, want, "tokenizer error: " + e.getMessage());
            return;
        }
        try {
            intStrBoolStrQuad r = BuilderHelper.isEquation(tokens);
            boolean ok = r.valid() && var.equals(r.var()) && r.order() == order;
            report(ok, latex, want, show(r));
        } catch (RuntimeException e) {
            report(false, latex, want, "CRASH " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    static void no(String latex) {
        List<Token> tokens;
        try {
            tokens = lhs(latex);
        } catch (ParseException e) {
            // rejected before isEquation even runs: that's fine too
            report(true, latex, "not an equation", "rejected by tokenizer: " + e.getMessage());
            return;
        }
        try {
            intStrBoolStrQuad r = BuilderHelper.isEquation(tokens);
            report(!r.valid(), latex, "not an equation", show(r));
        } catch (RuntimeException e) {
            report(false, latex, "not an equation", "CRASH " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    // Not pass/fail: open questions, prints what happens today
    static void decide(String latex, String question) {
        String now;
        try {
            now = show(BuilderHelper.isEquation(lhs(latex)));
        } catch (RuntimeException e) {
            now = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        System.out.printf("DECIDE  %-22s now: %s%n        %-22s %s%n", latex, now, "", question);
    }

    static String show(intStrBoolStrQuad r) {
        return (r.valid() ? "equation " : "not: ") + r.var() + ", order " + r.order() + "  (" + r.reason() + ")";
    }

    static void report(boolean ok, String latex, String want, String got) {
        if (ok) passed++; else failed++;
        System.out.printf("%s  %-22s %s%n", ok ? "PASS" : "FAIL", latex, ok ? got : "expected " + want + ", got " + got);
    }

    public static void main(String[] args) {
        System.out.println("--- common: what people actually type");
        yes("\\ddot x", "x", 2);              // spring: x'' = -kx
        yes("\\ddot\\theta", "theta", 2);      // pendulum
        yes("\\dot\\theta", "theta", 1);       // pendulum as a first-order system
        yes("\\dot\\omega", "omega", 1);
        yes("\\dot x", "x", 1);               // Lorenz
        yes("\\dot y", "y", 1);
        yes("\\dot z", "z", 1);
        yes("\\dot{N}", "N", 1);              // population growth
        yes("\\dot{P}", "P", 1);              // logistic
        yes("\\dot{S}", "S", 1);              // SIR epidemic
        yes("\\dot{I}", "I", 1);
        yes("\\dot{R}", "R", 1);
        yes("\\dot{Q}", "Q", 1);              // RC circuit
        yes("\\ddot{q}", "q", 2);             // LC circuit, Lagrangian coordinate
        yes("\\dot{v}", "v", 1);
        yes("\\ddot{y}", "y", 2);             // projectile
        yes("\\ddot{\\phi}", "phi", 2);
        yes("\\dot{\\phi}", "phi", 1);
        yes("x'", "x", 1);                    // maths-class notation
        yes("y''", "y", 2);
        yes("u'", "u", 1);
        yes("\\theta_1''", "theta_1", 2);     // double pendulum
        yes("\\theta_2''", "theta_2", 2);
        yes("\\ddot\\theta_1", "theta_1", 2);
        yes("x_1'", "x_1", 1);                // coupled oscillators
        yes("x_2''", "x_2", 2);
        yes("\\dot x_1", "x_1", 1);

        System.out.println("\n--- primes only");
        yes("x''", "x", 2);
        yes("y'''", "y", 3);
        yes("\\theta'", "theta", 1);
        yes("\\omega_0'", "omega_0", 1);
        yes("k_{12}''", "k_12", 2);

        System.out.println("\n--- dot / ddot");
        yes("\\ddot x", "x", 2);
        yes("\\dot\\omega_0", "omega_0", 1);

        System.out.println("\n--- braces");
        yes("\\dot{x}", "x", 1);
        yes("\\ddot{x}", "x", 2);
        yes("\\dot{\\theta}", "theta", 1);
        yes("{x'}", "x", 1);
        yes("{x}'", "x", 1);

        System.out.println("\n--- dots and primes add up");
        yes("\\dot x'", "x", 2);
        yes("\\dot{x}'", "x", 2);
        yes("\\dot{x'}", "x", 2);
        yes("\\dot{x'}'", "x", 3);
        yes("\\ddot{x}''", "x", 4);
        yes("\\ddot\\theta'", "theta", 3);

        System.out.println("\n--- wild but valid");
        yes("x''''''''''", "x", 10);          // tenth derivative
        yes("\\ddot{x'''}'''", "x", 8);        // 2 + 3 + 3
        yes("\\ddot\\omega_{12}''''", "omega_12", 6);
        yes("\\dot{k_{12}''}'", "k_12", 4);
        yes("y_{abc}''", "y_abc", 2);
        yes("x_{1 2}'", "x_12", 1);
        yes("\\Omega'", "Omega", 1);
        yes("\\dot\\Theta", "Theta", 1);
        yes("X'", "X", 1);
        yes("\\dot   x", "x", 1);              // extra spaces
        yes("\\dot\\,x", "x", 1);              // LaTeX thin space
        yes("\\dot {x}", "x", 1);
        yes("  x'  ", "x", 1);
        yes("\\dot x_1'", "x_1", 2);
        yes("\\dot{\\theta}''", "theta", 3);
        yes("{\\omega_0}''", "omega_0", 2);

        System.out.println("\n--- order 0: constants, not equations");
        no("x");
        no("\\theta");
        no("x_1");
        no("\\omega_0");
        no("{x}");

        System.out.println("\n--- ends in (0): initial values, not equations");
        no("x(0)");
        no("\\dot x(0)");
        no("x'(0)");
        no("\\dot{x}(0)");

        System.out.println("\n--- something before the variable");
        no("-x'");
        no("2x'");
        no("+x'");
        no("(x')");
        no("\\sin x'");
        no("\\pi'");
        no("-\\dot x");
        no("\\dot -x");

        System.out.println("\n--- something after the variable");
        no("x'+1");
        no("x'y");
        no("x'y'");
        no("xy'");
        no("\\dot x+1");
        no("\\dot x y");
        no("\\dot{x}+1");
        no("\\dot{x}y");
        no("x'^2");
        no("x''-x'");
        no("x\\cdot y'");
        no("x' = y");                         // a whole line passed by mistake: '=' is left over

        System.out.println("\n--- broken dot / brace shapes");
        no("\\dot");
        no("\\ddot");
        no("\\dot 5");
        no("\\dot\\dot x");
        no("\\dot\\ddot x");
        no("\\ddot\\dot x");
        no("\\dot{\\dot x}");
        no("\\dot{}");
        no("\\dot{x+y}");
        no("\\dot{5}");
        no("\\dot{x");
        no("\\dot{{x}}");
        no("{{x}}'");
        no("\\dot{x}{y}");
        no("\\dot x\\dot y");
        no("x'\\dot y");
        no("{x+y}'");
        no("{}");
        no("{");

        System.out.println("\n--- a dot on something that isn't a variable");
        no("\\dot\\pi");
        no("\\dot{\\pi}");
        no("\\dot\\sin x");
        no("\\dot\\frac{x}{y}");
        no("\\frac{x}{y}'");
        no("\\sqrt{x}'");
        no("(x)'");
        no("x^2'");

        System.out.println("\n--- the tokenizer should reject these first");
        no("x'_1");                           // subscript after a prime
        no("\\dot\\foo");                      // unknown command
        no("x'#");

        System.out.println("\n--- not even a variable");
        no("5");
        no("'");
        no("+");

        System.out.println("\n--- DECIDE: open questions (not counted)");
        decide("\\dot{x}_1", "physics books write this for d/dt of x_1: support it?");
        decide("\\dot{x}_{1}", "same thing with braces");
        decide("x '", "a space before the prime: same as x'?");
        decide("\\frac{dx}{dt}", "Leibniz notation, very common: support it (v2)?");
        decide("\\frac{d^2x}{dt^2}", "second derivative in Leibniz notation");
        decide("θ'", "a typed Unicode theta: allowed as a name?");

        System.out.println("\n" + passed + " passed, " + failed + " failed");
    }
}
