package com.pluralsight;

public enum BreadType {
    WHITE, WHEAT, RYE, WRAP;

    public String displayName() {
        return name().toLowerCase();
    }

    @Override
    public String toString() {
        return displayName();
    }
}
