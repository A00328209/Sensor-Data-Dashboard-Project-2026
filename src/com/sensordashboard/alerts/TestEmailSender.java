package com.sensordashboard.alerts;

import java.io.File;

/*
 * Sends a single test email using email.properties, so you can check the
 * mail settings work before starting the dashboard
 *
 * Run it as a Java Application
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class TestEmailSender {

    public static void main(String[] args) throws Exception {
        EmailSettings settings = EmailSettings.load(new File(EmailSettings.FILE_NAME));
        if (settings == null) {
            System.out.println("No " + EmailSettings.FILE_NAME + " found. Copy email.properties.example "
                    + "to email.properties and fill it in.");
            return;
        }

        System.out.println("Sending a test email through " + settings);
        new SmtpClient(settings).send("Sensor Dashboard: Test email",
                "This is a test email from Sensor Dashboard.\n\n"
                + "If you can read this, email notifications are set up correctly.");
        System.out.println("Test email sent.");
    }
}
