package org.tse.info11.comicvineapi;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class ComicVineApi {

    @Value("${comicvine.api.url}")
    private String apiUrl;

    @Value("${comicvine.api.key}")
    private String apiKey;

    private JsonObject sendRequest(String endpoint) {
        StringBuilder result = new StringBuilder();
        try {
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = rd.readLine()) != null) {
                    result.append(line);
                }
            }

            return JsonParser.parseString(result.toString()).getAsJsonObject();
        } catch (Exception e) {
            System.err.println("Erreur lors de la requête : " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public JsonObject searchComicsByTitle(String title) {
        String endpoint = apiUrl + "/volumes/?api_key=" + apiKey + "&format=json&filter=name:" + title;
        return sendRequest(endpoint);
    }

    public JsonObject searchCharacterDetails(String characterName) {
        String endpoint = apiUrl + "/characters/?api_key=" + apiKey + "&format=json&filter=name:" + characterName;
        return sendRequest(endpoint);
    }
}
