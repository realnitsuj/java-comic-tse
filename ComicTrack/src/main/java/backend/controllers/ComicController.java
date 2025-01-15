package backend.controllers;

import com.google.gson.Gson;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import backend.domain.Comic;
import backend.service.comic.ComicService;
import backend.service.comic.ComicSearcherService;

import com.google.gson.JsonArray;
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

            // Rechercher les comics, personnages et auteurs
            JsonArray charactersResults = comicSearcherService.fetchDetails(query, "character");
            JsonArray titlesResults = comicSearcherService.fetchDetails(query, "title");
            JsonArray authorsResults = comicSearcherService.fetchDetails(query, "author");

            // Combiner tous les résultats dans un seul JsonArray
            allResults.addAll(charactersResults);
            allResults.addAll(titlesResults);
            allResults.addAll(authorsResults);

            if (allResults.size() == 0) {
                return ResponseEntity.notFound().build();
            }

            // Convertir JsonArray en List<Map<String, Object>>
            List<Map<String, Object>> resultList = new ArrayList<>();
            allResults.forEach(jsonElement -> {
                Map<String, Object> map = new Gson().fromJson(jsonElement.getAsJsonObject(), Map.class);
                resultList.add(map);
            });

            return ResponseEntity.ok(resultList);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping
    public List<Comic> getComics() {
        return comicService.findAllComics();
    }

    @GetMapping("/{id}")
    @Transactional
    public ResponseEntity<?> findComic(@PathVariable Long id) {
        try {
            Comic retrievedComic = comicService.findComicById(id);
            if (retrievedComic == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(retrievedComic);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur interne.");
        }
    }

    @PostMapping
    public ResponseEntity<?> createComic(@RequestBody Comic comic) {
        try {
            Comic createdComic = comicService.createComic(comic);
            return ResponseEntity.status(201).body(createdComic);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la création du comic.");
        }
    }
}
