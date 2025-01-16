package frontend.ui;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.beans.factory.annotation.Autowired;
import backend.service.comic.ComicSearcherService;
import frontend.ui.component.ComicCard;
import frontend.ui.component.Header;
import frontend.ui.component.Sidebar;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Classe principale de l'application Swing avec intégration Spring Boot.
 */
@SpringBootApplication(scanBasePackages = {"backend", "frontend.ui"})
@EntityScan(basePackages = {"backend.domain"})
@EnableJpaRepositories(basePackages = {"backend.dao"})
public class Application extends JFrame implements CommandLineRunner {

    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);  // Fond mauve
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);

    // Contenu principal (zone centrale)
    private final JPanel content = new JPanel(new BorderLayout());

    // Composants
    private final Header header;
    private final Sidebar sidebar;
    private JScrollPane scrollPane;
    private JPanel comicsPanel;
    private JPanel loadingPanel;  // Panneau de chargement

    // Paramètres d'affichage
    private final int COLUMNS = 4;           // Nombre de colonnes pour la grille de comics
    private final int SCROLLBAR_WIDTH = 12;  // Largeur de la scrollbar

    // Pagination
    private int currentPage = 0;
    private final int itemsPerPage = 12;
    private List<ComicCard> allComics = new ArrayList<>();

    // Connexion
    private boolean connected = false;
    private String identifiant;

    // Service pour les recherches (injecté par Spring)
    private final ComicSearcherService comicSearcherService;

    /**
     * Constructeur unique : lancé par Spring Boot.
     */
    @Autowired
    public Application(ComicSearcherService comicSearcherService) {
        this.comicSearcherService = comicSearcherService;

        // Initialisation des composants
        header = new Header(nom, primary, customFont);
        sidebar = new Sidebar(primary, customFont, this);

        // Configuration de la JFrame (sans la rendre visible ici)
        setName(this.nom);
        setLayout(new BorderLayout());

        // Panel pour l'affichage en grille
        comicsPanel = new JPanel(new GridLayout(0, COLUMNS, 10, 10));
        comicsPanel.setBackground(primary);

        // ScrollPane (vertical)
        scrollPane = new JScrollPane(
                comicsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);

        // Largeur de la barre de défilement
        UIManager.put("ScrollBar.width", SCROLLBAR_WIDTH);
        scrollPane.getVerticalScrollBar().setPreferredSize(
                new Dimension(SCROLLBAR_WIDTH, Integer.MAX_VALUE)
        );

        // Configuration du panel central
        content.setBackground(primary);
        content.setBorder(BorderFactory.createMatteBorder(0, 10, 10, 10, Color.BLACK));

        // Configuration de la sidebar
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 10, 10, 0, Color.BLACK));
        sidebar.setVisible(connected); // Affiche ou non la sidebar en fonction de 'connected'

        // Placement global
        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        // On passe l'instance d'Application au Header
        header.setParentApp(this);

        // Configuration finale de la fenêtre (sans la rendre visible ici)
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * Méthode run() de CommandLineRunner, lancée après le démarrage de Spring Boot.
     */
    @Override
    public void run(String... args) {
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            // Écran d'accueil (ou liste de comics par défaut)
            afficherComics(null);
        });
    }

    /**
     * Méthode pour afficher une liste de ComicCard ou
     * l'écran d'accueil si la liste est vide (null).
     */
    public void afficherComics(List<ComicCard> comics) {
        showLoading();  // Montre le panneau de chargement (UI)

        new SwingWorker<List<ComicCard>, Void>() {
            @Override
            protected List<ComicCard> doInBackground() {
                if (comics == null) {
                    // Si "comics" est null, on utilise allComics (potentiellement vide)
                    return allComics;
                } else {
                    return comics;
                }
            }

            @Override
            protected void done() {
                try {
                    allComics = get();
                    currentPage = 0;
                    refreshContent();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de l'affichage des résultats : " + e.getMessage());
                } finally {
                    hideLoading();
                }
            }
        }.execute();
    }

    /**
     * Affiche le panneau de chargement (overlay) sur la zone de contenu.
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
        content.removeAll();
        content.add(loadingPanel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    /**
     * Masque le panneau de chargement.
     */
    private void hideLoading() {
        if (loadingPanel != null) {
            content.remove(loadingPanel);
        }
        content.revalidate();
        content.repaint();
    }

    /**
     * Réactualise l'interface en affichant
     * soit l'écran d'accueil, soit la grille de comics.
     */
    private void refreshContent() {
        content.removeAll();

        if (allComics.isEmpty()) {
            content.add(creerEcranAccueil(), BorderLayout.CENTER);
        } else {
            comicsPanel.removeAll();

            int columns = 4;  // Nombre de colonnes
            int rows = (int) Math.ceil((double) itemsPerPage / columns);  // Nombre de lignes fixes

            comicsPanel.setLayout(new GridLayout(rows, columns, 10, 10));  // Grid uniforme

            int start = currentPage * itemsPerPage;
            int end = Math.min(start + itemsPerPage, allComics.size());

            // Ajout des cartes
            for (int i = start; i < end; i++) {
                comicsPanel.add(allComics.get(i));
            }

            // Ajout de panneaux vides pour compléter la grille si nécessaire
            int totalDisplayed = end - start;
            int placeholders = itemsPerPage - totalDisplayed;

            for (int i = 0; i < placeholders; i++) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setPreferredSize(new Dimension(200, 350));  // Même taille que les ComicCard
                emptyPanel.setOpaque(false);
                comicsPanel.add(emptyPanel);
            }

            JScrollPane scrollPane = new JScrollPane(comicsPanel);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            scrollPane.getVerticalScrollBar().setUnitIncrement(30);
            scrollPane.setBorder(null);

            content.add(scrollPane, BorderLayout.CENTER);
            content.add(creerPaginationPanel(), BorderLayout.SOUTH);
        }

        content.revalidate();
        content.repaint();
    }

    /**
     * Crée le panneau de pagination (Précédent / Suivant).
     */
    private JPanel creerPaginationPanel() {
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        paginationPanel.setBackground(primary);

        int totalPages = 1 + (allComics.size() - 1) / itemsPerPage;
        JLabel pageNumber = new JLabel((currentPage + 1) + " / " + totalPages, JLabel.CENTER);
        pageNumber.setForeground(Color.white);

        JButton prevButton = new JButton("Précédent");
        JButton nextButton = new JButton("Suivant");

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
     * Crée l'écran d'accueil (logo + bouton "Recommandations").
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

        // Bouton Recommandations
        JButton btnRecommandations = new JButton("Recommandations") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        btnRecommandations.setFont(customFont.deriveFont(16f));
        btnRecommandations.setPreferredSize(new Dimension(220, 40));
        btnRecommandations.setFocusPainted(false);
        btnRecommandations.setForeground(Color.WHITE);
        btnRecommandations.setBackground(new Color(130, 30, 200));
        btnRecommandations.setBorder(new LineBorder(new Color(180, 180, 180, 0), 1, true));
        btnRecommandations.setMargin(new Insets(5, 15, 5, 15));
        btnRecommandations.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnRecommandations.addActionListener(e -> fetchRecommandations());

        // Organisation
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
     * Lance la recherche "recommendations" via le comicSearcher.
     */
    private void fetchRecommandations() {
        showLoading();

        new SwingWorker<List<ComicCard>, Void>() {
            @Override
            protected List<ComicCard> doInBackground() {
                List<ComicCard> comics = new ArrayList<>();
                try {
                    JsonArray results = comicSearcherService.fetchDetails("", "recommendations");

                    for (JsonElement element : results) {
                        JsonObject jsonObject = element.getAsJsonObject();
                        String title = jsonObject.has("name")
                                ? jsonObject.get("name").getAsString()
                                : "Titre inconnu";

                        String coverUrl = jsonObject.has("image")
                                ? jsonObject.getAsJsonObject("image").get("original_url").getAsString()
                                : "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

                        // Assure-toi que l'ID est traité comme un Long
                        Long idLong;
                        try {
                            idLong = jsonObject.get("id").getAsLong();
                        } catch (NumberFormatException | UnsupportedOperationException e) {
                            // Si l'ID n'est pas un Long, le traiter comme null ou une valeur par défaut
                            idLong = null;
                        }

                        Map<String, Object> comicData = Map.of(
                                "id", idLong,
                                "name", title,
                                "image", coverUrl // Assure-toi que 'image' est une chaîne de caractères
                        );
                        System.out.println("Création de comicData : " + comicData);
                        comics.add(new ComicCard(title, coverUrl, false, comicData, Application.this));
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
                    List<ComicCard> comics = get();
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
     * Définit l'utilisateur comme connecté => sidebar visible si true, masquée si false.
     */
    public void setConnected(boolean isConnected) {
        this.connected = isConnected;
        sidebar.setVisible(isConnected);

        // Mise à jour immédiate de toutes les "ComicCard"
        for (ComicCard card : allComics) {
            card.updateButtonsVisibility();  // Affiche ou masque les boutons selon la connexion
        }

        refreshContent();  // Rafraîchit l'affichage
    }

    public boolean isConnected() {
        return connected;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    /**
     * Point d'entrée principal de l'application.
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    /**
     * Affiche les listes en fonction de la catégorie sélectionnée depuis la sidebar.
     *
     * @param category La catégorie choisie : "Favoris", "À acheter", "À lire", "En cours", "Lu".
     */
    public void afficherListe(String category) {
        showLoading();

        new SwingWorker<List<ComicCard>, Void>() {
            @Override
            protected List<ComicCard> doInBackground() {
                List<ComicCard> comics = new ArrayList<>();
                try {
                    // Exemple d'appel pour récupérer la liste de la catégorie
                    JsonArray results = comicSearcherService.fetchDetails("", category.toLowerCase());

                    for (JsonElement element : results) {
                        JsonObject jsonObject = element.getAsJsonObject();
                        String title = jsonObject.has("name")
                                ? jsonObject.get("name").getAsString()
                                : "Titre inconnu";

                        String coverUrl = jsonObject.has("image")
                                ? jsonObject.getAsJsonObject("image").get("original_url").getAsString()
                                : "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

                        // Assure-toi que l'ID est traité comme un Long
                        Long idLong;
                        try {
                            idLong = jsonObject.get("id").getAsLong();
                        } catch (NumberFormatException | UnsupportedOperationException e) {
                            // Si l'ID n'est pas un Long, le traiter comme null ou une valeur par défaut
                            idLong = null;
                        }

                        Map<String, Object> comicData = Map.of(
                                "id", idLong,
                                "name", title,
                                "image", coverUrl // Assure-toi que 'image' est une chaîne de caractères
                        );
                        System.out.println("Création de comicData : " + comicData);
                        comics.add(new ComicCard(title, coverUrl, false, comicData, Application.this));
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de la récupération des données pour la catégorie " + category + " : " + e.getMessage());
                }
                return comics;
            }

            @Override
            protected void done() {
                try {
                    List<ComicCard> comics = get();
                    afficherComics(comics);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de l'affichage des résultats pour la catégorie " + category + ".");
                } finally {
                    hideLoading();
                }
            }
        }.execute();
    }
}
