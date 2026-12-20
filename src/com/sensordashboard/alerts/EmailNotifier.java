package com.sensordashboard.alerts;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * Sends an email when a reading goes outside the limits, and another one
 * when it's back to normal
 *
 * Emails can take a few seconds to send so they go out one at a time on a
 * separate thread, otherwise the graph and the sensors would freeze while
 * waiting on the mail server. If sending fails we just print the error and
 * carry on
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class EmailNotifier implements Notifier {

    private final EmailSettings settings;
    private final ExecutorService sender = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "email-sender");
        thread.setDaemon(true); // so this thread doesn't stop the program closing
        return thread;
    });

    public EmailNotifier(EmailSettings settings) {
        this.settings = settings;
    }

    @Override
    public void send(String subject, String message) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        sender.submit(() -> sendNow(subject, message, time));
    }

    private void sendNow(String subject, String message, String time) {
        String body = message + "\n\n"
                + "Time: " + time + "\n\n"
                + "This email was sent by Sensor Dashboard because of the limits set for this sensor.";
        try {
            new SmtpClient(settings).send("Sensor Dashboard: " + subject, body);
            System.out.println("Email sent to " + settings.getTo() + ": " + subject);
        } catch (IOException e) {
            System.err.println("Could not send email: " + e.getMessage());
        }
    }
}
