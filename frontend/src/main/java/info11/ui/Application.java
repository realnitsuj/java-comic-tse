package src.main.java.info11.ui;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.tse.info11.BooterSpring;
import src.main.java.info11.ui.component.ComicMinia;
import src.main.java.info11.ui.component.Header;
import src.main.java.info11.ui.component.Sidebar;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Application extends JFrame {

    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);
    private JPanel content = new JPanel();  // Panneau central pour afficher les comics
    private Header header = new Header(nom, primary, customFont);  // Barre de recherche
    private Sidebar sidebar = new Sidebar(primary, customFont);  // Menu latéral
    private JScrollPane scrollPane;  // ScrollPane global pour accéder aux barres de défilement

    private final int COLUMNS = 4;  // Nombre de colonnes fixes

    public Application(ConfigurableApplicationContext context) {
        setName(this.nom);
        setLayout(new BorderLayout());

        content.setLayout(new GridLayout(0, COLUMNS, 10, 10));  // Fixe à 4 colonnes
        content.setBackground(primary);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        header.setParentApp(this);  // Relier le Header à la fenêtre principale

        scrollPane = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);  // Défilement initial
        add(scrollPane, BorderLayout.CENTER);

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }

    /**
     * Affiche la liste des comics sous forme de vignettes dans le panneau central.
     *
     * @param comics La liste des vignettes `ComicMinia` à afficher.
     */
    public void afficherComics(List<ComicMinia> comics) {
        content.removeAll();  // Supprimer les anciens résultats
        int totalComics = comics.size();
        int placeholders = (COLUMNS - (totalComics % COLUMNS)) % COLUMNS;  // Nombre de cases vides nécessaires pour compléter la ligne

        for (ComicMinia comic : comics) {
            content.add(comic);
        }

        // Ajouter des "placeholders" invisibles pour compléter la ligne
        for (int i = 0; i < placeholders; i++) {
            JPanel emptyPanel = new JPanel();  // Panel vide pour remplir la grille
            emptyPanel.setPreferredSize(new Dimension(200, 350));  // Taille identique à une vignette normale
            emptyPanel.setOpaque(false);  // Invisible
            content.add(emptyPanel);
        }

        // Ajuster la vitesse de défilement en fonction du nombre de résultats
        int scrollSpeed = Math.max(10, totalComics / 4);  // Minimum de 10 pour éviter un scroll trop lent
        scrollPane.getVerticalScrollBar().setUnitIncrement(scrollSpeed);  // Appliquer la nouvelle vitesse

        System.out.println("Vitesse de défilement ajustée à : " + scrollSpeed);

        content.revalidate();  // Re-valider le panel pour rafraîchir l'affichage
        content.repaint();
    }

    /**
     * Point d'entrée principal de l'application.
     */
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BooterSpring.class, args);
        SwingUtilities.invokeLater(() -> new Application(context));
    }
}
