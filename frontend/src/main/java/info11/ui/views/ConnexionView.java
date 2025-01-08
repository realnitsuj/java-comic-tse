package src.main.java.info11.ui.views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ConnexionView extends JFrame {
    private final Font customFont = new Font("Sans Serif", Font.PLAIN, 18);  // Police cohérente avec la page d'accueil

    public ConnexionView() {
        // Configuration de la fenêtre principale
        setTitle("Connexion");
        setSize(500, 350); // Taille par défaut
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // Ferme uniquement cette fenêtre
        setLocationRelativeTo(null); // Centre la fenêtre
        setResizable(false);

        // Couleur principale de fond
        Color primaryColor = new Color(50, 50, 50); // Couleur gris foncé

        // Création du conteneur principal
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(primaryColor);
        mainPanel.setLayout(new GridBagLayout()); // Pour positionner les éléments
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Marges

        // Label "Connexion"
        JLabel lblTitre = new JLabel("Connexion");
        lblTitre.setFont(customFont.deriveFont(Font.BOLD, 24));
        lblTitre.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Occupe deux colonnes
        gbc.anchor = GridBagConstraints.CENTER; // Centre le texte
        mainPanel.add(lblTitre, gbc);

        // Champ Nom d'utilisateur
        JLabel lblIdentifiant = new JLabel("Identifiant :");
        lblIdentifiant.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(lblIdentifiant, gbc);

        JTextField txtIdentifiant = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        mainPanel.add(txtIdentifiant, gbc);

        // Champ Mot de passe
        JLabel lblMotDePasse = new JLabel("Mot de passe :");
        lblMotDePasse.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(lblMotDePasse, gbc);

        JPasswordField txtMotDePasse = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_START;
        mainPanel.add(txtMotDePasse, gbc);

        // Boutons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(primaryColor);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.addActionListener(e -> dispose());  // Ferme uniquement la fenêtre
        btnAnnuler.setFont(customFont);  // Appliquer la police cohérente

        JButton btnSinscrire = new JButton("S'inscrire");
        btnSinscrire.setFont(customFont);  // Appliquer la police cohérente
        btnSinscrire.addActionListener(e -> {
            dispose();  // Fermer la fenêtre de connexion
            SwingUtilities.invokeLater(InscriptionView::new);  // Ouvrir la fenêtre d'inscription
        });

        JButton btnValider = new JButton("Valider");
        btnValider.setFont(customFont);  // Appliquer la police cohérente

        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnSinscrire);
        buttonPanel.add(btnValider);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2; // Les boutons prennent deux colonnes
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        // Ajouter le panel principal à la fenêtre
        add(mainPanel);

        // Rendre la fenêtre visible
        setVisible(true);
    }
}
