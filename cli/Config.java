package cli;
import java.util.*;
import systemBuilder.*;
import exceptions.configExceptions.*;
/*
An ODE System entered in the CLI has the following main parameters:
    - Lines -> Not null, size >= 1, no null entry
    - Method -> not null
    - Out dir -> not blank after trimming, not null, no \0
    - Total time -> finite, > 0
    - Time step -> 1e6 >= step >= 1

    This has everything required to solve shi
*/
public record Config(List<Line> lines, MethodType method, String out, int stepCount, double time) {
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
    public Config {
        if (lines == null || lines.size() < 1 || hasNullEntry(lines)) throw new invalidConfigException("No Equations Entered.");
        if (method == null) throw new invalidConfigException("No method chosen");
        if (!Double.isFinite(time) || time <= 0) throw new invalidConfigException("t_end must be a FINITE POSITIVE REAL number");
        if (!(1000000 >= stepCount && stepCount >= 1)) throw new invalidConfigException("Step Count must be between 1 and 1e6 (both inclusive)");
        if (out == null || out.trim().equals("") || badDirName(out)) throw new invalidConfigException("Invalid output folder name");
    }
}
