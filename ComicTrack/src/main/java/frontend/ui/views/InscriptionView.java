package frontend.ui.views;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import frontend.ui.Application;
import frontend.ui.component.Header;



/**
 * Fenêtre d'Inscription.
 */
public class InscriptionView extends JFrame {

    private final Font customFont = new Font("Sans Serif", Font.PLAIN, 18);
    private final Application mainApp;
    private JLabel lblMessage; // Label pour afficher les messages d'erreur

    public InscriptionView(Application mainApp) {
        this.mainApp = mainApp;

        setTitle("Inscription");
        setSize(500, 400); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Color primaryColor = new Color(128, 0, 255);
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(primaryColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        JLabel lblBienvenue = new JLabel("Bienvenue !");
        lblBienvenue.setFont(customFont.deriveFont(Font.BOLD, 24));
        lblBienvenue.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblBienvenue, gbc);

        // Champ Identifiant
        JLabel lblIdentifiant = new JLabel("Identifiant : ");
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
        JLabel lblMotDePasse = new JLabel("Mot de passe : ");
        lblMotDePasse.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(lblMotDePasse, gbc);

        JPasswordField txtMotDePasse = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_START;
        mainPanel.add(txtMotDePasse, gbc);

        // Champ Confirmation de mot de passe
        JLabel lblConfirmMotDePasse = new JLabel("Confirmer le mot de passe : ");
        lblConfirmMotDePasse.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(lblConfirmMotDePasse, gbc);

        JPasswordField txtConfirmMotDePasse = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_START;
        mainPanel.add(txtConfirmMotDePasse, gbc);

        // Label pour les messages d'erreur
        lblMessage = new JLabel(" "); // Initialisation avec un espace pour éviter le saut de ligne
        lblMessage.setForeground(Color.RED); // Couleur rouge pour les messages d'erreur
        lblMessage.setFont(customFont.deriveFont(Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(lblMessage, gbc);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(primaryColor);

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.setFont(customFont);
        btnAnnuler.addActionListener(Header.AuthListener::clicAnnuler);


        JButton btnSeConnecter = new JButton("Se connecter");
        btnSeConnecter.setFont(customFont);
        // On passe ActionEvent + mainApp + lblMessage
        btnSeConnecter.addActionListener(e -> Header.AuthListener.clicSeConnecter(e, mainApp));

        JButton btnValider = new JButton("Valider");
        btnValider.setFont(customFont);
        btnValider.addActionListener(e -> {
            String motDePasse = new String(txtMotDePasse.getPassword());
            String confirmMotDePasse = new String(txtConfirmMotDePasse.getPassword());

            if (!motDePasse.equals(confirmMotDePasse)) {
                lblMessage.setText("Les mots de passe ne correspondent pas.");
            } else {
                lblMessage.setText(" "); // Réinitialiser le message en cas de succès
                Header.AuthListener.clicValiderInscription(txtIdentifiant, txtMotDePasse, mainApp, lblMessage);
            }
        });

        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnSeConnecter);
        buttonPanel.add(btnValider);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
        setVisible(true);
    }
}
