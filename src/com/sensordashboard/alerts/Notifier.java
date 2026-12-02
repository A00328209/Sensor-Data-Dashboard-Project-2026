package com.sensordashboard.alerts;

/*
 * Something that can tell the user about an alert
 *
 * Right now alerts are shown in the dashboard window and printed to the
 * console. An email notifier can be added later by writing another class
 * that implements this, without changing the ThresholdMonitor
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public interface Notifier {

    void send(String subject, String message);
}
