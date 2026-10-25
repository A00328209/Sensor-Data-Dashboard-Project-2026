package com.sensordashboard.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The units the graph can show, and how to convert between them.
 * Temperature: Celsius and Fahrenheit. Pressure: bar and psi.
 *
 * Jira: SDD-2 - Display sensor data on a graph
 */
public enum Unit {

    CELSIUS("°C", "C", "temperature"),
    FAHRENHEIT("°F", "F", "temperature"),
    BAR("bar", "bar", "pressure"),
    PSI("psi", "psi", "pressure");

    private static final double PSI_PER_BAR = 14.5038;

    private final String label;   // shown on screen
    private final String code;    // what a device sends
    private final String type;    // only units of the same type can be converted

    Unit(String label, String code, String type) {
        this.label = label;
        this.code = code;
        this.type = type;
    }

    /** Finds the unit a device sent, e.g. "C" or "bar". Returns null if it is not known. */
    public static Unit fromCode(String code) {
        for (Unit unit : values()) {
            if (unit.code.equalsIgnoreCase(code)) {
                return unit;
            }
        }
        return null;
    }

    /** Returns the units this one can be converted to, e.g. C gives C and F. */
    public List<Unit> compatibleUnits() {
        List<Unit> result = new ArrayList<Unit>();
        for (Unit unit : values()) {
            if (unit.type.equals(type)) {
                result.add(unit);
            }
        }
        return result;
    }

    /** Converts a value in this unit into another unit of the same type. */
    public double convert(double value, Unit target) {
        if (this == target) {
            return value;
        }
        if (this == CELSIUS && target == FAHRENHEIT) {
            return value * 9 / 5 + 32;
        }
        if (this == FAHRENHEIT && target == CELSIUS) {
            return (value - 32) * 5 / 9;
        }
        if (this == BAR && target == PSI) {
            return value * PSI_PER_BAR;
        }
        if (this == PSI && target == BAR) {
            return value / PSI_PER_BAR;
        }
        throw new IllegalArgumentException("Cannot convert " + this + " to " + target);
    }

    @Override
    public String toString() {
        return label;
    }
}
