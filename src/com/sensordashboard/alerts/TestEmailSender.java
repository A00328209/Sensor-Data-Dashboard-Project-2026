package com.sensordashboard.alerts;

import java.io.File;

/*
 * Sends one test email using the settings in email.properties, to check the
 * email server is set up correctly before running the dashboard
 *
 * Run this class as a Java Application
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
