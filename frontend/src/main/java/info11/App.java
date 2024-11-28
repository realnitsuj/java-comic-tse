package info11;

import java.awt.*;
import javax.swing.*;

public class App {
	private String nom = "ComicTrack";
	
	private JPanel header = new JPanel(new FlowLayout(FlowLayout.LEADING));
	private JPanel sidebar = new JPanel(new BorderLayout());
	private JPanel content = new JPanel(new BorderLayout());
	private JFrame frame;
	
	public App() {
		
		this.frame = new JFrame(this.nom);
		frame.setLayout(new BorderLayout());
		
		/** Header **/
		JButton accueil = new JButton(this.nom);
		JTextField recherche = new JTextField(30);
		
		JButton sInscrire = new JButton("S'inscrire");
		JButton seConnecter = new JButton("Se connecter");
		
		header.add(accueil, BorderLayout.WEST);
		header.add(recherche, BorderLayout.CENTER);
		header.add(sInscrire, BorderLayout.EAST);
		header.add(seConnecter, BorderLayout.EAST);
		
        header.setBackground(Color.LIGHT_GRAY);
		
		
		/** Sidebar **/
		
		String[] categories = {"Bibliothèque", "Recommandations", "Paramètres"};
				
		
		frame.add(header, BorderLayout.NORTH); // En-tête en haut
        frame.add(sidebar, BorderLayout.WEST); // Sidebar à gauche
        frame.add(content, BorderLayout.CENTER);
		
		frame.pack();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		frame.setVisible(true);
	}
	
	public static void main(String[] args) {
		new App();
	}
}
