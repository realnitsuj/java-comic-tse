package org.tse.info11.controllers;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.tse.info11.domain.Comic;
import org.tse.info11.service.comic.ComicService;
import org.tse.info11.comicvineapi.ComicSearcher;

import com.google.gson.JsonArray;

import java.text.SimpleDateFormat;
import java.util.List;

@RestController
@RequestMapping("/comics") // Base path commune
public class ComicController {

    @Autowired
    private ComicService comicService;

    @Autowired
    private ComicSearcher comicSearcher; // Injection de dépendance pour les recherches externes

    // === CRUD pour votre base de données ===

    @GetMapping
    public List<Comic> getComics() {
        return comicService.findAllComics();
    }

    @GetMapping("/{id}")
    @Transactional
    public Comic findComic(@PathVariable Long id) {
        SimpleDateFormat customDateFormat = new SimpleDateFormat("yyyy-MM-dd");

        Comic retrievedComic = comicService.findComicById(id);

        Comic comicToReturn = new Comic();
        comicToReturn.setDescription(retrievedComic.getDescription());
        comicToReturn.setTitle(retrievedComic.getTitle());
        comicToReturn.setCoverImage(retrievedComic.getCoverImage());
        comicToReturn.setPublishDate(retrievedComic.getPublishDate());
        comicToReturn.setIsbn(retrievedComic.getIsbn());
        comicToReturn.setId(retrievedComic.getId());

        return comicToReturn;
    }

    @PostMapping
    public Comic createComic(@RequestBody Comic comic) {
        return comicService.createComic(comic);
    }

    // === Recherches via l'API externe ===
    @GetMapping("/search")
    public JsonArray searchComics(@RequestParam String query, @RequestParam String type) {
        return comicSearcher.fetchDetails(query, type);
    }

}
