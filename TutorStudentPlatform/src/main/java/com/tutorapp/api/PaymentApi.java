package com.tutorapp.api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

public class PaymentApi {
    private final String baseUrl;
    private final HttpClient client = HttpClient.newHttpClient();

    public PaymentApi(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getPaymentsJson(int tutorId) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/payments?tutorId=" + tutorId))
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    public String updatePaymentStatus(int paymentId, String status) throws Exception {
        String body = "paymentId=" + paymentId + "&status=" + URLEncoder.encode(status, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/payment-status"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }
}