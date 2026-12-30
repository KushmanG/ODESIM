package cli;
import java.io.IOException;
import java.util.*;
import systemBuilder.*;
import io.*;

public class Main {
    public static void main(String[] args) {
        // First we print the banner
        System.out.println(Theme.banner());
        System.out.println("\n\n");
        // Then the Equations box 
        List<Line> lines = Prompt.box();
        System.out.println("\n");
        // Ask for method [Will be added to config]
        List<MethodType> methods = List.of(MethodType.Euler, MethodType.RK2, MethodType.RK4);
        MethodType method = Prompt.choice("Choose Method of Integration: ", methods);

        // Ask for total time and step count
        double totalTime = Prompt.decimalNumber("Integrate over 0 to T\n    Enter T > ");
        int stepCount = Prompt.intNumber("    Enter total number of steps > ");

        System.out.println("\n");
        // Ask for output directory
        String outDir = Prompt.text("Enter Output Directory > ", "~/Desktop/ODESIM-out");

        // Ask for the inference modules required

        // Compile the final configuration and solve it
        try {
            Config finalConfig = new Config(lines, method, outDir, stepCount, totalTime);
            finalConfig.solve();
            System.out.println("Wrote " + outDir +"/trajectory.csv");
        }

        catch(RuntimeException e) { 
            ErrorLog.log(e.getMessage());
        }

        catch(IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
