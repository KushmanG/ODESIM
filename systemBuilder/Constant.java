package systemBuilder;

/*
    A constant is just the value of constants in an equation:
        \gamma = 0.1
    So it just holds the var name and its value, simple
    Only constraint being the value must be real
*/
public record Constant(String name, double value) implements Line {
    public Constant {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Constant must be equal to a Real Number");
    }
}
