package com.sensordashboard;

import java.io.File;

import javax.swing.SwingUtilities;

import com.sensordashboard.alerts.ConsoleNotifier;
import com.sensordashboard.alerts.EmailNotifier;
import com.sensordashboard.alerts.EmailSettings;
import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.network.SensorServer;
import com.sensordashboard.ui.GraphWindow;

/*
 * Main class, starts everything up
 *
 * How it fits together: devices send readings to the SensorServer, which puts
 * them in the SensorDataStore, and the GraphWindow draws them. The
 * ThresholdMonitor checks every reading against the limits and sends out
 * notifications (and emails too if email.properties is set up)
 */
public class SensorDashboardApp {

    public static void main(String[] args) {
        SensorDataStore store = new SensorDataStore();
        ThresholdMonitor monitor = new ThresholdMonitor();
        monitor.addNotifier(new ConsoleNotifier());
        addEmailNotifier(monitor);
        new SensorServer(store, monitor).start();

        SwingUtilities.invokeLater(() -> new GraphWindow(store, monitor).setVisible(true));
    }

    // turn on email alerts if email.properties exists and isn't disabled
    private static void addEmailNotifier(ThresholdMonitor monitor) {
        try {
            EmailSettings settings = EmailSettings.load(new File(EmailSettings.FILE_NAME));
            if (settings == null) {
                System.out.println("Email notifications are off (no " + EmailSettings.FILE_NAME + " found)");
            } else if (!settings.isEnabled()) {
                System.out.println("Email notifications are off (email.enabled=false)");
            } else {
                monitor.addNotifier(new EmailNotifier(settings));
                System.out.println("Email notifications are on: " + settings);
            }
        } catch (Exception e) {
            System.err.println("Email notifications are off, could not read "
                    + EmailSettings.FILE_NAME + ": " + e.getMessage());
        }
    }
}
