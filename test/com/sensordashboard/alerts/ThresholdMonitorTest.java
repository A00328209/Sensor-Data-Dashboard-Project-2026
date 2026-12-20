package com.sensordashboard.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;
import com.sensordashboard.model.Unit;

/*
 * Tests that ThresholdMonitor sends one notification when a sensor goes out
 * of range and one when it comes back (that's what decides when emails get sent)
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 * Jira: SDD-5 - Set up email server for notifications
 */
public class ThresholdMonitorTest {

    private static final String BOILER = "esp32-boiler / temperature";

    private ThresholdMonitor monitor;
    private final List<String> subjects = new ArrayList<String>();
    private final List<String> messages = new ArrayList<String>();

    @Before
    public void setUp() {
        monitor = new ThresholdMonitor();
        monitor.addNotifier((subject, message) -> {
            subjects.add(subject);
            messages.add(message);
        });
    }

    private void reading(String line) {
        monitor.check(SensorReading.parse(line));
    }

    @Test
    public void noNotificationWithoutLimits() {
        reading("esp32-boiler,temperature,500,C");

        assertTrue(subjects.isEmpty());
    }

    @Test
    public void notifiesOnceWhileOutOfRange() {
        monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));

        reading("esp32-boiler,temperature,71,C");
        reading("esp32-boiler,temperature,72,C");
        reading("esp32-boiler,temperature,80,C");

        assertEquals(1, subjects.size());
        assertEquals("Sensor alert", subjects.get(0));
    }

    @Test
    public void notifiesWhenBackToNormal() {
        monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));

        reading("esp32-boiler,temperature,75,C");
        reading("esp32-boiler,temperature,65,C");

        assertEquals(2, subjects.size());
        assertEquals("Sensor back to normal", subjects.get(1));
        assertEquals(BOILER + " is back within limits at 65.00 C", messages.get(1));
    }

    @Test
    public void notifiesAgainForASecondBreach() {
        monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));

        reading("esp32-boiler,temperature,75,C");
        reading("esp32-boiler,temperature,65,C");
        reading("esp32-boiler,temperature,75,C");

        assertEquals(3, subjects.size());
        assertEquals("Sensor alert", subjects.get(2));
    }

    @Test
    public void readingOnTheLimitIsAllowed() {
        monitor.setThreshold(BOILER, new Threshold(50.0, 70.0, Unit.CELSIUS));

        reading("esp32-boiler,temperature,70,C");
        reading("esp32-boiler,temperature,50,C");

        assertTrue(subjects.isEmpty());
    }

    @Test
    public void convertsUnitsBeforeChecking() {
        // limit set in Fahrenheit, readings sent in Celsius. 160 F is about 71.1 C
        monitor.setThreshold(BOILER, new Threshold(null, 160.0, Unit.FAHRENHEIT));

        reading("esp32-boiler,temperature,70,C");
        assertTrue(subjects.isEmpty());

        reading("esp32-boiler,temperature,72,C");
        assertEquals(1, subjects.size());
    }

    @Test
    public void onlyChecksTheSensorWithLimits() {
        monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));

        reading("arduino-pump,pressure,99,bar");

        assertTrue(subjects.isEmpty());
    }

    @Test
    public void clearingLimitsStopsNotifications() {
        monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));
        monitor.setThreshold(BOILER, null);

        reading("esp32-boiler,temperature,90,C");

        assertTrue(subjects.isEmpty());
        assertNull(monitor.getThreshold(BOILER));
    }

    @Test
    public void sendsToEveryNotifier() {
        List<String> second = new ArrayList<String>();
        monitor.addNotifier((subject, message) -> second.add(subject));
        monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));

        reading("esp32-boiler,temperature,75,C");

        assertEquals(1, subjects.size());
        assertEquals(1, second.size());
    }
}
