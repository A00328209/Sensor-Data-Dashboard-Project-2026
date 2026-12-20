package com.sensordashboard.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;

/*
 * Traffic light for the selected sensor, like the one in moneo
 *
 * green = within limits, amber = close to a limit, red = outside a limit.
 * All three stay off if there's no data yet or no limits are set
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

        // three lights in a row, only the current one is lit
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
