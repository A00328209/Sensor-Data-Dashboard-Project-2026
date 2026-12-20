package com.sensordashboard.alerts;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;

/*
 * Checks each new reading against the limits set for that sensor and sends
 * a notification if it goes out of range
 *
 * You only get one notification when a sensor goes out of range (not one per
 * reading) and one more when it comes back. Otherwise you'd get spammed,
 * especially with emails turned on
 *
 * Readings come in on the network threads but limits are set from the
 * window, which is why the methods are synchronized
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class ThresholdMonitor {

    private final Map<String, Threshold> thresholds = new HashMap<String, Threshold>();
    private final Map<String, Boolean> outOfRange = new HashMap<String, Boolean>();
    private final List<Notifier> notifiers = new ArrayList<Notifier>();

    public synchronized void addNotifier(Notifier notifier) {
        notifiers.add(notifier);
    }

    // set the limits for a sensor, passing null clears them
    public synchronized void setThreshold(String sensorKey, Threshold threshold) {
        if (threshold == null) {
            thresholds.remove(sensorKey);
        } else {
            thresholds.put(sensorKey, threshold);
        }
        outOfRange.remove(sensorKey); // start fresh with the new limits
    }

    public synchronized Threshold getThreshold(String sensorKey) {
        return thresholds.get(sensorKey);
    }

    // called every time a reading comes in
    public synchronized void check(SensorReading reading) {
        String key = reading.getSensorKey();
        Threshold threshold = thresholds.get(key);
        if (threshold == null) {
            return;
        }

        boolean wasOutside = Boolean.TRUE.equals(outOfRange.get(key));
        boolean isOutside = threshold.isOutside(reading);
        outOfRange.put(key, isOutside);

        if (isOutside && !wasOutside) {
            String side = threshold.isAbove(reading)
                    ? "above the high limit of " + format(threshold.getHigh())
                    : "below the low limit of " + format(threshold.getLow());
            sendToAll("Sensor alert", reading.getSensorKey() + " is " + format(reading.getValue()) + " "
                    + reading.getUnit() + ", " + side + " " + threshold.getUnitLabel());
        } else if (!isOutside && wasOutside) {
            sendToAll("Sensor back to normal", reading.getSensorKey() + " is back within limits at "
                    + format(reading.getValue()) + " " + reading.getUnit());
        }
    }

    private void sendToAll(String subject, String message) {
        for (Notifier notifier : notifiers) {
            notifier.send(subject, message);
        }
    }

    private static String format(double value) {
        return String.format("%.2f", value);
    }
}
