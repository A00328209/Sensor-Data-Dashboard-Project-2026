package com.sensordashboard.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;
import com.sensordashboard.model.Unit;

/*
 * Makes sure emails go out when a reading breaks the limits. Uses a fake
 * email server so nothing real gets sent
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class EmailNotifierTest {

    private static final String BOILER = "esp32-boiler / temperature";

    @Test
    public void emailsWhenLimitIsBrokenAndWhenBackToNormal() throws Exception {
        try (FakeSmtpServer server = new FakeSmtpServer(2)) {
            ThresholdMonitor monitor = monitorEmailing(server);
            monitor.setThreshold(BOILER, new Threshold(null, 70.0, Unit.CELSIUS));

            monitor.check(SensorReading.parse("esp32-boiler,temperature,65,C"));
            monitor.check(SensorReading.parse("esp32-boiler,temperature,75,C"));
            monitor.check(SensorReading.parse("esp32-boiler,temperature,76,C")); // still too hot, no new email
            monitor.check(SensorReading.parse("esp32-boiler,temperature,60,C"));

            assertTrue("Expected two emails", server.waitForEmails(10));
            Thread.sleep(300); // give any extra emails time to arrive
            List<String> emails = server.getEmails();
            assertEquals(2, emails.size());

            assertEquals("Sensor Dashboard: Sensor alert", FakeSmtpServer.subject(emails.get(0)));
            String alert = FakeSmtpServer.body(emails.get(0));
            assertTrue(alert, alert.startsWith(BOILER + " is 75.00 C, above the high limit of 70.00 °C"));
            assertTrue(alert, alert.contains("Time: "));

            assertEquals("Sensor Dashboard: Sensor back to normal", FakeSmtpServer.subject(emails.get(1)));
            assertTrue(FakeSmtpServer.body(emails.get(1)).startsWith(BOILER + " is back within limits at 60.00 C"));
        }
    }

    @Test
    public void emailsWhenBelowLowLimit() throws Exception {
        try (FakeSmtpServer server = new FakeSmtpServer(1)) {
            ThresholdMonitor monitor = monitorEmailing(server);
            monitor.setThreshold("arduino-pump / pressure", new Threshold(2.0, null, Unit.BAR));

            monitor.check(SensorReading.parse("arduino-pump,pressure,1.5,bar"));

            assertTrue(server.waitForEmails(10));
            String body = FakeSmtpServer.body(server.getEmails().get(0));
            assertTrue(body, body.contains("below the low limit of 2.00 bar"));
        }
    }

    @Test
    public void noEmailWhenReadingsStayWithinLimits() throws Exception {
        try (FakeSmtpServer server = new FakeSmtpServer(1)) {
            ThresholdMonitor monitor = monitorEmailing(server);
            monitor.setThreshold(BOILER, new Threshold(50.0, 70.0, Unit.CELSIUS));

            monitor.check(SensorReading.parse("esp32-boiler,temperature,55,C"));
            monitor.check(SensorReading.parse("esp32-boiler,temperature,69,C"));

            assertFalse("No email should be sent", server.waitForEmails(1));
        }
    }

    @Test
    public void keepsRunningWhenEmailServerIsDown() throws Exception {
        FakeSmtpServer server = new FakeSmtpServer(1);
        EmailNotifier notifier = new EmailNotifier(
                server.settings("", "", Collections.singletonList("bob@example.test")));
        server.close();

        // should just print an error, not throw
        notifier.send("Sensor alert", "Boiler is too hot");
        Thread.sleep(500);
    }

    private static ThresholdMonitor monitorEmailing(FakeSmtpServer server) throws IOException {
        ThresholdMonitor monitor = new ThresholdMonitor();
        monitor.addNotifier(new EmailNotifier(
                server.settings("", "", Collections.singletonList("bob@example.test"))));
        return monitor;
    }
}
