package com.sensordashboard.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;

/*
 * A traffic light showing whether the chosen sensor is within its limits,
 * like the traffic light widget on an ifm moneo dashboard
 *
 * Green: within the limits. Amber: close to a limit. Red: outside a limit.
 * All lights are off while there is no data or no limits are set
 *
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 * Jira: SDD-7 - UI similar to ifm software
 */
public class StatusLight extends LiveWidget {

    public StatusLight(SensorDataStore store, ThresholdMonitor monitor) {
        super(store, monitor);
        setPreferredSize(new Dimension(240, 90));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        smooth(g2);
        int top = drawTile(g2, "Status");

        Status status = status();
        Status[] lights = {Status.OUTSIDE, Status.WARNING, Status.OK};

        // Three lamps in a row, only the current one lit
        int size = 22;
        int gap = 8;
        int x = 14;
        int y = top + (getHeight() - top - size) / 2 - 2;
        for (Status light : lights) {
            g2.setColor(light == status ? statusColor(light) : theme.grid);
            g2.fillOval(x, y, size, size);
            g2.setColor(theme.tileBorder);
            g2.drawOval(x, y, size, size);
            x += size + gap;
        }

        g2.setFont(UiFonts.HEADING);
        g2.setColor(theme.text);
        g2.drawString(status.text, x + 6, y + size / 2 + 5);
    }
}
