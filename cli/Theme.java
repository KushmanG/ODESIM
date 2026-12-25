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


}
