package frontend.ui.component;

import javax.swing.*;
import java.awt.*;

public class Sidebar extends JPanel {

	private final Color TEXT_COLOR = Color.WHITE;

	public Sidebar(Color background, Font customFont) {
		String[] categories = {"Favoris", "À acheter", "À lire", "En cours", "Lu"};
		Font sidebarFont = customFont.deriveFont(16f);  // Police réduite

		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBackground(background);
		setPreferredSize(new Dimension(200, 0));  // Taille fixe de la Sidebar
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Padding général de la Sidebar pour éviter que tout colle aux bords

		// Titre « Bibliothèque » avec icône blanche directe
		JLabel titleLabel = new JLabel("Bibliothèque");
		ImageIcon dbIcon = new ImageIcon(getClass().getResource("/img/database-icon.png"));  // Chargement direct de l'icône blanche
		if (dbIcon != null) {
			dbIcon = resizeIcon(dbIcon, 24, 24);  // Redimensionner l'icône si besoin
			titleLabel.setIcon(dbIcon);
			titleLabel.setIconTextGap(8);  // Espace entre l'icône et le texte
		}

		titleLabel.setFont(sidebarFont.deriveFont(Font.BOLD, 18f));  // Titre légèrement plus gros
		titleLabel.setForeground(TEXT_COLOR);
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);  // Aligné à gauche de la Sidebar
		titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 0));  // Décalage de 10px à gauche pour éviter qu'il soit collé

		add(titleLabel);
		add(Box.createVerticalStrut(10));  // Petit espace sous le titre

		// Boutons de la Sidebar
		for (String category : categories) {
			JButton categoryButton = new JButton(category);
			categoryButton.setFont(sidebarFont);
			categoryButton.setForeground(TEXT_COLOR);
			categoryButton.setOpaque(false);
			categoryButton.setContentAreaFilled(false);
			categoryButton.setBorderPainted(false);
			categoryButton.setFocusPainted(false);
			categoryButton.setHorizontalAlignment(SwingConstants.LEFT);  // Texte aligné à gauche
			categoryButton.setAlignmentX(Component.LEFT_ALIGNMENT);  // Bouton aligné à gauche
			categoryButton.setBorder(BorderFactory.createEmptyBorder(5, 25, 5, 0));  // Décalage de 25px à gauche pour les boutons

			categoryButton.addMouseListener(new java.awt.event.MouseAdapter() {
				@Override
				public void mouseEntered(java.awt.event.MouseEvent e) {
					categoryButton.setForeground(new Color(200, 200, 200));  // Gris clair au survol
				}

				@Override
				public void mouseExited(java.awt.event.MouseEvent e) {
					categoryButton.setForeground(TEXT_COLOR);  // Retour au blanc
				}
			});

			add(categoryButton);
			add(Box.createVerticalStrut(10));  // Espace entre chaque bouton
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
