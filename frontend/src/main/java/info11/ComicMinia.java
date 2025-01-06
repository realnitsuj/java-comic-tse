package src.main.java.info11;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URL;
import java.util.Map;
import java.util.HashMap;

public class ComicMinia extends JPanel {
        private String titre;
        private JLabel imgLabel;
        private static final Map<String, ImageIcon> imageCache = new HashMap<>();

        public ComicMinia(String titreComic, String coverURL, boolean isPublisher) {
                this.titre = titreComic;
                setOpaque(false);
                setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                setBorder(BorderFactory.createLineBorder(Color.WHITE));

                imgLabel = new JLabel("Chargement...");
                imgLabel.setForeground(Color.LIGHT_GRAY);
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

                add(Box.createVerticalGlue());
                add(imgLabel);
                add(Box.createRigidArea(new Dimension(0, 10)));
                add(lblTitle);
                add(btnPanel);
                add(Box.createRigidArea(new Dimension(0, 10)));

                // Charger l'image avec la taille adaptée
                loadImageAsync(coverURL, isPublisher);
        }

        private void loadImageAsync(String coverURL, boolean isPublisher) {
                if (imageCache.containsKey(coverURL)) {
                        imgLabel.setIcon(imageCache.get(coverURL));
                        imgLabel.setText("");
                } else {
                        new SwingWorker<ImageIcon, Void>() {
                                @Override
                                protected ImageIcon doInBackground() throws Exception {
                                        URL imageUrl = new URI(coverURL).toURL();
                                        ImageIcon imageIcon = new ImageIcon(imageUrl);
                                        // Taille différente selon le type (Publisher vs Comic)
                                        int width = isPublisher ? 200 : 250;
                                        int height = isPublisher ? 200 : 350;
                                        Image scaledImage = imageIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                                        return new ImageIcon(scaledImage);
                                }

                                @Override
                                protected void done() {
                                        try {
                                                ImageIcon icon = get();
                                                imageCache.put(coverURL, icon); // Stocke dans le cache
                                                imgLabel.setIcon(icon);
                                                imgLabel.setText("");
                                        } catch (Exception e) {
                                                imgLabel.setText("Erreur de chargement");
                                                imgLabel.setForeground(Color.RED);
                                        }
                                }
                        }.execute();
                }
        }

        public String getTitre() {
                return this.titre;
        }
}
