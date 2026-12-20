package com.sensordashboard.alerts;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/*
 * A pretend email server for the tests. It answers like a real SMTP server,
 * remembers every line the dashboard sends and keeps each email it receives,
 * so the tests can check them without sending real emails
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class FakeSmtpServer implements AutoCloseable {

    private final ServerSocket serverSocket;
    private final List<String> lines = Collections.synchronizedList(new ArrayList<String>());
    private final List<String> emails = Collections.synchronizedList(new ArrayList<String>());
    private final CountDownLatch emailsLatch;
    private volatile String failOn; // a command to reject, e.g. "RCPT", or null

    public FakeSmtpServer(int expectedEmails) throws IOException {
        serverSocket = new ServerSocket(0); // any free port
        emailsLatch = new CountDownLatch(expectedEmails);
        Thread thread = new Thread(this::acceptLoop, "fake-smtp");
        thread.setDaemon(true);
        thread.start();
    }

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    // Makes the server reply with an error when it gets this command
    public void failOn(String command) {
        failOn = command;
    }

    public List<String> getLines() {
        synchronized (lines) {
            return new ArrayList<String>(lines);
        }
    }

    public List<String> getEmails() {
        synchronized (emails) {
            return new ArrayList<String>(emails);
        }
    }

    public boolean waitForEmails(long seconds) throws InterruptedException {
        return emailsLatch.await(seconds, TimeUnit.SECONDS);
    }

    // Settings that point at this server, with no encryption
    public EmailSettings settings(String username, String password, List<String> to) {
        return new EmailSettings(true, "localhost", getPort(), EmailSettings.Security.NONE,
                username, password, "dashboard@example.test", to);
    }

    private void acceptLoop() {
        while (!serverSocket.isClosed()) {
            try (Socket socket = serverSocket.accept()) {
                handle(socket);
            } catch (IOException e) {
                // closed, or the client hung up
            }
        }
    }

    private void handle(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
        OutputStream out = socket.getOutputStream();
        reply(out, "220 fake.example.test ready");

        boolean readingData = false;
        int authStep = 0;
        StringBuilder email = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            lines.add(line);

            if (readingData) {
                if (line.equals(".")) {
                    readingData = false;
                    emails.add(email.toString());
                    email.setLength(0);
                    reply(out, "250 queued");
                    emailsLatch.countDown();
                } else {
                    email.append(line).append("\r\n");
                }
                continue;
            }

            String upper = line.toUpperCase();
            if (failOn != null && upper.startsWith(failOn)) {
                reply(out, "550 rejected by test");
            } else if (authStep == 1) {
                authStep = 2;
                reply(out, "334 UGFzc3dvcmQ6"); // asks for the password
            } else if (authStep == 2) {
                authStep = 0;
                reply(out, "235 logged in");
            } else if (upper.startsWith("EHLO")) {
                reply(out, "250-fake.example.test\r\n250 AUTH LOGIN");
            } else if (upper.equals("AUTH LOGIN")) {
                authStep = 1;
                reply(out, "334 VXNlcm5hbWU6"); // asks for the username
            } else if (upper.startsWith("MAIL FROM") || upper.startsWith("RCPT TO")) {
                reply(out, "250 ok");
            } else if (upper.equals("DATA")) {
                readingData = true;
                reply(out, "354 send the email");
            } else if (upper.equals("QUIT")) {
                reply(out, "221 bye");
                return;
            } else {
                reply(out, "502 unknown command");
            }
        }
    }

    private static void reply(OutputStream out, String text) throws IOException {
        out.write((text + "\r\n").getBytes(StandardCharsets.US_ASCII));
        out.flush();
    }

    // Decodes the base64 body of an email the server received
    public static String body(String email) {
        String encoded = email.substring(email.indexOf("\r\n\r\n") + 4).replace("\r\n", "");
        return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
    }

    // Decodes the subject header of an email the server received
    public static String subject(String email) {
        for (String header : email.split("\r\n")) {
            if (header.startsWith("Subject: =?UTF-8?B?")) {
                String encoded = header.substring("Subject: =?UTF-8?B?".length(), header.length() - 2);
                return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    @Override
    public void close() throws IOException {
        serverSocket.close();
    }
}
