package info11;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.net.URI;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class App extends JFrame {
	
    private String nom = "ComicTrack";
    private Color primary = new Color(109, 49, 162);
    private Font customFont = new Font("Sans Serif", Font.PLAIN, 25);

    private JPanel content = new JPanel();
    private Header header = new Header(nom, primary, customFont);
    private Sidebar sidebar = new Sidebar(primary, customFont);

    public App() {
    	setName(this.nom);
        setLayout(new BorderLayout());
        
        content.setLayout(new GridLayout(2, 4, 10, 10)); // 2 lignes, 4 colonnes
        content.setBackground(primary);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        content.add(new ComicMinia("Batman in Bethlehem", "https://comicvine.gamespot.com/a/uploads/scale_large/5/56044/1973911-batman__1940__666.jpeg"));
        content.add(new ComicMinia("Wonder Woman", "https://comicvine.gamespot.com/a/uploads/scale_large/0/4/46617-3824-55260-1-wonder-woman.jpg"));
        content.add(new ComicMinia("Hawkeye Epic Collection: Shafted", "https://comicvine.gamespot.com/a/uploads/scale_large/11182/111829875/9562445-img_6785.jpeg"));
        content.add(new ComicMinia("In the Hands of ... Mephisto!", "https://comicvine.gamespot.com/a/uploads/scale_large/11/117763/2403520-ss16.png"));
        content.add(new ComicMinia("Under the Hood, Part 1: New Business", "https://comicvine.gamespot.com/a/uploads/scale_large/0/4/67892-796-100890-1-batman.jpg"));
        content.add(new ComicMinia("The Underworld Rises Again", "https://comicvine.gamespot.com/a/uploads/scale_large/0/4/32659-4571-36430-1-superman-the-man-of.jpg"));
        content.add(new ComicMinia("What If?: Into The Multiverse Omnibus", "https://comicvine.gamespot.com/a/uploads/scale_large/11182/111829875/9562455-img_6889.jpeg"));
        content.add(new ComicMinia("Transformers", "https://comicvine.gamespot.com/a/uploads/scale_large/11161/111615891/9561887-cover.jpg"));

        /** Frame **/
        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }

    public static void main(String[] args) {
        new App();
    }
}