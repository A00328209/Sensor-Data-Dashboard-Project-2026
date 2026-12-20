package com.sensordashboard.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/*
 * Tests reading the lines that devices send, DEVICE,SENSOR,VALUE,UNIT
 *
 * The NaN and Infinity tests were added for a bug: Java's parseDouble
 * accepts "NaN" and "Infinity", so a broken sensor could send them and they
 * got through. NaN never breaks a limit (any comparison with NaN is false)
 * and one NaN in the latest 60 readings stopped the graph drawing properly
 *
 * Jira: SDD-1 - Take in sensor data
 */
public class SensorReadingTest {

    @Test
    public void parsesAValidLine() {
        SensorReading reading = SensorReading.parse("esp32-boiler,temperature,65.2,C");

        assertEquals("esp32-boiler", reading.getDeviceName());
        assertEquals("temperature", reading.getSensorName());
        assertEquals(65.2, reading.getValue(), 0.0001);
        assertEquals("C", reading.getUnit());
        assertEquals("esp32-boiler / temperature", reading.getSensorKey());
    }

    @Test
    public void ignoresSpacesAroundValues() {
        SensorReading reading = SensorReading.parse("  esp32-boiler , temperature , 65.2 , C  ");

        assertEquals("esp32-boiler / temperature", reading.getSensorKey());
        assertEquals(65.2, reading.getValue(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsWrongNumberOfParts() {
        SensorReading.parse("esp32-boiler,temperature,65.2");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsValueThatIsNotANumber() {
        SensorReading.parse("esp32-boiler,temperature,hot,C");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNaN() {
        SensorReading.parse("esp32-boiler,temperature,NaN,C");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInfinity() {
        SensorReading.parse("esp32-boiler,temperature,Infinity,C");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNumberTooBigForADouble() {
        // parseDouble turns this into Infinity instead of failing
        SensorReading.parse("esp32-boiler,temperature,1e400,C");
    }
}
