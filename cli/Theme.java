package cli;
import java.util.*;
import core.helperDataTypes.*;
import org.jline.utils.*;

import java.io.IOException;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.*;


public class Theme {
    // Initialise a terminal and line reader
    final static Terminal terminal;
    final static LineReader reader;
    static{
        try{
            terminal = TerminalBuilder.builder().build();
            reader = LineReaderBuilder.builder().terminal(terminal).build().option(LineReader.Option.DISABLE_EVENT_EXPANSION, true);
        } 

        catch (IOException e) {throw new RuntimeException("Fatal Error: Can't open terminal ", e);}
    }

    // Primary accent color --> Electric Violet RGB = (191, 64, 255)
    static final RGB primary = Colors.ElectricViolet;
    static final List<RGB> gradient = List.of(Colors.gradient1, Colors.gradient2, Colors.gradient3, 
                                              Colors.gradient4, Colors.gradient5, Colors.gradient6);
    

    static String colorString(String string, RGB color) {
        AttributedString colored = new AttributedString(string, AttributedStyle.BOLD.foreground(color.R(),color.G(),color.B()));
        return colored.toAnsi(terminal);
    }

    static final String version = "v1.0";
    static final String workingDirectory = System.getProperty("user.dir"); // To get the current directory

    // Banner
    static final List<String> errors = new ArrayList<>();
    final static String banner() {
        String eLatest = new String("");
        String eSecond = new String("");
        String eThird = new String("");
        if (errors.size() == 1) {eLatest = errors.get(0);}
        else if (errors.size() == 2) {eLatest = errors.get(0); eSecond = errors.get(1);}
        else if (errors.size() >= 3) {eLatest = errors.get(0); eSecond = errors.get(1); eThird = errors.get(2);}
        List<String> baseBanner = List.of(
            " ██████╗ ██████╗ ███████╗███████╗██╗███╗   ███╗", "ODE Simulator ", version,
            "██╔═══██╗██╔══██╗██╔════╝██╔════╝██║████╗ ████║", "Working in ", workingDirectory,
            "██║   ██║██║  ██║█████╗  ███████╗██║██╔████╔██║", "================ ", "● Recent Errors", " =================",
            "██║   ██║██║  ██║██╔══╝  ╚════██║██║██║╚██╔╝██║", "    ✗ " + eLatest,
            "╚██████╔╝██████╔╝███████╗███████║██║██║ ╚═╝ ██║", "    ✗ " + eSecond,
            " ╚═════╝ ╚═════╝ ╚══════╝╚══════╝╚═╝╚═╝     ╚═╝", "    ✗ " + eThird
        );

        List<String> Banner = new ArrayList<>();
        Banner.add(colorString(baseBanner.get(0), gradient.get(0)));
        Banner.add(colorString(baseBanner.get(1), primary));
        Banner.add(colorString(baseBanner.get(2), Colors.Grey));

        Banner.add(colorString(baseBanner.get(3), gradient.get(1)));
        Banner.add(colorString(baseBanner.get(4), primary));
        Banner.add(colorString(baseBanner.get(5), Colors.Grey));

        Banner.add(colorString(baseBanner.get(6), gradient.get(2)));
        Banner.add(colorString(baseBanner.get(7), Colors.Grey));
        Banner.add(colorString(baseBanner.get(8), primary));
        Banner.add(colorString(baseBanner.get(9), Colors.Grey));

        Banner.add(colorString(baseBanner.get(10), gradient.get(3)));
        Banner.add(colorString(baseBanner.get(11), Colors.Red));

        Banner.add(colorString(baseBanner.get(12), gradient.get(4)));
        Banner.add(colorString(baseBanner.get(13), Colors.Red));

        Banner.add(colorString(baseBanner.get(14), gradient.get(5)));
        Banner.add(colorString(baseBanner.get(15), Colors.Red));

        String finalBanner = Banner.get(0) + "  " + Banner.get(1) + " " + Banner.get(2) + "\n" +
                             Banner.get(3) + "  " + Banner.get(4) + " " + Banner.get(5) + "\n" +
                             Banner.get(6) + "  " + Banner.get(7) + Banner.get(8) + Banner.get(9) + "\n" +
                             Banner.get(10) + Banner.get(11) + "\n" +
                             Banner.get(12) + Banner.get(13) + "\n" +
                             Banner.get(14) + Banner.get(15);

        return finalBanner;
    }

    final static String boxTop() {
        return colorString(
            "╔══════════ EQUATIONS ══════════════════════════════════════════════════════════════════════════════ ",
            Colors.gradient2
        );
    }

    final static String boxBottom() {
        return colorString(
            "╚═══════════════════════════════════════════════════════════════════════════════════════════════════", // 100px
            Colors.gradient6
        );
    }

    final static String verticalBorderLine(int count) {
        // count -> height
        // We partition [0 to count] into 4 sections and assign 
        //  - gradient 2 -> Partition 1 i.e 
        //  - gradient 3 -> Parition 2
        //  - gradient 4 -> Partition 3
        //  - gradient 5 -> Partition 4
        // Partitioning -> [0 to count/4][count/4 to count/2][count/2 to 3count/4][3count/4 to count].. GIF for all divisions
        // Question is how do I overwrite? You don't need to, count = height so just replace the string, 
        // at the same cursor, user's cursor will be handled in Prompt.java
        String string = "";
        for (int i = 0; i < count-1; i++) {
            string += "║ " + (i+1) + " |\n";
        }
        string += "║ " + count + " |";
        
        String s1 = colorString(string.substring(0, 6*count/4), Colors.gradient2);
        String s2 = colorString(string.substring(6*count/4, 6*count/2), Colors.gradient3);
        String s3 = colorString(string.substring(6*count/2, 6*3*count/4), Colors.gradient4);
        String s4 = colorString(string.substring(6*3*count/4, 6*count-1), Colors.gradient5); 
        return s1+s2+s3+s4;
    }


    public static void main(String[] args) {
        System.out.println(boxTop());
        System.out.println(verticalBorderLine(7));
        System.out.println(boxBottom());
    }
}   
