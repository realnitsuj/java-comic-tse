package backend.controllers;

import backend.service.comic.ComicService;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import backend.service.comic.ComicSearcherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comics")
public class ComicController {

    @Autowired
    private ComicService comicService;

    @Autowired
    private ComicSearcherService comicSearcherService;

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchComics(@RequestParam String query, @RequestParam String type) {
        try {
            JsonArray allResults = new JsonArray();

            switch (type.toLowerCase()) {
                case "all":
                    // Exécuter toutes les recherches
                    JsonArray charactersResults = comicSearcherService.fetchDetails(query, "character");
                    JsonArray titlesResults = comicSearcherService.fetchDetails(query, "title");
                    JsonArray authorsResults = comicSearcherService.fetchDetails(query, "author");

                    allResults.addAll(charactersResults);
                    allResults.addAll(titlesResults);
                    allResults.addAll(authorsResults);
                    break;

                case "character":
                    // Exécuter uniquement la recherche des personnages
                    JsonArray characterResult = comicSearcherService.fetchDetails(query, "character");
                    allResults.addAll(characterResult);
                    break;

                case "title":
                    // Exécuter uniquement la recherche des séries
                    JsonArray titleResult = comicSearcherService.fetchDetails(query, "title");
                    allResults.addAll(titleResult);
                    break;

                case "author":
                    // Exécuter uniquement la recherche des auteurs
                    JsonArray authorResult = comicSearcherService.fetchDetails(query, "author");
                    allResults.addAll(authorResult);
                    break;

                default:
                    // Type invalide
                    return ResponseEntity.badRequest().body(null);
            }

            if (allResults.size() == 0) {
                return ResponseEntity.notFound().build();
            }

            // Convertir JsonArray en List<Map<String, Object>>
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (JsonElement jsonElement : allResults) {
                Map<String, Object> map = new Gson().fromJson(jsonElement.getAsJsonObject(), Map.class);
                resultList.add(map);
            }

            return ResponseEntity.ok(resultList);

        } catch (Exception e) {
            // Enregistrer l'erreur pour le débogage
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ... autres méthodes
}
