package backend.externalapi;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class ComicVineApiClient {

    @Value("${comicvine.api.url}")
    private String apiUrl;

    @Value("${comicvine.api.key}")
    private String apiKey;

    /**
     * Envoie une requête HTTP GET à un endpoint et retourne la réponse sous forme de JsonObject.
     */
    public JsonObject sendRequest(String endpoint) {
        StringBuilder result = new StringBuilder();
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
            throw new RuntimeException("Erreur lors de l'envoi de la requête : " + e.getMessage());
        }
    }

    /**
     * Recherche des comics par titre.
     */
    public JsonObject searchComicsByTitle(String title) {
        String encodedTitle = title.replace(" ", "%20");
        String endpoint = apiUrl + "/volumes/?api_key=" + apiKey + "&format=json&filter=name:" + encodedTitle;
        return sendRequest(endpoint);
    }

    /**
     * Recherche des détails d'un personnage.
     */
    public JsonObject searchCharacterDetails(String characterName) {
        String encodedCharacter = characterName.replace(" ", "%20");
        String endpoint = apiUrl + "/characters/?api_key=" + apiKey + "&format=json&filter=name:" + encodedCharacter;
        return sendRequest(endpoint);
    }

    /**
     * Recherche des éditeurs par nom.
     */
    public JsonObject searchPublisherByName(String publisherName) {
        String encodedPublisher = publisherName.replace(" ", "%20");
        String endpoint = apiUrl + "/publishers/?api_key=" + apiKey + "&format=json&filter=name:" + encodedPublisher;
        return sendRequest(endpoint);
    }

    /**
     * Récupère les derniers volumes ajoutés (recommandations).
     */
    public JsonObject getLatestVolumes() {
        String endpoint = apiUrl + "/volumes/?api_key=" + apiKey + "&format=json&sort=date_added:desc&limit=8";
        return sendRequest(endpoint);
    }
}
