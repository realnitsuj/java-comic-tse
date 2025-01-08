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

    // Panneau principal au centre (celui qui affiche soit l'accueil soit la grille)
    private JPanel content = new JPanel(new BorderLayout());

    // Barre de recherche (Header)
    private Header header = new Header(nom, primary, customFont);
    // Menu latéral (Sidebar)
    private Sidebar sidebar = new Sidebar(primary, customFont);

    // ScrollPane contenant le panneau de vignettes
    private JScrollPane scrollPane;
    // Panneau contenant les vignettes de comics
    private JPanel comicsPanel;

    private final int COLUMNS = 4;  // Nombre de colonnes fixes
    private final int SCROLLBAR_WIDTH = 12;

    public Application(ConfigurableApplicationContext context) {
        setName(this.nom);
        setLayout(new BorderLayout());

        // Panneau pour les vignettes (4 colonnes)
        comicsPanel = new JPanel(new GridLayout(0, COLUMNS, 10, 10));
        comicsPanel.setBackground(primary);

        // ScrollPane pour scroller les vignettes
        scrollPane = new JScrollPane(
                comicsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);  // Pas de bordure autour de la scrollbar
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);  // Défilement fluide

        // Largeur affinée de la scrollbar
        UIManager.put("ScrollBar.width", SCROLLBAR_WIDTH);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, Integer.MAX_VALUE));

        // Le contentPanel a un padding noir sur la droite et en bas
        content.setBackground(primary);
        content.setBorder(new MatteBorder(0, 10, 10, 10, Color.BLACK));

        // On n'ajoute PAS immédiatement scrollPane => car on veut décider
        // d'afficher l'écran d'accueil si pas de comics.

        // Bordure noire à gauche et en bas de la Sidebar
        sidebar.setBorder(new MatteBorder(0, 10, 10, 0, Color.BLACK));

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);  // On place le content

        header.setParentApp(this);  // Permet au Header de ré-injecter les résultats de recherche ici

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);

        // Au démarrage, on affiche l’écran d’accueil (puisqu'aucun comics n'est encore chargé)
        afficherComics(null);
    }

    /**
     * Affiche la liste des comics sous forme de vignettes, ou l'écran d'accueil si la liste est vide/nulle.
     */
    public void afficherComics(List<ComicMinia> comics) {
        // On supprime tout le contenu existant du panneau central
        content.removeAll();

        // Cas 1 : pas de comics => écran d’accueil
        if (comics == null || comics.isEmpty()) {
            content.add(creerEcranAccueil(), BorderLayout.CENTER);
        }
        // Cas 2 : on a des comics => affichage de la grille
        else {
            // On remet le scrollPane dans le content
            content.add(scrollPane, BorderLayout.CENTER);

            // On vide le panneau de comics, puis on y ajoute
            comicsPanel.removeAll();
            int totalComics = comics.size();
            int placeholders = (COLUMNS - (totalComics % COLUMNS)) % COLUMNS;  // Cases vides pour compléter la ligne

            // Ajout de chaque ComicMinia
            for (ComicMinia comic : comics) {
                comicsPanel.add(comic);
            }
            // Placeholders pour compléter la grille (alignement)
            for (int i = 0; i < placeholders; i++) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setPreferredSize(new Dimension(200, 350));
                emptyPanel.setOpaque(false);
                comicsPanel.add(emptyPanel);
            }
            comicsPanel.revalidate();
            comicsPanel.repaint();
        }

        // On rafraîchit le content
        content.revalidate();
        content.repaint();
    }

    /**
     * Crée un écran d’accueil qui affiche un logo au-dessus
     * puis un texte "Bienvenue !" au centre de la page.
     */
    private JPanel creerEcranAccueil() {
        // Panneau central (BoxLayout vertical)
        JPanel accueilPanel = new JPanel();
        accueilPanel.setBackground(primary);
        accueilPanel.setLayout(new BoxLayout(accueilPanel, BoxLayout.Y_AXIS));

        // Logo (à adapter selon le chemin de l’image)
        // Ex : /img/logo.png si vous le placez dans src/main/resources/img/
        ImageIcon logoIcon = null;
        try {
            logoIcon = new ImageIcon(getClass().getResource("component/img/logo.png"));
        } catch (Exception e) {
            System.err.println("Logo introuvable, vérifiez le chemin : " + e.getMessage());
        }
        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Texte "Bienvenue !"
        JLabel welcomeLabel = new JLabel("Bienvenue !");
        welcomeLabel.setFont(customFont.deriveFont(36f));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // On espace verticalement
        accueilPanel.add(Box.createVerticalGlue());
        if (logoIcon != null) {
            accueilPanel.add(logoLabel);
            accueilPanel.add(Box.createVerticalStrut(20));
        }
        accueilPanel.add(welcomeLabel);
        accueilPanel.add(Box.createVerticalGlue());

        return accueilPanel;
    }

    /**
     * Point d'entrée principal de l'application.
     */
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BooterSpring.class, args);
        SwingUtilities.invokeLater(() -> new Application(context));
    }
}
