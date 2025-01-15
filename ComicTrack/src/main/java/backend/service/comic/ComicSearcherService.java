package backend.service.comic;

import backend.externalapi.ComicVineApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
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
                    return fetchAndAddResults(query, "character", false);

                case "title":
                    return fetchAndAddResults(query, "title", false);

                case "author":
                    return fetchAndAddResults(query, "author", true);

                case "all":
                    allResults.addAll(fetchAndAddResults(query, "character", false));
                    allResults.addAll(fetchAndAddResults(query, "title", false));
                    allResults.addAll(fetchAndAddResults(query, "author", true));
                    return allResults;

                case "recommendations":
                    return fetchAndAddResults("", "recommendations", false);

                default:
                    throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche des données : " + e.getMessage());
        }
    }

    private JsonArray fetchAndAddResults(String query, String type, boolean isPublisher) {
        JsonArray results = new JsonArray();
        JsonObject response;

        // Appel du bon service en fonction du type
        switch (type) {
            case "character":
                response = comicVineApiClient.searchCharacterDetails(query);
                break;

            case "title":
                response = comicVineApiClient.searchComicsByTitle(query);
                break;

            case "author":
                response = comicVineApiClient.searchPublisherByName(query);
                break;

            case "recommendations":
                response = comicVineApiClient.getLatestVolumes();
                break;

            default:
                throw new IllegalArgumentException("Type de recherche invalide : " + type);
        }

        // Gestion des résultats null ou vides
        if (response == null || !response.has("results")) {
            throw new RuntimeException("Aucun résultat trouvé pour : " + query + " (" + type + ")");
        }

        JsonArray fetchedResults = response.getAsJsonArray("results");
        for (var element : fetchedResults) {
            JsonObject item = element.getAsJsonObject();
            item.addProperty("isPublisher", isPublisher);  // Ajoute l'information pour le front-end
            results.add(item);
        }

        return results;
    }
}
