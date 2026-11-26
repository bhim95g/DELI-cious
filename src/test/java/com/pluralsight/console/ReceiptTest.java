package com.pluralsight.console;

import com.pluralsight.models.Menu;
import com.pluralsight.models.Order;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceiptTest {

    private static Order sampleOrder() {
        Order order = new Order();
        order.addChips(Menu.standard().chips("Regular"));
        return order;
    }

    @Test
    void receiptShowsItemsAndTotal() {
        String text = Receipt.format(sampleOrder(), LocalDateTime.of(2026, 11, 26, 14, 0));
        assertTrue(text.contains("Regular chips - $1.50"));
        assertTrue(text.contains("Total: $1.50"));
        assertTrue(text.contains("Nov 26, 2026"));
    }

    // Regression: two orders in the same second used to overwrite each other's receipt.
    @Test
    void ordersInTheSameSecondGetSeparateFiles() throws Exception {
        Path folder = Files.createTempDirectory("receipts");
        Receipt receipt = new Receipt(folder.resolve("receipts"));
        LocalDateTime time = LocalDateTime.of(2026, 11, 26, 14, 0, 0);

        Path first = receipt.save(sampleOrder(), time);
        Path second = receipt.save(sampleOrder(), time);

        assertNotEquals(first, second);
        assertEquals("20261126-140000.txt", first.getFileName().toString());
        assertEquals("20261126-140000-1.txt", second.getFileName().toString());
        assertTrue(Files.exists(first));
        assertTrue(Files.exists(second));
    }
}
