package cli;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import systemBuilder.*;
import exceptions.configExceptions.*;
import io.TrajectoryCSV;
import core.*;
import solver.*;

/*
An ODE System entered in the CLI has the following main parameters:
    - Lines -> Not null, size >= 1, no null entry
    - Method -> not null
    - Out dir -> not blank after trimming, not null, no \0
    - Total time -> finite, > 0
    - Time step -> 1e6 >= step >= 1

    This has everything required to solve shi
*/
public class Config {
    private final List<Line> lines;
    private final MethodType method;
    private final String outDir;
    private final int stepCount;
    private final double time;

    // Simple search --> return bool functions
    static boolean hasNullEntry(List<Line> lines) {
        for (Line line : lines) {
            if (line == null) return true;
        }
        return false;
    }
    static boolean badDirName(String out) {
        for (char c : out.toCharArray()) {
            if (c == '\0') return true;
        }
        return false;
    }

    // Constraint based constructor (constraints in the top comment)
    public Config(List<Line> lines, MethodType method, String outDir, int stepCount, double time) {
        if (lines == null || lines.size() < 1 || hasNullEntry(lines)) throw new invalidConfigException("No Equations Entered.");
        if (method == null) throw new invalidConfigException("No method chosen");
        if (!Double.isFinite(time) || time <= 0) throw new invalidConfigException("t_end must be a FINITE POSITIVE REAL number");
        if (!(1000000 >= stepCount && stepCount >= 1)) throw new invalidConfigException("Step Count must be between 1 and 1e6 (both inclusive)");
        if (outDir == null || badDirName(outDir)) throw new invalidConfigException("Invalid output folder name");

        this.lines = lines;
        this.method = method;
        this.outDir = outDir;
        this.stepCount = stepCount;
        this.time = time;
    }

    // Getter functions
    public List<Line> lines() { return lines; };
    public MethodType method() { return method; }
    public String outDir() { return outDir; }
    public int stepCount() { return stepCount; }
    public double time() { return time; }

    /*
        Now the config tells everything about the described System and has everything to solve it.
        We follow these steps:
            1. List of Lines -> ODESystem called "sys" (using SystemBuilder.buildSystem(lines))
            2. We pick the Integrator using method.integrator() (MethodType already maps each method to its integrator)
            3. Then we just:
                    Trajectory tr = integrator.solve(sys, time, stepCount);
                    TrajectoryCSV.write(tr, <outDir>/trajectory.csv);

            Its a void function cz it just writes a CSV file.
            It does NOT catch the IOException (no System.exit either), it throws it so Main can print a nice error
            and ask for another folder, the CLI shouldn't die cz of a bad path.
    */
    // Writes the CSV only
   public void solve() throws IOException {
        // Make the folder first (createDirectories makes every missing parent and does nothing if it already exists),
        // we do this BEFORE solving so a bad folder fails fast and not after the whole integration
        Path folder = Path.of(outDir);
        Files.createDirectories(folder);

        ODESystem sys = SystemBuilder.buildSystem(lines);
        Integrator integrator = method.integrator();
        // method = null check is done in the constructor itself so no need to check again
        Trajectory tr = integrator.solve(sys, time, stepCount);
        // resolve() puts the right "/" between the folder and the file name (outDir + "trajectory.csv" had no separator)
        TrajectoryCSV.write(tr, folder.resolve("trajectory.csv").toString());
   }
}
