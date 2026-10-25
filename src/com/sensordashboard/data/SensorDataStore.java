package com.sensordashboard.data;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.sensordashboard.model.SensorReading;

/**
 * Keeps every reading received so it can be graphed.
 *
 * Readings are added by the network thread and read by the graph, so the
 * methods are synchronized to stop both happening at the same time.
 *
 * Jira: SDD-1 - Take in sensor data
 */
public class SensorDataStore {

    private final List<SensorReading> readings = new ArrayList<SensorReading>();

    public synchronized void add(SensorReading reading) {
        readings.add(reading);
    }

    /** Returns all readings for one sensor, oldest first. */
    public synchronized List<SensorReading> getReadings(String sensorKey) {
        List<SensorReading> result = new ArrayList<SensorReading>();
        for (SensorReading reading : readings) {
            if (reading.getSensorKey().equals(sensorKey)) {
                result.add(reading);
            }
        }
        return result;
    }

    /** Returns the names of all sensors that have sent data, in the order they first appeared. */
    public synchronized Set<String> getSensorKeys() {
        Set<String> keys = new LinkedHashSet<String>();
        for (SensorReading reading : readings) {
            keys.add(reading.getSensorKey());
        }
        return keys;
    }
}
