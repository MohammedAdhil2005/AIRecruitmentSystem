
package test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GroqConnectionTest {

    public static void main(String[] args) {

        try {

            String apiKey = System.getenv("GROQ_API_KEY");

            if (apiKey == null || apiKey.trim().isEmpty()) {
                System.out.println("GROQ_API_KEY not found!");
                return;
            }

            System.out.println("Groq API key loaded successfully!");

            String json = """
                    {
                      "model": "openai/gpt-oss-20b",
                      "messages": [
                        {
                          "role": "user",
                          "content": "Reply with exactly: Groq AI connected successfully!"
                        }
                      ],
                      "temperature": 0.2,
                      "max_completion_tokens": 100
                    }
                    """;

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                        "https://api.groq.com/openai/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(60))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("HTTP Status: " + response.statusCode());
            System.out.println("Groq Response:");
            System.out.println(response.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
