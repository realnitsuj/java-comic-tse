package src.main.java.info11.ui.component;

import src.main.java.info11.ui.views.ComicDetailsView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class ComicMinia extends JPanel {
        private String titre;
        private JLabel imgLabel;
        private static final Map<String, ImageIcon> imageCache = new HashMap<>();
        private Map<String, Object> comicData;  // Stocke les informations du comic

        public ComicMinia(String titreComic, String coverURL, boolean isPublisher, Map<String, Object> comicData) {
                this.titre = titreComic;
                this.comicData = comicData;  // Stocker les données pour l'affichage des détails
                setOpaque(false);
                setLayout(new BorderLayout());
                setBorder(BorderFactory.createLineBorder(Color.WHITE));
                setPreferredSize(new Dimension(200, 350));

                JPanel imagePanel = new JPanel();
                imagePanel.setLayout(new BorderLayout());
                imgLabel = new JLabel("Chargement...", JLabel.CENTER);
                imgLabel.setForeground(Color.LIGHT_GRAY);
                imagePanel.add(imgLabel, BorderLayout.CENTER);

                JPanel textPanel = new JPanel();
                textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
                textPanel.setOpaque(false);

                JLabel lblTitle = new JLabel(titreComic);
                lblTitle.setFont(new Font("Sans Serif", Font.BOLD, 16));
                lblTitle.setForeground(Color.WHITE);
                lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

                textPanel.add(lblTitle);
                textPanel.add(Box.createVerticalStrut(10));  // Espacement sous le titre

                JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
                btnPanel.setOpaque(false);
                JButton btnCheck = new JButton("✔");
                JButton btnAdd = new JButton("+");
                JButton btnBuy = new JButton("$");
                btnPanel.add(btnCheck);
                btnPanel.add(btnAdd);
                btnPanel.add(btnBuy);

                textPanel.add(btnPanel);

                add(imagePanel, BorderLayout.CENTER);
                add(textPanel, BorderLayout.SOUTH);

                // Charger l'image avec la taille adaptée
                loadImageAsync(coverURL, isPublisher);

                // Événement pour un clic simple sur l'image
                imgLabel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                                new ComicDetailsView(comicData);  // Ouvre la fenêtre des détails
                        }
                });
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
                                        int width = 180;
                                        int height = 250;
                                        Image scaledImage = imageIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                                        return new ImageIcon(scaledImage);
                                }

                                @Override
                                protected void done() {
                                        try {
                                                ImageIcon icon = get();
                                                imageCache.put(coverURL, icon);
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
