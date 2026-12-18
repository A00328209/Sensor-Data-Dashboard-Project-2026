package com.sensordashboard.alerts;

/*
 * Something that can tell the user about an alert
 *
 * Alerts are shown in the dashboard window, printed to the console and,
 * if it is set up, emailed by the EmailNotifier. Each one is a class that
 * implements this, so the ThresholdMonitor does not need to change
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 * Jira: SDD-5 - Set up email server for notifications
 */
public interface Notifier {

    void send(String subject, String message);
}
