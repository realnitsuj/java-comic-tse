// frontend/ui/component/ComicCard.java
package frontend.ui.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import com.fasterxml.jackson.databind.ObjectMapper;

import backend.domain.ComicStatus;
import backend.dto.AddComicRequest;
import backend.dto.Image;
import backend.dto.Publisher;
import frontend.net.RestHttpClient;
import frontend.ui.Application;
import frontend.ui.views.ComicDetailsView;

/**
 * Composant UI représentant une carte de comic.
 */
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

        /**
         * Constructeur pour créer une carte de comic.
         *
         * @param titreComic        Le titre du comic.
         * @param coverURL          L'URL de l'image de couverture.
         * @param isPublisher       Indique si l'utilisateur est un éditeur.
         * @param comicData         Les données du comic sous forme de Map.
         * @param parentApplication L'application parent pour vérifier la connexion.
         */
        public ComicCard(String titreComic, String coverURL, boolean isPublisher, Map<String, Object> comicData, Application parentApplication) {
                this.titre = titreComic;
                this.comicData = comicData;
                this.parentApplication = parentApplication;
                setOpaque(false);
                setLayout(new BorderLayout());
                setBorder(BorderFactory.createLineBorder(Color.WHITE));
                setPreferredSize(new Dimension(200, 350));

                // Panel pour l'image
                JPanel imagePanel = new JPanel(new BorderLayout());
                imgLabel = new JLabel("Chargement...", JLabel.CENTER);
                imgLabel.setForeground(Color.LIGHT_GRAY);
                imagePanel.add(imgLabel, BorderLayout.CENTER);

                // Panel pour le texte et les boutons
                JPanel textPanel = new JPanel();
                textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
                textPanel.setOpaque(false);

                JLabel lblTitle = new JLabel(titreComic);
                lblTitle.setFont(new Font("Sans Serif", Font.BOLD, 16));
                lblTitle.setForeground(Color.WHITE);
                lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

                textPanel.add(lblTitle);
                textPanel.add(Box.createVerticalStrut(10));

                // Panel pour les boutons
                btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
                btnPanel.setOpaque(false);

                btnFavoris = createButton("⭐");
                btnListeAchat = createButton("🛒");
                btnALire = createButton("📚");
                btnLectureEnCours = createButton("📖");
                btnTermine = createButton("🏁");

                // Ajouter les écouteurs d'événements aux boutons
                btnFavoris.addActionListener(e -> envoyerVersListe("FAVORITE"));
                btnListeAchat.addActionListener(e -> envoyerVersListe("TO_BUY"));
                btnALire.addActionListener(e -> envoyerVersListe("TO_READ"));
                btnLectureEnCours.addActionListener(e -> envoyerVersListe("READING"));
                btnTermine.addActionListener(e -> envoyerVersListe("READ"));

                // Ajouter les boutons en fonction du rôle de l'utilisateur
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

                // Ajouter un écouteur pour afficher les détails du comic au clic sur l'image
                imgLabel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                                new ComicDetailsView(comicData);
                        }
                });
        }

        /**
         * Crée un bouton avec le texte spécifié et des préférences de taille.
         *
         * @param text Le texte du bouton.
         * @return Le JButton créé.
         */
        private JButton createButton(String text) {
                JButton button = new JButton(text);
                Dimension btnSize = new Dimension(40, 30);
                button.setPreferredSize(btnSize);
                button.setFocusPainted(false);
                return button;
        }

        /**
         * Envoie une requête pour ajouter un comic à une liste spécifique.
         *
         * @param status Le statut de la liste (FAVORITE, TO_BUY, TO_READ, READING, READ).
         */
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

                // Utiliser 'externalId' pour identifier le comic
                Object idObj = comicData.get("id");
                if (idObj == null) {
                        JOptionPane.showMessageDialog(this, "L'ID du comic est obligatoire.");
                        return;
                }

                try {
                        // Créer l'objet AddComicRequest
                        AddComicRequest addComicRequest = new AddComicRequest();
                        addComicRequest.setStatus(ComicStatus.valueOf(status));

                        // Assurer que l'ID est un Long sans décimales
                        if (idObj instanceof Number) {
                                addComicRequest.setExternalId(((Number) idObj).longValue());
                        } else {
                                throw new RuntimeException("ID du comic invalide");
                        }

                        // Mapper les données du comic
                        String title = (String) comicData.getOrDefault("name", "Titre inconnu");
                        addComicRequest.setTitle(title);
                        addComicRequest.setDescription((String) comicData.getOrDefault("description", "Pas de description disponible"));

                        // Traiter l'image si elle est présente
                        if (comicData.get("image") != null) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> imageMap = (Map<String, Object>) comicData.get("image");
                                Image comicImage = new Image();
                                comicImage.setOriginalUrl((String) imageMap.getOrDefault("original_url", null));
                                comicImage.setMediumUrl((String) imageMap.getOrDefault("medium_url", null));
                                comicImage.setThumbUrl((String) imageMap.getOrDefault("thumb_url", null));
                                addComicRequest.setImage(comicImage);
                        }

                        // Traiter le publisher si présent
                        if (comicData.get("publisher") != null) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> publisherMap = (Map<String, Object>) comicData.get("publisher");
                                Publisher publisher = new Publisher();
                                publisher.setName((String) publisherMap.getOrDefault("name", null));
                                addComicRequest.setPublisher(publisher);
                        }

                        // Ajouter les autres champs
                        addComicRequest.setReleaseDate((String) comicData.getOrDefault("releaseDate", null));
                        addComicRequest.setAuthor((String) comicData.getOrDefault("author", null));

                        // Envoyer la requête JSON au serveur
                        ObjectMapper objectMapper = new ObjectMapper();
                        String jsonBody = objectMapper.writeValueAsString(addComicRequest);
                        String url = "http://localhost:8080/users/" +
                                URLEncoder.encode(identifiant, StandardCharsets.UTF_8) + "/comics";

                        try {
                                String response = RestHttpClient.sendPostJson(url, jsonBody);
                                Map<String, String> responseMap = objectMapper.readValue(response, Map.class);
                                JOptionPane.showMessageDialog(this, responseMap.get("message"));
                        } catch (frontend.net.RestHttpClient.RestHttpClientException e) {
                                // Gérer les conflits (code 409) ou autres erreurs
                                if (e.getMessage().contains("409")) {
                                        JOptionPane.showMessageDialog(this, "Utilisateur déjà présent dans la liste.");
                                } else {
                                        JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout : Une erreur est survenue.");
                                }
                        }

                } catch (Exception e) {
                        JOptionPane.showMessageDialog(this, "Erreur inattendue : Une erreur est survenue.");
                        e.printStackTrace();
                }
        }


        /**
         * Charge l'image de couverture de manière asynchrone.
         *
         * @param coverURL    L'URL de l'image de couverture.
         * @param isPublisher Indique si l'utilisateur est un éditeur.
         */
        private void loadImageAsync(String coverURL, boolean isPublisher) {
                if (imageCache.containsKey(coverURL)) {
                        imgLabel.setIcon(imageCache.get(coverURL));
                        imgLabel.setText("");
                } else {
                        new SwingWorker<ImageIcon, Void>() {
                                @Override
                                protected ImageIcon doInBackground() throws Exception {
                                        try {
                                                URL imageUrl = new URI(coverURL).toURL();
                                                ImageIcon imageIcon = new ImageIcon(imageUrl);
                                                // Utiliser java.awt.Image explicitement pour éviter les conflits
                                                java.awt.Image scaledImage = imageIcon.getImage().getScaledInstance(180, 250, java.awt.Image.SCALE_SMOOTH);
                                                return new ImageIcon(scaledImage);
                                        } catch (Exception e) {
                                                e.printStackTrace();
                                                return null;
                                        }
                                }

                                @Override
                                protected void done() {
                                        try {
                                                ImageIcon icon = get();
                                                if (icon != null) {
                                                        imageCache.put(coverURL, icon);
                                                        imgLabel.setIcon(icon);
                                                        imgLabel.setText("");
                                                } else {
                                                        imgLabel.setText("Erreur de chargement");
                                                        imgLabel.setForeground(Color.RED);
                                                }
                                        } catch (Exception e) {
                                                imgLabel.setText("Erreur de chargement");
                                                imgLabel.setForeground(Color.RED);
                                                e.printStackTrace();
                                        }
                                }
                        }.execute();
                }
        }

        /**
         * Met à jour la visibilité des boutons en fonction de l'état de connexion et du rôle de l'utilisateur.
         */
        public void updateButtonsVisibility() {
                btnPanel.removeAll();
                if (parentApplication.isConnected()) {
                        if (Boolean.TRUE.equals(comicData.getOrDefault("isPublisher", false))) {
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
