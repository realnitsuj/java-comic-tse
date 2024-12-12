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

    public JsonObject fetchPublisherDetails(String publisherName) {
        // Étape 1 : Rechercher l’éditeur par nom
        JsonObject searchResponse = comicVineApi.searchPublisherByName(publisherName);
        if (searchResponse == null || !"OK".equals(searchResponse.get("error").getAsString())) {
            throw new RuntimeException("Erreur lors de la recherche de l'éditeur.");
        }

        // On récupère la liste des résultats
        JsonArray publisherResults = searchResponse.getAsJsonArray("results");
        if (publisherResults.size() == 0) {
            throw new RuntimeException("Aucun éditeur trouvé pour : " + publisherName);
        }

        // On prend le premier résultat trouvé
        JsonObject firstPublisher = publisherResults.get(0).getAsJsonObject();
        String publisherId = firstPublisher.get("id").getAsString();

        // Étape 2 : Récupérer les détails complets de l’éditeur via son ID
        JsonObject publisherDetailsResponse = comicVineApi.getPublisherDetailsById(publisherId);
        if (publisherDetailsResponse == null || !"OK".equals(publisherDetailsResponse.get("error").getAsString())) {
            throw new RuntimeException("Erreur lors de la récupération des détails de l'éditeur.");
        }

        // Extraction des données pertinentes
        JsonObject results = publisherDetailsResponse.getAsJsonObject("results");
        if (results == null) {
            throw new RuntimeException("Données de l'éditeur introuvables dans la réponse.");
        }

        String namePublisher = results.get("name") != null ? results.get("name").getAsString() : "Inconnu";
        JsonArray charactersPublisher = results.getAsJsonArray("characters") != null
                ? results.getAsJsonArray("characters")
                : new JsonArray();
        JsonArray volumesPublisher = results.getAsJsonArray("volumes") != null
                ? results.getAsJsonArray("volumes")
                : new JsonArray();

        // Créer un nouvel objet JSON avec uniquement les informations demandées
        JsonObject publisherInfo = new JsonObject();
        publisherInfo.addProperty("namePublisher", namePublisher);
        publisherInfo.add("charactersPublisher", charactersPublisher);
        publisherInfo.add("volumesPublisher", volumesPublisher);

        return publisherInfo;
    }

}
