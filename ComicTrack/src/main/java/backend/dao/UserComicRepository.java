// backend/dao/UserComicRepository.java
package backend.dao;

import backend.domain.UserComic;
import backend.domain.ComicStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
     * Vérifie si une relation UserComic existe pour un utilisateur donné et un comic spécifique.
     *
     * @param userId      L'identifiant de l'utilisateur (String).
     * @param externalId  L'identifiant externe du comic (Long).
     * @return true si la relation existe, false sinon.
     */
    boolean existsByUserIdAndComicExternalId(String userId, Long externalId);
}
