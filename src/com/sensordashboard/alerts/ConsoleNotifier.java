package com.sensordashboard.alerts;

/*
 * Just prints alerts to the console. Handy when testing, and it doubles as a log
 *
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class ConsoleNotifier implements Notifier {

    @Override
    public void send(String subject, String message) {
        System.out.println("[" + subject + "] " + message);
    }
}
