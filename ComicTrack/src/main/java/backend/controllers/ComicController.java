package backend.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import backend.service.comic.ComicSearcherService;

@RestController
@RequestMapping("/comics")
public class ComicController {

    @Autowired
    private ComicSearcherService comicSearcherService;

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchComics(@RequestParam String query, @RequestParam String type) {
        try {
            JsonArray allResults = new JsonArray();

            CompletableFuture<JsonArray> characterFuture = CompletableFuture.supplyAsync(() -> comicSearcherService.fetchDetails(query, "character"));
            CompletableFuture<JsonArray> titleFuture = CompletableFuture.supplyAsync(() -> comicSearcherService.fetchDetails(query, "title"));
            CompletableFuture<JsonArray> authorFuture = CompletableFuture.supplyAsync(() -> comicSearcherService.fetchDetails(query, "author"));
            CompletableFuture<JsonArray> recommendationsFuture = CompletableFuture.supplyAsync(() -> comicSearcherService.fetchDetails(query, "recommendations"));

            if (type.equalsIgnoreCase("all")) {
                CompletableFuture.allOf(characterFuture, titleFuture, authorFuture, recommendationsFuture).join();
                allResults.addAll(characterFuture.join());
                allResults.addAll(titleFuture.join());
                allResults.addAll(authorFuture.join());
            } else {
                switch (type.toLowerCase()) {
                    case "character":
                        allResults.addAll(characterFuture.join());
                        break;
                    case "title":
                        allResults.addAll(titleFuture.join());
                        break;
                    case "author":
                        allResults.addAll(authorFuture.join());
                        break;
                    case "recommendations":
                        allResults.addAll(recommendationsFuture.join());
                        break;
                    default:
                        return ResponseEntity.badRequest().body(null);
                }
            }

            if (allResults.size() == 0) {
                return ResponseEntity.notFound().build();
            }

            List<Map<String, Object>> resultList = new ArrayList<>();
            for (JsonElement jsonElement : allResults) {
                Map<String, Object> map = new Gson().fromJson(jsonElement.getAsJsonObject(), Map.class);
                resultList.add(map);
            }

            return ResponseEntity.ok(resultList);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}