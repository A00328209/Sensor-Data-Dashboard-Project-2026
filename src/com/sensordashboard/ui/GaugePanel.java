package com.sensordashboard.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.List;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;

/*
 * A half circle gauge for the chosen sensor, like the gauge widget on an ifm
 * moneo dashboard
 *
 * The scale covers the recent readings and the limits. The part of the scale
 * between the limits is green and the parts outside them are red, and the
 * orange needle points at the latest value
 *
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 * Jira: SDD-7 - UI similar to ifm software
 */
public class GaugePanel extends LiveWidget {

    private static final int RECENT = 60; // readings used to choose the scale

    public GaugePanel(SensorDataStore store, ThresholdMonitor monitor) {
        super(store, monitor);
        setPreferredSize(new Dimension(240, 170));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        smooth(g2);
        int top = drawTile(g2, "Gauge");

        List<SensorReading> readings = sensorKey != null ? latestReadings(RECENT) : null;
        if (readings == null || readings.isEmpty()) {
            return;
        }

        // Scale: recent readings and limits, with a little space either side
        Threshold threshold = threshold();
        Double low = threshold != null ? threshold.getLow(displayUnit) : null;
        Double high = threshold != null ? threshold.getHigh(displayUnit) : null;
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (SensorReading reading : readings) {
            double v = toDisplayUnit(reading);
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        if (low != null) {
            min = Math.min(min, low);
            max = Math.max(max, low);
        }
        if (high != null) {
            min = Math.min(min, high);
            max = Math.max(max, high);
        }
        double padding = Math.max((max - min) * 0.1, 0.5);
        min -= padding;
        max += padding;

        // Size and centre of the half circle
        int thickness = 14;
        int radius = Math.min((getWidth() - 40) / 2, getHeight() - top - 40);
        int cx = getWidth() / 2;
        int cy = top + radius + 10;
        double box = radius * 2.0;

        // Coloured bands: red below the low limit, green between, red above the high limit
        double greenFrom = low != null ? low : min;
        double greenTo = high != null ? high : max;
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        drawBand(g2, cx, cy, box, min, max, min, greenFrom, theme.limit);
        drawBand(g2, cx, cy, box, min, max, greenFrom, greenTo, threshold != null ? theme.ok : theme.grid);
        drawBand(g2, cx, cy, box, min, max, greenTo, max, theme.limit);

        // Needle pointing at the latest value
        double value = toDisplayUnit(readings.get(readings.size() - 1));
        double angle = Math.toRadians(angleFor(value, min, max));
        int needle = radius - thickness;
        g2.setColor(Theme.ACCENT);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx, cy, cx + (int) (Math.cos(angle) * needle), cy - (int) (Math.sin(angle) * needle));
        g2.fillOval(cx - 5, cy - 5, 10, 10);

        // Scale ends and the value under the needle
        g2.setFont(UiFonts.SMALL);
        g2.setColor(theme.secondaryText);
        g2.drawString(String.format("%.1f", min), cx - radius - 4, cy + 16);
        String maxText = String.format("%.1f", max);
        g2.drawString(maxText, cx + radius - g2.getFontMetrics().stringWidth(maxText) + 4, cy + 16);
        g2.setFont(UiFonts.HEADING);
        g2.setColor(theme.text);
        drawCentred(g2, String.format("%.2f", value) + " " + unitLabel(readings.get(0)), cy + 22);
    }

    // Draws the part of the scale from one value to another in a colour
    private void drawBand(Graphics2D g2, int cx, int cy, double box, double min, double max,
            double from, double to, Color color) {
        if (to <= from) {
            return;
        }
        double start = angleFor(from, min, max);
        double end = angleFor(to, min, max);
        g2.setColor(color);
        g2.draw(new Arc2D.Double(cx - box / 2, cy - box / 2, box, box, end, start - end, Arc2D.OPEN));
    }

    // 180 degrees is the left end of the scale (min) and 0 degrees the right end (max)
    private static double angleFor(double value, double min, double max) {
        double fraction = Math.max(0, Math.min(1, (value - min) / (max - min)));
        return 180 - fraction * 180;
    }
}
