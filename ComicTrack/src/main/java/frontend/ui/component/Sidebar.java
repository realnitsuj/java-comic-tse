package frontend.ui.component;

import com.google.gson.*;
import frontend.net.RestHttpClient;
import frontend.ui.Application;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class Sidebar extends JPanel {

    private final Color TEXT_COLOR = Color.WHITE;
    private Application parentApp;
    private JLabel titleLabel = new JLabel("Bibliothèque");

    public Sidebar(Color background, Font customFont, Application parentApp) {
        this.parentApp = parentApp;
        String[] categories = {"Favoris", "À acheter", "À lire", "En cours", "Lu", "Poursuivre"};
        Font sidebarFont = customFont.deriveFont(16f);  // Police réduite

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(background);
        setPreferredSize(new Dimension(200, 0));  // Taille fixe de la Sidebar
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre "Bibliothèque" avec image
        
        ImageIcon dbIcon = new ImageIcon(getClass().getResource("/img/database-icon.png"));  // Charger l'image
        if (dbIcon != null) {
            dbIcon = resizeIcon(dbIcon, 24, 24);  // Redimensionner l'icône
            titleLabel.setIcon(dbIcon);
            titleLabel.setIconTextGap(8);  // Espace entre l'icône et le texte
        }

        titleLabel.setFont(sidebarFont.deriveFont(Font.BOLD, 18f));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 0));

        add(titleLabel);
        add(Box.createVerticalStrut(10));

        // Boutons de la Sidebar
        for (String category : categories) {
            JButton categoryButton = new JButton(category);
            categoryButton.setFont(sidebarFont);
            categoryButton.setForeground(TEXT_COLOR);
            categoryButton.setOpaque(false);
            categoryButton.setContentAreaFilled(false);
            categoryButton.setBorderPainted(false);
            categoryButton.setFocusPainted(false);
            categoryButton.setHorizontalAlignment(SwingConstants.LEFT);
            categoryButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            categoryButton.setBorder(BorderFactory.createEmptyBorder(5, 25, 5, 0));

            categoryButton.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    categoryButton.setForeground(new Color(200, 200, 200));
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    categoryButton.setForeground(TEXT_COLOR);
                }
            });

            categoryButton.addActionListener(e -> construireVignetteSimple(category));

            add(categoryButton);
            add(Box.createVerticalStrut(10));
        }
    }
    
    public void updateConnexion() {
    	titleLabel.setText("<html>Bibliothèque de " + parentApp.getIdentifiant() + "</html>");
    }

    private void afficherListe(String category) {
        try {
            String status = convertirCategorieEnStatus(category);
            String url = "http://localhost:8080/users/" + parentApp.getIdentifiant() + "/comics?status=" + status;
            String response = RestHttpClient.sendGet(url);
            parentApp.afficherListe(response);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'affichage : " + e.getMessage());
        }
    }

    private void construireVignetteSimple(String category) {
        try {
            String status = convertirCategorieEnStatus(category);
            String url = "http://localhost:8080/users/" + parentApp.getIdentifiant() + "/comics?status=" + status;
            String response = RestHttpClient.sendGet(url);

            // LOG POUR DEBUG
            System.out.println("Réponse brute de l'API : " + response);

            JsonArray jsonArray = JsonParser.parseString(response).getAsJsonArray();
            List<ComicCard> comics = new ArrayList<>();

            for (JsonElement element : jsonArray) {
                JsonObject jsonObject = element.getAsJsonObject();

                // Vérifier si l'objet contient "comic"
                if (!jsonObject.has("comic") || jsonObject.get("comic").isJsonNull()) {
                    System.out.println("L'objet JSON ne contient pas de champ 'comic' ou il est null.");
                    continue; // Passer au prochain élément si 'comic' n'est pas présent
                }

                JsonObject comicObject = jsonObject.getAsJsonObject("comic");

                // Récupérer le titre depuis 'comic.title'
                String title = comicObject.has("title") && !comicObject.get("title").isJsonNull()
                        ? comicObject.get("title").getAsString()
                        : "Titre inconnu";

                // Récupérer l'URL de couverture depuis 'comic.coverImage'
                String coverUrl = comicObject.has("coverImage") && !comicObject.get("coverImage").isJsonNull()
                        ? comicObject.get("coverImage").getAsString()
                        : "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

                // Créer une Map pour image avec 'original_url' (si nécessaire)
                Map<String, Object> imageMap = new HashMap<>();
                if (coverUrl != null) {
                    imageMap.put("original_url", coverUrl);
                }

                // Créer une Map pour comicData en incluant les détails nécessaires
                Map<String, Object> comicData = new HashMap<>();
                comicData.put("id", jsonObject.has("id") && !jsonObject.get("id").isJsonNull()
                        ? jsonObject.get("id").getAsLong()
                        : null);
                comicData.put("externalId", comicObject.has("externalId") && !comicObject.get("externalId").isJsonNull()
                        ? comicObject.get("externalId").getAsLong()
                        : null);
                comicData.put("title", title);
                comicData.put("name", title); // Assurer que 'name' existe pour la compatibilité
                comicData.put("image", imageMap);

                // Ajouter d'autres champs si nécessaire (description, etc.)
                comicData.put("description", comicObject.has("description") && !comicObject.get("description").isJsonNull()
                        ? comicObject.get("description").getAsString()
                        : "Pas de description disponible");

                System.out.println("Création de comicData : " + comicData);

                comics.add(new ComicCard(title, coverUrl, false, comicData, parentApp));
            }

            parentApp.afficherComics(comics);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'affichage des vignettes : " + e.getMessage());
            e.printStackTrace(); // LOG POUR DEBUG
        }
    }





    private String convertirCategorieEnStatus(String category) {
        switch (category) {
            case "Favoris":
                return "FAVORITE";
            case "À acheter":
                return "TO_BUY";
            case "À lire":
                return "TO_READ";
            case "En cours":
                return "READING";
            case "Lu":
                return "READ";
            default:
                throw new IllegalArgumentException("Catégorie inconnue : " + category);
        }
    }

    /**
     * Méthode pour redimensionner une icône.
     */
    private ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}
