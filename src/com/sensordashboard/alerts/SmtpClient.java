package com.sensordashboard.alerts;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/*
 * Sends an email through an SMTP email server, such as Gmail or Outlook
 *
 * This talks to the server directly with a socket, the same way the
 * dashboard talks to the sensors, so no extra libraries are needed
 *
 * Jira: SDD-5 - Set up email server for notifications
 */
public class SmtpClient {

    private static final int TIMEOUT_MS = 15000;

    private final EmailSettings settings;
    private Socket socket;
    private BufferedReader in;
    private OutputStream out;

    public SmtpClient(EmailSettings settings) {
        this.settings = settings;
    }

    public void send(String subject, String body) throws IOException {
        try {
            connect();
            expect(220);
            hello();

            if (settings.getSecurity() == EmailSettings.Security.STARTTLS) {
                command("STARTTLS", 220);
                upgradeToTls();
                hello(); // the server must be greeted again once encrypted
            }

            if (settings.needsLogin()) {
                command("AUTH LOGIN", 334);
                command(base64(settings.getUsername()), 334);
                command(base64(settings.getPassword()), 235);
            }

            command("MAIL FROM:<" + settings.getFrom() + ">", 250);
            for (String address : settings.getTo()) {
                command("RCPT TO:<" + address + ">", 250);
            }
            command("DATA", 354);
            write(buildMessage(subject, body));
            command(".", 250);
            command("QUIT", 221);
        } finally {
            if (socket != null) {
                socket.close();
            }
        }
    }

    private void connect() throws IOException {
        if (settings.getSecurity() == EmailSettings.Security.SSL) {
            socket = SSLSocketFactory.getDefault().createSocket();
        } else {
            socket = new Socket();
        }
        socket.connect(new InetSocketAddress(settings.getHost(), settings.getPort()), TIMEOUT_MS);
        socket.setSoTimeout(TIMEOUT_MS);
        openStreams();
    }

    // Wraps the plain connection in an encrypted one after STARTTLS
    private void upgradeToTls() throws IOException {
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        SSLSocket tls = (SSLSocket) factory.createSocket(socket, settings.getHost(), settings.getPort(), true);
        tls.startHandshake();
        socket = tls;
        openStreams();
    }

    private void openStreams() throws IOException {
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
        out = socket.getOutputStream();
    }

    private void hello() throws IOException {
        command("EHLO sensor-dashboard", 250);
    }

    private void command(String line, int expectedCode) throws IOException {
        write(line + "\r\n");
        expect(expectedCode);
    }

    private void write(String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
        out.flush();
    }

    // Reads the server's reply. A reply can be several lines like "250-..."
    // and the last line has a space after the code, like "250 OK"
    private void expect(int expectedCode) throws IOException {
        String line;
        StringBuilder reply = new StringBuilder();
        do {
            line = in.readLine();
            if (line == null) {
                throw new IOException("Email server closed the connection");
            }
            reply.append(line).append(' ');
        } while (line.length() > 3 && line.charAt(3) == '-');

        int code;
        try {
            code = Integer.parseInt(line.substring(0, 3));
        } catch (RuntimeException e) {
            throw new IOException("Unexpected reply from email server: " + reply);
        }
        if (code != expectedCode) {
            throw new IOException("Email server error: " + reply.toString().trim());
        }
    }

    // The body is sent in base64 so symbols like ° arrive correctly
    private String buildMessage(String subject, String body) {
        String date = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss Z", Locale.ENGLISH).format(new Date());
        String encodedBody = Base64.getMimeEncoder().encodeToString(
                body.replace("\r\n", "\n").replace("\n", "\r\n").getBytes(StandardCharsets.UTF_8));

        return "Date: " + date + "\r\n"
                + "From: Sensor Dashboard <" + settings.getFrom() + ">\r\n"
                + "To: " + String.join(", ", settings.getTo()) + "\r\n"
                + "Subject: =?UTF-8?B?" + base64(subject) + "?=\r\n"
                + "MIME-Version: 1.0\r\n"
                + "Content-Type: text/plain; charset=UTF-8\r\n"
                + "Content-Transfer-Encoding: base64\r\n"
                + "\r\n"
                + encodedBody + "\r\n";
    }

    private static String base64(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }
}
