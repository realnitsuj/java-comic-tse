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

import java.awt.List;
import java.util.HashMap;
import java.util.Map;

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
            Comic comic = new Comic();
            comic.setExternalId(request.getExternalId());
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

            boolean isAdded = userService.addComicToList(identifiant, comic, request.getStatus());

            if (isAdded) {
                return ResponseEntity.ok(Map.of("message", "Comic ajouté avec succès !"));
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "Utilisateur déjà présent dans la liste."));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Erreur de validation : " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur inattendue : Une erreur est survenue."));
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
            System.out.println("Statut invalide : " + status);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Statut invalide : " + status));
        } catch (Exception e) {
            // Gestion des erreurs inattendues
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Erreur lors de la récupération des comics : " + e.getMessage()));
        }
    }

    /**
     * Méthode utilitaire pour créer une réponse d'erreur au format JSON.
     *
     * @param message Le message d'erreur.
     * @return Une Map contenant le message d'erreur.
     */
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("error", message);
        return response;
    }

    // Modification Pour Salma pour poursuivre 

    @GetMapping("/{identifiant}/continue")
    public ResponseEntity<?> getNextTitles(@PathVariable String identifiant) {
        try {
            java.util.List<Comic> nextTitles = userService.getNextTitlesForUser(identifiant);
            return ResponseEntity.ok(nextTitles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of("message", "Erreur : " + e.getMessage()));
        }
    }

}
