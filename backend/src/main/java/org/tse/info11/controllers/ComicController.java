package org.tse.info11.controllers;

import com.google.gson.Gson;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tse.info11.domain.Comic;
import org.tse.info11.service.comic.ComicService;
import org.tse.info11.comicvineapi.ComicSearcher;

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
    private ComicSearcher comicSearcher;

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchComics(@RequestParam String query, @RequestParam String type) {
        try {
            JsonArray results = comicSearcher.fetchDetails(query, type);

            if (results.size() == 0) {
                return ResponseEntity.notFound().build();
            }

            List<Map<String, Object>> resultList = new ArrayList<>();
            results.forEach(jsonElement -> {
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
