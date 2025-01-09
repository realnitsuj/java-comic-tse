package backend.user;

import frontend.ui.views.ConnexionView;
import frontend.ui.views.InscriptionView;

public class UserValidation {

    public static void main(String[] args) {
        // Pour tester la récupération des champs de connexion
        new ConnexionView();
        // Pour tester la récupération des champs d'inscription
        // new InscriptionView();
    }

    public static void validateConnexion(String identifiant, String motDePasse) {
        // Logique de validation pour la connexion
        System.out.println("Identifiant: " + identifiant);
        System.out.println("Mot de passe: " + motDePasse);
    }

    public static void validateInscription(String identifiant, String motDePasse) {
        // Logique de validation pour l'inscription
        System.out.println("Identifiant: " + identifiant);
        System.out.println("Mot de passe: " + motDePasse);
    }
}