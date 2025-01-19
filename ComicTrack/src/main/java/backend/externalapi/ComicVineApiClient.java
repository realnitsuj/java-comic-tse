package backend.externalapi;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

@Component
public class ComicVineApiClient {

    @Value("${comicvine.api.url}")
    private String apiUrl;

    @Value("${comicvine.api.key}")
    private String apiKey;

    private static final int MAX_RETRIES = 3;

    public JsonObject sendRequest(String endpoint) {
        StringBuilder result = new StringBuilder();
        int attempt = 0;

        while (attempt < MAX_RETRIES) {
            try {
                URL url = new URL(endpoint);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "ComicVineAPI/1.0");

                try (BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = rd.readLine()) != null) {
                        result.append(line);
                    }
                }

                return JsonParser.parseString(result.toString()).getAsJsonObject();
            } catch (Exception e) {
                attempt++;
                if (attempt >= MAX_RETRIES) {
                    throw new RuntimeException("Erreur lors de l'envoi de la requête : " + e.getMessage());
                }
                try {
                    Thread.sleep((long) (Math.pow(2, attempt) * 100)); // Backoff exponentiel
                } catch (InterruptedException ie) {
                    throw new RuntimeException("Erreur lors de l'attente avant de réessayer : " + ie.getMessage());
                }
            }
        }
        throw new RuntimeException("Erreur après plusieurs tentatives");
    }

    public JsonObject searchComicsByTitle(String title) {
        String encodedTitle = title.replace(" ", "%20");
        String endpoint = apiUrl + "/volumes/?api_key=" + apiKey + "&format=json&filter=name:" + encodedTitle + "&limit=10";
        return sendRequest(endpoint);
    }

    public JsonObject searchCharacterDetails(String characterName) {
        String encodedCharacter = characterName.replace(" ", "%20");
        String endpoint = apiUrl + "/characters/?api_key=" + apiKey + "&format=json&filter=name:" + encodedCharacter + "&limit=10";
        return sendRequest(endpoint);
    }

    public JsonObject searchPublisherByName(String publisherName) {
        String encodedPublisher = publisherName.replace(" ", "%20");
        String endpoint = apiUrl + "/publishers/?api_key=" + apiKey + "&format=json&filter=name:" + encodedPublisher + "&limit=10";
        return sendRequest(endpoint);
    }

    public JsonObject getLatestVolumes() {
        String endpoint = apiUrl + "/volumes/?api_key=" + apiKey + "&format=json&sort=date_added:desc&limit=8";
        return sendRequest(endpoint);
    }

    public JsonArray getComicsBySeries(String seriesId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getComicsBySeries'");
    }


    // Modification pour Salma pour poursuivre 

    public JsonArray fetchNextTitlesFromSeries(String seriesId) {
        String endpoint = apiUrl + "/issues/?api_key=" + apiKey 
                          + "&format=json&filter=volume:" + seriesId 
                          + "&sort=issue_number:asc&limit=10"; // Trier par numéro d'édition
    
        StringBuilder result = new StringBuilder();
        int attempt = 0;
    
        while (attempt < MAX_RETRIES) {
            try {
                URL url = new URL(endpoint);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "ComicVineAPI/1.0");
    
                try (BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = rd.readLine()) != null) {
                        result.append(line);
                    }
                }
    
                JsonObject response = JsonParser.parseString(result.toString()).getAsJsonObject();
                if (response.has("results")) {
                    return response.getAsJsonArray("results");
                } else {
                    throw new RuntimeException("Aucun résultat trouvé pour la série ID : " + seriesId);
                }
            } catch (Exception e) {
                attempt++;
                if (attempt >= MAX_RETRIES) {
                    throw new RuntimeException("Erreur lors de l'envoi de la requête : " + e.getMessage());
                }
                try {
                    Thread.sleep((long) (Math.pow(2, attempt) * 100)); // Backoff exponentiel
                } catch (InterruptedException ie) {
                    throw new RuntimeException("Erreur lors de l'attente avant de réessayer : " + ie.getMessage());
                }
            }
        }
        throw new RuntimeException("Erreur après plusieurs tentatives pour récupérer les comics par série.");
    }
    
}
