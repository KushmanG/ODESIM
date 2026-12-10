package systemBuilder;
import expressions.*;
/*
    An equation is of the form: 
        \ddot\theta = -\frac{g}{L}\sin\theta OR x' = \sigma(y-x)
    
    Generally, a derivative variable on the LHS and an equation on the RHS
    So now an Equation has 3 things:
        1. The rate variable (theta or x in the above equations respectively)
        2. Order of the rate (theta->2, x->1)
        3. Expression tree of RHS
    All of this is devised from a list of tokens
*/
public record Equation(String variable, int order, Node exprTree) implements Line {
    // Order 0 is not permitted so we need to initialize the constructor
    public Equation {
        if (order < 1) throw new IllegalArgumentException("Equation of non positive order is not permitted");
    }
}
