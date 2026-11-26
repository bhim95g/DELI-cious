package com.pluralsight.console;

import com.pluralsight.models.Chips;
import com.pluralsight.models.Drink;
import com.pluralsight.models.DrinkSize;
import com.pluralsight.models.Menu;
import com.pluralsight.models.Money;
import com.pluralsight.models.Order;
import com.pluralsight.models.Sandwich;
import com.pluralsight.models.SandwichSize;
import com.pluralsight.models.Topping;
import com.pluralsight.models.ToppingCategory;

import java.io.IOException;
import java.math.BigDecimal;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console front end for DELI-cious.
 * Every prompt re-asks on bad input instead of crashing, and every choice comes from the {@link Menu}.
 */
public class App {
    private final Menu menu;
    private final Scanner in;
    private final PrintStream out;
    private final Receipt receipt;

    public App(Scanner in, PrintStream out, Receipt receipt) {
        this(Menu.standard(), in, out, receipt);
    }

    public App(Menu menu, Scanner in, PrintStream out, Receipt receipt) {
        this.menu = menu;
        this.in = in;
        this.out = out;
        this.receipt = receipt;
    }

    public static void main(String[] args) {
        new App(new Scanner(System.in), System.out, new Receipt(Path.of("receipts"))).run();
    }

    /** Signals that input ran out (e.g. Ctrl+D), so the app can exit cleanly. */
    private static class InputClosed extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public void run() {
        try {
            boolean running = true;
            while (running) {
                out.println();
                out.println("====== Welcome to DELI-cious ======");
                out.println("1) New Order");
                out.println("0) Exit");
                switch (readInt("Please select an option: ", 0, 1)) {
                    case 1 -> orderMenu(new Order());
                    case 0 -> running = false;
                    default -> { }
                }
            }
        } catch (InputClosed e) {
            // fall through to goodbye
        }
        out.println("Thank you! Goodbye.");
    }

    private void orderMenu(Order order) {
        while (true) {
            out.println();
            out.println("Order Menu (" + order.itemCount() + " items, " + Money.format(order.getTotal()) + ")");
            out.println("1) Add Sandwich");
            out.println("2) Add Drink");
            out.println("3) Add Chips");
            out.println("4) Checkout");
            out.println("0) Cancel Order");
            switch (readInt("Select an option: ", 0, 4)) {
                case 1 -> {
                    Sandwich sandwich = buildSandwich();
                    order.addSandwich(sandwich);
                    out.println("Added: " + sandwich);
                }
                case 2 -> {
                    Drink drink = buildDrink();
                    order.addDrink(drink);
                    out.println("Added: " + drink);
                }
                case 3 -> {
                    Chips chips = menu.chips(readChoice("Choose chips:", menu.getChipFlavors()));
                    order.addChips(chips);
                    out.println("Added: " + chips);
                }
                case 4 -> {
                    if (checkout(order)) return;
                }
                case 0 -> {
                    if (order.isEmpty() || readYesNo("Cancel this order and lose all items? (yes/no): ")) {
                        out.println("Order canceled.");
                        return;
                    }
                }
                default -> { }
            }
        }
    }

    Sandwich buildSandwich() {
        List<SandwichSize> sizeOptions = menu.getSizes();
        List<String> sizes = new ArrayList<>();
        for (SandwichSize s : sizeOptions) {
            sizes.add(s + " (" + Money.format(s.basePrice()) + ")");
        }
        SandwichSize size = sizeOptions.get(readIndex("Choose a size:", sizes));

        String bread = readChoice("Choose bread:", menu.getBreads());
        boolean toasted = readYesNo("Toasted? (yes/no): ");
        Sandwich sandwich = new Sandwich(size, bread, toasted);

        addPremium(sandwich, ToppingCategory.MEAT, "meat", size.meatPrice(), size.extraMeatPrice());
        addPremium(sandwich, ToppingCategory.CHEESE, "cheese", size.cheesePrice(), size.extraCheesePrice());

        for (String name : readMultiChoice(
                "Regular toppings (free). Enter numbers or names separated by commas, or press Enter for none:",
                menu.toppings(ToppingCategory.REGULAR))) {
            sandwich.addTopping(menu.topping(name));
        }
        return sandwich;
    }

    private void addPremium(Sandwich sandwich, ToppingCategory category, String label,
                            BigDecimal first, BigDecimal extra) {
        List<String> options = menu.toppings(category);
        while (true) {
            out.println();
            out.println("Add " + label + "? " + Money.format(first) + " first serving, "
                    + Money.format(extra) + " each extra serving.");
            for (int i = 0; i < options.size(); i++) {
                out.println((i + 1) + ") " + options.get(i));
            }
            out.println("0) Done with " + label);
            int pick = readInt("Select: ", 0, options.size());
            if (pick == 0) return;
            String name = options.get(pick - 1);
            int already = sandwich.getToppings().stream()
                    .filter(t -> t.getName().equals(name)).mapToInt(Topping::getQuantity).sum();
            int max = Topping.MAX_SERVINGS - already;
            if (max < 1) {
                out.println("You already have the maximum " + Topping.MAX_SERVINGS + " servings of " + name + ".");
                continue;
            }
            int servings = readInt("How many servings of " + name + "? (1-" + max + "): ", 1, max);
            sandwich.addTopping(menu.topping(name, servings));
        }
    }

    Drink buildDrink() {
        List<DrinkSize> sizeOptions = menu.getDrinkSizes();
        List<String> sizes = new ArrayList<>();
        for (DrinkSize d : sizeOptions) sizes.add(d + " (" + Money.format(d.price()) + ")");
        DrinkSize size = sizeOptions.get(readIndex("Choose a drink size:", sizes));
        String flavor = readChoice("Choose a drink:", menu.getDrinkFlavors());
        return menu.drink(size.name(), flavor);
    }

    /** Returns true when the order is finished, false to go back and keep editing. */
    boolean checkout(Order order) {
        if (order.isEmpty()) {
            out.println("Your order is empty. Add something first.");
            return false;
        }
        out.println();
        out.println("===== Checkout =====");
        out.print(order);
        if (!readYesNo("Confirm and place this order? (yes/no): ")) {
            out.println("No problem. Back to your order.");
            return false;
        }
        try {
            Path file = receipt.save(order);
            out.println("Receipt saved as: " + file);
        } catch (IOException e) {
            out.println("Your order is placed, but the receipt could not be saved: " + e.getMessage());
        }
        out.println("Thank you! Your order has been placed.");
        return true;
    }

    // ---------- input helpers ----------

    private String readLine(String prompt) {
        out.print(prompt);
        if (!in.hasNextLine()) throw new InputClosed();
        return in.nextLine().trim();
    }

    int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt).toLowerCase();
            if (line.equals("yes") || line.equals("y")) return true;
            if (line.equals("no") || line.equals("n")) return false;
            out.println("Please answer yes or no.");
        }
    }

    /** Shows a numbered list and returns the chosen index. Accepts the number or the name. */
    private int readIndex(String title, List<String> options) {
        out.println();
        out.println(title);
        for (int i = 0; i < options.size(); i++) {
            out.println((i + 1) + ") " + options.get(i));
        }
        while (true) {
            String line = readLine("Select: ");
            int index = indexOf(options, line);
            if (index >= 0) return index;
            out.println("Please choose 1 to " + options.size() + ".");
        }
    }

    private String readChoice(String title, List<String> options) {
        return options.get(readIndex(title, options));
    }

    private List<String> readMultiChoice(String title, List<String> options) {
        out.println();
        out.println(title);
        for (int i = 0; i < options.size(); i++) {
            out.println((i + 1) + ") " + options.get(i));
        }
        while (true) {
            String line = readLine("Toppings: ");
            List<String> chosen = new ArrayList<>();
            List<String> unknown = new ArrayList<>();
            if (!line.isEmpty() && !line.equalsIgnoreCase("none") && !line.equalsIgnoreCase("done")) {
                for (String token : line.split(",")) {
                    if (token.isBlank()) continue;
                    int index = indexOf(options, token);
                    if (index < 0) unknown.add(token.trim());
                    else if (!chosen.contains(options.get(index))) chosen.add(options.get(index));
                }
            }
            if (unknown.isEmpty()) return chosen;
            out.println("Not on the menu: " + String.join(", ", unknown) + ". Please try again.");
        }
    }

    /** Matches input to an option by its 1-based number or its name (case-insensitive). */
    private static int indexOf(List<String> options, String input) {
        String text = input.trim();
        try {
            int n = Integer.parseInt(text);
            return (n >= 1 && n <= options.size()) ? n - 1 : -1;
        } catch (NumberFormatException e) {
            String wanted = Menu.normalize(text);
            for (int i = 0; i < options.size(); i++) {
                String option = Menu.normalize(options.get(i));
                // match "8"" as well as "8"" ($7.00)" style labels
                if (option.equals(wanted) || option.startsWith(wanted + " (")) return i;
            }
            return -1;
        }
    }
}
