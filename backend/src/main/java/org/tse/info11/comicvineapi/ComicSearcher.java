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

    public String fetchDetails(String query, String searchType) {
        JsonObject jsonResponse = switch (searchType.toLowerCase()) {
            case "character" -> comicVineApi.searchCharacterDetails(query);
            case "title" -> comicVineApi.searchComicsByTitle(query);
            default -> throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
        };

        if (jsonResponse == null) {
            return "Erreur : impossible de récupérer les données depuis l'API.";
        }

        if (!"OK".equals(jsonResponse.get("error").getAsString())) {
            return "Erreur dans la réponse de l'API : " + jsonResponse.get("error").getAsString();
        }

        JsonArray results = jsonResponse.getAsJsonArray("results");
        if (results.isEmpty()) {
            return "Aucun résultat trouvé pour : " + query;
        }

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            JsonObject result = results.get(i).getAsJsonObject();
            output.append("Résultat ").append(i + 1).append(" :\n")
                  .append("Nom : ").append(result.get("name").getAsString()).append("\n")
                  .append("---------------------------------------\n");
        }
        return output.toString();
    }
}
