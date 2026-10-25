package com.sensordashboard;

import javax.swing.SwingUtilities;

import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.network.SensorServer;
import com.sensordashboard.ui.GraphWindow;

/**
 * Starts the Sensor Dashboard. Run this class as a Java Application.
 *
 * Devices send readings to the SensorServer, which saves them in the
 * SensorDataStore, and the GraphWindow draws them.
 */
public class SensorDashboardApp {

    public static void main(String[] args) {
        SensorDataStore store = new SensorDataStore();
        new SensorServer(store).start();

        SwingUtilities.invokeLater(() -> new GraphWindow(store).setVisible(true));
    }
}
