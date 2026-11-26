package com.pluralsight.models;

public enum ToppingCategory {
    REGULAR, MEAT, CHEESE;

    public boolean isPremium() {
        return this != REGULAR;
    }
}
