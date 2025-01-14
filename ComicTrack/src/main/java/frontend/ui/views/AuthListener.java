package frontend.ui.views;

import frontend.ui.Application;
import frontend.net.HttpClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Classe AuthListener gérant les actions sur les boutons
 * (connexion, inscription, annuler, etc.).
 */
public class AuthListener {

    private static final String BASE_URL = "http://localhost:8080"; // Endpoint racine sans /auth

    /**
     * Bouton "Annuler": ferme la fenêtre en cours.
     */
    public static void clicAnnuler(ActionEvent e) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();
    }

    /**
     * Bouton "S'inscrire": ferme la fenêtre de Connexion et ouvre la fenêtre d'Inscription.
     * @param e       ActionEvent
     * @param mainApp L'instance de l'application principale
     */
    public static void clicSinscrire(ActionEvent e, Application mainApp) {
        // Fermer la fenêtre de Connexion
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();

        // Ouvrir la fenêtre d'Inscription
        SwingUtilities.invokeLater(() -> new InscriptionView(mainApp));
    }

    /**
     * Bouton "Se connecter": ferme la fenêtre d'Inscription et ouvre la fenêtre de Connexion.
     * @param e       ActionEvent
     * @param mainApp L'instance de l'application principale
     */
    public static void clicSeConnecter(ActionEvent e, Application mainApp) {
        // Fermer la fenêtre d'Inscription
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor((JButton) e.getSource());
        frame.dispose();

        // Ouvrir la fenêtre de Connexion
        SwingUtilities.invokeLater(() -> new ConnexionView(mainApp));
    }

    /**
     * Bouton "Valider" dans la fenêtre de Connexion.
     * Effectue une requête POST vers /login.
     */
    public static void clicValiderConnexion(JTextField txtIdentifiant,
                                            JPasswordField txtMotDePasse,
                                            Application mainApp,
                                            JLabel lblMessage) {
        String identifiant = txtIdentifiant.getText().trim();
        String motDePasse = new String(txtMotDePasse.getPassword()).trim();

        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Veuillez renseigner l'identifiant et le mot de passe.");
            return;
        }

        try {
            // Encodage des paramètres
            String encodedIdentifiant = URLEncoder.encode(identifiant, StandardCharsets.UTF_8);
            String encodedMotDePasse = URLEncoder.encode(motDePasse, StandardCharsets.UTF_8);

            // Préparation de l'URL et des paramètres
            String url = BASE_URL + "/login";
            String urlParameters = "identifiant=" + encodedIdentifiant + "&motDePasse=" + encodedMotDePasse;

            // Effectuer la requête POST vers /login
            String response = HttpClient.sendPost(url, urlParameters);
            JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

            // Analyse de la réponse
            String message = jsonResponse.has("message") ? jsonResponse.get("message").getAsString() : "Connexion réussie";
            String status = jsonResponse.has("status") ? jsonResponse.get("status").getAsString() : "OK";

            if ("OK".equalsIgnoreCase(status)) {
                lblMessage.setForeground(new Color(0, 128, 0)); // Vert pour réussite
                lblMessage.setText(message);
                mainApp.setConnected(true);
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(txtIdentifiant);
                frame.dispose();
            } else {
                lblMessage.setForeground(Color.RED);
                lblMessage.setText(message);
            }
        } catch (Exception ex) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Erreur lors de la connexion : " + ex.getMessage());
        }
    }

    /**
     * Bouton "Valider" dans la fenêtre d'Inscription.
     * Effectue une requête POST vers /register.
     */
    public static void clicValiderInscription(JTextField txtIdentifiant,
                                              JPasswordField txtMotDePasse,
                                              Application mainApp,
                                              JLabel lblMessage) {
        String identifiant = txtIdentifiant.getText().trim();
        String motDePasse = new String(txtMotDePasse.getPassword()).trim();

        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Les champs Identifiant et Mot de passe ne doivent pas être vides.");
            return;
        }

        try {
            // Encodage des paramètres
            String encodedIdentifiant = URLEncoder.encode(identifiant, StandardCharsets.UTF_8);
            String encodedMotDePasse = URLEncoder.encode(motDePasse, StandardCharsets.UTF_8);

            // Préparation de l'URL et des paramètres
            String url = BASE_URL + "/register";
            String urlParameters = "identifiant=" + encodedIdentifiant + "&motDePasse=" + encodedMotDePasse;

            // Effectuer la requête POST vers /register
            String response = HttpClient.sendPost(url, urlParameters);
            JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

            // Analyse de la réponse
            String message = jsonResponse.has("message") ? jsonResponse.get("message").getAsString() : "Inscription réussie";
            String status = jsonResponse.has("status") ? jsonResponse.get("status").getAsString() : "OK";

            if ("OK".equalsIgnoreCase(status)) {
                lblMessage.setForeground(new Color(0, 128, 0)); // Vert pour réussite
                lblMessage.setText(message);
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(txtIdentifiant);
                frame.dispose();
                // Optionnel : ouvrir la fenêtre de connexion
                SwingUtilities.invokeLater(() -> new ConnexionView(mainApp));
            } else {
                lblMessage.setForeground(Color.RED);
                lblMessage.setText(message);
            }
        } catch (Exception ex) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Erreur lors de l'inscription : " + ex.getMessage());
        }
    }
}
