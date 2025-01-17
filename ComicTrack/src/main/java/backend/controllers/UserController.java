// backend/controllers/UserController.java
package backend.controllers;

import backend.domain.ComicStatus;
import backend.dto.AddComicRequest;
import backend.domain.Comic;
import backend.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Transactional
public class UserController {

    private final UserService userService;

    /**
     * Constructeur avec injection des dépendances.
     *
     * @param userService Le service pour gérer les opérations liées aux utilisateurs.
     */
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Ajoute un comic à la liste d'un utilisateur avec un statut spécifique.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param request     La requête contenant les détails du comic à ajouter.
     * @return Une réponse HTTP indiquant le succès ou l'échec de l'opération.
     */
    @PostMapping("/{identifiant}/comics")
    public ResponseEntity<?> addComicToList(
            @PathVariable String identifiant,
            @RequestBody @Validated AddComicRequest request) {
        try {
            // Log des données reçues pour débogage
            System.out.println("Requête reçue pour l'utilisateur : " + identifiant);
            System.out.println("Données du comic : " + request.getTitle() + ", External ID: " + request.getExternalId());
            if (request.getImage() != null) {
                System.out.println("Image Medium URL: " + request.getImage().getMediumUrl());
            }
            if (request.getPublisher() != null) {
                System.out.println("Publisher Name: " + request.getPublisher().getName());
            }

            // Créer une instance de Comic à partir du DTO
            Comic comic = new Comic();
            comic.setExternalId(request.getExternalId()); // Utilisation de externalId
            comic.setTitle(request.getTitle());
            comic.setDescription(request.getDescription());
            if (request.getImage() != null) {
                comic.setCoverImage(request.getImage().getMediumUrl());
            }
            comic.setAuthor(request.getAuthor());
            if (request.getPublisher() != null) {
                comic.setPublisher(request.getPublisher().getName());
            }
            comic.setReleaseDate(request.getReleaseDate());

            // Ajouter le comic à la liste de l'utilisateur avec le statut
            userService.addComicToList(identifiant, comic, request.getStatus());

            return ResponseEntity.ok("Comic ajouté avec succès !");
        } catch (IllegalArgumentException e) {
            // Erreurs liées aux arguments invalides
            System.err.println("Erreur d'argument : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Erreur : " + e.getMessage());
        } catch (Exception e) {
            // Autres erreurs
            e.printStackTrace(); // Logs détaillés pour débogage
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    /**
     * Récupère tous les comics d'un utilisateur ayant un statut spécifique.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param status      Le statut des comics à récupérer.
     * @return Une réponse HTTP contenant la liste des comics ou une erreur si le statut est invalide.
     */
    @GetMapping("/{identifiant}/comics")
    public ResponseEntity<?> getComicsByStatus(
            @PathVariable String identifiant,
            @RequestParam("status") String status) {
        try {
            // Validation et conversion du statut
            ComicStatus comicStatus = ComicStatus.valueOf(status.toUpperCase());

            // Récupérer les comics par statut
            var comics = userService.getComicsByStatus(identifiant, comicStatus);

            return ResponseEntity.ok(comics); // Retourner la liste des comics
        } catch (IllegalArgumentException e) {
            // Erreur si le statut n'est pas valide
            System.err.println("Statut invalide : " + status);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Statut invalide : " + status);
        } catch (Exception e) {
            // Autres erreurs
            e.printStackTrace(); // Logs détaillés pour débogage
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la récupération : " + e.getMessage());
        }
    }
}
