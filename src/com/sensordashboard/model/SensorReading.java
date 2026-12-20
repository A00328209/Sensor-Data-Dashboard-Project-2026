package com.sensordashboard.model;

/*
 * A single value from a sensor, e.g. the boiler temperature from the ESP32
 *
 * Devices send one reading per line, like this:
 *     DEVICE,SENSOR,VALUE,UNIT
 *     e.g. esp32-boiler,temperature,65.2,C
 *
 * Jira: SDD-1 - Take in sensor data
 */
public class SensorReading {

    private final String deviceName;
    private final String sensorName;
    private final double value;
    private final String unit;
    private final long time; // when we got it (ms)

    public SensorReading(String deviceName, String sensorName, double value, String unit, long time) {
        this.deviceName = deviceName;
        this.sensorName = sensorName;
        this.value = value;
        this.unit = unit;
        this.time = time;
    }

    /**
     * Parses one line sent by a device
     *
     * @throws IllegalArgumentException if the line is not in the format DEVICE,SENSOR,VALUE,UNIT
     */
    public static SensorReading parse(String line) {
        String[] parts = line.trim().split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Expected DEVICE,SENSOR,VALUE,UNIT but got: " + line);
        }
        double value;
        try {
            value = Double.parseDouble(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Value is not a number: " + parts[2]);
        }
        // parseDouble also accepts "NaN" and "Infinity" (and turns huge numbers
        // into Infinity), which would break the graph and the limit checks
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Value is not a real number: " + parts[2]);
        }
        return new SensorReading(parts[0].trim(), parts[1].trim(), value, parts[3].trim(),
                System.currentTimeMillis());
    }

    // Unique name for a sensor on a device, e.g. "esp32-boiler / temperature"
    public String getSensorKey() {
        return deviceName + " / " + sensorName;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public String getSensorName() {
        return sensorName;
    }

    public double getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public long getTime() {
        return time;
    }

    @Override
    public String toString() {
        return getSensorKey() + " = " + value + " " + unit;
    }
}
