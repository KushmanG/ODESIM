package cli;
import solver.*;

public enum MethodType {
    Euler, 
    RK2, 
    RK4;

    public Integrator integrator() {
        return switch(this) {
            case Euler -> new EulerIntegrator();
            case RK2 -> new RK2Integrator();
            case RK4 -> new RK4Integrator();
        };
    }
}
