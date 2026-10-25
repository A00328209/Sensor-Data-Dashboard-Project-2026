# Sensor Dashboard

A Java 8 application for Agile Software Design 3 that takes in data from
IoT sensors (such as ESP32 and Arduino devices) and graphs it.

Work is planned in Jira (project key `SDD`); commit messages start with the Jira story key.

## SDD-1 Take in sensor data

Devices connect to the dashboard on port 5050 and send one reading per line:

```
DEVICE,SENSOR,VALUE,UNIT
esp32-boiler,temperature,65.2,C
```

Readings are stored in memory and printed to the console. Bad lines are ignored.

## SDD-2 Display sensor data on a graph

Choose a sensor and a unit, and the latest 60 readings are drawn as a line graph
that updates every second. Units: °C / °F for temperature, bar / psi for pressure.

## How to run

1. Run `SensorDashboardApp` (Run As > Java Application).
2. Run `network/TestSensorSender` to send test readings, or use the ESP32 sketch in `device-examples/`.

## Project structure

```
src/com/sensordashboard/
  SensorDashboardApp.java     starts the server and the window
  model/SensorReading.java    one reading, and parsing a line of text
  model/Unit.java             C/F and bar/psi conversion
  data/SensorDataStore.java   keeps the readings in memory
  network/SensorServer.java   receives readings from devices on port 5050
  network/TestSensorSender.java  pretends to be an ESP32 and an Arduino
  ui/GraphWindow.java         sensor and unit drop-downs
  ui/GraphPanel.java          draws the line graph
```
