package cli;
import org.jline.consoleui.prompt.ConsolePrompt;
import org.jline.consoleui.prompt.ListResult;
import org.jline.consoleui.prompt.PromptResultItemIF;
import org.jline.consoleui.prompt.builder.ListPromptBuilder;
import org.jline.consoleui.prompt.builder.PromptBuilder;
import org.jline.reader.*;
import java.io.*;
import java.util.*;
import systemBuilder.*;
import tokenizer.*;
import exceptions.parsingExceptions.*;

// Here we are using JLine to make a better, Claude code typa CLI App
public class Prompt {
    public static String text(String prompt, String fallback) {
    // we show the prompt, then fix up whatever the user typed (not the prompt itself)
    String t = Theme.reader.readLine(Theme.colorString(prompt, Theme.primary));
    Theme.terminal.flush();

    // if they just hit Enter we use the default
    if (t == null || t.isBlank()) t = fallback;
    t = t.trim();

    // java doesnt understand ~ so we swap it for the home folder ourselves
    if (t.equals("~") || t.startsWith("~/")) {
        t = System.getProperty("user.home") + t.substring(1);
    }
    return t;
}

    public static double decimalNumber(String prompt) {
        while (true) {
            String input = Theme.reader.readLine(Theme.colorString(prompt, Theme.primary));
            Theme.terminal.flush();
            try {double num = Double.parseDouble(input); return num;}
            catch(NumberFormatException e) {System.out.println("✗ Not a number");}
        }
    }

    public static int intNumber(String prompt) {
        while (true) {
            String input = Theme.reader.readLine(Theme.colorString(prompt, Theme.primary));
            Theme.terminal.flush();
            try {int num = Integer.parseInt(input); return num;}
            catch (NumberFormatException e) {System.out.println("✗ Not an integer");}
        }
    }

/* 
    private static String updateStatus(List<Line> lines, int varCount, int constCount, int initCount) {
        // The written system is valid if alphabet in all Equation objects have either a const assigned to it
        // or value initialised, also if one alphabet must have exactly one const/init
        /*
            ***THE GAME PLAN***(dramatic):
                We make a list of equations from lines

        */
    //}


    public static List<Line> box() {
        List<Line> lines = new ArrayList<>();
        int size = 1;
        System.out.println(Theme.boxTop());
        while(true) {
            try {
                String idk = "║ " + size + " | ";
                String input = Theme.reader.readLine(Theme.colorString(idk, Theme.primary));
                Theme.terminal.flush();
                if ("EXIT".equalsIgnoreCase(input)) {
                    System.out.println(Theme.boxBottom());
                    break; // If you type exit (irrespective of upper/lowercase [ignoreCase]) the equation stream ends
                }
                // Skip blank lines (trim to cut the whitespace cz we chill w dat asw) cz we chill w dat
                if (input.trim().equals("")) continue;

                // Tokenize
                List<Token> tokens = Tokenizer.tokenize(input);

                // Convert each list of tokens into a Line and append to the List<Line>
                Line l = LineBuilder.buildLine(tokens);
                lines.add(l);
                size++;
            }
            
            catch (ParseException e) {
                System.out.println("ERROR: Line " + (lines.size() + 1) + " Col " + e.getCol() + " " + e.getMessage());
                continue;
            }

            catch (EndOfFileException e) {
                // For ctrl-D
                System.out.println(Theme.boxBottom());
                break;
            }
        }
        return lines;
    }

    public static List<Line> line(String prompt) {
        List<Line> lines = new ArrayList<>();
        while(true) {
            try {
                String input = Theme.reader.readLine(Theme.colorString(prompt, Theme.primary));
                System.out.println(input);
                Theme.terminal.flush();
                if ("EXIT".equalsIgnoreCase(input)) break; // If you type exit (irrespective of upper/lowercase [ignoreCase]) the equation stream ends

                // Skip blank lines (trim to cut the whitespace cz we chill w dat asw) cz we chill w dat
                if (input.trim().equals("")) continue;
                // Tokenize
                List<Token> tokens = Tokenizer.tokenize(input);

                // Convert each list of tokens into a Line and append to the List<Line>
                Line l = LineBuilder.buildLine(tokens);
                lines.add(l);
            }

            catch (ParseException e) {
                System.out.println("ERROR: Line " + (lines.size() + 1) + " Col " + e.getCol() + " " + e.getMessage());
                continue;
            }

            catch (EndOfFileException e) {
                // For ctrl-D
                break;
            }
        }
        return lines; 
    }

    // Use checkbox instead
    public static MethodType choice(String prompt, List<MethodType> options) {
        ConsolePrompt ui = new ConsolePrompt(Theme.terminal);
        PromptBuilder builder = ui.getPromptBuilder();
        
        ListPromptBuilder CPB = builder.createListPrompt()
                                                   .name("Method")
                                                   .message(prompt + "\n");
        // No option is default btw
        for (int i = 0; i < options.size(); i++) {
            String name = options.get(i).toString();
            CPB.newItem(name).text(name).add();
        }

        CPB.addPrompt();

        try {
            Map<String, PromptResultItemIF> result = ui.prompt(builder.build());
            ListResult results = (ListResult) result.get("Method");
            String choice = results.getSelectedId();
            return MethodType.valueOf(choice);
        }

        catch (IOException e) {
            throw new RuntimeException("Fatal Error: Theme.terminal died", e);
        }

    }
}
