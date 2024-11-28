package info11;

import java.awt.*;
import javax.swing.*;

public class App {
	private String nom = "ComicTrack";
	private Color primary = new Color(109, 49, 162);
	
	private JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
	private JPanel sidebar = new JPanel(new BorderLayout());
	private JPanel content = new JPanel(new BorderLayout());
	private JFrame frame;
	
	private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);
	
	public App() {
		
		this.frame = new JFrame(this.nom);
		frame.setLayout(new BorderLayout());
		
		/** Header **/
		
		String filtresListe[] = { "Tout", "Personnages", "Séries", "Auteurs" };
		
		JButton accueil = new JButton(this.nom);
		JTextField recherche = new JTextField(30);
		JComboBox<String> filtres = new JComboBox<String>(filtresListe);
		JButton sInscrire = new JButton("S'inscrire");
		JButton seConnecter = new JButton("Se connecter");
		
		accueil.setFont(customFont);
        recherche.setFont(customFont);
        filtres.setFont(customFont);
        sInscrire.setFont(customFont);
        seConnecter.setFont(customFont);
		
		header.add(accueil, BorderLayout.WEST);
		header.add(recherche, BorderLayout.CENTER);
		header.add(filtres, BorderLayout.CENTER);
		header.add(sInscrire, BorderLayout.EAST);
		header.add(seConnecter, BorderLayout.EAST);
		
        header.setBackground(primary);
		
		
		/** Sidebar **/
		
		String[] categories = {"À acheter", "À lire", "En cours", "Lu"};
		
		
		
		sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
		sidebar.setBackground(primary);
		
		sidebar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		
		//sidebar.add(Box.createVerticalGlue());
		
		for (String category : categories) {
			
            JButton categoryButton = new JButton(category);
            categoryButton.setFont(customFont);
            categoryButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(categoryButton);
            sidebar.add(Box.createRigidArea(new Dimension(200, 20)));
        }		
		
		/** Frame **/
		
		frame.add(header, BorderLayout.NORTH);
        frame.add(sidebar, BorderLayout.WEST);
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
