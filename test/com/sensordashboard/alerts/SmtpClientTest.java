package com.sensordashboard.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/*
 * Checks the SmtpClient talks to an email server correctly, using a pretend
 * server so no real emails are sent
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class SmtpClientTest {

    private FakeSmtpServer server;

    @Before
    public void startServer() throws IOException {
        server = new FakeSmtpServer(1);
    }

    @After
    public void stopServer() throws IOException {
        server.close();
    }

    @Test
    public void sendsEmailWithSubjectAndBody() throws Exception {
        EmailSettings settings = server.settings("", "", Collections.singletonList("bob@example.test"));

        new SmtpClient(settings).send("Sensor alert", "Boiler is too hot");

        assertTrue(server.waitForEmails(5));
        String email = server.getEmails().get(0);
        assertEquals("Sensor alert", FakeSmtpServer.subject(email));
        assertEquals("Boiler is too hot", FakeSmtpServer.body(email));
        assertTrue(email.contains("To: bob@example.test\r\n"));
        assertTrue(email.contains("From: Sensor Dashboard <dashboard@example.test>\r\n"));
    }

    @Test
    public void sendsCommandsInTheRightOrder() throws Exception {
        EmailSettings settings = server.settings("", "", Collections.singletonList("bob@example.test"));

        new SmtpClient(settings).send("Subject", "Body");

        List<String> lines = server.getLines();
        assertEquals("EHLO sensor-dashboard", lines.get(0));
        assertEquals("MAIL FROM:<dashboard@example.test>", lines.get(1));
        assertEquals("RCPT TO:<bob@example.test>", lines.get(2));
        assertEquals("DATA", lines.get(3));
        assertEquals("QUIT", lines.get(lines.size() - 1));
    }

    @Test
    public void logsInWhenUsernameIsSet() throws Exception {
        EmailSettings settings = server.settings("bob", "secret", Collections.singletonList("bob@example.test"));

        new SmtpClient(settings).send("Subject", "Body");

        List<String> lines = server.getLines();
        assertEquals("AUTH LOGIN", lines.get(1));
        assertEquals("Ym9i", lines.get(2)); // "bob" in base64
        assertEquals("c2VjcmV0", lines.get(3)); // "secret" in base64
    }

    @Test
    public void doesNotLogInWithoutUsername() throws Exception {
        EmailSettings settings = server.settings("", "", Collections.singletonList("bob@example.test"));

        new SmtpClient(settings).send("Subject", "Body");

        assertFalse(server.getLines().contains("AUTH LOGIN"));
    }

    @Test
    public void sendsToEveryRecipient() throws Exception {
        EmailSettings settings = server.settings("", "",
                Arrays.asList("bob@example.test", "alice@example.test"));

        new SmtpClient(settings).send("Subject", "Body");

        List<String> lines = server.getLines();
        assertTrue(lines.contains("RCPT TO:<bob@example.test>"));
        assertTrue(lines.contains("RCPT TO:<alice@example.test>"));
        assertTrue(server.getEmails().get(0).contains("To: bob@example.test, alice@example.test\r\n"));
    }

    @Test
    public void keepsSymbolsLikeDegrees() throws Exception {
        EmailSettings settings = server.settings("", "", Collections.singletonList("bob@example.test"));

        new SmtpClient(settings).send("Sensor alert °C", "High limit of 70.00 °C");

        String email = server.getEmails().get(0);
        assertEquals("Sensor alert °C", FakeSmtpServer.subject(email));
        assertEquals("High limit of 70.00 °C", FakeSmtpServer.body(email));
    }

    @Test
    public void throwsWhenServerRejectsEmail() throws Exception {
        server.failOn("RCPT");
        EmailSettings settings = server.settings("", "", Collections.singletonList("bob@example.test"));

        try {
            new SmtpClient(settings).send("Subject", "Body");
            fail("Expected an IOException");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("550"));
        }
        assertTrue(server.getEmails().isEmpty());
    }

    @Test(expected = IOException.class)
    public void throwsWhenServerIsNotRunning() throws Exception {
        EmailSettings settings = server.settings("", "", Collections.singletonList("bob@example.test"));
        server.close();

        new SmtpClient(settings).send("Subject", "Body");
    }
}
