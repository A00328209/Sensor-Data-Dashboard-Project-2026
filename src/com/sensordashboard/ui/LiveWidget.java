package com.sensordashboard.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;
import com.sensordashboard.model.Unit;

/*
 * Shared code for everything that shows live data for the selected sensor
 * (the graph and the value, gauge and status tiles)
 *
 * They all redraw once a second and use the current theme's colours
 *
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 */
public abstract class LiveWidget extends JPanel {

    protected final SensorDataStore store;
    protected final ThresholdMonitor monitor;
    protected String sensorKey;  // which sensor to show
    protected Unit displayUnit;  // which unit to show it in (null = as received)
    protected Theme theme = Theme.DEFAULT;

    protected LiveWidget(SensorDataStore store, ThresholdMonitor monitor) {
        this.store = store;
        this.monitor = monitor;
        setBackground(theme.background);
        new Timer(1000, e -> repaint()).start();
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
        setBackground(theme.background);
        repaint();
    }

    public void setSensor(String sensorKey, Unit displayUnit) {
        this.sensorKey = sensorKey;
        this.displayUnit = displayUnit;
        repaint();
    }

    // up to max of the newest readings, oldest first
    protected List<SensorReading> latestReadings(int max) {
        List<SensorReading> all = store.getReadings(sensorKey);
        return all.subList(Math.max(0, all.size() - max), all.size());
    }

    // newest reading, or null if nothing has come in yet
    protected SensorReading latestReading() {
        List<SensorReading> latest = latestReadings(1);
        return latest.isEmpty() ? null : latest.get(0);
    }

    // this sensor's limits (null if none)
    protected Threshold threshold() {
        return sensorKey != null ? monitor.getThreshold(sensorKey) : null;
    }

    // unit label shown next to values, e.g. "°C"
    protected String unitLabel(SensorReading reading) {
        return displayUnit != null ? displayUnit.toString() : reading.getUnit();
    }

    // convert a reading to the selected unit (if it can be converted)
    protected double toDisplayUnit(SensorReading reading) {
        Unit sourceUnit = Unit.fromCode(reading.getUnit());
        if (sourceUnit == null || displayUnit == null) {
            return reading.getValue();
        }
        return sourceUnit.convert(reading.getValue(), displayUnit);
    }

    // traffic light status for the latest reading
    protected Status status() {
        SensorReading reading = sensorKey != null ? latestReading() : null;
        if (reading == null) {
            return Status.NO_DATA;
        }
        Threshold threshold = threshold();
        if (threshold == null) {
            return Status.NO_LIMITS;
        }
        if (threshold.isOutside(reading)) {
            return Status.OUTSIDE;
        }
        // amber if we're within 10% of a limit
        double value = toDisplayUnit(reading);
        Double low = threshold.getLow(displayUnit);
        Double high = threshold.getHigh(displayUnit);
        double margin = (low != null && high != null) ? (high - low) * 0.1
                : Math.abs(low != null ? low : high) * 0.1;
        boolean nearLow = low != null && value - low <= margin;
        boolean nearHigh = high != null && high - value <= margin;
        return nearLow || nearHigh ? Status.WARNING : Status.OK;
    }

    // draws the rounded tile background and the caption in the top left,
    // and returns the y where the tile's content should start
    protected int drawTile(Graphics2D g2, String caption) {
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        g2.setColor(theme.tile);
        g2.fillRoundRect(0, 0, w, h, 10, 10);
        g2.setColor(theme.tileBorder);
        g2.drawRoundRect(0, 0, w, h, 10, 10);
        g2.setColor(theme.secondaryText);
        g2.setFont(UiFonts.CAPTION);
        g2.drawString(caption.toUpperCase(), 12, 20);
        return 28;
    }

    // draw text centred horizontally
    protected void drawCentred(Graphics2D g2, String text, int y) {
        int x = (getWidth() - g2.getFontMetrics().stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }

    protected Color statusColor(Status status) {
        switch (status) {
            case OK:
                return theme.ok;
            case WARNING:
                return theme.warning;
            case OUTSIDE:
                return theme.limit;
            default:
                return theme.grid;
        }
    }

    protected enum Status {
        NO_DATA("Waiting for data"),
        NO_LIMITS("No limits set"),
        OK("Within limits"),
        WARNING("Close to a limit"),
        OUTSIDE("Outside limits");

        public final String text;

        Status(String text) {
            this.text = text;
        }
    }

    protected static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
