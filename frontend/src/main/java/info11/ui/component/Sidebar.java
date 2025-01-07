package src.main.java.info11.ui.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

public class Sidebar extends JPanel {
	
	public Sidebar(Color background, Font customFont) {
		String[] categories = {"À acheter", "À lire", "En cours", "Lu"};
	
	    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
	    setBackground(background);
	    setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
	
	    for (String category : categories) {
	        JButton categoryButton = new JButton(category);
	        categoryButton.setFont(customFont);
	        categoryButton.setAlignmentX(Component.CENTER_ALIGNMENT);
	        add(categoryButton);
	        add(Box.createRigidArea(new Dimension(0, 20)));
	    }
	}
	
}
