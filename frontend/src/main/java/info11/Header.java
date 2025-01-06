package src.main.java.info11;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import java.awt.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Header extends JPanel {

	private JTextField recherche;
	private JComboBox<String> filtres;
	private App parentApp;

	public Header(String titre, Color background, Font customFont) {
		String[] filtresListe = {"Tout", "Personnages", "Séries", "Auteurs"};

		JButton accueil = new JButton(titre);
		recherche = new JTextField(20);
		filtres = new JComboBox<>(filtresListe);
		JButton boutonRecherche = new JButton("Rechercher");
		JButton sInscrire = new JButton("S'inscrire");
		JButton seConnecter = new JButton("Se connecter");

		accueil.setFont(customFont);
		recherche.setFont(customFont);
		filtres.setFont(customFont);
		boutonRecherche.setFont(customFont);
		sInscrire.setFont(customFont);
		seConnecter.setFont(customFont);

		// Bouton "Rechercher"
		boutonRecherche.addActionListener(e -> effectuerRecherche());

		// Permettre de lancer la recherche en appuyant sur "Entrée"
		recherche.addActionListener(e -> effectuerRecherche());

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

		setBackground(background);
		accueil.setBackground(background);
		accueil.setForeground(Color.WHITE);
		sInscrire.setBackground(Color.DARK_GRAY);
		sInscrire.setForeground(Color.WHITE);
		seConnecter.setBackground(Color.GRAY);
		seConnecter.setForeground(Color.WHITE);
	}

	public void setParentApp(App app) {
		this.parentApp = app;
	}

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
					System.out.println("Recherche pour : query=" + query + ", type=" + endpointType);
					String response = HttpClient.sendGet(url);

					JsonArray jsonArray = JsonParser.parseString(response).getAsJsonArray(); // Déclaration de `jsonArray`

					List<ComicMinia> comics = new ArrayList<>();

					for (JsonElement element : jsonArray) {
						JsonObject jsonObject = element.getAsJsonObject();
						String title = jsonObject.has("name") ? jsonObject.get("name").getAsString() : "Nom inconnu";
						String coverUrl = jsonObject.has("image") ? jsonObject.getAsJsonObject("image").get("original_url").getAsString() : "https://via.placeholder.com/250x350.png?text=Image+non+disponible";

						// Ajouter le paramètre isPublisher pour gérer l'affichage
						boolean isPublisher = "author".equals(endpointType);  // Vérifie si c'est un auteur pour afficher un logo carré

						comics.add(new ComicMinia(title, coverUrl, isPublisher));
						System.out.println("→ Ajout de l'élément : " + title);
					}

					if (parentApp != null) {
						parentApp.afficherComics(comics);
					}

					System.out.println("Nombre de résultats dans le JSON : " + jsonArray.size());
					if (!jsonArray.isEmpty()) {
						System.out.println("Premier résultat : " + jsonArray.get(0).toString());
					}

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(null, "Erreur lors de la recherche : " + ex.getMessage());
					ex.printStackTrace();
				}
				return null;
			}
		}.execute();
	}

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

}
