package frontend.ui.views;

import frontend.net.HttpClient;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Classe Listener gérant les actions sur les boutons de connexion/inscription.
 * Dans cet exemple, on appelle un contrôleur AuthController dans le backend via HTTP POST.
 */
public class Listener {

    /**
     * Bouton "Annuler" : ferme simplement la fenêtre en cours.
     */
    public static void clicAnnuler(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
    }

    /**
     * Bouton "S'inscrire" : ferme la fenêtre de Connexion et ouvre la fenêtre d'Inscription.
     */
    public static void clicSinscrire(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
        SwingUtilities.invokeLater(InscriptionView::new);
    }

    /**
     * Bouton "Se connecter" : ferme la fenêtre d'Inscription et ouvre la fenêtre de Connexion.
     */
    public static void clicSeConnecter(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
        SwingUtilities.invokeLater(ConnexionView::new);
    }

    /**
     * Bouton "Valider" dans la fenêtre de Connexion.
     * Envoie une requête POST à l'endpoint /auth/login pour vérifier l'utilisateur.
     */
    public static void clicValiderConnexion(JTextField txtIdentifiant, JPasswordField txtMotDePasse) {
        String identifiant = txtIdentifiant.getText().trim();
        String motDePasse = new String(txtMotDePasse.getPassword()).trim();

        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Veuillez renseigner l'identifiant et le mot de passe.");
            return;
        }

        try {
            // Construction de l'URL d'appel : POST /auth/login
            String endpoint = "http://localhost:8080/auth/login?"
                    + "identifiant=" + URLEncoder.encode(identifiant, StandardCharsets.UTF_8)
                    + "&motDePasse=" + URLEncoder.encode(motDePasse, StandardCharsets.UTF_8);

            // Appel HTTP POST via HttpClient
            String response = HttpClient.sendPost(endpoint);

            // Si le code HTTP est 200, on est ici dans le bloc try, donc c'est OK
            JOptionPane.showMessageDialog(null, "Connexion réussie ! Réponse du serveur : " + response);
            System.out.println("Connexion réussie pour " + identifiant);

            // TODO : Rediriger l'utilisateur vers une autre vue si besoin (page principale, etc.).

        } catch (Exception ex) {
            // Gestion des codes d'erreur ou exceptions
            JOptionPane.showMessageDialog(null,
                    "Erreur lors de la connexion : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Bouton "Valider" dans la fenêtre d'Inscription.
     * Envoie une requête POST à l'endpoint /auth/register pour créer un nouvel utilisateur.
     */
    public static void clicValiderInscription(JTextField txtIdentifiant, JPasswordField txtMotDePasse) {
        String identifiant = txtIdentifiant.getText().trim();
        String motDePasse = new String(txtMotDePasse.getPassword()).trim();

        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Attention, les champs Identifiant et Mot de passe ne doivent pas être vides.");
            return;
        }

        try {
            // Construction de l'URL d'appel : POST /auth/register
            String endpoint = "http://localhost:8080/auth/register?"
                    + "identifiant=" + URLEncoder.encode(identifiant, StandardCharsets.UTF_8)
                    + "&motDePasse=" + URLEncoder.encode(motDePasse, StandardCharsets.UTF_8);

            // Appel HTTP POST via HttpClient
            String response = HttpClient.sendPost(endpoint);

            JOptionPane.showMessageDialog(null, "Inscription réussie ! Réponse du serveur : " + response);
            System.out.println("Inscription réussie - Identifiant: " + identifiant);

            // TODO : Fermer la fenêtre et ouvrir la fenêtre de connexion, par exemple
            // SwingUtilities.invokeLater(ConnexionView::new);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Erreur lors de l’inscription : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
