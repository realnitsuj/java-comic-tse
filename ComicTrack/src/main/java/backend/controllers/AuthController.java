package backend.controllers;

import backend.domain.User;
import backend.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestParam String identifiant,
                                      @RequestParam String motDePasse) {
        if (userService.userExists(identifiant)) {
            return ResponseEntity.badRequest().body("L'identifiant existe déjà !");
        }
        userService.addUser(identifiant, motDePasse);
        return ResponseEntity.ok("Inscription réussie");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String identifiant,
                                   @RequestParam String motDePasse) {
        if (!userService.userExists(identifiant)) {
            return ResponseEntity.status(404).body("Utilisateur inexistant");
        }
        if (userService.validateUser(identifiant, motDePasse)) {
            return ResponseEntity.ok("Connexion réussie");
        }
        return ResponseEntity.status(401).body("Mot de passe incorrect");
    }
}
