package info11;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class App {
    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);

    private JPanel header = new JPanel();
    private JPanel sidebar = new JPanel();
    private JPanel content = new JPanel();
    private JFrame frame;

    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);

    public App() {
        this.frame = new JFrame(this.nom);
        frame.setLayout(new BorderLayout());

        /** Header **/
        String filtresListe[] = {"Tout", "Personnages", "Séries", "Auteurs"};

        JButton accueil = new JButton(this.nom);
        JTextField recherche = new JTextField(20); // Limiter la taille
        JComboBox<String> filtres = new JComboBox<>(filtresListe);
        JButton sInscrire = new JButton("S'inscrire");
        JButton seConnecter = new JButton("Se connecter");

        accueil.setFont(customFont);
        recherche.setFont(customFont);
        filtres.setFont(customFont);
        sInscrire.setFont(customFont);
        seConnecter.setFont(customFont);

        header.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10); // Espacement entre composants
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.weightx = 0.2;
        header.add(accueil, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1; // Le champ de recherche prend plus d'espace
        header.add(recherche, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.2;
        header.add(filtres, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.2;
        header.add(sInscrire, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.2;
        header.add(seConnecter, gbc);

        header.setBackground(primary);
        accueil.setBackground(primary);
        accueil.setForeground(Color.WHITE);
        sInscrire.setBackground(Color.DARK_GRAY);
        sInscrire.setForeground(Color.WHITE);
        seConnecter.setBackground(Color.GRAY);
        seConnecter.setForeground(Color.WHITE);

        /** Sidebar **/
        String[] categories = {"À acheter", "À lire", "En cours", "Lu"};

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(primary);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (String category : categories) {
            JButton categoryButton = new JButton(category);
            categoryButton.setFont(customFont);
            categoryButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(categoryButton);
            sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        /** Content **/
        content.setLayout(new GridLayout(2, 4, 10, 10)); // 2 lignes, 4 colonnes
        content.setBackground(primary);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (int i = 1; i <= 8; i++) {
            JPanel card = new JPanel();
            card.setBackground(primary);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createLineBorder(Color.WHITE));

            // Charger et ajouter l'image
            JLabel imgLabel;
            try {
                ImageIcon image = new ImageIcon("placeholder.jpg"); // Chemin de l'image
                Image scaledImage = image.getImage().getScaledInstance(100, 150, Image.SCALE_SMOOTH);
                imgLabel = new JLabel(new ImageIcon(scaledImage));
            } catch (Exception e) {
                imgLabel = new JLabel("Image non trouvée");
                imgLabel.setForeground(Color.WHITE);
            }
            imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTitle = new JLabel("Comic " + i);
            lblTitle.setFont(new Font("Sans Serif", Font.BOLD, 18));
            lblTitle.setForeground(Color.WHITE);
            lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
            btnPanel.setBackground(primary);

            JButton btnCheck = new JButton("✔");
            JButton btnAdd = new JButton("+");
            JButton btnBuy = new JButton("$");

            btnPanel.add(btnCheck);
            btnPanel.add(btnAdd);
            btnPanel.add(btnBuy);

            // Ajout des espaces flexibles pour la mise en page
            card.add(Box.createVerticalGlue()); // Espace flexible avant l'image
            card.add(imgLabel);
            card.add(Box.createRigidArea(new Dimension(0, 10))); // Petit espace fixe
            card.add(Box.createVerticalGlue()); // Espace flexible après l'image
            card.add(lblTitle);
            card.add(btnPanel);
            card.add(Box.createRigidArea(new Dimension(0, 10))); // Petit espace en bas

            content.add(card);
        }

        /** Frame **/
        frame.add(header, BorderLayout.NORTH);
        frame.add(sidebar, BorderLayout.WEST);
        frame.add(content, BorderLayout.CENTER);

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new App();
    }
}