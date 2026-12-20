package com.sensordashboard.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/*
 * Tests the limits for one sensor
 *
 * The NaN and Infinity tests were added for the same bug as in
 * SensorReadingTest: typing "NaN" as a limit was accepted, and because
 * nothing is ever less or more than NaN the limit silently did nothing
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class ThresholdTest {

    private static SensorReading reading(double celsius) {
        return SensorReading.parse("esp32-boiler,temperature," + celsius + ",C");
    }

    @Test
    public void readingInsideLimitsIsNotOutside() {
        Threshold threshold = new Threshold(60.0, 70.0, Unit.CELSIUS);

        assertFalse(threshold.isOutside(reading(65)));
    }

    @Test
    public void readingAboveOrBelowIsOutside() {
        Threshold threshold = new Threshold(60.0, 70.0, Unit.CELSIUS);

        assertTrue(threshold.isAbove(reading(71)));
        assertTrue(threshold.isBelow(reading(59)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsLowAboveHigh() {
        new Threshold(70.0, 60.0, Unit.CELSIUS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNaNLimit() {
        new Threshold(Double.NaN, 70.0, Unit.CELSIUS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInfiniteLimit() {
        new Threshold(null, Double.POSITIVE_INFINITY, Unit.CELSIUS);
    }
}
