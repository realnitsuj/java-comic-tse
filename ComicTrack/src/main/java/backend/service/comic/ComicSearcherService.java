package backend.service.comic;

import backend.externalapi.ComicVineApiClient;
import com.google.gson.JsonArray;
import org.springframework.stereotype.Service;

@Service
public class ComicSearcherService {

    private final ComicVineApiClient comicVineApiClient;

    public ComicSearcherService(ComicVineApiClient comicVineApiClient) {
        this.comicVineApiClient = comicVineApiClient;
    }

    public JsonArray fetchDetails(String query, String searchType) {
        JsonArray allResults = new JsonArray();

        try {
            switch (searchType.toLowerCase()) {
                case "character":
                    return comicVineApiClient.searchCharacterDetails(query).getAsJsonArray("results");

                case "title":
                    return comicVineApiClient.searchComicsByTitle(query).getAsJsonArray("results");

                case "author":
                    return comicVineApiClient.searchPublisherByName(query).getAsJsonArray("results");

                case "all":
                    allResults.addAll(comicVineApiClient.searchCharacterDetails(query).getAsJsonArray("results"));
                    allResults.addAll(comicVineApiClient.searchComicsByTitle(query).getAsJsonArray("results"));
                    allResults.addAll(comicVineApiClient.searchPublisherByName(query).getAsJsonArray("results"));
                    return allResults;

                case "recommendations":
                    return comicVineApiClient.getLatestVolumes().getAsJsonArray("results");

                default:
                    throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche des données : " + e.getMessage());
        }
    }
}
