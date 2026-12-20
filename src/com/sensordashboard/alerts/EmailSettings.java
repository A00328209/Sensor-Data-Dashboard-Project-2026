package com.sensordashboard.alerts;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/*
 * Email server settings, loaded from email.properties in the project folder
 *
 * email.properties has the password in it so it's kept out of git. To set it
 * up, copy email.properties.example, rename it to email.properties and fill it in
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class EmailSettings {

    public static final String FILE_NAME = "email.properties";

    // type of encryption used for the mail server connection
    public enum Security {
        SSL,      // encrypted from the start, normally port 465
        STARTTLS, // starts plain then switches to encrypted, normally port 587
        NONE      // not encrypted, only for a test server on this computer
    }

    private final boolean enabled;
    private final String host;
    private final int port;
    private final Security security;
    private final String username;
    private final String password;
    private final String from;
    private final List<String> to;

    public EmailSettings(boolean enabled, String host, int port, Security security,
            String username, String password, String from, List<String> to) {
        if (host == null || host.isEmpty()) {
            throw new IllegalArgumentException("email.host is missing");
        }
        if (from == null || from.isEmpty()) {
            throw new IllegalArgumentException("email.from is missing");
        }
        if (to == null || to.isEmpty()) {
            throw new IllegalArgumentException("email.to is missing");
        }
        this.enabled = enabled;
        this.host = host;
        this.port = port;
        this.security = security;
        this.username = username;
        this.password = password;
        this.from = from;
        this.to = to;
    }

    // Loads the settings file. If there isn't one this returns null and the
    // dashboard just runs without email
    public static EmailSettings load(File file) throws IOException {
        if (!file.exists()) {
            return null;
        }
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
        }

        Security security;
        try {
            security = Security.valueOf(get(props, "email.security", "STARTTLS").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("email.security must be SSL, STARTTLS or NONE");
        }

        int defaultPort = security == Security.SSL ? 465 : security == Security.STARTTLS ? 587 : 25;
        int port;
        try {
            port = Integer.parseInt(get(props, "email.port", String.valueOf(defaultPort)));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("email.port is not a number");
        }

        String username = get(props, "email.username", "");
        String from = get(props, "email.from", username);

        List<String> to = new ArrayList<String>();
        for (String address : get(props, "email.to", "").split(",")) {
            if (!address.trim().isEmpty()) {
                to.add(address.trim());
            }
        }

        return new EmailSettings(
                Boolean.parseBoolean(get(props, "email.enabled", "true")),
                get(props, "email.host", ""),
                port,
                security,
                username,
                get(props, "email.password", ""),
                from,
                to);
    }

    private static String get(Properties props, String name, String defaultValue) {
        String value = props.getProperty(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public Security getSecurity() {
        return security;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean needsLogin() {
        return username != null && !username.isEmpty();
    }

    public String getFrom() {
        return from;
    }

    public List<String> getTo() {
        return to;
    }

    @Override
    public String toString() {
        return host + ":" + port + " (" + security + "), sending to " + to;
    }
}
