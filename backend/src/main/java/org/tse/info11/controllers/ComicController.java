package org.tse.info11.controllers;

import com.google.gson.Gson;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tse.info11.domain.Comic;
import org.tse.info11.service.comic.ComicService;
import org.tse.info11.comicvineapi.ComicSearcher;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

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

    /**
     * Recherche de comics en fonction du type de recherche et de la requête.
     */
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchComics(@RequestParam String query, @RequestParam String type) {
        System.out.println("Appel au contrôleur avec query=" + query + ", type=" + type);

        try {
            if (!type.equalsIgnoreCase("title") && !type.equalsIgnoreCase("character")
                    && !type.equalsIgnoreCase("author") && !type.equalsIgnoreCase("all")) {
                System.err.println("Type de recherche non valide reçu : " + type);
                return ResponseEntity.badRequest().body(new ArrayList<>());
            }

            JsonArray results = comicSearcher.fetchDetails(query, type);
            System.out.println("Nombre de résultats trouvés dans le contrôleur : " + results.size());

            if (results.size() == 0) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
            }

            // Convertir JsonArray en List<Map<String, Object>>
            List<Map<String, Object>> resultList = new ArrayList<>();
            results.forEach(jsonElement -> {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                Map<String, Object> map = new Gson().fromJson(jsonObject, Map.class);
                resultList.add(map);
            });

            return ResponseEntity.ok(resultList);

        } catch (Exception e) {
            System.err.println("Erreur lors de l'appel au contrôleur Spring : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }


    /**
     * Validation des types de recherche.
     */
    private boolean isTypeValid(String type) {
        return type.equalsIgnoreCase("title") || type.equalsIgnoreCase("character") || type.equalsIgnoreCase("author");
    }

    /**
     * Récupération de tous les comics en base de données.
     */
    @GetMapping
    public List<Comic> getComics() {
        return comicService.findAllComics();
    }

    /**
     * Recherche d'un comic par son ID.
     */
    @GetMapping("/{id}")
    @Transactional
    public ResponseEntity<?> findComic(@PathVariable Long id) {
        try {
            Comic retrievedComic = comicService.findComicById(id);
            if (retrievedComic == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Comic non trouvé");
            }
            return ResponseEntity.ok(retrievedComic);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur interne lors de la récupération du comic.");
        }
    }

    /**
     * Création d'un nouveau comic en base de données.
     */
    @PostMapping
    public ResponseEntity<?> createComic(@RequestBody Comic comic) {
        try {
            Comic createdComic = comicService.createComic(comic);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdComic);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la création du comic.");
        }
    }
}
