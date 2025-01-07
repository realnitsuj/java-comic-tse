package src.main.java.info11;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.awt.*;
import java.util.List;  // Import correct pour les collections


public class App extends JFrame {

    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);
    private JPanel content = new JPanel(); // Panneau central pour afficher les comics
    private Header header = new Header(nom, primary, customFont); // Barre de recherche
    private Sidebar sidebar = new Sidebar(primary, customFont); // Menu latéral

    public App(ConfigurableApplicationContext context) {
        setName(this.nom);
        setLayout(new BorderLayout());

        // GridLayout avec 4 colonnes et autant de lignes que nécessaire
        content.setLayout(new GridLayout(0, 4, 10, 10)); // 4 colonnes, espacement horizontal et vertical de 10 pixels
        content.setBackground(primary);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        header.setParentApp(this); // Relier le Header à la fenêtre principale

        JScrollPane scrollPane = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }

    public void afficherComics(List<ComicMinia> comics) {
        content.removeAll();
        for (ComicMinia comic : comics) {
            content.add(comic);
        }
        content.revalidate();
        content.repaint();
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(org.tse.info11.Info11Application.class, args);
        SwingUtilities.invokeLater(() -> new App(context));
    }
}
