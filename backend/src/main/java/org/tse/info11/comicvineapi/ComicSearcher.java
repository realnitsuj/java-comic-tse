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

    /**
     * Recherche des détails en fonction du type de recherche (character, title, author, all).
     */
    public JsonArray fetchDetails(String query, String searchType) {
        JsonArray allResults = new JsonArray();  // Résultats combinés pour "all"

        try {
            switch (searchType.toLowerCase()) {
                case "character":
                    System.out.println("Recherche de personnages...");
                    return comicVineApi.searchCharacterDetails(query).getAsJsonArray("results");

                case "title":
                    System.out.println("Recherche de titres...");
                    return comicVineApi.searchComicsByTitle(query).getAsJsonArray("results");

                case "author":
                    System.out.println("Recherche des éditeurs (auteurs)...");
                    return comicVineApi.searchPublisherByName(query).getAsJsonArray("results");

                case "all":
                    System.out.println("Recherche globale (all) pour : " + query);

                    // Recherche des personnages
                    try {
                        JsonArray characters = comicVineApi.searchCharacterDetails(query).getAsJsonArray("results");
                        if (characters != null) {
                            allResults.addAll(characters);
                            System.out.println("Personnages trouvés : " + characters.size());
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors de la recherche des personnages : " + e.getMessage());
                    }

                    // Recherche des titres
                    try {
                        JsonArray titles = comicVineApi.searchComicsByTitle(query).getAsJsonArray("results");
                        if (titles != null) {
                            allResults.addAll(titles);
                            System.out.println("Titres trouvés : " + titles.size());
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors de la recherche des titres : " + e.getMessage());
                    }

                    // Recherche des éditeurs
                    try {
                        JsonArray publishers = comicVineApi.searchPublisherByName(query).getAsJsonArray("results");
                        if (publishers != null) {
                            allResults.addAll(publishers);
                            System.out.println("Éditeurs trouvés : " + publishers.size());
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors de la recherche des éditeurs : " + e.getMessage());
                    }

                    return allResults;

                default:
                    throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des détails : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la recherche des données : " + e.getMessage());
        }
    }


    private JsonObject fetchPublisherDetails(String publisherName) {
        System.out.println("Recherche des détails de l'éditeur pour : " + publisherName);
        JsonObject searchResponse = comicVineApi.searchPublisherByName(publisherName);
        if (searchResponse == null || !"OK".equalsIgnoreCase(searchResponse.get("error").getAsString())) {
            throw new RuntimeException("Erreur lors de la recherche de l'éditeur.");
        }
        JsonArray publisherResults = searchResponse.getAsJsonArray("results");
        if (publisherResults.size() == 0) {
            throw new RuntimeException("Aucun éditeur trouvé pour : " + publisherName);
        }
        return publisherResults.get(0).getAsJsonObject();
    }
}
