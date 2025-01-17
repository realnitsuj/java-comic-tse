package frontend.ui.component;

import frontend.ui.Application;
import frontend.ui.views.ComicDetailsView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class ComicCard extends JPanel {
        private String titre;
        private JLabel imgLabel;
        private static final Map<String, ImageIcon> imageCache = new HashMap<>();
        private Map<String, Object> comicData;
        private Application parentApplication;
        private JPanel btnPanel;
        private JButton btnFavoris;
        private JButton btnListeAchat;
        private JButton btnALire;
        private JButton btnLectureEnCours;
        private JButton btnTermine;

        public ComicCard(String titreComic, String coverURL, boolean isPublisher, Map<String, Object> comicData, Application parentApplication) {
                this.titre = titreComic;
                this.comicData = comicData;
                this.parentApplication = parentApplication;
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
                textPanel.add(Box.createVerticalStrut(10));

                btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
                btnPanel.setOpaque(false);

                btnFavoris = new JButton("⭐");
                btnListeAchat = new JButton("🛒");
                btnALire = new JButton("📚");
                btnLectureEnCours = new JButton("📖");
                btnTermine = new JButton("🏁");

                Dimension btnSize = new Dimension(40, 30);
                btnFavoris.setPreferredSize(btnSize);
                btnListeAchat.setPreferredSize(btnSize);
                btnALire.setPreferredSize(btnSize);
                btnLectureEnCours.setPreferredSize(btnSize);
                btnTermine.setPreferredSize(btnSize);

                if (parentApplication.isConnected()) {
                        if (isPublisher) {
                                btnPanel.add(btnFavoris);
                        } else {
                                btnPanel.add(btnFavoris);
                                btnPanel.add(btnListeAchat);
                                btnPanel.add(btnALire);
                                btnPanel.add(btnLectureEnCours);
                                btnPanel.add(btnTermine);
                        }
                }

                textPanel.add(btnPanel);
                add(imagePanel, BorderLayout.CENTER);
                add(textPanel, BorderLayout.SOUTH);
                loadImageAsync(coverURL, isPublisher);

                imgLabel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                                new ComicDetailsView(comicData);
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

        public void updateButtonsVisibility() {
                btnPanel.removeAll();
                if (parentApplication.isConnected()) {
                        if ((boolean) comicData.getOrDefault("isPublisher", false)) {
                                btnPanel.add(btnFavoris);
                        } else {
                                btnPanel.add(btnFavoris);
                                btnPanel.add(btnListeAchat);
                                btnPanel.add(btnALire);
                                btnPanel.add(btnLectureEnCours);
                                btnPanel.add(btnTermine);
                        }
                }
                revalidate();
                repaint();
        }
}
