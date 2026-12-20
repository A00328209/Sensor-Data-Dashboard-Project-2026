package com.sensordashboard.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;

/*
 * A tile showing the latest value of the chosen sensor in large numbers,
 * like the value display widget on an ifm moneo dashboard
 *
 * The number turns amber when it is close to a limit and red when it is outside one
 *
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 * Jira: SDD-7 - UI similar to ifm software
 */
public class ValueTile extends LiveWidget {

    public ValueTile(SensorDataStore store, ThresholdMonitor monitor) {
        super(store, monitor);
        setPreferredSize(new Dimension(240, 130));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        smooth(g2);
        drawTile(g2, "Current value");

        SensorReading reading = sensorKey != null ? latestReading() : null;
        if (reading == null) {
            g2.setColor(theme.secondaryText);
            g2.setFont(UiFonts.NORMAL);
            drawCentred(g2, "--", getHeight() / 2 + 10);
            return;
        }

        Status status = status();
        String value = String.format("%.2f", toDisplayUnit(reading));
        String unit = " " + unitLabel(reading);

        // Value and unit side by side, centred
        g2.setFont(UiFonts.BIG_VALUE);
        int valueWidth = g2.getFontMetrics().stringWidth(value);
        g2.setFont(UiFonts.UNIT);
        int unitWidth = g2.getFontMetrics().stringWidth(unit);
        int x = (getWidth() - valueWidth - unitWidth) / 2;
        int y = getHeight() / 2 + 20;

        g2.setFont(UiFonts.BIG_VALUE);
        g2.setColor(status == Status.OUTSIDE || status == Status.WARNING ? statusColor(status) : theme.text);
        g2.drawString(value, x, y);
        g2.setFont(UiFonts.UNIT);
        g2.setColor(theme.secondaryText);
        g2.drawString(unit, x + valueWidth, y);

        // Sensor name and time of the reading underneath
        g2.setFont(UiFonts.SMALL);
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date(reading.getTime()));
        drawCentred(g2, sensorKey + "  ·  " + time, getHeight() - 12);
    }
}
