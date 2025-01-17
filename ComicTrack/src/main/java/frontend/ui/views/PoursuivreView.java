package frontend.ui.views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PoursuivreView extends JPanel {

    public PoursuivreView() {
        // Définir la couleur de fond (violette)
        setBackground(new Color(109, 49, 162)); // Code couleur violet
        
        // Utiliser un layout pour centrer le contenu
        setLayout(new BorderLayout());
        
        // Ajouter un titre
        JLabel title = new JLabel("Voici la liste des titres qui suivent mes dernières lectures", SwingConstants.CENTER);
        title.setFont(new Font("Sans Serif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        
        add(title, BorderLayout.CENTER);
    }
}

