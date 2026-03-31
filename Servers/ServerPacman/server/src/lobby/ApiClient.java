package lobby;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import io.github.cdimascio.dotenv.Dotenv;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ApiClient {
    private static final Logger logger = LogManager.getLogger(ApiClient.class);

    public static final int ERROR = -1;
    public static final int OK = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int INTERNAL_ERROR = 500;

    private static Dotenv dotenv;
    public static void init(Dotenv dotenv) {ApiClient.dotenv = dotenv;}
    private static final HttpClient client = HttpClient.newHttpClient();

    public static int Connect(String jsonBody) throws IOException, InterruptedException {
        return Post(dotenv.get("CONNECT_ENDPOINT"), jsonBody);
    }

    public static int SaveGame(String jsonBody) throws IOException, InterruptedException {
        return Post(dotenv.get("SAVE_GAME_ENDPOINT"), jsonBody);
    }
    
    private static int Post(String endpoint, String jsonBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(dotenv.get("API_BASE_URL") + endpoint))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        HttpResponse<String> response = client.send(
            request, HttpResponse.BodyHandlers.ofString()
        );

        logger.debug("HTTP POST {} - Status: {}", endpoint, response.statusCode());
        return response.statusCode();
    }
}