package backend.service.comic;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import backend.externalapi.ComicVineApiClient;

@Service
public class ComicSearcherService {

    private final ComicVineApiClient comicVineApiClient;

    public ComicSearcherService(ComicVineApiClient comicVineApiClient) {
        this.comicVineApiClient = comicVineApiClient;
    }

    @Cacheable(value = "comicSearchCache", key = "#query + '-' + #searchType")
    public JsonArray fetchDetails(String query, String searchType) {
        JsonArray allResults = new JsonArray();

        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());
            CompletableFuture<JsonObject> responseFuture = CompletableFuture.supplyAsync(() -> {
                switch (searchType.toLowerCase()) {
                    case "character":
                        return comicVineApiClient.searchCharacterDetails(encodedQuery);
                    case "title":
                        return comicVineApiClient.searchComicsByTitle(encodedQuery);
                    case "author":
                        return comicVineApiClient.searchPublisherByName(encodedQuery);
                    case "recommendations":
                        return comicVineApiClient.getLatestVolumes(); // Appel direct aux recommandations
                    default:
                        throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
                }
            });

            JsonObject response = responseFuture.join();
            if (response != null && response.has("results")) {
                JsonArray results = response.getAsJsonArray("results");
                for (var element : results) {
                    JsonObject item = element.getAsJsonObject();
                    item.addProperty("isPublisher", searchType.equals("author"));
                    item.addProperty("isRecommendation", searchType.equals("recommendations")); // Ajout de cet indicateur
                    allResults.add(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return allResults;
    }

}