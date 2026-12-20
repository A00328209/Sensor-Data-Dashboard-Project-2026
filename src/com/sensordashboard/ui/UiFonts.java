package com.sensordashboard.ui;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;

/*
 * The fonts used across the dashboard
 *
 * ifm's Windows software, such as moneo configure, uses a clean sans serif
 * font with large, bold numbers for live values and small grey captions.
 * Segoe UI is used when it is installed (it is on Windows), otherwise Java's
 * own sans serif font
 *
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 * Jira: SDD-7 - UI similar to ifm software
 */
public final class UiFonts {

    private static final String FAMILY = pickFamily("Segoe UI", "Open Sans", "Arial");

    public static final Font NORMAL = new Font(FAMILY, Font.PLAIN, 13);   // labels, buttons, boxes
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 11);    // axis labels
    public static final Font CAPTION = new Font(FAMILY, Font.BOLD, 11);   // tile headings, in capitals
    public static final Font TITLE = new Font(FAMILY, Font.BOLD, 18);     // header bar title
    public static final Font HEADING = new Font(FAMILY, Font.BOLD, 14);   // graph title
    public static final Font BIG_VALUE = new Font(FAMILY, Font.BOLD, 40); // live value tile
    public static final Font UNIT = new Font(FAMILY, Font.PLAIN, 18);     // unit next to a live value

    private UiFonts() {
    }

    // Returns the first font family that is installed, or Java's sans serif font
    private static String pickFamily(String... wanted) {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String family : wanted) {
            if (installed.contains(family)) {
                return family;
            }
        }
        return Font.SANS_SERIF;
    }
}
