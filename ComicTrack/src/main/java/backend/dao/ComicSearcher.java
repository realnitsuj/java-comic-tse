package backend.dao;

import com.google.gson.JsonArray;
import org.springframework.stereotype.Service;

@Service
public class ComicSearcher {

    private final ComicVineApi comicVineApi;

    public ComicSearcher(ComicVineApi comicVineApi) {
        this.comicVineApi = comicVineApi;
    }

    public JsonArray fetchDetails(String query, String searchType) {
        JsonArray allResults = new JsonArray();

        try {
            switch (searchType.toLowerCase()) {
                case "character":
                    return comicVineApi.searchCharacterDetails(query).getAsJsonArray("results");

                case "title":
                    return comicVineApi.searchComicsByTitle(query).getAsJsonArray("results");

                case "author":
                    return comicVineApi.searchPublisherByName(query).getAsJsonArray("results");

                case "all":
                    allResults.addAll(comicVineApi.searchCharacterDetails(query).getAsJsonArray("results"));
                    allResults.addAll(comicVineApi.searchComicsByTitle(query).getAsJsonArray("results"));
                    allResults.addAll(comicVineApi.searchPublisherByName(query).getAsJsonArray("results"));
                    return allResults;

                case "recommendations":
                    return comicVineApi.getLatestVolumes().getAsJsonArray("results");

                default:
                    throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche des données : " + e.getMessage());
        }
    }
}
