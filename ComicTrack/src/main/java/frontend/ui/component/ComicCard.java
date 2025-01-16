package frontend.ui.component;

import backend.domain.ComicStatus;
import backend.dto.AddComicRequest;
import backend.dto.Origin;
import backend.dto.Publisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import frontend.net.RestHttpClient;
import frontend.ui.Application;
import frontend.ui.views.ComicDetailsView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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

                btnFavoris.addActionListener(e -> envoyerVersListe("FAVORITE"));
                btnListeAchat.addActionListener(e -> envoyerVersListe("TO_BUY"));
                btnALire.addActionListener(e -> envoyerVersListe("TO_READ"));
                btnLectureEnCours.addActionListener(e -> envoyerVersListe("READING"));
                btnTermine.addActionListener(e -> envoyerVersListe("READ"));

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

        private void envoyerVersListe(String status) {
                if (!parentApplication.isConnected()) {
                        JOptionPane.showMessageDialog(this, "Vous devez être connecté pour ajouter un comic à une liste.");
                        return;
                }

                String identifiant = parentApplication.getIdentifiant();
                if (identifiant == null || identifiant.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Identifiant utilisateur manquant. Vous devez être connecté.");
                        return;
                }

                // Vérification stricte de l'ID
                if (comicData.get("id") == null) {
                        JOptionPane.showMessageDialog(this, "L'ID du comic est obligatoire.");
                        return;
                }

                try {
                        // Créer l'objet AddComicRequest
                        AddComicRequest addComicRequest = new AddComicRequest();
                        addComicRequest.setStatus(ComicStatus.valueOf(status));

                        // Assurer que l'ID est un Long sans décimales
                        Object idObj = comicData.get("id");
                        if (idObj instanceof Number) {
                                addComicRequest.setId(((Number) idObj).longValue());
                        } else {
                                throw new RuntimeException("ID du comic invalide");
                        }

                        // Traiter les champs optionnels
                        addComicRequest.setTitle((String) comicData.getOrDefault("name", "Titre inconnu"));
                        addComicRequest.setDescription((String) comicData.getOrDefault("description", "Pas de description disponible"));

                        // Traiter l'image si elle est présente
                        if (comicData.get("image") != null) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> imageMap = (Map<String, Object>) comicData.get("image");
                                backend.dto.Image image = new backend.dto.Image();
                                image.setIconUrl((String) imageMap.getOrDefault("icon_url", null));
                                image.setMediumUrl((String) imageMap.getOrDefault("medium_url", null));
                                image.setScreenUrl((String) imageMap.getOrDefault("screen_url", null));
                                image.setScreenLargeUrl((String) imageMap.getOrDefault("screen_large_url", null));
                                image.setSmallUrl((String) imageMap.getOrDefault("small_url", null));
                                image.setSuperUrl((String) imageMap.getOrDefault("super_url", null));
                                image.setThumbUrl((String) imageMap.getOrDefault("thumb_url", null));
                                image.setTinyUrl((String) imageMap.getOrDefault("tiny_url", null));
                                image.setOriginalUrl((String) imageMap.getOrDefault("original_url", null));
                                image.setImageTags((String) imageMap.getOrDefault("image_tags", null));
                                addComicRequest.setImage(image);
                        }

                        // Traiter l'origine si présente
                        if (comicData.get("origin") != null) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> originMap = (Map<String, Object>) comicData.get("origin");
                                Origin origin = new Origin();
                                origin.setApiDetailUrl((String) originMap.getOrDefault("api_detail_url", null));
                                origin.setId(originMap.get("id") != null ? ((Number) originMap.get("id")).doubleValue() : null);
                                origin.setName((String) originMap.getOrDefault("name", null));
                                addComicRequest.setOrigin(origin);
                        }

                        // Traiter le publisher si présent
                        if (comicData.get("publisher") != null) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> publisherMap = (Map<String, Object>) comicData.get("publisher");
                                Publisher publisher = new Publisher();
                                publisher.setApiDetailUrl((String) publisherMap.getOrDefault("api_detail_url", null));
                                publisher.setId(publisherMap.get("id") != null ? ((Number) publisherMap.get("id")).doubleValue() : null);
                                publisher.setName((String) publisherMap.getOrDefault("name", null));
                                addComicRequest.setPublisher(publisher);
                        }

                        // Traiter les autres champs optionnels
                        addComicRequest.setReleaseDate((String) comicData.getOrDefault("releaseDate", null));
                        addComicRequest.setAuthor((String) comicData.getOrDefault("author", null));

                        // Envoyer les données JSON au serveur
                        ObjectMapper objectMapper = new ObjectMapper();
                        String jsonBody = objectMapper.writeValueAsString(addComicRequest);
                        String url = "http://localhost:8080/users/" +
                                URLEncoder.encode(identifiant, StandardCharsets.UTF_8) + "/comics";
                        String response = RestHttpClient.sendPostJson(url, jsonBody);

                        JOptionPane.showMessageDialog(this, "Ajouté à la liste : " + status);
                } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout : " + e.getMessage());
                }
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
                                        // Utilisation du nom complet pour éviter le conflit avec backend.dto.Image
                                        java.awt.Image scaledImage = imageIcon.getImage().getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH);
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
