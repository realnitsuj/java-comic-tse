// backend/service/comic/ComicServiceImpl.java
package backend.service.comic;

import backend.dao.ComicRepository;
import backend.domain.Comic;


import org.springframework.stereotype.Service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service ComicService pour gérer les opérations sur les entités Comic.
 */
@Service
public class ComicServiceImpl implements ComicService {

    private final ComicRepository comicRepository;

    /**
     * Constructeur pour l'injection des dépendances.
     *
     * @param comicRepository Le repository pour accéder aux données des comics.
     */
    public ComicServiceImpl(ComicRepository comicRepository) {
        this.comicRepository = comicRepository;
    }

    /**
     * Récupère tous les comics de la base de données.
     *
     * @return Une liste de tous les comics.
     */
    @Override
    public List<Comic> findAllComics() {
        return comicRepository.findAll();
    }

    /**
     * Récupère un comic spécifique à partir de son ID externe.
     *
     * @param externalId L'identifiant externe unique du comic (provenant de l'API Comic Vine).
     * @return L'objet Comic correspondant à l'ID externe, ou null si non trouvé.
     */
    @Override
    public Comic findComicByExternalId(Long externalId) {
        if (externalId == null) {
            throw new IllegalArgumentException("externalId ne peut pas être null.");
        }
        Optional<Comic> comic = comicRepository.findById(externalId);
        return comic.orElse(null);
    }

    /**
     * Crée ou met à jour un comic dans la base de données.
     *
     * @param comic L'objet Comic à créer ou mettre à jour.
     *              L'ID externe doit être défini pour la création ou la mise à jour.
     * @return Le Comic enregistré avec son ID externe.
     */
    @Override
    public Comic createOrUpdateComic(Comic comic) {
        if (comic.getExternalId() == null) {
            throw new IllegalArgumentException("externalId ne peut pas être null lors de la création ou mise à jour d'un Comic.");
        }
        return comicRepository.save(comic);
    }

    /**
     * Supprime un comic spécifique de la base de données à partir de son ID externe.
     *
     * @param externalId L'identifiant externe unique du comic à supprimer.
     */
    @Override
    public void deleteComicByExternalId(Long externalId) {
        if (externalId == null) {
            throw new IllegalArgumentException("externalId ne peut pas être null lors de la suppression d'un Comic.");
        }
        if (!comicRepository.existsById(externalId)) {
            throw new RuntimeException("Le Comic avec externalId " + externalId + " n'existe pas.");
        }
        comicRepository.deleteById(externalId);
    }
    
    // Modification pour salma pour poursuivre 
    @Override
    public List<Comic> getNextTitlesInSeries(Long comicExternalId) {
        Comic comic = findComicByExternalId(comicExternalId);
        if (comic == null) {
            throw new IllegalArgumentException("Comic introuvable.");
        }

        // Récupérer le seriesId du comic
        String seriesId = comic.getSeriesId(); // Si ce champ n'existe pas, il faut l'ajouter.
        if (seriesId == null) {
            throw new IllegalArgumentException("Ce comic n'est pas associé à une série.");
        }

        JsonArray comicsArray = ComicVineApiClient.fetchNextTitlesFromSeries(seriesId);
        List<Comic> nextTitles = new ArrayList<>();

        for (var element : comicsArray) {
            JsonObject comicJson = element.getAsJsonObject();
            Comic nextComic = new Comic();
            nextComic.setExternalId(comicJson.get("id").getAsLong());
            nextComic.setTitle(comicJson.get("name").getAsString());
            nextComic.setDescription(comicJson.get("description").getAsString());
            nextComic.setReleaseDate(comicJson.get("cover_date").getAsString());
            nextComic.setCoverImage(comicJson.get("image").getAsJsonObject().get("medium_url").getAsString());
            nextTitles.add(nextComic);
        }

        return nextTitles;
    }


}
