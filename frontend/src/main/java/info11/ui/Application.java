package src.main.java.info11.ui;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.tse.info11.BooterSpring;
import src.main.java.info11.ui.component.ComicMinia;
import src.main.java.info11.ui.component.Header;
import src.main.java.info11.ui.component.Sidebar;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.List;

public class Application extends JFrame {

    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);  // Fond mauve
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);
    private JPanel content = new JPanel(new BorderLayout());  // Panneau central contenant le scrollPane et les vignettes
    private Header header = new Header(nom, primary, customFont);  // Barre de recherche
    private Sidebar sidebar = new Sidebar(primary, customFont);  // Menu latéral
    private JScrollPane scrollPane;  // ScrollPane contenant les vignettes
    private JPanel comicsPanel;  // Panneau contenant les vignettes

    private final int COLUMNS = 4;  // Nombre de colonnes fixes

    public Application(ConfigurableApplicationContext context) {
        setName(this.nom);
        setLayout(new BorderLayout());

        // Panneau pour les vignettes
        comicsPanel = new JPanel(new GridLayout(0, COLUMNS, 10, 10));
        comicsPanel.setBackground(primary);

        // ScrollPane pour les vignettes
        scrollPane = new JScrollPane(comicsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);  // Pas de bordure autour de la scrollbar
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);  // Défilement fluide

        // Affinage de la scrollbar
        UIManager.put("ScrollBar.width", 12);  // Largeur affinée de la scrollbar
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(12, Integer.MAX_VALUE));

        // Ajouter le scrollPane directement DANS le content
        content.setBackground(primary);
        content.setBorder(new MatteBorder(0, 10, 10, 10, Color.BLACK));  // Bordure noire fine : 10px à droite et en bas
        content.add(scrollPane, BorderLayout.CENTER);  // La scrollbar est bien dans le content

        // Ajouter une bordure noire à gauche et en bas de la Sidebar
        sidebar.setBorder(new MatteBorder(0, 10, 10, 0, Color.BLACK));  // Bordure noire de 10px à gauche et en bas

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);  // Ajouter le content (qui contient le scrollPane) au centre

        header.setParentApp(this);  // Relier le Header à la fenêtre principale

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
        comicsPanel.removeAll();  // Supprimer les anciens résultats
        int totalComics = comics.size();
        int placeholders = (COLUMNS - (totalComics % COLUMNS)) % COLUMNS;  // Cases vides pour compléter la ligne

        for (ComicMinia comic : comics) {
            comicsPanel.add(comic);
        }

        // Ajouter des "placeholders" invisibles pour compléter la ligne
        for (int i = 0; i < placeholders; i++) {
            JPanel emptyPanel = new JPanel();  // Panel vide pour remplir la grille
            emptyPanel.setPreferredSize(new Dimension(200, 350));  // Taille identique à une vignette normale
            emptyPanel.setOpaque(false);  // Invisible
            comicsPanel.add(emptyPanel);
        }

        comicsPanel.revalidate();  // Re-valider pour rafraîchir l'affichage
        comicsPanel.repaint();
    }

    /**
     * Point d'entrée principal de l'application.
     */
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BooterSpring.class, args);
        SwingUtilities.invokeLater(() -> new Application(context));
    }
}
