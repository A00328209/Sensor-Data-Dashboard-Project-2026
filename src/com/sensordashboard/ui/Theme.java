package com.sensordashboard.ui;

import java.awt.Color;

/*
 * The colours used by the dashboard for light and dark mode
 * Dark mode is the default
 */
public enum Theme {

    DARK("Light mode",
            new Color(30, 30, 30),    // window background
            new Color(45, 45, 48),    // controls and input boxes
            new Color(220, 220, 220), // text
            new Color(70, 70, 70),    // graph grid lines
            new Color(80, 160, 255),  // graph line
            new Color(255, 90, 90),   // limits and readings outside them
            new Color(110, 30, 30),   // alert bar when a limit is crossed
            new Color(30, 80, 40),    // alert bar normally
            new Color(140, 140, 140)), // drop down arrows

    LIGHT("Dark mode",
            Color.WHITE,
            new Color(238, 238, 238),
            Color.BLACK,
            Color.LIGHT_GRAY,
            new Color(0, 102, 204),
            new Color(204, 0, 0),
            new Color(255, 205, 205),
            new Color(205, 240, 205),
            new Color(238, 238, 238));

    public static final Theme DEFAULT = DARK;

    private final String switchLabel; // text on the button that switches to the other theme
    public final Color background;
    public final Color controlBackground;
    public final Color text;
    public final Color grid;
    public final Color line;
    public final Color limit;
    public final Color alert;
    public final Color normal;
    public final Color arrowBackground;

    Theme(String switchLabel, Color background, Color controlBackground, Color text, Color grid,
            Color line, Color limit, Color alert, Color normal, Color arrowBackground) {
        this.switchLabel = switchLabel;
        this.background = background;
        this.controlBackground = controlBackground;
        this.text = text;
        this.grid = grid;
        this.line = line;
        this.limit = limit;
        this.alert = alert;
        this.normal = normal;
        this.arrowBackground = arrowBackground;
    }

    public Theme other() {
        return this == DARK ? LIGHT : DARK;
    }

    public String getSwitchLabel() {
        return switchLabel;
    }
}
