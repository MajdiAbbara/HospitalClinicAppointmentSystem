package com.hospital.app;

import com.hospital.ui.WebUiServer;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

public class WebUiMain {

    private static final int PORT = 8085;

    public static void main(String[] args) throws IOException {
        WebUiServer server = new WebUiServer(PORT);
        server.start();

        String url = "http://localhost:" + PORT;
        System.out.println("Hospital Appointment Web UI running at: " + url);
        System.out.println("Press Ctrl+C to stop the server.");

        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try {
                Desktop.getDesktop().browse(URI.create(url));
            } catch (Exception ignored) {
                // Headless or browser launch unavailable; URL is already printed above.
            }
        }
    }
}
