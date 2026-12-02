# Sensor Dashboard

A Java 8 application for Agile Software Design 3 that takes in data from
IoT sensors (such as ESP32 and Arduino devices) and graphs it.

## How to run

1. Run `SensorDashboardApp` (Run As > Java Application).
2. Run `network/TestSensorSender` to send test readings, or use the ESP32 sketch in `device-examples/`.
3. To get alerts, choose a sensor, type a low and/or high limit and click Set limits.
   A notification pops up when a reading goes outside the limits.

