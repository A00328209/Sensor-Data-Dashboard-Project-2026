# Sensor Dashboard

A Java 8 application for Agile Software Design 3 that takes in data from
IoT sensors (such as ESP32 and Arduino devices) and graphs it.

## Inspiration: ifm moneo configure

This project is intended to imitate ifm's moneo configure software, a Windows
tool for finding IO-Link sensors on a network, setting their parameters and
showing their live values on dashboards. Sensor Dashboard copies the parts of
that idea that fit a small Java project:

| moneo configure | Sensor Dashboard |
| --- | --- |
| Finds the IO-Link devices connected to the network | New sensors appear in the Sensor list as soon as they send a reading over WiFi |
| Shows live values and a short trend history on a dashboard | Draws a live graph of the latest 60 readings for the chosen sensor |
| Reads and writes sensor parameters, such as switch points | Low and high limits for each sensor, with an alert when a reading goes outside them |

It does not talk to real IO-Link masters or IODD files. Devices send simple
text readings instead. This is a student project and is not connected to or
endorsed by ifm.

## How to run

1. Run `SensorDashboardApp` (Run As > Java Application).
2. Run `network/TestSensorSender` to send test readings, or use the ESP32 sketch in `device-examples/`.
3. To get alerts, choose a sensor, type a low and/or high limit and click Set limits.
   A notification pops up when a reading goes outside the limits.

