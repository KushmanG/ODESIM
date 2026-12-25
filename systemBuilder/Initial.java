package systemBuilder;

/*
    An initial value is of the form:
        \theta(0) = 9.8

    So it has 3 parameters:
        1. The variable (theta)
        2. It's order
        2. The value of the independant variable is necessarily 0 (in v1) since it is arbitrary and should be same for all variables 
           to make it an initial value problem
        3. The value of the dependant variable (9.8)
*/
public record Initial(String variable, int order, double value) implements Line {
    public Initial {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Initial value must be equal to a Real Number");
    }
}
