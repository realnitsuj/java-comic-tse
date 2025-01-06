package src.main.java.info11;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class InscriptionView extends JFrame {
    public InscriptionView() {
        // Configuration de la fenêtre principale
        setTitle("Inscription");
        setSize(500, 300); // Taille par défaut
        setAlwaysOnTop(true);
        setLocationRelativeTo(null); // Centrer la fenêtre
        setResizable(false);

        // Couleur principale de fond
        Color primaryColor = new Color(128, 0, 255); // Couleur violette

        // Création du conteneur principal
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(primaryColor);
        mainPanel.setLayout(new GridBagLayout()); // Pour positionner les éléments
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Marges

        // Label "Bienvenue !"
        JLabel lblBienvenue = new JLabel("Bienvenue !");
        lblBienvenue.setFont(new Font("Sans Serif", Font.BOLD, 24));
        lblBienvenue.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Occupe deux colonnes
        gbc.anchor = GridBagConstraints.CENTER; // Centre le texte
        mainPanel.add(lblBienvenue, gbc);

        // Champ Identifiant
        JLabel lblIdentifiant = new JLabel("Identifiant :");
        lblIdentifiant.setFont(new Font("Sans Serif", Font.PLAIN, 18));
        lblIdentifiant.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(lblIdentifiant, gbc);

        JTextField txtIdentifiant = new JTextField(20);
        txtIdentifiant.setFont(new Font("Sans Serif", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        mainPanel.add(txtIdentifiant, gbc);

        // Champ Mot de passe
        JLabel lblMotDePasse = new JLabel("Mot de passe :");
        lblMotDePasse.setFont(new Font("Sans Serif", Font.PLAIN, 18));
        lblMotDePasse.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(lblMotDePasse, gbc);

        JPasswordField txtMotDePasse = new JPasswordField(20);
        txtMotDePasse.setFont(new Font("Sans Serif", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_START;
        mainPanel.add(txtMotDePasse, gbc);

        // Boutons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(primaryColor);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Dispose the second window (close it)
                dispose();
            }
        });
        btnAnnuler.setBackground(Color.RED);
        btnAnnuler.setForeground(Color.WHITE);
        btnAnnuler.setFont(new Font("Sans Serif", Font.PLAIN, 16));

        JButton btnSeConnecter = new JButton("Se connecter");
        btnSeConnecter.setBackground(Color.GRAY);
        btnSeConnecter.setForeground(Color.WHITE);
        btnSeConnecter.setFont(new Font("Sans Serif", Font.PLAIN, 16));

        JButton btnValider = new JButton("Valider");
        btnValider.setBackground(Color.GREEN);
        btnValider.setForeground(Color.WHITE);
        btnValider.setFont(new Font("Sans Serif", Font.PLAIN, 16));

        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnSeConnecter);
        buttonPanel.add(btnValider);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2; // Les boutons prennent deux colonnes
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        // Ajouter le panel principal à la fenêtre
        add(mainPanel);

        // Rendre la fenêtre visible
        setVisible(true);
    }

}