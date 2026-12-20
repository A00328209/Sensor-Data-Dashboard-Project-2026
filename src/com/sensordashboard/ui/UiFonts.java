package com.sensordashboard.ui;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;

/*
 * All the fonts the dashboard uses, in one place
 *
 * moneo configure uses a plain sans serif font with big bold numbers for live
 * values and small grey captions, so we do the same. Uses Segoe UI if it's
 * installed (it is on Windows), otherwise falls back to Java's sans serif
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

    // first font in the list that's actually installed, or Java's default sans serif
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
