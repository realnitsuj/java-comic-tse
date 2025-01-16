// backend/dao/UserComicRepository.java
package backend.dao;

import backend.domain.UserComic;
import backend.domain.ComicStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}
