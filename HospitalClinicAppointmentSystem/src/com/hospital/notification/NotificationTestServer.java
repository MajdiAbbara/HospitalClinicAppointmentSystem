package com.hospital.notification;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

public class NotificationTestServer {

    public static HttpServer start() throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        AtomicInteger requests = new AtomicInteger(0);

        server.createContext("/notifications", exchange -> {

            int attempt = requests.incrementAndGet();

            byte[] response;

            if (attempt < 3) {
                response = "Temporary server error".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(503, response.length);
            } else {
                response = "Notification received".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, response.length);
            }

            exchange.getResponseBody().write(response);
            exchange.close();

            System.out.println("Server request number: " + attempt);
        });

        server.start();
        System.out.println("Test server started on port 8080.");

        return server;
    }
}
