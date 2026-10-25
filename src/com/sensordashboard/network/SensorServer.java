package com.sensordashboard.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;

/**
 * Waits for devices (ESP32, Arduino with WiFi, or the TestSensorSender) to connect
 * over the network and send readings, one per line.
 *
 * Each device gets its own thread, so several devices can send data at once.
 *
 * Jira: SDD-1 - Take in sensor data
 */
public class SensorServer {

    public static final int PORT = 5050;

    private final SensorDataStore store;

    public SensorServer(SensorDataStore store) {
        this.store = store;
    }

    /** Starts listening in the background. */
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

    /** Reads lines from one device until it disconnects. */
    private void readFromDevice(Socket device) {
        System.out.println("Device connected: " + device.getInetAddress().getHostAddress());
        try (BufferedReader in = new BufferedReader(new InputStreamReader(device.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    SensorReading reading = SensorReading.parse(line);
                    store.add(reading);
                    System.out.println("Received: " + reading);
                } catch (IllegalArgumentException e) {
                    System.out.println("Ignored bad data: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            // device disconnected
        }
        System.out.println("Device disconnected");
    }
}
