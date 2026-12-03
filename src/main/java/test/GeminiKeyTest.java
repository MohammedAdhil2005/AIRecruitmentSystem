
package test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GeminiKeyTest {

    public static void main(String[] args) {

        try {
            String apiKey = System.getenv("GEMINI_API_KEY");

            if (apiKey == null || apiKey.trim().isEmpty()) {
                System.out.println("Gemini API key not found!");
                return;
            }

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(20))
                    .build();

            String json = """
                {
                    "model": "gemini-3.6-flash",
                    "input": "Reply with exactly: Gemini AI connected successfully!"
                }
                """;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                        "https://generativelanguage.googleapis.com/v1beta/interactions"
                    ))
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            System.out.println("Connecting to Gemini AI...");

            HttpResponse<String> response = null;

            for (int attempt = 1; attempt <= 3; attempt++) {

                System.out.println("Attempt: " + attempt);

                response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                System.out.println("HTTP Status: " + response.statusCode());

                if (response.statusCode() == 200) {
                    break;
                }

                if (response.statusCode() != 503) {
                    break;
                }

                if (attempt < 3) {
                    int waitTime = attempt * 5000;

                    System.out.println("Gemini is busy. Retrying in "
                            + (waitTime / 1000) + " seconds...");

                    Thread.sleep(waitTime);
                }
            }

            System.out.println(response.body());

        } catch (Exception e) {
            System.out.println("Connection error!");
            e.printStackTrace();
        }
    }
}
