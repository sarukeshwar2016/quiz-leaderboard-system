package com.quiz.service;

import com.google.gson.Gson;
import com.quiz.model.PollResponse;
import com.quiz.model.SubmitRequest;
import com.quiz.model.SubmitResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Handles all HTTP communication with the validator API.
 */
public class ApiClient {

    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private static final String REG_NO   = "RA2311003011470";
    private static final int    TOTAL_POLLS = 10;
    private static final int    POLL_DELAY_MS = 5000; // 5 seconds mandatory delay

    private final HttpClient httpClient;
    private final Gson gson;

    public ApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.gson = new Gson();
    }

    /**
     * Polls the quiz API 10 times (poll=0 to poll=9) with a 5-second delay between each call.
     * @return Array of PollResponse objects, one per poll.
     */
    public PollResponse[] fetchAllPolls() throws IOException, InterruptedException {
        PollResponse[] responses = new PollResponse[TOTAL_POLLS];

        for (int poll = 0; poll < TOTAL_POLLS; poll++) {
            System.out.printf("[Poll %d/%d] Fetching poll index %d ...%n", poll + 1, TOTAL_POLLS, poll);

            String url = String.format("%s/quiz/messages?regNo=%s&poll=%d", BASE_URL, REG_NO, poll);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(30))
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.printf("[Poll %d] ERROR — HTTP %d: %s%n", poll, response.statusCode(), response.body());
                throw new IOException("Unexpected HTTP status: " + response.statusCode() + " for poll=" + poll);
            }

            String body = response.body();
            System.out.printf("[Poll %d] Response: %s%n", poll, body);

            responses[poll] = gson.fromJson(body, PollResponse.class);

            // Mandatory 5-second delay between polls (skip after last poll)
            if (poll < TOTAL_POLLS - 1) {
                System.out.printf("[Poll %d] Waiting 5 seconds before next poll...%n", poll);
                Thread.sleep(POLL_DELAY_MS);
            }
        }

        return responses;
    }

    /**
     * Submits the final leaderboard to the validator API.
     * @param submitRequest The leaderboard payload.
     * @return SubmitResponse with correctness result.
     */
    public SubmitResponse submitLeaderboard(SubmitRequest submitRequest) throws IOException, InterruptedException {
        String url = BASE_URL + "/quiz/submit";
        String requestBody = gson.toJson(submitRequest);

        System.out.println("\n[Submit] Posting leaderboard to: " + url);
        System.out.println("[Submit] Payload: " + requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("[Submit] HTTP Status: " + response.statusCode());
        System.out.println("[Submit] Response: " + response.body());

        return gson.fromJson(response.body(), SubmitResponse.class);
    }
}
