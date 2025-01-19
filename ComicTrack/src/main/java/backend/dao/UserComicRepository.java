package backend.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import backend.domain.ComicStatus;
import backend.domain.UserComic;

/**
 * Repository pour l'entité UserComic.
 * Fournit des méthodes CRUD ainsi que des méthodes de requête personnalisées.
 */
@Repository
public interface UserComicRepository extends JpaRepository<UserComic, Long> {

    /**
     * Récupère la liste des UserComic pour un utilisateur donné et un statut spécifique.
     *
     * @param userId L'identifiant de l'utilisateur (String).
     * @param status Le statut des comics.
     * @return Une liste de UserComic correspondant aux critères.
     */
    List<UserComic> findByUserIdAndStatus(String userId, ComicStatus status);

    /**
     * Vérifie si une relation UserComic existe pour un utilisateur donné
     * et un comic spécifique avec un statut précis.
     *
     * @param userId      L'identifiant de l'utilisateur (String).
     * @param externalId  L'identifiant externe du comic (Long).
     * @param status      Le statut de la liste (FAVORITE, TO_BUY, TO_READ, READING, READ).
     * @return true si la relation existe, false sinon.
     */
    boolean existsByUserIdAndComicExternalIdAndStatus(String userId, Long externalId, ComicStatus status);

    /**
     * Vérifie si une relation UserComic existe pour un utilisateur donné
     * et un comic spécifique (tous statuts confondus).
     *
     * @param userId     L'identifiant de l'utilisateur (String).
     * @param externalId L'identifiant externe du comic (Long).
     * @return true si une relation existe, false sinon.
     */
    boolean existsByUserIdAndComicExternalId(String userId, Long externalId);

    /**
     * Supprime une relation UserComic pour un utilisateur donné, un comic spécifique,
     * et un statut précis.
     *
     * @param userId     L'identifiant de l'utilisateur (String).
     * @param externalId L'identifiant externe du comic (Long).
     * @param status     Le statut de la liste.
     */
    void deleteByUserIdAndComicExternalIdAndStatus(String userId, Long externalId, ComicStatus status);
}
