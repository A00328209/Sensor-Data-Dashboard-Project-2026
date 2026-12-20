package com.sensordashboard.alerts;

/*
 * Anything that can let the user know about an alert
 *
 * Right now alerts go to the window, the console and (if it's set up) email.
 * Each of those implements this interface, so adding a new one doesn't mean
 * changing the ThresholdMonitor
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 * Jira: SDD-5 - Set up email server for notifications
 */
public interface Notifier {

    void send(String subject, String message);
}
