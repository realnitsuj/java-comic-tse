package frontend.ui.component;

import frontend.ui.Application;
import frontend.ui.views.ConnexionView;
import frontend.ui.views.InscriptionView;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.*;
import frontend.net.HttpClient;
import java.util.Map;

/**
 * Barre de navigation en haut de l'interface (header),
 * contenant le logo, la barre de recherche, les boutons (S'inscrire/Se connecter), etc.
 */
public class Header extends JPanel {

	private JTextField recherche;
	private JComboBox<String> filtres;
	private Application parentApplication; // <-- On stocke l'instance de l'application

	// Couleurs existantes
	private final Color GREY_BUTTON_COLOR = new Color(80, 80, 80);
	private final Color PURPLE_BUTTON_COLOR = new Color(109, 49, 162);
	private final Color TEXT_COLOR = Color.WHITE;
	private final Color BUTTON_HOVER_COLOR = new Color(100, 100, 100);
	private final Color CLICK_COLOR = new Color(70, 70, 70);

	/**
	 * Constructeur du Header.
	 * @param titre Nom de l'application (ex: "ComicTrack")
	 * @param background Couleur de fond (si besoin)
	 * @param customFont Police personnalisée
	 */
	public Header(String titre, Color background, Font customFont) {
		/*
		 * Police intermédiaire (18 px), équilibrée pour être lisible
		 * et éviter les coupures.
		 */
		Font mediumFont = customFont.deriveFont(18f);

		// Choix des filtres
		String[] filtresListe = {"Tout", "Personnages", "Séries", "Auteurs"};

		// Composants
		JButton accueil = new JButton(titre);  // "ComicTrack"
		recherche = new JTextField();
		filtres = new JComboBox<>(filtresListe);
		JButton boutonRecherche = new JButton("Rechercher");
		JButton sInscrire = new JButton("S'inscrire");
		JButton seConnecter = new JButton("Se connecter");

		// Appliquer la police
		accueil.setFont(mediumFont);
		recherche.setFont(mediumFont);
		filtres.setFont(mediumFont);
		boutonRecherche.setFont(mediumFont);
		sInscrire.setFont(mediumFont);
		seConnecter.setFont(mediumFont);

		// Styles des boutons
		styleGreyButton(accueil);
		styleGreyButton(boutonRecherche);
		styleGreyButton(sInscrire);
		stylePurpleButton(seConnecter);

		// ActionListener pour ramener à la page d'accueil
		accueil.addActionListener(e -> {
			if (parentApplication != null) {
				// Ex : Réinitialiser/afficher la page d'accueil
				parentApplication.afficherComics(new ArrayList<>());
			}
		});

		// Action sur le bouton "Rechercher"
		boutonRecherche.addActionListener(e -> effectuerRecherche());
		// Permet aussi de lancer la recherche si on appuie sur Entrée dans la barre de recherche
		recherche.addActionListener(e -> effectuerRecherche());

		// Bouton "Se connecter" => Ouvre la fenêtre de Connexion
		// ----> IMPORTANT : on passe parentApplication pour le constructeur ConnexionView
		seConnecter.addActionListener(e -> {
			SwingUtilities.invokeLater(() -> new ConnexionView(parentApplication));
		});

		// Bouton "S'inscrire" => Ouvre la fenêtre d'Inscription
		// ----> Même logique si InscriptionView a besoin d'Application
		sInscrire.addActionListener(e -> {
			SwingUtilities.invokeLater(() -> new InscriptionView(parentApplication));
		});

		// Layout en X
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		setBackground(Color.BLACK);

		/*
		 * On aligne le Header avec la Sidebar (marge de 20 px).
		 */
		setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

		// Hauteur globale du Header (plus fin)
		setPreferredSize(new Dimension(0, 65));

		/*
		 * On fixe les tailles pour empêcher l'étirement :
		 * - Barre de recherche très large (500 px).
		 * - ComboBox collée (aucun espace).
		 * - Les autres composants conservent une largeur adaptée à leur texte.
		 */
		Dimension searchDim = new Dimension(500, 30);  // Barre de recherche élargie
		Dimension comboDim = new Dimension(130, 30);   // ComboBox (assez large pour "Personnages")
		Dimension btnDim = new Dimension(120, 30);     // Pour les boutons
		Dimension accueilDim = new Dimension(140, 30); // "ComicTrack"

		// ComicTrack
		accueil.setPreferredSize(accueilDim);
		accueil.setMaximumSize(accueilDim);

		// Barre de recherche
		recherche.setPreferredSize(searchDim);
		recherche.setMaximumSize(searchDim);

		// ComboBox (collée à la barre, même hauteur)
		filtres.setPreferredSize(comboDim);
		filtres.setMaximumSize(comboDim);

		// Bouton "Rechercher"
		boutonRecherche.setPreferredSize(btnDim);
		boutonRecherche.setMaximumSize(btnDim);

		// Boutons "S'inscrire" et "Se connecter"
		sInscrire.setPreferredSize(btnDim);
		sInscrire.setMaximumSize(btnDim);
		seConnecter.setPreferredSize(btnDim);
		seConnecter.setMaximumSize(btnDim);

		// PanelDroite pour aligner tout à droite
		JPanel panelDroite = new JPanel();
		panelDroite.setLayout(new BoxLayout(panelDroite, BoxLayout.X_AXIS));
		panelDroite.setOpaque(false);

		/*
		 * On colle directement la ComboBox (filtres) à la barre de recherche.
		 * Il n'y a aucun strut entre les deux => 0 espace.
		 */
		panelDroite.add(recherche);
		panelDroite.add(filtres);

		// Petit espace avant le bouton Rechercher
		panelDroite.add(Box.createHorizontalStrut(10));
		panelDroite.add(boutonRecherche);

		// Espaces entre les autres boutons
		panelDroite.add(Box.createHorizontalStrut(8));
		panelDroite.add(sInscrire);
		panelDroite.add(Box.createHorizontalStrut(8));
		panelDroite.add(seConnecter);

		// Placer ComicTrack à gauche
		add(accueil);
		// Pousser le reste à droite
		add(Box.createHorizontalGlue());
		add(panelDroite);
	}

	/**
	 * Permet à l'Application de passer son instance à ce Header.
	 */
	public void setParentApp(Application application) {
		this.parentApplication = application;
	}

	/**
	 * Effectue la recherche en fonction de la barre de recherche et du filtre choisi.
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

				// Encodage de la requête
				query = URLEncoder.encode(query, StandardCharsets.UTF_8);
				String endpointType = convertTypeToEndpoint(type);

				try {
					// Exemple d'appel GET sur "http://localhost:8080/comics/search"
					String url = "http://localhost:8080/comics/search?query=" + query + "&type=" + endpointType;
					String response = HttpClient.sendGet(url);

					JsonArray jsonArray = JsonParser.parseString(response).getAsJsonArray();
					List<frontend.ui.component.ComicMinia> comics = new ArrayList<>();

					for (JsonElement element : jsonArray) {
						JsonObject jsonObject = element.getAsJsonObject();
						String title = jsonObject.has("name") ? jsonObject.get("name").getAsString() : "Nom inconnu";
						String coverUrl = jsonObject.has("image")
								? jsonObject.getAsJsonObject("image").get("original_url").getAsString()
								: "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

						Map<String, Object> comicData = new Gson().fromJson(jsonObject, Map.class);
						boolean isPublisher = "author".equals(endpointType);

						comics.add(new frontend.ui.component.ComicMinia(title, coverUrl, isPublisher, comicData));
					}

					if (parentApplication != null) {
						// Mise à jour de l'affichage dans l'application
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
	 * Convertit le type choisi dans la comboBox en paramètre pour l'endpoint.
	 */
	private String convertTypeToEndpoint(String type) {
		switch (type) {
			case "Tout":
				return "all";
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
	 * Style visuel pour un bouton "gris".
	 */
	private void styleGreyButton(JButton button) {
		button.setBackground(GREY_BUTTON_COLOR);
		button.setForeground(TEXT_COLOR);
		button.setBorder(new LineBorder(Color.DARK_GRAY, 1));
		button.setOpaque(true);
		button.setFocusPainted(false);
		button.setMargin(new Insets(5, 8, 5, 8));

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
	 * Style visuel pour un bouton "violet".
	 */
	private void stylePurpleButton(JButton button) {
		button.setBackground(PURPLE_BUTTON_COLOR);
		button.setForeground(TEXT_COLOR);
		button.setBorder(new LineBorder(Color.DARK_GRAY, 1));
		button.setOpaque(true);
		button.setFocusPainted(false);
		button.setMargin(new Insets(5, 8, 5, 8));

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
