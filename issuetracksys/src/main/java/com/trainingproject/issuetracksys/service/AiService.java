package com.trainingproject.issuetracksys.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
public class AiService {

    @Value("${sarvam.api.key}")
    private String apiKey;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    public TicketSuggestion analyzeIssue(String userText) {
        try {
            String prompt = "You are a campus issue system assistant. A student reported the following problem: '" + userText + "'. " +
                    "Return a JSON object with 'title', 'description', 'category' (choose from: PLUMBING, ELECTRICAL, CLEANING, SECURITY, OTHER), " +
                    "and 'priority' (choose from: LOW, MEDIUM, HIGH). Return ONLY the JSON string.";

            Map<String, Object> body = Map.of(
                    "model", "sarvam-105b",
                    "messages", new Object[]{
                            Map.of("role", "user", "content", prompt)
                    }
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.sarvam.ai/v1/chat/completions"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode node = mapper.readTree(response.body());
                String aiText = node.path("choices").get(0).path("message").path("content").asText();
                
                // Extremely basic parsing for the JSON back from AI
                int start = aiText.indexOf("{");
                int end = aiText.lastIndexOf("}");
                if (start != -1 && end != -1) {
                    aiText = aiText.substring(start, end + 1);
                }
                
                return mapper.readValue(aiText, TicketSuggestion.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static record TicketSuggestion(String title, String description, String category, String priority) {}
}
