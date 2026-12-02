package com.sensordashboard.alerts;

/*
 * Prints alerts to the console, useful for testing and keeping a log
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class ConsoleNotifier implements Notifier {

    @Override
    public void send(String subject, String message) {
        System.out.println("[" + subject + "] " + message);
    }
}
