package com.sensordashboard;

import javax.swing.SwingUtilities;

import com.sensordashboard.alerts.ConsoleNotifier;
import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.network.SensorServer;
import com.sensordashboard.ui.GraphWindow;

/*
 * Starts the Sensor Dashboard
 *
 * Devices send readings to the SensorServer, which saves them in the
 * SensorDataStore, and the GraphWindow draws them. The ThresholdMonitor
 * checks each reading against the user's limits and sends notifications
 */
public class SensorDashboardApp {

    public static void main(String[] args) {
        SensorDataStore store = new SensorDataStore();
        ThresholdMonitor monitor = new ThresholdMonitor();
        monitor.addNotifier(new ConsoleNotifier());
        new SensorServer(store, monitor).start();

        SwingUtilities.invokeLater(() -> new GraphWindow(store, monitor).setVisible(true));
    }
}
