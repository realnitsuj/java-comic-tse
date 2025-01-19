package backend.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import backend.service.user.UserService;

@RestController
public class AuthController {

    private final UserService userService;

    @Autowired // Injection via le constructeur
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Endpoint pour l'inscription des utilisateurs.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param motDePasse  Le mot de passe de l'utilisateur.
     * @return Une réponse JSON avec le statut et le message.
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestParam String identifiant,
                                                        @RequestParam String motDePasse) {
        Map<String, String> response = new HashMap<>();

        if (userService.userExists(identifiant)) {
            response.put("status", "error");
            response.put("message", "L'identifiant existe déjà !");
            return ResponseEntity.badRequest().body(response);
        }

        userService.addUser(identifiant, motDePasse);
        response.put("status", "OK");
        response.put("message", "Inscription réussie");
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint pour la connexion des utilisateurs.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param motDePasse  Le mot de passe de l'utilisateur.
     * @return Une réponse JSON avec le statut et le message.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestParam String identifiant,
                                                     @RequestParam String motDePasse) {
        Map<String, String> response = new HashMap<>();

        if (!userService.userExists(identifiant)) {
            response.put("status", "error");
            response.put("message", "Utilisateur inexistant");
            return ResponseEntity.status(404).body(response);
        }

        if (userService.validateUser(identifiant, motDePasse)) {
            response.put("status", "OK");
            response.put("message", "Connexion réussie");
            return ResponseEntity.ok(response);
        }

        response.put("status", "error");
        response.put("message", "Mot de passe incorrect");
        return ResponseEntity.status(401).body(response);
    }
}
