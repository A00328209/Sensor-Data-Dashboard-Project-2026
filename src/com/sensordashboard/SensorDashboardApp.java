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
 * Starts the Sensor Dashboard
 *
 * Devices send readings to the SensorServer, which saves them in the
 * SensorDataStore, and the GraphWindow draws them. The ThresholdMonitor
 * checks each reading against the user's limits and sends notifications,
 * including emails if email.properties has been set up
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

    // Turns on email notifications if email.properties exists and is enabled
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
