package com.sensordashboard.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;

/*
 * Draws a line graph of the latest readings from one sensor, in the unit the user chose
 * It redraws every second so new readings appear automatically
 * If limits are set, they are drawn as red dashed lines and readings outside them are red
 *
 * The graph sits in a tile like the line chart widget on an ifm moneo dashboard
 *
 * Jira: SDD-2 - Display sensor data on a graph
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 * Jira: SDD-7 - UI similar to ifm software
 */
public class GraphPanel extends LiveWidget {

    private static final int MAX_POINTS = 60; // how many of the latest readings to show
    private static final int MARGIN = 60; // space for the axis labels

    public GraphPanel(SensorDataStore store, ThresholdMonitor monitor) {
        super(store, monitor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        smooth(g2);
        drawTile(g2, "Trend - last " + MAX_POINTS + " readings");

        if (sensorKey == null) {
            g2.setColor(theme.secondaryText);
            g2.setFont(UiFonts.HEADING);
            drawCentred(g2, "Waiting for sensor data...", getHeight() / 2);
            return;
        }

        // Get the latest readings for this sensor
        List<SensorReading> readings = latestReadings(MAX_POINTS);
        if (readings.isEmpty()) {
            return;
        }

        // Convert them into the chosen unit
        double[] values = new double[readings.size()];
        for (int i = 0; i < readings.size(); i++) {
            values[i] = toDisplayUnit(readings.get(i));
        }
        String unitLabel = unitLabel(readings.get(0));

        // Limits for this sensor, in the chosen unit (null if not set)
        Threshold threshold = threshold();
        Double low = threshold != null ? threshold.getLow(displayUnit) : null;
        Double high = threshold != null ? threshold.getHigh(displayUnit) : null;

        // Work out the range of the Y axis, with a little space above and below
        // The limits are included so their lines are always on screen
        double min = values[0];
        double max = values[0];
        for (double v : values) {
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

        int left = MARGIN;
        int top = 62;
        int width = getWidth() - MARGIN - 20;
        int height = getHeight() - top - 40;

        // Sensor name and unit
        g2.setColor(theme.text);
        g2.setFont(UiFonts.HEADING);
        g2.drawString(sensorKey + "  (" + unitLabel + ")", 12, 44);
        g2.setFont(UiFonts.SMALL);

        // Y axis grid lines and labels
        for (int i = 0; i <= 4; i++) {
            int y = top + height - i * height / 4;
            double labelValue = min + (max - min) * i / 4;
            g2.setColor(theme.grid);
            g2.drawLine(left, y, left + width, y);
            g2.setColor(theme.secondaryText);
            g2.drawString(String.format("%.1f", labelValue), 12, y + 4);
        }

        // X axis labels: time of the first and last reading shown
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        g2.drawString(timeFormat.format(new Date(readings.get(0).getTime())), left, top + height + 20);
        String lastTime = timeFormat.format(new Date(readings.get(readings.size() - 1).getTime()));
        g2.drawString(lastTime, left + width - 50, top + height + 20);
        g2.setColor(theme.grid);
        g2.drawRect(left, top, width, height);

        // Limit lines
        drawLimit(g2, low, "low", min, max, left, top, width, height);
        drawLimit(g2, high, "high", min, max, left, top, width, height);

        // The line itself, with points outside the limits in red
        Color lineColor = theme.line;
        g2.setStroke(new BasicStroke(2f));
        int previousX = 0;
        int previousY = 0;
        for (int i = 0; i < values.length; i++) {
            int x = left + (values.length == 1 ? 0 : i * width / (values.length - 1));
            int y = top + height - (int) ((values[i] - min) / (max - min) * height);
            if (i > 0) {
                g2.setColor(lineColor);
                g2.drawLine(previousX, previousY, x, y);
            }
            boolean outside = threshold != null && threshold.isOutside(readings.get(i));
            g2.setColor(outside ? theme.limit : lineColor);
            g2.fillOval(x - 3, y - 3, 6, 6);
            previousX = x;
            previousY = y;
        }
    }

    // Draws one limit as a red dashed line across the graph with its value
    private void drawLimit(Graphics2D g2, Double limit, String name, double min, double max,
            int left, int top, int width, int height) {
        if (limit == null) {
            return;
        }
        int y = top + height - (int) ((limit - min) / (max - min) * height);
        Stroke oldStroke = g2.getStroke();
        g2.setColor(theme.limit);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {6f, 4f}, 0f));
        g2.drawLine(left, y, left + width, y);
        g2.setStroke(oldStroke);
        g2.drawString(name + " " + String.format("%.1f", limit), left + width - 70, y - 4);
    }
}
