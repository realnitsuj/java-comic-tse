package frontend.ui.views;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import frontend.net.RestHttpClient;
import frontend.ui.Application;
import frontend.ui.component.Header;

/**
 * Fenêtre de Connexion.
 */
public class ConnexionView extends JFrame {

    private final Font customFont = new Font("Sans Serif", Font.PLAIN, 18);
    private final Application mainApp;
    private JLabel lblMessage; // Ajout du JLabel pour les messages

    public ConnexionView(Application mainApp) {
        this.mainApp = mainApp;

        setTitle("Connexion");
        setSize(500, 400); // Augmenter la taille pour accueillir le JLabel
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Color primaryColor = new Color(50, 50, 50);
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(primaryColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel lblConnexion = new JLabel("Connexion");
        lblConnexion.setFont(customFont.deriveFont(Font.BOLD, 24));
        lblConnexion.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblConnexion, gbc);

        // Label + champ Identifiant
        JLabel lblIdentifiant = new JLabel("Identifiant : ");
        lblIdentifiant.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(lblIdentifiant, gbc);

        JTextField txtIdentifiant = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(txtIdentifiant, gbc);

        // Label + champ Mot de passe
        JLabel lblMotDePasse = new JLabel("Mot de passe : ");
        lblMotDePasse.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(lblMotDePasse, gbc);

        JPasswordField txtMotDePasse = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(txtMotDePasse, gbc);

        // Label pour les messages
        lblMessage = new JLabel(" "); // Initialiser avec un espace pour éviter le saut de ligne
        lblMessage.setForeground(Color.RED); // Couleur par défaut pour les erreurs
        lblMessage.setFont(customFont.deriveFont(Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(lblMessage, gbc);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(primaryColor);

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.setFont(customFont);
        btnAnnuler.addActionListener(Header.AuthListener::clicAnnuler);

        JButton btnSinscrire = new JButton("S'inscrire");
        btnSinscrire.setFont(customFont);
        // On passe e + mainApp (2 paramètres) + lblMessage
        btnSinscrire.addActionListener(e -> Header.AuthListener.clicSinscrire(e, mainApp));

        JButton btnValider = new JButton("Valider");
        btnValider.setFont(customFont);
        // On passe le champ identifiant, mot de passe + mainApp + lblMessage
        btnValider.addActionListener(e -> clicValiderConnexion(txtIdentifiant, txtMotDePasse, mainApp, lblMessage));

        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnSinscrire);
        buttonPanel.add(btnValider);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
        setVisible(true);
    }

    /**
     * Gère l'action de validation de la connexion.
     */
    private void clicValiderConnexion(JTextField txtIdentifiant,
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

        // Effectue la connexion avec l'identifiant et le mot de passe
        try {
            // Encodage des paramètres
            String encodedIdentifiant = URLEncoder.encode(identifiant, StandardCharsets.UTF_8);
            String encodedMotDePasse = URLEncoder.encode(motDePasse, StandardCharsets.UTF_8);

            // Préparation de l'URL et des paramètres
            String url = "http://localhost:8080/login";  // URL de l'API pour la connexion
            String urlParameters = "identifiant=" + encodedIdentifiant +
                    "&motDePasse=" + encodedMotDePasse;

            // Effectuer la requête POST vers /login
            String response = RestHttpClient.sendPost(url, urlParameters);
            JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

            if ("OK".equalsIgnoreCase(jsonResponse.get("status").getAsString())) {
                // Si la connexion est réussie, on met à jour l'ID utilisateur
                mainApp.setIdentifiant(identifiant);  // L'identifiant est enregistré dans l'application
                mainApp.setConnected(true);  // L'utilisateur est connecté
                lblMessage.setForeground(new Color(0, 128, 0)); // Vert pour la réussite
                lblMessage.setText("Connexion réussie !");
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(txtIdentifiant);
                frame.dispose();
            } else {
                lblMessage.setForeground(Color.RED);
                lblMessage.setText(jsonResponse.get("message").getAsString());
            }
        } catch (Exception ex) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Erreur lors de la connexion : " + ex.getMessage());
        }
    }
}
