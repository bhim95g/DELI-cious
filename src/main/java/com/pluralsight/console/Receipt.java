package com.pluralsight.console;

import com.pluralsight.models.Order;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Formats receipts and saves each one to its own file. */
public class Receipt {
    private static final DateTimeFormatter FILE_NAME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final DateTimeFormatter PRINTED = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final Path folder;

    public Receipt(Path folder) {
        this.folder = folder;
    }

    public static String format(Order order, LocalDateTime time) {
        return "====== DELI-cious Receipt ======\n"
                + time.format(PRINTED) + "\n\n"
                + order
                + "\nThank you for your order!\n";
    }

    public Path save(Order order) throws IOException {
        return save(order, LocalDateTime.now());
    }

    /** Saves the receipt. Two orders in the same second get separate files instead of overwriting. */
    public Path save(Order order, LocalDateTime time) throws IOException {
        Files.createDirectories(folder);
        String base = time.format(FILE_NAME);
        String text = format(order, time);
        for (int n = 0; ; n++) {
            Path file = folder.resolve(n == 0 ? base + ".txt" : base + "-" + n + ".txt");
            try {
                // CREATE_NEW fails if the file exists, so we never overwrite an earlier receipt
                return Files.writeString(file, text, StandardCharsets.UTF_8,
                        java.nio.file.StandardOpenOption.CREATE_NEW);
            } catch (FileAlreadyExistsException e) {
                // try the next suffix
            }
        }
    }
}
