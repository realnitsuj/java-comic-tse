package frontend.ui.component;

import frontend.net.RestHttpClient;
import frontend.ui.Application;

import javax.swing.*;
import java.awt.*;

public class Sidebar extends JPanel {

    private final Color TEXT_COLOR = Color.WHITE;
    private Application parentApp;

    public Sidebar(Color background, Font customFont, Application parentApp) {
        this.parentApp = parentApp;
        String[] categories = {"Favoris", "À acheter", "À lire", "En cours", "Lu", "Poursuivre"};
        Font sidebarFont = customFont.deriveFont(16f);  // Police réduite

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(background);
        setPreferredSize(new Dimension(200, 0));  // Taille fixe de la Sidebar
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre "Bibliothèque" avec image
        JLabel titleLabel = new JLabel("Bibliothèque");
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

            categoryButton.addActionListener(e -> afficherListe(category));

            add(categoryButton);
            add(Box.createVerticalStrut(10));
        }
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
