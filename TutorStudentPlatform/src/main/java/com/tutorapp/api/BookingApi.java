package com.tutorapp.api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

public class BookingApi {
    private final String baseUrl;
    private final HttpClient client = HttpClient.newHttpClient();

    public BookingApi(String baseUrl) { this.baseUrl = baseUrl; }

    public String getByTutorJson(long tutorId) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/bookings?tutorId=" + tutorId))
                .GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    public String getByStudentJson(long studentId) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/bookings?studentId=" + studentId))
                .GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    public String updateStatus(long bookingId, String status) throws Exception {
        String body = "bookingId=" + bookingId + "&status=" + URLEncoder.encode(status, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/booking-status"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }
}