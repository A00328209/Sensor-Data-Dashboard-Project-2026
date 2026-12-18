package com.sensordashboard.alerts;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * Emails the user when a reading goes outside the limits they set, and again
 * when it comes back within them
 *
 * Sending an email can take a few seconds, so emails are sent one at a time
 * on their own thread. This way the sensors and the graph are never held up
 * waiting for the email server. If an email fails the error is printed and
 * the dashboard keeps running
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class EmailNotifier implements Notifier {

    private final EmailSettings settings;
    private final ExecutorService sender = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "email-sender");
        thread.setDaemon(true); // do not keep the program open after the window closes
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
