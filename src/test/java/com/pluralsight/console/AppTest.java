package com.pluralsight.console;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Drives the console app with scripted input, the way a customer would. */
class AppTest {

    private record Run(String output, List<Path> receipts) { }

    private static Run run(String... lines) throws Exception {
        Path folder = Files.createTempDirectory("deli");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Scanner in = new Scanner(String.join("\n", lines) + "\n");
        new App(in, out, new Receipt(folder)).run();
        List<Path> receipts;
        try (Stream<Path> files = Files.list(folder)) {
            receipts = files.toList();
        }
        return new Run(bytes.toString(StandardCharsets.UTF_8), receipts);
    }

    @Test
    void customerPlacesAFullOrder() throws Exception {
        Run r = run(
                "1",            // new order
                "1",            // add sandwich
                "2",            // 8"
                "wheat",        // bread by name
                "yes",          // toasted
                "7", "2",       // turkey x2
                "0",            // done with meat
                "4", "1",       // swiss x1
                "0",            // done with cheese
                "1, tomato",    // lettuce, tomato
                "2", "2", "4",  // medium lemonade
                "3", "1",       // BBQ chips
                "4", "yes",     // checkout and confirm
                "0");           // exit

        assertEquals(1, r.receipts().size());
        String receipt = Files.readString(r.receipts().get(0));
        // 7.00 + turkey (2.00 + 1.00) + swiss 1.50 = 11.50; + 2.50 + 1.50 = 15.50
        assertTrue(receipt.contains("turkey x2"), receipt);
        assertTrue(receipt.contains("Medium Lemonade - $2.50"), receipt);
        assertTrue(receipt.contains("Total: $15.50"), receipt);
    }

    // Regression: letters or out-of-range numbers used to crash the app.
    @Test
    void badInputIsRejectedWithoutCrashing() throws Exception {
        Run r = run("abc", "7", "1", "1", "6", "1", "bagel", "white", "maybe", "no",
                "0", "0", "pickles, caviar", "pickles", "0", "yes", "0");
        assertTrue(r.output().contains("Please enter a number from 0 to 1."));
        assertTrue(r.output().contains("Please choose 1 to 3."));
        assertTrue(r.output().contains("Please choose 1 to 4."));
        assertTrue(r.output().contains("Please answer yes or no."));
        assertTrue(r.output().contains("Not on the menu: caviar"));
        assertTrue(r.output().contains("Order canceled."));
        assertTrue(r.output().contains("Goodbye"));
        assertEquals(0, r.receipts().size());
    }

    @Test
    void cannotCheckOutAnEmptyOrder() throws Exception {
        Run r = run("1", "4", "0", "0");
        assertTrue(r.output().contains("Your order is empty."));
        assertEquals(0, r.receipts().size());
    }

    // Regression: answering "no" at checkout used to throw the whole order away.
    @Test
    void sayingNoAtCheckoutKeepsTheOrder() throws Exception {
        Run r = run("1", "3", "2", "4", "no", "4", "yes", "0");
        assertTrue(r.output().contains("Back to your order."));
        assertEquals(1, r.receipts().size());
    }

    @Test
    void endOfInputExitsCleanly() throws Exception {
        Run r = run("1", "1");
        assertTrue(r.output().contains("Goodbye"));
    }
}
