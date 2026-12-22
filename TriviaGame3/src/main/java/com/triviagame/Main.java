package com.triviagame;

import javafx.application.Application;

/**
 * Main class is the starting point for the JavaFX.
 * launches the GUI and provides methods to use the OpenAI API key to generate trivia questions.
 *
 * @author Nilesh, Samuel, Aditi
 * @version 1.0
 * @since 2025-05-30
 */
public class Main {
    /**
     * main method launches the JavaFX application.
     * starts GUI class to initialize the game's UI.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        Application.launch(GUI.class, args);
    }

    /**
     * Sends a message to the OpenAI API to generate a trivia question.
     * Constructs a JSON request with the message, sends it to the API, and processes response.
     *
     * @param message the prompt sent to the OpenAI API
     * @return the API's response content, or an error message if the request fails
     */
    public static String chatGPT(String message) {
        String apiKey = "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";
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("Error: OPENAI_API_KEY environment variable not set.");
            return "Error: API key not configured.";
        }
        String url = "https://api.openai.com/v1/chat/completions";

        try {
            org.json.JSONObject messageObj = new org.json.JSONObject();
            messageObj.put("role", "user");
            messageObj.put("content", message);

            org.json.JSONObject body = new org.json.JSONObject();
            body.put("model", System.getenv().getOrDefault("OPENAI_MODEL", "gpt-4o-mini"));
            body.put("messages", new org.json.JSONArray().put(messageObj));

            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(url))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return extractContentFromResponse(response.body());
            } else {
                System.err.println("OpenAI API Error (" + response.statusCode() + "): " + response.body());
                return "Error: Unable to get trivia question.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Unable to get trivia question.";
        }
    }

    /**
     * Extracts the content from the OpenAI API's JSON response.
     * Parses the JSON to get the message from the first choice in the response.
     *
     * @param response the JSON response string from the OpenAI API
     * @return the extracted content, or an error message if parsing fails
     */
    public static String extractContentFromResponse(String response) {
        try {
            org.json.JSONObject json = new org.json.JSONObject(response);
            if (json.has("choices") && !json.isNull("choices") && json.getJSONArray("choices").length() > 0) {
                org.json.JSONObject firstChoice = json.getJSONArray("choices").getJSONObject(0);
                if (firstChoice.has("message") && !firstChoice.isNull("message") && firstChoice.getJSONObject("message").has("content")) {
                    return firstChoice.getJSONObject("message").getString("content").trim();
                } else {
                    System.err.println("Failed to extract content: 'message' or 'content' field missing.");
                    return "Error parsing response.";
                }
            } else {
                System.err.println("Failed to extract content: 'choices' array is missing or empty.");
                return "Error parsing response.";
            }
        } catch (Exception e) {
            System.err.println("Failed to parse JSON response: " + e.getMessage());
            return "Error parsing response.";                        
        }
    }
}
