package io;

import java.io.IOException;
import java.nio.file.*;

public class ErrorLog {
    private static final Path FILE =
            Path.of(System.getProperty("user.home"), "errors.log");

    public static void log(String message) {
        try {
            Files.writeString(FILE, message + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Could not write to log: " + e.getMessage());
        }
    }
}