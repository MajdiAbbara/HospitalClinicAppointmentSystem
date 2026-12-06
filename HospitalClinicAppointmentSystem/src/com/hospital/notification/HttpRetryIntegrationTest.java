package com.hospital.notification;

import com.sun.net.httpserver.HttpServer;

public class HttpRetryIntegrationTest {

    public static void main(String[] args) throws Exception {

        HttpServer server = NotificationTestServer.start();

        try {
            NotificationGateway httpGateway =
                    new HttpNotificationGateway(
                            "http://localhost:8080/notifications"
                    );

            NotificationGateway retryGateway =
                    new RetryingNotificationGateway(httpGateway, 3);

            retryGateway.send("Appointment booked successfully.");

            System.out.println("HTTP Retry integration test completed.");

        } finally {
            server.stop(0);
        }
    }
}
