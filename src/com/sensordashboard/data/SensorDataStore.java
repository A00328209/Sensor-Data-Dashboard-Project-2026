package com.sensordashboard.data;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.sensordashboard.model.SensorReading;

/*
 * Holds on to every reading so the graph can use them
 *
 * The network thread adds readings while the graph reads them, so everything
 * is synchronized to stop the two clashing
 *
 * Jira: SDD-1 - Take in sensor data
 */
public class SensorDataStore {

    private final List<SensorReading> readings = new ArrayList<SensorReading>();

    public synchronized void add(SensorReading reading) {
        readings.add(reading);
    }

    // all readings for one sensor, oldest first
    public synchronized List<SensorReading> getReadings(String sensorKey) {
        List<SensorReading> result = new ArrayList<SensorReading>();
        for (SensorReading reading : readings) {
            if (reading.getSensorKey().equals(sensorKey)) {
                result.add(reading);
            }
        }
        return result;
    }

    // names of every sensor that's sent data, in the order they showed up
    public synchronized Set<String> getSensorKeys() {
        Set<String> keys = new LinkedHashSet<String>();
        for (SensorReading reading : readings) {
            keys.add(reading.getSensorKey());
        }
        return keys;
    }
}
