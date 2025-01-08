package src.main.java.info11.ui.views;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class ComicDetailsView extends JFrame {

    private JPanel loadingPanel;  // Panneau de chargement
    private JPanel mainPanel;  // Panneau principal des détails

    public ComicDetailsView(Map<String, Object> comicData) {
        setTitle("Détails du Comic : " + comicData.getOrDefault("name", "Inconnu"));
        setSize(600, 600);
        setLocationRelativeTo(null);  // Centre la fenêtre
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // Ferme uniquement cette fenêtre

        // Couleur principale pour un affichage agréable
        Color primaryColor = new Color(50, 50, 50);

        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(primaryColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panneau de chargement
        loadingPanel = new JPanel();
        loadingPanel.setBackground(new Color(0, 0, 0, 150));
        loadingPanel.setLayout(new GridBagLayout());
        JLabel loadingLabel = new JLabel("Chargement...");
        loadingLabel.setFont(new Font("Sans Serif", Font.BOLD, 24));
        loadingLabel.setForeground(Color.WHITE);
        loadingPanel.add(loadingLabel);

        getContentPane().add(loadingPanel, BorderLayout.CENTER);
        setVisible(true);

        // Charger les détails après une petite attente pour afficher le chargement
        new Timer(10, e -> {
            ((Timer) e.getSource()).stop();
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    try {
                        Thread.sleep(100);  // Simulation d'un petit délai
                    } catch (InterruptedException ignored) {
                    }
                    createDetailsView(comicData);
                    return null;
                }

                @Override
                protected void done() {
                    getContentPane().remove(loadingPanel);
                    getContentPane().add(mainPanel, BorderLayout.CENTER);
                    revalidate();
                    repaint();
                }
            }.execute();
        }).start();
    }

    private void createDetailsView(Map<String, Object> comicData) {
        // Affichage de l'image
        JLabel imageLabel = new JLabel();
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        String coverUrl = extractNestedField(comicData, "image", "original_url", "https://via.placeholder.com/250x350.png?text=Image+non+disponible");
        ImageIcon imageIcon = new ImageIcon(new ImageIcon(coverUrl).getImage().getScaledInstance(250, 350, Image.SCALE_SMOOTH));
        imageLabel.setIcon(imageIcon);

        JLabel titleLabel = new JLabel((String) comicData.getOrDefault("name", "Titre inconnu"));
        titleLabel.setFont(new Font("Sans Serif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(imageLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Ajout du scrollable panel pour les détails
        JTextPane detailsPane = createDetailsPane(comicData);
        JScrollPane scrollPane = new JScrollPane(detailsPane);
        scrollPane.setPreferredSize(new Dimension(550, 300));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);  // Évite le dépassement horizontal
        mainPanel.add(scrollPane);
    }

    /**
     * Crée un JTextPane pour afficher tous les détails du comic.
     */
    private JTextPane createDetailsPane(Map<String, Object> comicData) {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");  // Permet d'utiliser du HTML pour un affichage formaté
        textPane.setEditable(false);  // Empêche la modification par l'utilisateur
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
                    String key = entry.getKey();
                    String formattedValue = formatValue(entry.getValue());
                    htmlContent.append("<p><strong>").append(key).append(": </strong>").append(formattedValue).append("</p>");
                }
                htmlContent.append("</body></html>");
                return null;
            }

            @Override
            protected void done() {
                textPane.setText(htmlContent.toString());  // Affiche les détails une fois chargés
                textPane.setCaretPosition(0);  // Scrolle en haut par défaut
            }
        }.execute();

        return textPane;
    }

    /**
     * Formatte une valeur pour qu'elle soit lisible dans l'interface.
     */
    private String formatValue(Object value) {
        if (value instanceof Map) {
            StringBuilder sb = new StringBuilder();
            sb.append("<ul>");
            @SuppressWarnings("unchecked")
            Map<String, Object> nestedMap = (Map<String, Object>) value;
            for (Map.Entry<String, Object> nestedEntry : nestedMap.entrySet()) {
                sb.append("<li>").append(nestedEntry.getKey()).append(": ").append(nestedEntry.getValue()).append("</li>");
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
     */
    private String extractNestedField(Map<String, Object> map, String outerKey, String innerKey, String defaultValue) {
        if (map.containsKey(outerKey) && map.get(outerKey) instanceof Map) {
            Map<?, ?> nestedMap = (Map<?, ?>) map.get(outerKey);
            if (nestedMap.containsKey(innerKey)) {
                return nestedMap.get(innerKey).toString();
            }
        }
        return defaultValue;
    }
}
