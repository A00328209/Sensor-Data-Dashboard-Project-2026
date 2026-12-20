package com.sensordashboard.ui;

import java.awt.Color;

/*
 * The colours used by the dashboard for light and dark mode
 * Dark mode is the default
 *
 * The orange accent, header bar, tiles and green / amber / red status colours
 * follow the look of ifm software such as moneo configure, so the dashboard
 * feels familiar to users who already know it
 *
 * Jira: SDD-7 - UI similar to ifm software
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
            new Color(140, 140, 140), // drop down arrows
            new Color(40, 40, 42),    // header bar and widget tiles
            new Color(65, 65, 65),    // tile borders
            new Color(160, 160, 160), // secondary text, such as tile captions
            new Color(76, 175, 80),   // status OK
            new Color(255, 179, 0)),  // status warning (close to a limit)

    LIGHT("Dark mode",
            new Color(240, 240, 240),
            Color.WHITE,
            Color.BLACK,
            Color.LIGHT_GRAY,
            new Color(0, 102, 204),
            new Color(204, 0, 0),
            new Color(255, 205, 205),
            new Color(205, 240, 205),
            new Color(238, 238, 238),
            Color.WHITE,
            new Color(210, 210, 210),
            new Color(100, 100, 100),
            new Color(46, 160, 67),
            new Color(230, 150, 0));

    public static final Theme DEFAULT = DARK;

    // ifm style orange, used for the header stripe, gauge needle and highlights
    public static final Color ACCENT = new Color(240, 125, 0);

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
    public final Color tile;
    public final Color tileBorder;
    public final Color secondaryText;
    public final Color ok;
    public final Color warning;

    Theme(String switchLabel, Color background, Color controlBackground, Color text, Color grid,
            Color line, Color limit, Color alert, Color normal, Color arrowBackground,
            Color tile, Color tileBorder, Color secondaryText, Color ok, Color warning) {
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
        this.tile = tile;
        this.tileBorder = tileBorder;
        this.secondaryText = secondaryText;
        this.ok = ok;
        this.warning = warning;
    }

    public Theme other() {
        return this == DARK ? LIGHT : DARK;
    }

    public String getSwitchLabel() {
        return switchLabel;
    }
}
