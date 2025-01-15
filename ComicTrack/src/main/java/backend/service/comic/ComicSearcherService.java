package backend.service.comic;

import backend.externalapi.ComicVineApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class ComicSearcherService {

    private final ComicVineApiClient comicVineApiClient;

    public ComicSearcherService(ComicVineApiClient comicVineApiClient) {
        this.comicVineApiClient = comicVineApiClient;
    }

    public JsonArray fetchDetails(String query, String searchType) {
        JsonArray allResults = new JsonArray();

        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());  // Encodage correct de la requête
            JsonObject response = null;

            // Traitement selon le type de recherche
            switch (searchType.toLowerCase()) {
                case "character":
                    response = comicVineApiClient.searchCharacterDetails(encodedQuery);  // Recherche par personnage
                    break;

                case "title":
                    response = comicVineApiClient.searchComicsByTitle(encodedQuery);  // Recherche par titre
                    break;

                case "author":
                    response = comicVineApiClient.searchPublisherByName(encodedQuery);  // Recherche par auteur (éditeur)
                    break;

                case "all":
                    response = comicVineApiClient.searchComicsByTitle(encodedQuery);  // Recherche générale par titre
                    break;

                case "recommendations":
                    response = comicVineApiClient.getLatestVolumes();  // Récupérer les derniers volumes (recommandations)
                    break;

                default:
                    throw new IllegalArgumentException("Type de recherche invalide : " + searchType);
            }

            // Vérification si les résultats existent
            if (response == null || !response.has("results")) {
                return allResults;  // Retourne un tableau vide si aucun résultat
            }

            JsonArray results = response.getAsJsonArray("results");
            if (results != null && results.size() > 0) {
                for (var element : results) {
                    JsonObject item = element.getAsJsonObject();
                    item.addProperty("isPublisher", searchType.equals("author"));  // Ajout d'un indicateur pour l'éditeur
                    allResults.add(item);
                }
            }

        } catch (Exception e) {
            System.out.println("Erreur lors de la recherche API pour la requête : " + query);
            e.printStackTrace();  // Afficher l'erreur si quelque chose va mal
        }

        return allResults;
    }
}
