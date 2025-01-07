package src.main.java.info11.ui.component;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import src.main.java.info11.net.HttpClient;
import src.main.java.info11.ui.Application;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Header extends JPanel {

	private JTextField recherche;
	private JComboBox<String> filtres;
	private Application parentApplication;

	// Couleurs souhaitées
	private final Color GREY_BUTTON_COLOR = new Color(80, 80, 80);     // Boutons gris
	private final Color PURPLE_BUTTON_COLOR = new Color(109, 49, 162); // Bouton se connecter (mauve)
	private final Color TEXT_COLOR = Color.WHITE;                      // Couleur du texte en blanc
	private final Color BUTTON_HOVER_COLOR = new Color(100, 100, 100); // Couleur survolée
	private final Color CLICK_COLOR = new Color(70, 70, 70);           // Couleur à l'appui

	public Header(String titre, Color background, Font customFont) {
		String[] filtresListe = {"Tout", "Personnages", "Séries", "Auteurs"};

		JButton accueil = new JButton(titre);         // Bouton "ComicTrack"
		recherche = new JTextField(20);
		filtres = new JComboBox<>(filtresListe);
		JButton boutonRecherche = new JButton("Rechercher");
		JButton sInscrire = new JButton("S'inscrire");
		JButton seConnecter = new JButton("Se connecter");

		// Appliquer la police personnalisée
		accueil.setFont(customFont);
		recherche.setFont(customFont);
		filtres.setFont(customFont);
		boutonRecherche.setFont(customFont);
		sInscrire.setFont(customFont);
		seConnecter.setFont(customFont);

		// Personnaliser le style des boutons
		styleGreyButton(accueil);
		styleGreyButton(sInscrire);
		stylePurpleButton(seConnecter);

		// Bouton "Rechercher"
		styleGreyButton(boutonRecherche);

		// Bouton "Rechercher" → déclenche la recherche
		boutonRecherche.addActionListener(e -> effectuerRecherche());
		// Lancer la recherche avec la touche "Entrée"
		recherche.addActionListener(e -> effectuerRecherche());

		// Mise en page
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 10, 5, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.weightx = 0.2;
		add(accueil, gbc);

		gbc.gridx = 1;
		gbc.weightx = 1;
		add(recherche, gbc);

		gbc.gridx = 2;
		gbc.weightx = 0.1;
		add(filtres, gbc);

		gbc.gridx = 3;
		gbc.weightx = 0.1;
		add(boutonRecherche, gbc);

		gbc.gridx = 4;
		gbc.weightx = 0.2;
		add(sInscrire, gbc);

		gbc.gridx = 5;
		gbc.weightx = 0.2;
		add(seConnecter, gbc);

		// Couleur de fond du Header
		setBackground(background);
	}

	/**
	 * Définit la fenêtre parent afin de pouvoir rafraîchir l'affichage.
	 */
	public void setParentApp(Application application) {
		this.parentApplication = application;
	}

	/**
	 * Lance une recherche selon la requête et le type sélectionné dans la ComboBox.
	 */
	private void effectuerRecherche() {
		new SwingWorker<Void, Void>() {
			@Override
			protected Void doInBackground() {
				String query = recherche.getText().trim();
				String type = (String) filtres.getSelectedItem();

				if (query.isEmpty()) {
					JOptionPane.showMessageDialog(null, "Le champ de recherche est vide !");
					return null;
				}

				query = URLEncoder.encode(query, StandardCharsets.UTF_8);
				String endpointType = convertTypeToEndpoint(type);

				try {
					String url = "http://localhost:8080/comics/search?query=" + query + "&type=" + endpointType;
					String response = HttpClient.sendGet(url);

					JsonArray jsonArray = JsonParser.parseString(response).getAsJsonArray();
					List<ComicMinia> comics = new ArrayList<>();

					for (JsonElement element : jsonArray) {
						JsonObject jsonObject = element.getAsJsonObject();
						String title = jsonObject.has("name") ? jsonObject.get("name").getAsString() : "Nom inconnu";
						String coverUrl = jsonObject.has("image")
								? jsonObject.getAsJsonObject("image").get("original_url").getAsString()
								: "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

						Map<String, Object> comicData = new Gson().fromJson(jsonObject, Map.class);
						boolean isPublisher = "author".equals(endpointType);

						comics.add(new ComicMinia(title, coverUrl, isPublisher, comicData));
					}

					if (parentApplication != null) {
						parentApplication.afficherComics(comics);
					}

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "Erreur lors de la recherche : " + ex.getMessage());
				}
				return null;
			}
		}.execute();
	}

	/**
	 * Convertit le type de recherche sélectionné en paramètre d'URL pour le back-end.
	 */
	private String convertTypeToEndpoint(String type) {
		switch (type) {
			case "Tout":
				return "all";  // Recherche globale
			case "Personnages":
				return "character";
			case "Séries":
				return "title";
			case "Auteurs":
				return "author";
			default:
				throw new IllegalArgumentException("Type de recherche invalide : " + type);
		}
	}

	/**
	 * Applique un style "gris" à un bouton (fond gris et texte blanc).
	 */
	private void styleGreyButton(JButton button) {
		button.setBackground(GREY_BUTTON_COLOR);
		button.setForeground(TEXT_COLOR);
		button.setBorder(new LineBorder(Color.DARK_GRAY, 1));  // Bordure fine
		button.setOpaque(true);
		button.setFocusPainted(false);
		button.setMargin(new Insets(8, 12, 8, 12));

		// Ajout d'animations au survol et à l'appui
		button.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				button.setBackground(BUTTON_HOVER_COLOR);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				button.setBackground(GREY_BUTTON_COLOR);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				button.setBackground(CLICK_COLOR);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				button.setBackground(BUTTON_HOVER_COLOR);
			}
		});
	}

	/**
	 * Applique un style "mauve" à un bouton (fond mauve et texte blanc).
	 */
	private void stylePurpleButton(JButton button) {
		button.setBackground(PURPLE_BUTTON_COLOR);
		button.setForeground(TEXT_COLOR);
		button.setBorder(new LineBorder(Color.DARK_GRAY, 1));  // Bordure fine
		button.setOpaque(true);
		button.setFocusPainted(false);
		button.setMargin(new Insets(8, 12, 8, 12));

		// Ajout d'animations au survol et à l'appui
		button.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				button.setBackground(PURPLE_BUTTON_COLOR.darker());
			}

			@Override
			public void mouseExited(MouseEvent e) {
				button.setBackground(PURPLE_BUTTON_COLOR);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				button.setBackground(PURPLE_BUTTON_COLOR.darker().darker());
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				button.setBackground(PURPLE_BUTTON_COLOR.darker());
			}
		});
	}
}
