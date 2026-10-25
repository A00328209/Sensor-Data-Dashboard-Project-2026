package com.sensordashboard.network;

import java.io.PrintWriter;
import java.net.Socket;

/**
 * Acts like two real devices so the dashboard can be shown without hardware:
 * an ESP32 measuring a boiler temperature (C) and an Arduino measuring pump pressure (bar).
 *
 * Run the dashboard first, then run this class as a Java Application.
 *
 * Jira: SDD-1 - Take in sensor data
 */
public class TestSensorSender {

    public static void main(String[] args) throws Exception {
        try (Socket socket = new Socket("localhost", SensorServer.PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to dashboard, sending a reading every second...");
            for (int i = 0; i < 300; i++) {
                double temperature = 65 + 8 * Math.sin(i / 10.0) + Math.random();
                double pressure = 2.5 + 0.4 * Math.cos(i / 8.0) + Math.random() * 0.05;

                out.println("esp32-boiler,temperature," + round(temperature) + ",C");
                out.println("arduino-pump,pressure," + round(pressure) + ",bar");

                Thread.sleep(1000);
            }
        }
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
