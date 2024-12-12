package info11;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.net.URI;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ComicMinia extends JPanel {

	public ComicMinia(String titreComic, String coverURL) {
		setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createLineBorder(Color.WHITE));
        
     // Charger et ajouter l'image
        JLabel imgLabel;
        try {
        	URL imageUrl = new URI(coverURL).toURL();
        	ImageIcon image = new ImageIcon(imageUrl);
        	Image scaledImage = image.getImage().getScaledInstance(250, 350, Image.SCALE_SMOOTH);
            imgLabel = new JLabel(new ImageIcon(scaledImage));
        } catch (Exception e) {
            imgLabel = new JLabel("Couverture non trouvée");
            imgLabel.setForeground(Color.WHITE);
        }
        imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel(titreComic);
        lblTitle.setFont(new Font("Sans Serif", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnPanel.setOpaque(false);

        JButton btnCheck = new JButton("✔");
        JButton btnAdd = new JButton("+");
        JButton btnBuy = new JButton("$");

        btnPanel.add(btnCheck);
        btnPanel.add(btnAdd);
        btnPanel.add(btnBuy);

        // Ajout des espaces flexibles pour la mise en page
        add(Box.createVerticalGlue()); // Espace flexible avant l'image
        add(imgLabel);
        add(Box.createRigidArea(new Dimension(0, 10))); // Petit espace fixe
        add(Box.createVerticalGlue()); // Espace flexible après l'image
        add(lblTitle);
        add(btnPanel);
        add(Box.createRigidArea(new Dimension(0, 10))); // Petit espace en bas

	}
}
