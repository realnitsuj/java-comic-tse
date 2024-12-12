package info11;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class Header extends JPanel {
	
	public Header(String titre, Color background, Font customFont) {
		String filtresListe[] = {"Tout", "Personnages", "Séries", "Auteurs"};

	    JButton accueil = new JButton(titre);
	    JTextField recherche = new JTextField(20); // Limiter la taille
	    JComboBox<String> filtres = new JComboBox<>(filtresListe);
	    JButton sInscrire = new JButton("S'inscrire");
	    JButton seConnecter = new JButton("Se connecter");

	    accueil.setFont(customFont);
	    recherche.setFont(customFont);
	    filtres.setFont(customFont);
	    sInscrire.setFont(customFont);
	    seConnecter.setFont(customFont);
	    
	    sInscrire.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new InscriptionView();
            }
        });
	    
	    seConnecter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ConnexionView();
            }
        });

	    setLayout(new GridBagLayout());
	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.insets = new Insets(5, 10, 5, 10); // Espacement entre composants
	    gbc.fill = GridBagConstraints.HORIZONTAL;

	    gbc.gridx = 0;
	    gbc.weightx = 0.2;
	    add(accueil, gbc);

	    gbc.gridx = 1;
	    gbc.weightx = 1; // Le champ de recherche prend plus d'espace
	    add(recherche, gbc);

	    gbc.gridx = 2;
	    gbc.weightx = 0.2;
	    add(filtres, gbc);

	    gbc.gridx = 3;
	    gbc.weightx = 0.2;
	    add(sInscrire, gbc);

	    gbc.gridx = 4;
	    gbc.weightx = 0.2;
	    add(seConnecter, gbc);

	    setBackground(background);
	    accueil.setBackground(background);
	    accueil.setForeground(Color.WHITE);
	    sInscrire.setBackground(Color.DARK_GRAY);
	    sInscrire.setForeground(Color.WHITE);
	    seConnecter.setBackground(Color.GRAY);
	    seConnecter.setForeground(Color.WHITE);
	}
	
    
}
