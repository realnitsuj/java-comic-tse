package frontend.ui.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import frontend.ui.Application;

public class Sidebar extends JPanel {

	private final Color TEXT_COLOR = Color.WHITE;

	public Sidebar(Color background, Font customFont) {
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

			        // MODIFICATION : Action spécifique pour le bouton "À acheter"
        if (category.equals("À acheter")) {
            categoryButton.addActionListener(e -> {
                Application app = (Application) SwingUtilities.getWindowAncestor(Sidebar.this);
                app.showAcheterView(); // Appeler la méthode pour afficher AcheterView
            });
        }

		// MODIFICATION : Action spécifique pour le bouton "Favoris"
		if (category.equals("Favoris")) {
			categoryButton.addActionListener(e -> {
				Application app = (Application) SwingUtilities.getWindowAncestor(Sidebar.this);
				app.showFavorisView(); // Appeler la méthode pour afficher FavorisView
			});
		}

		// MODIFICATION : Action spécifique pour le bouton "Lu"
		if (category.equals("Lu")) {
			categoryButton.addActionListener(e -> {
				Application app = (Application) SwingUtilities.getWindowAncestor(Sidebar.this);
				app.showLuView(); // Appeler la méthode pour afficher FavorisView
			});
		}

		// MODIFICATION : Action spécifique pour le bouton "À lire"
		if (category.equals("À lire")) {
			categoryButton.addActionListener(e -> {
				Application app = (Application) SwingUtilities.getWindowAncestor(Sidebar.this);
				app.showALireView(); // Appeler la méthode pour afficher ALireView
			});
		}

		// MODIFICATION : Action spécifique pour le bouton "En cours"
		if (category.equals("En cours")) {
			categoryButton.addActionListener(e -> {
				Application app = (Application) SwingUtilities.getWindowAncestor(Sidebar.this);
				app.showEnCoursView(); // Appeler la méthode pour afficher EnCoursView
			});
		}

		// MODIFICATION : Action spécifique pour le bouton "Poursuivre"
		if (category.equals("Poursuivre")) {
			categoryButton.addActionListener(e -> {
				Application app = (Application) SwingUtilities.getWindowAncestor(Sidebar.this);
				app.showPoursuivreView(); // Appeler la méthode pour afficher PoursuivreView
			});
		}

			add(categoryButton);
			add(Box.createVerticalStrut(10));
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
