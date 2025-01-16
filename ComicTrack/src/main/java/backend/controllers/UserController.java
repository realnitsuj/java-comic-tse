package backend.controllers;

import backend.domain.ComicStatus;
import backend.dto.AddComicRequest;
import backend.domain.Comic;
import backend.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/{identifiant}/comics")
    public ResponseEntity<?> addComicToList(
            @PathVariable String identifiant,
            @RequestBody @Validated AddComicRequest request) {
        try {
            // Log les données reçues
            System.out.println("Requête reçue pour l'utilisateur : " + identifiant);
            System.out.println("Données du comic : " + request.getTitle() + ", ID: " + request.getId());
            System.out.println("Image Medium URL: " + request.getImage().getMediumUrl());
            System.out.println("Publisher Name: " + request.getPublisher().getName());

            // Créer une instance de Comic à partir du DTO
            Comic comic = new Comic();
            comic.setId(request.getId());
            comic.setTitle(request.getTitle());
            comic.setDescription(request.getDescription());
            comic.setCoverImage(request.getImage().getMediumUrl()); // Utiliser une URL spécifique
            comic.setAuthor(request.getAuthor());
            comic.setPublisher(request.getPublisher().getName());
            comic.setReleaseDate(request.getReleaseDate());

            // Ajouter d'autres champs si nécessaire

            // Ajouter le comic à la liste de l'utilisateur
            userService.addComicToList(identifiant, comic, request.getStatus());

            return ResponseEntity.ok("Comic ajouté avec succès !");
        } catch (Exception e) {
            e.printStackTrace(); // Pour des logs plus détaillés
            return ResponseEntity.badRequest().body("Erreur lors de l'ajout: " + e.getMessage());
        }
    }

    @GetMapping("/{identifiant}/comics")
    public ResponseEntity<?> getComicsByStatus(
            @PathVariable String identifiant,
            @RequestParam("status") String status) {
        try {
            // Convertir le statut en énumération si nécessaire
            var comicStatus = ComicStatus.valueOf(status.toUpperCase());

            // Récupérer les comics par statut
            var comics = userService.getComicsByStatus(identifiant, comicStatus);

            return ResponseEntity.ok(comics); // Retourner la liste des comics
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Statut invalide : " + status);
        } catch (Exception e) {
            e.printStackTrace(); // Pour debug
            return ResponseEntity.badRequest().body("Erreur lors de la récupération : " + e.getMessage());
        }
    }
}
