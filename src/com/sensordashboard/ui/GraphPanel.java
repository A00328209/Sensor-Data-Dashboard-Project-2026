package com.sensordashboard.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Unit;

/**
 * Draws a line graph of the latest readings from one sensor, in the unit the user chose.
 * It redraws every second so new readings appear automatically.
 *
 * Jira: SDD-2 - Display sensor data on a graph
 */
public class GraphPanel extends JPanel {

    private static final int MAX_POINTS = 60; // how many of the latest readings to show
    private static final int MARGIN = 60;     // space for the axis labels

    private final SensorDataStore store;
    private String sensorKey;  // which sensor to draw
    private Unit displayUnit;  // which unit to draw it in (null = as received)

    public GraphPanel(SensorDataStore store) {
        this.store = store;
        setBackground(Color.WHITE);
        new Timer(1000, e -> repaint()).start();
    }

    public void setSensor(String sensorKey, Unit displayUnit) {
        this.sensorKey = sensorKey;
        this.displayUnit = displayUnit;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (sensorKey == null) {
            g2.drawString("Waiting for sensor data...", getWidth() / 2 - 70, getHeight() / 2);
            return;
        }

        // 1. Get the latest readings for this sensor
        List<SensorReading> all = store.getReadings(sensorKey);
        List<SensorReading> readings = all.subList(Math.max(0, all.size() - MAX_POINTS), all.size());
        if (readings.isEmpty()) {
            return;
        }

        // 2. Convert them into the chosen unit
        double[] values = new double[readings.size()];
        for (int i = 0; i < readings.size(); i++) {
            values[i] = toDisplayUnit(readings.get(i));
        }
        String unitLabel = displayUnit != null ? displayUnit.toString() : readings.get(0).getUnit();

        // 3. Work out the range of the Y axis, with a little space above and below
        double min = values[0];
        double max = values[0];
        for (double v : values) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        double padding = Math.max((max - min) * 0.1, 0.5);
        min -= padding;
        max += padding;

        int left = MARGIN;
        int top = 40;
        int width = getWidth() - MARGIN - 20;
        int height = getHeight() - top - 40;

        // 4. Title and latest value
        g2.setColor(Color.BLACK);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
        g2.drawString(sensorKey + "   latest: " + String.format("%.2f", values[values.length - 1])
                + " " + unitLabel, left, 25);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 11f));

        // 5. Y axis grid lines and labels
        for (int i = 0; i <= 4; i++) {
            int y = top + height - i * height / 4;
            double labelValue = min + (max - min) * i / 4;
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, y, left + width, y);
            g2.setColor(Color.BLACK);
            g2.drawString(String.format("%.1f", labelValue), 10, y + 4);
        }
        g2.drawString(unitLabel, 10, top - 8);

        // 6. X axis labels: time of the first and last reading shown
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        g2.drawString(timeFormat.format(new Date(readings.get(0).getTime())), left, top + height + 20);
        String lastTime = timeFormat.format(new Date(readings.get(readings.size() - 1).getTime()));
        g2.drawString(lastTime, left + width - 50, top + height + 20);
        g2.drawRect(left, top, width, height);

        // 7. The line itself
        g2.setColor(new Color(0, 102, 204));
        g2.setStroke(new BasicStroke(2f));
        int previousX = 0;
        int previousY = 0;
        for (int i = 0; i < values.length; i++) {
            int x = left + (values.length == 1 ? 0 : i * width / (values.length - 1));
            int y = top + height - (int) ((values[i] - min) / (max - min) * height);
            if (i > 0) {
                g2.drawLine(previousX, previousY, x, y);
            }
            g2.fillOval(x - 3, y - 3, 6, 6);
            previousX = x;
            previousY = y;
        }
    }

    /** Converts a reading into the chosen unit, if the units are compatible. */
    private double toDisplayUnit(SensorReading reading) {
        Unit sourceUnit = Unit.fromCode(reading.getUnit());
        if (sourceUnit == null || displayUnit == null) {
            return reading.getValue();
        }
        return sourceUnit.convert(reading.getValue(), displayUnit);
    }
}
