import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class main {
    // --- API KEYS ---
    private static final String WEATHER_KEY = "be678e0fceee7bec161ed08cee928ee4";
    private static final String AI_KEY = ""; // Replace with your key

    public static String getAiWeather(String city) throws Exception {
        // 1. Fetch Weather Data
        String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + WEATHER_KEY + "&units=metric";
        String weatherData = fetchData(weatherUrl);

        // 2. THE GOSSIP PROMPT
        String prompt = "You are a dramatic gossip columnist who knows all the secrets of the atmosphere. " +
                        "Use this data: " + weatherData.replace("\"", "") + ". " +
                        "First, give me the 'Tea' (City, Area, Temp, Wind Speed). " +
                        "Then, spill the 'Secret Forecast' (will it rain or be wintery?). " +
                        "Finally, write a 3-sentence gossip piece about the weather's 'attitude' today in " + city + ". " +
                        "Use words like 'Honey', 'Darling', 'Spilling the tea', and 'Drama'.";

        String jsonBody = "{"
                + "\"model\": \"llama-3.3-70b-versatile\","
                + "\"messages\": ["
                    + "{\"role\": \"system\", \"content\": \"You are a sassy, high-energy gossip columnist.\"},"
                    + "{\"role\": \"user\", \"content\": \"" + prompt + "\"}"
                + "],"
                + "\"temperature\": 0.9" 
                + "}";

        // 3. Send to Groq and clean the result
        String rawResponse = postToGroq(jsonBody);
        return cleanAIResponse(rawResponse);
    }

    // New helper method to handle the POST request
    private static String postToGroq(String jsonBody) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .header("Authorization", "Bearer " + AI_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String fetchData(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String cleanAIResponse(String raw) {
        try {
            int start = raw.indexOf("\"content\":\"") + 11;
            int end = raw.indexOf("\"", start);
            return raw.substring(start, end).replace("\\n", "\n").replace("\\\"", "\"");
        } catch (Exception e) {
            return "Error parsing AI response: " + raw;
        }
    }
}