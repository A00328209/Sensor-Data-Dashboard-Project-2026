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
| Sends notifications when a value goes out of range | Emails the user when a reading breaks a limit and when it comes back |
| Sends notifications when a value goes out of range | Emails the user when a reading breaks a limit and when it comes back |

It does not talk to real IO-Link masters or IODD files. Devices send simple
text readings instead. This is a student project and is not connected to or
endorsed by ifm.

## Dashboard layout

The dashboard is one page, styled like a moneo dashboard so it is easy to
pick up for anyone who has used ifm software:

- A header bar with an orange line underneath, and the light / dark mode switch
- A trend graph of the latest 60 readings, with the limits as dashed red lines
- A current value tile with the latest reading in large numbers
- A gauge with the range between the limits in green and outside them in red
- A traffic light status: green within the limits, amber close to a limit,
  red outside a limit

## How to run

1. Run `SensorDashboardApp` (Run As > Java Application).
2. Run `network/TestSensorSender` to send test readings, or use the ESP32 sketch in `device-examples/`.
3. To get alerts, choose a sensor, type a low and/or high limit and click Set limits.
   A notification pops up when a reading goes outside the limits.


## Email notifications

The dashboard can email you when a reading goes outside the limits you set,
and again when it comes back within them.

1. Copy `email.properties.example` to `email.properties` in the project folder.
2. Fill in your email server, login and the address to send notifications to.
   For Gmail, use an [app password](https://myaccount.google.com/apppasswords),
   not your normal password.
3. Run `alerts/TestEmailSender` to check a test email arrives.
4. Run `SensorDashboardApp`. The console says whether email notifications are on.

`email.properties` holds your password, so it is ignored by git. Without it the
dashboard still runs and shows alerts in the window as before.

## Tests

The `test` folder has JUnit 4 tests for the limits and the email
notifications. They use a pretend email server, so no real emails are sent.
In Eclipse, right click the `test` folder and choose Run As > JUnit Test.
