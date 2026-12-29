package com.pulsecheck.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.pulsecheck.dto.HttpCheckResult;
import java.net.ConnectException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;

@Service
public class HttpCheckService {
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(CONNECT_TIMEOUT)
            .build();

    public HttpCheckResult check(String url) {
        long startTime = System.nanoTime();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();

            HttpResponse<Void> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.discarding());

            return HttpCheckResult.success(response.statusCode(), elapsedMillisSince(startTime));

        } catch (HttpConnectTimeoutException e) {
            return HttpCheckResult.failure(
                    "Connection timed out after 5 seconds", elapsedMillisSince(startTime));

        } catch (HttpTimeoutException e) {
            return HttpCheckResult.failure(
                    "No response within 10 seconds", elapsedMillisSince(startTime));

        } catch (ConnectException e) {
            return HttpCheckResult.failure(
                    "Could not connect: the site is unreachable or the domain does not exist",
                    elapsedMillisSince(startTime));

        } catch (IOException e) {
            return HttpCheckResult.failure(
                    "Network error: " + e.getClass().getSimpleName(), elapsedMillisSince(startTime));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return HttpCheckResult.failure("Check was interrupted", elapsedMillisSince(startTime));

        } catch (IllegalArgumentException e) {
            return HttpCheckResult.failure("Invalid URL", elapsedMillisSince(startTime));
        }
    }

    private long elapsedMillisSince(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000;
    }
}