package com.sensordashboard.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/*
 * Tests that email.properties gets read properly, including the defaults and
 * what happens when settings are missing
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class EmailSettingsTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private File writeSettings(String... lines) throws IOException {
        File file = folder.newFile("email.properties");
        Files.write(file.toPath(), Arrays.asList(lines), StandardCharsets.UTF_8);
        return file;
    }

    @Test
    public void readsAllSettings() throws IOException {
        File file = writeSettings(
                "email.enabled=true",
                "email.host=smtp.example.test",
                "email.security=SSL",
                "email.port=2465",
                "email.username=bob@example.test",
                "email.password=secret",
                "email.from=dashboard@example.test",
                "email.to=bob@example.test");

        EmailSettings settings = EmailSettings.load(file);

        assertTrue(settings.isEnabled());
        assertEquals("smtp.example.test", settings.getHost());
        assertEquals(EmailSettings.Security.SSL, settings.getSecurity());
        assertEquals(2465, settings.getPort());
        assertEquals("bob@example.test", settings.getUsername());
        assertEquals("secret", settings.getPassword());
        assertEquals("dashboard@example.test", settings.getFrom());
        assertEquals(Arrays.asList("bob@example.test"), settings.getTo());
        assertTrue(settings.needsLogin());
    }

    @Test
    public void returnsNullWhenThereIsNoFile() throws IOException {
        assertNull(EmailSettings.load(new File(folder.getRoot(), "missing.properties")));
    }

    @Test
    public void usesStartTlsOnPort587ByDefault() throws IOException {
        File file = writeSettings("email.host=smtp.example.test", "email.username=bob@example.test",
                "email.to=bob@example.test");

        EmailSettings settings = EmailSettings.load(file);

        assertEquals(EmailSettings.Security.STARTTLS, settings.getSecurity());
        assertEquals(587, settings.getPort());
        assertTrue(settings.isEnabled());
    }

    @Test
    public void usesPort465ForSsl() throws IOException {
        File file = writeSettings("email.host=smtp.example.test", "email.security=ssl",
                "email.from=a@example.test", "email.to=bob@example.test");

        assertEquals(465, EmailSettings.load(file).getPort());
    }

    @Test
    public void sendsFromUsernameWhenFromIsEmpty() throws IOException {
        File file = writeSettings("email.host=smtp.example.test", "email.username=bob@example.test",
                "email.from=", "email.to=alice@example.test");

        assertEquals("bob@example.test", EmailSettings.load(file).getFrom());
    }

    @Test
    public void splitsRecipientsOnCommas() throws IOException {
        File file = writeSettings("email.host=smtp.example.test", "email.from=a@example.test",
                "email.to= bob@example.test , alice@example.test,,");

        assertEquals(Arrays.asList("bob@example.test", "alice@example.test"), EmailSettings.load(file).getTo());
    }

    @Test
    public void canBeTurnedOff() throws IOException {
        File file = writeSettings("email.enabled=false", "email.host=smtp.example.test",
                "email.from=a@example.test", "email.to=bob@example.test");

        assertFalse(EmailSettings.load(file).isEnabled());
    }

    @Test
    public void noLoginWithoutUsername() throws IOException {
        File file = writeSettings("email.host=localhost", "email.security=NONE",
                "email.from=a@example.test", "email.to=bob@example.test");

        EmailSettings settings = EmailSettings.load(file);

        assertFalse(settings.needsLogin());
        assertEquals(25, settings.getPort());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnknownSecurity() throws IOException {
        EmailSettings.load(writeSettings("email.host=smtp.example.test", "email.security=TLS2",
                "email.from=a@example.test", "email.to=bob@example.test"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsPortThatIsNotANumber() throws IOException {
        EmailSettings.load(writeSettings("email.host=smtp.example.test", "email.port=abc",
                "email.from=a@example.test", "email.to=bob@example.test"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingHost() throws IOException {
        EmailSettings.load(writeSettings("email.from=a@example.test", "email.to=bob@example.test"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingRecipient() throws IOException {
        EmailSettings.load(writeSettings("email.host=smtp.example.test", "email.from=a@example.test"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingSender() throws IOException {
        EmailSettings.load(writeSettings("email.host=smtp.example.test", "email.to=bob@example.test"));
    }
}
