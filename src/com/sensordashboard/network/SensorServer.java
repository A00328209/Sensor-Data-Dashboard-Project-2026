package com.sensordashboard.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;

/*
 * Waits for devices to connect
 * over the network and send readings, one per line
 *
 * Each device gets its own thread, so several devices can send data at once
 * Every reading is also checked against the limits the user has set
 *
 * Jira: SDD-1 - Take in sensor data
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class SensorServer {

    public static final int PORT = 5050;

    private final SensorDataStore store;
    private final ThresholdMonitor monitor;

    public SensorServer(SensorDataStore store, ThresholdMonitor monitor) {
        this.store = store;
        this.monitor = monitor;
    }

    // Starts listening in the background
    public void start() {
        new Thread(this::acceptDevices).start();
    }

    private void acceptDevices() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Waiting for devices on port " + PORT + "...");
            while (true) {
                Socket device = serverSocket.accept();
                Thread deviceThread = new Thread(() -> readFromDevice(device));
                deviceThread.setDaemon(true);
                deviceThread.start();
            }
        } catch (IOException e) {
            System.out.println("Sensor server stopped: " + e.getMessage());
        }
    }

    // Reads lines from one device until it disconnects
    private void readFromDevice(Socket device) {
        System.out.println("Device connected: " + device.getInetAddress().getHostAddress());
        try (BufferedReader in = new BufferedReader(new InputStreamReader(device.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    SensorReading reading = SensorReading.parse(line);
                    store.add(reading);
                    System.out.println("Received: " + reading);
                    monitor.check(reading);
                } catch (IllegalArgumentException e) {
                    System.out.println("Ignored bad data: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            //device disconnected
        }
        System.out.println("Device disconnected");
    }
}
