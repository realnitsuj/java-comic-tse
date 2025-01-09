package frontend.ui;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import frontend.ui.component.ComicMinia;
import frontend.ui.component.Header;
import frontend.ui.component.Sidebar;
import backend.dao.ComicSearcher;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;

/**
 * Classe principale de l'application Swing.
 */
@SpringBootApplication(scanBasePackages = {"backend"})
@EntityScan(basePackages = {"backend.domain"})
@EnableJpaRepositories(basePackages = {"backend.dao"})
public class Application extends JFrame {

    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);  // Fond mauve
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);

    // Contenu principal
    private JPanel content = new JPanel(new BorderLayout());

    // Composants
    private Header header = new Header(nom, primary, customFont);
    private Sidebar sidebar = new Sidebar(primary, customFont);
    private JScrollPane scrollPane;
    private JPanel comicsPanel;
    private JPanel loadingPanel;  // Panneau de chargement

    // Paramètres
    private final int COLUMNS = 4;           // Nombre de colonnes pour l'affichage
    private final int SCROLLBAR_WIDTH = 12;  // Largeur de la scrollbar

    // Pagination
    private int currentPage = 0;
    private final int itemsPerPage = 12;
    private List<ComicMinia> allComics = new ArrayList<>();

    // Connexion (optionnel)
    private boolean connected = false;

    // Service pour les recherches
    private final ComicSearcher comicSearcher;

    /**
     * Constructeur principal, lancé par Spring Boot.
     */
    public Application(ConfigurableApplicationContext context) {
        // Récupération du Bean pour les recherches
        comicSearcher = context.getBean(ComicSearcher.class);

        // Configuration de la JFrame
        setName(this.nom);
        setLayout(new BorderLayout());

        // Panneau pour l'affichage sous forme de grille
        comicsPanel = new JPanel(new GridLayout(0, COLUMNS, 10, 10));
        comicsPanel.setBackground(primary);

        // ScrollPane avec scroll vertical
        scrollPane = new JScrollPane(
                comicsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);

        // Réglage de la largeur de la barre de défilement
        UIManager.put("ScrollBar.width", SCROLLBAR_WIDTH);
        scrollPane.getVerticalScrollBar().setPreferredSize(
                new Dimension(SCROLLBAR_WIDTH, Integer.MAX_VALUE)
        );

        // Configuration du panel central
        content.setBackground(primary);
        content.setBorder(new MatteBorder(0, 10, 10, 10, Color.BLACK));

        // Configuration de la sidebar
        sidebar.setBorder(new MatteBorder(0, 10, 10, 0, Color.BLACK));
        sidebar.setVisible(connected); // Affichage conditionnel si l'utilisateur est "connecté"

        // Agencement global
        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        // Le header a besoin de connaître l'Application pour appeler afficherComics()
        header.setParentApp(this);

        // Configuration finale de la fenêtre
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);

        // Affiche l'écran d'accueil par défaut
        afficherComics(null);
    }

    /**
     * Méthode pour afficher une liste de ComicMinia ou l'écran d'accueil si la liste est vide (null).
     */
    public void afficherComics(List<ComicMinia> comics) {
        showLoading();  // Montre le panneau de chargement

        new SwingWorker<List<ComicMinia>, Void>() {
            @Override
            protected List<ComicMinia> doInBackground() {
                if (comics == null) {
                    // Utiliser la liste complète si "comics" est null
                    return allComics;
                } else {
                    return comics;
                }
            }

            @Override
            protected void done() {
                try {
                    allComics = get();    // Récupère la liste de comics
                    currentPage = 0;      // Réinitialise la pagination
                    refreshContent();     // Met à jour l'affichage
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de l'affichage des résultats : " + e.getMessage());
                } finally {
                    hideLoading(); // Masque le panneau de chargement, succès ou erreur
                }
            }
        }.execute();
    }

    /**
     * Affiche le panneau de chargement sur le content panel.
     */
    private void showLoading() {
        if (loadingPanel == null) {
            loadingPanel = new JPanel();
            loadingPanel.setBackground(new Color(0, 0, 0, 150));
            loadingPanel.setLayout(new GridBagLayout());
            JLabel loadingLabel = new JLabel("Chargement...");
            loadingLabel.setFont(customFont.deriveFont(30f));
            loadingLabel.setForeground(Color.WHITE);
            loadingPanel.add(loadingLabel);
        }
        content.removeAll();                 // Retire tout ce qui est dans content
        content.add(loadingPanel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    /**
     * Masque le panneau de chargement et rend la main à l'UI.
     */
    private void hideLoading() {
        if (loadingPanel != null) {
            content.remove(loadingPanel);
        }
        content.revalidate();
        content.repaint();
    }

    /**
     * Réactualise l'interface en affichant soit l'écran d'accueil, soit la grille de comics.
     */
    private void refreshContent() {
        content.removeAll();  // Vide le content pour réafficher correctement

        // Si la liste est vide, on affiche l'écran d'accueil
        if (allComics.isEmpty()) {
            content.add(creerEcranAccueil(), BorderLayout.CENTER);
        } else {
            // Sinon, on affiche la liste de comics sous forme de grille
            int start = currentPage * itemsPerPage;
            int end = Math.min(start + itemsPerPage, allComics.size());

            comicsPanel.removeAll();
            for (int i = start; i < end; i++) {
                comicsPanel.add(allComics.get(i));
            }

            // Pour compléter la grille et éviter le décalage sur la dernière ligne
            int placeholders = (COLUMNS - ((end - start) % COLUMNS)) % COLUMNS;
            for (int i = 0; i < placeholders; i++) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setPreferredSize(new Dimension(200, 350));
                emptyPanel.setOpaque(false);
                comicsPanel.add(emptyPanel);
            }
            comicsPanel.revalidate();
            comicsPanel.repaint();

            content.add(scrollPane, BorderLayout.CENTER);
            content.add(creerPaginationPanel(), BorderLayout.SOUTH);
        }

        content.revalidate();
        content.repaint();
    }

    /**
     * Crée le panneau de pagination (Précédent - Page X/Y - Suivant).
     */
    private JPanel creerPaginationPanel() {
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        paginationPanel.setBackground(primary);

        int totalPage = 1 + allComics.size() / itemsPerPage;
        JLabel pageNumber = new JLabel((currentPage + 1) + " / " + totalPage, JLabel.CENTER);
        pageNumber.setForeground(Color.white);

        JButton prevButton = new JButton("Précédent");
        JButton nextButton = new JButton("Suivant");

        // Désactive ou active les boutons selon la page actuelle
        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled((currentPage + 1) * itemsPerPage < allComics.size());

        prevButton.addActionListener(e -> {
            currentPage--;
            refreshContent();
        });

        nextButton.addActionListener(e -> {
            currentPage++;
            refreshContent();
        });

        paginationPanel.add(prevButton);
        paginationPanel.add(pageNumber);
        paginationPanel.add(nextButton);

        return paginationPanel;
    }

    /**
     * Crée l'écran d'accueil (image + message + bouton).
     */
    private JPanel creerEcranAccueil() {
        JPanel accueilPanel = new JPanel(new BorderLayout());
        accueilPanel.setBackground(primary);

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(primary);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel("Bienvenue !");
        welcomeLabel.setFont(customFont.deriveFont(36f));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Logo
        ImageIcon logoIcon = null;
        try {
            logoIcon = new ImageIcon(getClass().getResource("/img/logo.png"));
        } catch (Exception e) {
            System.err.println("Logo introuvable : " + e.getMessage());
        }
        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Bouton Recommandations amélioré ---
        JButton btnRecommandations = new JButton("Recommandations") {
            // Pour un léger arrondi, on surcharge paintComponent
            @Override
            protected void paintComponent(Graphics g) {
                // Active l'antialiasing
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Couleur de fond
                g2d.setColor(getBackground());
                // Arrondi à 15 px
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        btnRecommandations.setFont(customFont.deriveFont(16f));
        btnRecommandations.setPreferredSize(new Dimension(220, 40));
        btnRecommandations.setFocusPainted(false);
        btnRecommandations.setForeground(Color.WHITE);

        // Couleur de base (violette plus vive)
        btnRecommandations.setBackground(new Color(130, 30, 200));

        // Bordure transparente + marges internes
        btnRecommandations.setBorder(new LineBorder(new Color(180, 180, 180, 0), 1, true));
        btnRecommandations.setMargin(new Insets(5, 15, 5, 15));
        btnRecommandations.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Effet survol/clic
        btnRecommandations.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnRecommandations.setBackground(new Color(150, 50, 220));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnRecommandations.setBackground(new Color(130, 30, 200));
            }
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                btnRecommandations.setBackground(new Color(100, 0, 170));
            }
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                btnRecommandations.setBackground(new Color(150, 50, 220));
            }
        });

        // Action du bouton => lancer la recherche "recommendations"
        btnRecommandations.addActionListener(e -> fetchRecommandations());

        // Organisation des composants
        centerPanel.add(Box.createVerticalGlue());
        if (logoIcon != null) {
            centerPanel.add(logoLabel);
            centerPanel.add(Box.createVerticalStrut(20));
        }
        centerPanel.add(welcomeLabel);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(btnRecommandations);
        centerPanel.add(Box.createVerticalGlue());

        accueilPanel.add(centerPanel, BorderLayout.CENTER);

        return accueilPanel;
    }

    /**
     * Lance la recherche pour récupérer les recommandations (dernieres parutions).
     */
    private void fetchRecommandations() {
        showLoading();

        new SwingWorker<List<ComicMinia>, Void>() {
            @Override
            protected List<ComicMinia> doInBackground() {
                List<ComicMinia> comics = new ArrayList<>();
                try {
                    JsonArray results = comicSearcher.fetchDetails("", "recommendations");

                    for (JsonElement element : results) {
                        JsonObject jsonObject = element.getAsJsonObject();
                        String title = jsonObject.has("name")
                                ? jsonObject.get("name").getAsString()
                                : "Titre inconnu";

                        String coverUrl = jsonObject.has("image")
                                ? jsonObject.getAsJsonObject("image").get("original_url").getAsString()
                                : "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

                        Map<String, Object> comicData = Map.of("name", title, "coverUrl", coverUrl);
                        comics.add(new ComicMinia(title, coverUrl, false, comicData));
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de la récupération des recommandations : " + e.getMessage());
                }

                return comics;
            }

            @Override
            protected void done() {
                try {
                    List<ComicMinia> comics = get();
                    afficherComics(comics);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de l'affichage des résultats.");
                } finally {
                    hideLoading();
                }
            }
        }.execute();
    }

    /**
     * Bascule l'affichage de la Sidebar pour simuler une connexion/déconnexion.
     */
    public void commuteConnection() {
        sidebar.setVisible(!connected);
        connected = !connected;
    }

    public Boolean getConnection() {
        return connected;
    }

    /**
     * Point d'entrée principal.
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
