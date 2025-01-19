// backend/service/comic/ComicService.java
package backend.service.comic;

import java.util.List;

import backend.domain.Comic;

/**
 * Interface du service Comic pour gérer les opérations sur les entités Comic.
 */
public interface ComicService {

    /**
     * Récupère tous les comics de la base de données.
     *
     * @return Une liste de tous les comics.
     */
    List<Comic> findAllComics();

    /**
     * Récupère un comic spécifique à partir de son ID externe.
     *
     * @param externalId L'identifiant externe unique du comic (provenant de l'API Comic Vine).
     * @return L'objet Comic correspondant à l'ID externe, ou null si non trouvé.
     */
    Comic findComicByExternalId(Long externalId);

    /**
     * Crée ou met à jour un comic dans la base de données.
     *
     * @param comic L'objet Comic à enregistrer ou mettre à jour.
     *              L'ID externe doit être défini pour la création ou la mise à jour.
     * @return Le Comic enregistré avec son ID externe.
     */
    Comic createOrUpdateComic(Comic comic);

    /**
     * Supprime un comic spécifique de la base de données à partir de son ID externe.
     *
     * @param externalId L'identifiant externe unique du comic à supprimer.
     */
    void deleteComicByExternalId(Long externalId);


    /**
     * Récupère les titres suivants dans une série, à partir d'un comic donné.
     *
     * @param comicExternalId L'ID externe du comic de départ.
     * @return Une liste des comics suivants dans la série.
     */
    List<Comic> getNextTitlesInSeries(Long comicExternalId);
}

