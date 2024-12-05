package org.tse.info11.comicvineapi;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;

@Service
public class ComicSearcher {

    private final ComicVineApi comicVineApi;

    public ComicSearcher(ComicVineApi comicVineApi) {
        this.comicVineApi = comicVineApi;
    }

    public JsonArray fetchDetails(String query, String searchType) {
        JsonObject jsonResponse = switch (searchType.toLowerCase()) {
            case "character" -> comicVineApi.searchCharacterDetails(query);
            case "title" -> comicVineApi.searchComicsByTitle(query);
            default -> throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
        };

        if (jsonResponse == null) {
            throw new RuntimeException("Erreur : impossible de récupérer les données depuis l'API.");
        }

        if (!"OK".equals(jsonResponse.get("error").getAsString())) {
            throw new RuntimeException("Erreur dans la réponse de l'API : " + jsonResponse.get("error").getAsString());
        }

        JsonArray results = jsonResponse.getAsJsonArray("results");
        if (results.isEmpty()) {
            throw new RuntimeException("Aucun résultat trouvé pour : " + query);
        }

        return results; // Retourne le JSON brut
    }

    // Méthodes utilitaires pour gérer les valeurs JSON
    private String getJsonString(JsonObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.get(key).isJsonNull() ? jsonObject.get(key).getAsString() : "Non spécifié";
    }

    private int getJsonInt(JsonObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.get(key).isJsonNull() ? jsonObject.get(key).getAsInt() : 0;
    }

}
