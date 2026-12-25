package systemBuilder;
import java.io.IOException;
import java.util.*;
import core.*;
import expressions.*;
import io.TrajectoryCSV;
import tokenizer.*;
import solver.*;

/*
So to build an ODESystem out of a bunch of lines having initial values, equations constants we make up a couple of
thigs required by an ODESystem object:
    1. A list of all variables in all equations
    2. A list of all initial values corresponding to these variables
        ~ Append that to the SequencedMap y0
    3. For F:
        - We have t[i] and y[i] as the inputs sys.f().f(t[i],y[i])
        - So here t[i] is calculated in the solver itself (i*step)
        - y[i] = the list of values of every variable in the phase space at t[i] 
        - So for evaluating y[i] we need to make a global lookup table for all constants
*/
public class SystemBuilder {
    public static ODESystem buildSystem(List<Line> lines) {
        /*
        Construction of y0:
            If we have 1 equation of order n then we need n-1 initial values corresponding to that equations core variable
            and its n-1 derivatives.

            So we iterate through the List of lines, if a line is an equation we extract its core variables and order
            then iterate through the list again n-1 times (n = order) to look for the initial values of each derivative
            then the loop repeats to find more core variables

            Time complexity of this is pretty big tho (Doesn't affect compute much cz equations are usually not so big)
            Will try to reduce Time complexity if possible in higher versions
        */

        // This will be helpful in the formulation of F [Look for HI LOL near the F formulation area]
        List<Equation> equations = new ArrayList<>();
        List<Constant> constants = new ArrayList<>();
        List<Initial> initials = new ArrayList<>();

        SequencedMap<String,Double> y0 = new LinkedHashMap<>(); // keeps insersion order
        String coreVar = ""; // Keep getting updated each time we see a new equation
        int order = -1; // Same
        for (Line l : lines) {
            if (l instanceof Equation) {
                Equation eq = (Equation) l;

                // For F
                equations.add(eq);

                coreVar = eq.variable();
                order = eq.order();

                for (int i = 0; i < order; i++) {
                    for (Line line : lines) {
                        if (line instanceof Initial) {
                            Initial init = (Initial) line;
                            String var = init.variable(); // Variable name 
                            int ord = init.order();
                            double val = init.value();
                            if (ord == i && var.equals(coreVar)) {
                                int temp_ord = ord;
                                while (temp_ord--> 0) {
                                    var += "\'";
                                }
                                y0.put(var,val);
                            }
                        }
                    }
                }
            }

            else if (l instanceof Constant) {
                constants.add((Constant) l);
            }

            else if (l instanceof Initial) {
                initials.add((Initial) l);
            }
        }


        /*
            Construction of f():
                So for an ODESystem sys, sys.f().f(t[i],y[i]), here remember y is the phase space not the variable vector 
                so for the pendullum equation in the tester below y = [theta, theta'], so y[i] = [theta(t[i]), theta'(t[i])]
                where t[i] = i * step. Now the question of the hour is how tf do I compute that lmfao idk. 

                So now the flow shall go smt like this for the pendullum system in the main():
                Call 1: f(0.0, [1.0,0.0])
                    lookup table for eval = {g = 9.81, L = 1, c = 0.2, t = 0.0, theta = 1.0, theta' = 0.0}

                - Now a cool thing I just noticed is that since I am keeping insersion order due to LinkedHashMap all degrees of a core variable
                  are always sequential in the phase space vector

                  So now for a general phase space [x,x',x'',z,z'] = [x0,x'0,x''0, z0, z'0]
                  Say, Euler Integrator does:
                    x1 = x0 + h*rate(x0)

                    So for that.. like we basically need to return the vector that will be multiplied by h and that will be:
                    rate(x0) = x'0
                    rate(x'0) = x''(0)
                    rate(x''0) = exprTree_x.eval(lookup)
                    rate(z0) = z'0
                    rate(z'0) = exprTree_z.eval(lookup)

                    and so on generally
                    So for our pendullum system:
                        expressionTree = equation.exprTree();
                        rate(theta_0) = theta'_0
                        rate(theta'_0) = expressionTree.eval(lookup);

                        So since we gotta get an indexed array.. 
                        We call it z, z[i] = z[i+1] if the core var is same for both, 
                        otherwise we evaluate the expressionTree
            Sounds good.
        */

        // Making a list of phase space in variable format like [x,x',x''...]
        List<String> phaseSpace = new ArrayList<>();
        for (Map.Entry<String,Double> e : y0.entrySet()) {
            phaseSpace.add(e.getKey());
        }

        ODESystem.F f = (t,y) -> {
            Map<String,Double> lookup = new HashMap<>();
            for (Constant c : constants) {
                lookup.put(c.name(), c.value());
            }

            lookup.put("t",t);

            for(int i = 0; i < y.length; i++) {
                lookup.put(phaseSpace.get(i), y[i]);
            }

            double[] z = new double[y.length];
            for (int i = 0; i <= y.length - 1; i++) {
                if (i == y.length - 1) {
                    for (Equation e : equations) {
                        if (e.variable().equals(phaseSpace.get(y.length-1).split("\'")[0])) {
                            Node expressionTree = e.exprTree();
                            z[y.length-1] = expressionTree.eval(lookup);
                        }
                    } 

                    continue;
                }

                String thisCoreName = phaseSpace.get(i).split("\'")[0];
                String nextCoreName = phaseSpace.get(i+1).split("\'")[0];

                if (thisCoreName.equals(nextCoreName)) {
                    z[i] = y[i+1];
                }

                else {
                    // HI LOL
                    for (Equation e : equations) {
                        if (e.variable().equals(phaseSpace.get(i).split("\'")[0])) {
                            Node expressionTree = e.exprTree();
                            z[i] = expressionTree.eval(lookup);
                        }
                    }
                }
            }

            return z;
        };

        return new ODESystem(y0, f);
    }

    public static void main(String[] args) { // For testing
        /*
            Say we have these lines for a simple pendullum simulation:
                g = 9.81
                L = 1
                c = 0.2
                \ddot\theta = -\frac{g}{L}\sin\theta - c\theta'
                \theta(0) = 1
                \dot\theta(0) = 0
            
            So y0 should be {theta=1.0, theta'=0.0} [WORKS]
        */
        List<Line> lines = new ArrayList<>();
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        sc.nextLine();
        int i = 1;
        while (N-->0) {
            String input = sc.nextLine();
            List<Token> tokens = Tokenizer.tokenize(input);
            System.out.println("TOKENS: " + tokens + " for line " + i);
            Line line = LineBuilder.buildLine(tokens);
            System.out.println("LINE: " + line + " index = " + i);
            lines.add(line);
            i++;
        }
        System.out.println(buildSystem(lines));

        ODESystem sys = buildSystem(lines);
        System.out.println(sys); // OK 

        Integrator euler = new EulerIntegrator();
        int steps = 100;
        String pathEuler = "systemBuilder/SpringEuler_" + steps + ".csv";
        Trajectory trE = euler.solve(sys, 2 * Math.PI, steps);
        try {TrajectoryCSV.write(trE, pathEuler);}
        catch (IOException e) {
            System.err.println("Could not save file: " + e.getMessage());
            System.exit(1);
        }

        // OK
        /*
        Next steps:
            - Exception and edge case handling (Run passes for a basic univariate system)
            - Improve efficiency only if efficiency is extremely poor as number of variables is scaled (Threshold: CSV generation takes > 1s)
            - After that, make the final main function 

        I genuinely wrote a good amount of code in 2 hours on a flight while listening to heavy metal,
        proud of myself.. I've grown a lot since last time :D. No AI used, quick, working code. 

        Lets add another test case:
            I think I shd try to solve your System of equations from the Zurecher's Thermodynamics paper using the RK4 Integrator
        */


        sc.close();
    }
}
