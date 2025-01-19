// frontend/ui/views/ComicDetailsView.java
package frontend.ui.views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.net.URL;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Vue détaillée pour afficher les informations complètes d'un comic.
 */
public class ComicDetailsView extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JPanel loadingPanel;  // Panneau de chargement
    private final JPanel mainPanel;     // Panneau principal des détails

    /**
     * Constructeur de la vue des détails d'un comic.
     *
     * @param comicData Les données du comic à afficher.
     */
    public ComicDetailsView(Map<String, Object> comicData) {
        setTitle("Détails du Comic : " + comicData.getOrDefault("name", "Inconnu"));
        setSize(600, 800);
        setLocationRelativeTo(null);  // Centre la fenêtre
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // Ferme uniquement cette fenêtre

        // Couleur principale pour un affichage agréable
        Color primaryColor = new Color(50, 50, 50);

        // Initialisation du panneau principal
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(primaryColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Initialisation du panneau de chargement
        loadingPanel = new JPanel();
        loadingPanel.setBackground(new Color(0, 0, 0, 150));
        loadingPanel.setLayout(new GridBagLayout());
        JLabel loadingLabel = new JLabel("Chargement...");
        loadingLabel.setFont(new Font("Sans Serif", Font.BOLD, 24));
        loadingLabel.setForeground(Color.WHITE);
        loadingPanel.add(loadingLabel);

        // Ajout du panneau de chargement au contenu de la fenêtre
        getContentPane().add(loadingPanel, BorderLayout.CENTER);
        setVisible(true);

        // Charger les détails après une petite attente pour afficher le chargement
        new Timer(100, e -> {
            ((Timer) e.getSource()).stop();
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    // Simulation d'un délai pour afficher le panneau de chargement
                    try {
                        Thread.sleep(100);  // Simulation d'un petit délai
                    } catch (InterruptedException ignored) {
                    }
                    createDetailsView(comicData);
                    return null;
                }

                @Override
                protected void done() {
                    SwingUtilities.invokeLater(() -> {
                        getContentPane().remove(loadingPanel);
                        getContentPane().add(new JScrollPane(mainPanel), BorderLayout.CENTER);
                        revalidate();
                        repaint();
                    });
                }
            }.execute();
        }).start();
    }

    /**
     * Crée et ajoute les composants de la vue des détails au panneau principal.
     *
     * @param comicData Les données du comic à afficher.
     */
    private void createDetailsView(Map<String, Object> comicData) {
        // Affichage de l'image
        JLabel imageLabel = new JLabel();
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        String coverUrl = extractNestedField(comicData, "image", "original_url", "https://via.placeholder.com/250x350.png?text=Image+non+disponible");
        ImageIcon imageIcon = loadImageIcon(coverUrl, 250, 350);
        imageLabel.setIcon(imageIcon);

        // Affichage du titre
        JLabel titleLabel = new JLabel((String) comicData.getOrDefault("name", "Titre inconnu"));
        titleLabel.setFont(new Font("Sans Serif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ajout des composants au panneau principal
        SwingUtilities.invokeLater(() -> {
            mainPanel.add(imageLabel);
            mainPanel.add(Box.createVerticalStrut(20));
            mainPanel.add(titleLabel);
            mainPanel.add(Box.createVerticalStrut(20));

            // Ajout du panneau de détails
            JTextPane detailsPane = createDetailsPane(comicData);
            JScrollPane scrollPane = new JScrollPane(detailsPane);
            scrollPane.setPreferredSize(new Dimension(550, 300));
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);  // Évite le dépassement horizontal
            mainPanel.add(scrollPane);
        });
    }

    /**
     * Crée un JTextPane pour afficher tous les détails du comic.
     *
     * @param comicData Les données du comic à afficher.
     * @return Le JTextPane contenant les détails formatés.
     */
    private JTextPane createDetailsPane(Map<String, Object> comicData) {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");  // Permet d'utiliser du HTML pour un affichage formaté
        textPane.setEditable(false);           // Empêche la modification par l'utilisateur
        textPane.setBackground(new Color(40, 40, 40));  // Fond sombre
        textPane.setForeground(Color.WHITE);  // Texte blanc pour tout contenu non-HTML
        textPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);  // Honore les propriétés de couleur de police

        // Utilisation de SwingWorker pour améliorer la réactivité
        new SwingWorker<Void, Void>() {
            StringBuilder htmlContent = new StringBuilder();

            @Override
            protected Void doInBackground() {
                htmlContent.append("<html><body style='color: white; background-color: #282828; width: 100%; padding: 10px;'>");
                for (Map.Entry<String, Object> entry : comicData.entrySet()) {
                    String key = formatKey(entry.getKey());
                    String formattedValue = formatValue(entry.getValue());
                    htmlContent.append("<p><strong>").append(key).append(": </strong>").append(formattedValue).append("</p>");
                }
                htmlContent.append("</body></html>");
                return null;
            }

            @Override
            protected void done() {
                SwingUtilities.invokeLater(() -> {
                    textPane.setText(htmlContent.toString());  // Affiche les détails une fois chargés
                    textPane.setCaretPosition(0);             // Scrolle en haut par défaut
                });
            }
        }.execute();

        return textPane;
    }

    /**
     * Formatte une clé pour qu'elle soit lisible dans l'interface.
     *
     * @param key La clé originale.
     * @return La clé formatée.
     */
    private String formatKey(String key) {
        // Remplace les underscores par des espaces et capitalise la première lettre
        String formattedKey = key.replace("_", " ");
        if (formattedKey.length() > 0) {
            formattedKey = formattedKey.substring(0, 1).toUpperCase() + formattedKey.substring(1);
        }
        return formattedKey;
    }

    /**
     * Formatte une valeur pour qu'elle soit lisible dans l'interface.
     *
     * @param value La valeur originale.
     * @return La valeur formatée.
     */
    private String formatValue(Object value) {
        if (value instanceof Map) {
            StringBuilder sb = new StringBuilder();
            sb.append("<ul>");
            @SuppressWarnings("unchecked")
            Map<String, Object> nestedMap = (Map<String, Object>) value;
            for (Map.Entry<String, Object> nestedEntry : nestedMap.entrySet()) {
                sb.append("<li>").append(formatKey(nestedEntry.getKey())).append(": ").append(formatValue(nestedEntry.getValue())).append("</li>");
            }
            sb.append("</ul>");
            return sb.toString();
        } else if (value instanceof Iterable) {
            StringBuilder sb = new StringBuilder();
            for (Object obj : (Iterable<?>) value) {
                sb.append(obj.toString()).append(", ");
            }
            return sb.length() > 0 ? sb.substring(0, sb.length() - 2) : "Aucun élément";
        }
        return value != null ? value.toString() : "Non disponible";
    }

    /**
     * Méthode utilitaire pour extraire un champ imbriqué dans une map JSON.
     *
     * @param map          La map principale.
     * @param outerKey     La clé externe.
     * @param innerKey     La clé interne.
     * @param defaultValue La valeur par défaut si les clés ne sont pas trouvées.
     * @return La valeur extraite ou la valeur par défaut.
     */
    private String extractNestedField(Map<String, Object> map, String outerKey, String innerKey, String defaultValue) {
        if (map.containsKey(outerKey) && map.get(outerKey) instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> nestedMap = (Map<String, Object>) map.get(outerKey);
            if (nestedMap.containsKey(innerKey) && nestedMap.get(innerKey) != null) {
                return nestedMap.get(innerKey).toString();
            }
        }
        return defaultValue;
    }

    /**
     * Charge une ImageIcon à partir d'une URL et redimensionne l'image.
     *
     * @param url    L'URL de l'image.
     * @param width  La largeur souhaitée.
     * @param height La hauteur souhaitée.
     * @return L'ImageIcon redimensionnée ou une image par défaut en cas d'erreur.
     */
    private ImageIcon loadImageIcon(String url, int width, int height) {
        try {
            ImageIcon originalIcon = new ImageIcon(new URL(url));
            Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'image : " + e.getMessage());
            // Retourne une image par défaut en cas d'erreur
            ImageIcon defaultIcon = new ImageIcon("https://via.placeholder.com/250x350.png?text=Image+non+disponible");
            Image scaledImage = defaultIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        }
    }
}
