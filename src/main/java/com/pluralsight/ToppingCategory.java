package com.pluralsight;

public enum ToppingCategory {
    REGULAR, MEAT, CHEESE;

    public boolean isPremium() {
        return this != REGULAR;
    }
}
