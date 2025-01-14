package backend.user;

import frontend.ui.Application;
import frontend.ui.views.ConnexionView;
import frontend.ui.views.InscriptionView;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class UserValidation {

    public static void validateConnexion(String identifiant, String motDePasse) {
        // Logique de validation pour la connexion (ex. affichage simple)
        System.out.println("Identifiant: " + identifiant);
        System.out.println("Mot de passe: " + motDePasse);
    }

    public static void validateInscription(String identifiant, String motDePasse) {
        // Logique de validation pour l'inscription (ex. affichage simple)
        System.out.println("Identifiant: " + identifiant);
        System.out.println("Mot de passe: " + motDePasse);
    }
}
