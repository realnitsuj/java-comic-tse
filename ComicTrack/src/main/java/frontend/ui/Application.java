package frontend.ui;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import frontend.ui.component.ComicMinia;
import frontend.ui.component.Header;
import frontend.ui.component.Sidebar;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication(scanBasePackages = {"backend"})
@EntityScan(basePackages = {"backend.domain"})  // Scanne le package contenant les entités
@EnableJpaRepositories(basePackages = {"backend.dao"})
public class Application extends JFrame {

    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);  // Fond mauve
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);

    private JPanel content = new JPanel(new BorderLayout());  // Panneau central
    private Header header = new Header(nom, primary, customFont);
    private Sidebar sidebar = new Sidebar(primary, customFont);
    private JScrollPane scrollPane;
    private JPanel comicsPanel;
    private JPanel loadingPanel;  // Nouveau panneau de chargement

    private final int COLUMNS = 4;  // Nombre de colonnes fixes
    private final int SCROLLBAR_WIDTH = 12;

    // Variables pour la pagination
    private int currentPage = 0;  // Page actuelle
    private final int itemsPerPage = 12;  // Nombre d'items par page
    private List<ComicMinia> allComics = new ArrayList<>();  // Liste complète des résultats
    
    private boolean connected = false;	// statut de connexion

    public Application(ConfigurableApplicationContext context) {
        setName(this.nom);
        setLayout(new BorderLayout());

        // Panneau pour les vignettes
        comicsPanel = new JPanel(new GridLayout(0, COLUMNS, 10, 10));
        comicsPanel.setBackground(primary);

        // ScrollPane pour scroller les vignettes
        scrollPane = new JScrollPane(
                comicsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);

        // Largeur affinée de la scrollbar
        UIManager.put("ScrollBar.width", SCROLLBAR_WIDTH);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, Integer.MAX_VALUE));

        content.setBackground(primary);
        content.setBorder(new MatteBorder(0, 10, 10, 10, Color.BLACK));

        sidebar.setBorder(new MatteBorder(0, 10, 10, 0, Color.BLACK));

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        
        sidebar.setVisible(connected);	// Considère l'état de connexion par défaut
        
        header.setParentApp(this);  // Permet au Header de pouvoir appeler afficherComics()

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);

        afficherComics(null);  // Écran d'accueil par défaut
    }

    /**
     * Affiche la liste des comics sous forme de vignettes, ou l'écran d'accueil si la liste est vide.
     */
    public void afficherComics(List<ComicMinia> comics) {
        SwingUtilities.invokeLater(() -> {
            showLoading();  // Affiche immédiatement le panneau de chargement
            content.paintImmediately(content.getBounds());  // Force le rendu immédiat pour afficher le chargement instantanément
        });

        new Timer(10, e -> {  // Très court délai pour lancer l'affichage
            ((Timer) e.getSource()).stop();
            new SwingWorker<List<ComicMinia>, Void>() {
                @Override
                protected List<ComicMinia> doInBackground() {
                    if (comics == null) {
                        return allComics;  // Utiliser la liste complète si "comics" est null
                    } else {
                        return comics;
                    }
                }

                @Override
                protected void done() {
                    try {
                        allComics = get();
                        currentPage = 0;  // Réinitialise la page actuelle
                    } catch (Exception ignored) {
                    }
                    hideLoading();  // Masquer le chargement une fois la récupération terminée
                    refreshContent();
                }
            }.execute();
        }).start();
    }

    private void showLoading() {
        if (loadingPanel == null) {
            loadingPanel = new JPanel();
            loadingPanel.setBackground(new Color(0, 0, 0, 150));  // Fond semi-transparent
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

    private void hideLoading() {
        content.remove(loadingPanel);
        content.revalidate();
        content.repaint();
    }

    private void refreshContent() {
        content.removeAll();

        if (allComics.isEmpty()) {
            // Affichage de la page d'accueil si la liste est vide
            content.add(creerEcranAccueil(), BorderLayout.CENTER);
        } else {
            int start = currentPage * itemsPerPage;
            int end = Math.min(start + itemsPerPage, allComics.size());

            comicsPanel.removeAll();
            for (int i = start; i < end; i++) {
                comicsPanel.add(allComics.get(i));
            }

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
     * Crée un panneau de pagination avec les boutons "Précédent" et "Suivant".
     */
    private JPanel creerPaginationPanel() {
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        paginationPanel.setBackground(primary);

        int totalPage = 1 + allComics.size() / itemsPerPage;
        JLabel pageNumber = new JLabel(currentPage + 1 + " / " + totalPage, JLabel.CENTER);
        pageNumber.setForeground(Color.white);
        JButton prevButton = new JButton("Précédent");
        JButton nextButton = new JButton("Suivant");

        prevButton.setEnabled(currentPage > 0);
        nextButton.setEnabled((currentPage + 1) * itemsPerPage < allComics.size());

        prevButton.addActionListener(e -> {
            currentPage--;  // Passe à la page précédente
            refreshContent();  // Rafraîchit le contenu de la page
        });

        nextButton.addActionListener(e -> {
            currentPage++;  // Passe à la page suivante
            refreshContent();  // Rafraîchit le contenu de la page
        });

        paginationPanel.add(prevButton);
        paginationPanel.add(pageNumber);
        paginationPanel.add(nextButton);

        return paginationPanel;
    }

    /**
     * Crée un écran d’accueil qui affiche un logo et un message de bienvenue.
     */
    private JPanel creerEcranAccueil() {
        JPanel accueilPanel = new JPanel();
        accueilPanel.setBackground(primary);
        accueilPanel.setLayout(new BoxLayout(accueilPanel, BoxLayout.Y_AXIS));

        ImageIcon logoIcon = null;
        try {
            logoIcon = new ImageIcon(getClass().getResource("/img/logo.png"));
        } catch (Exception e) {
            System.err.println("Logo introuvable : " + e.getMessage());
        }
        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcomeLabel = new JLabel("Bienvenue !");
        welcomeLabel.setFont(customFont.deriveFont(36f));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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
     * Permet de commuter l'état de connexion de l'application
     */
    public void commuteConnection() {
		sidebar.setVisible(!connected);
		connected = !connected;
	}
    
    public Boolean getConnection() {
		return connected;
	}

    /**
     * Point d'entrée principal de l'application.
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
