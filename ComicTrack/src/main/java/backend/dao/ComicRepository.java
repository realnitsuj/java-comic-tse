// backend/dao/ComicRepository.java
package backend.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import backend.domain.Comic;

/**
 * Repository pour l'entité Comic.
 * Fournit des méthodes CRUD ainsi que des méthodes de requête personnalisées.
 */
@Repository
public interface ComicRepository extends JpaRepository<Comic, Long> {

    /**
     * Recherche un comic par son identifiant externe.
     *
     * @param externalId L'identifiant externe unique du comic (provenant de l'API Comic Vine).
     * @return Un Optional contenant le comic si trouvé, sinon vide.
     */
    Optional<Comic> findByExternalId(Long externalId);

    /**
     * Vérifie si un comic existe par son identifiant externe.
     *
     * @param externalId L'identifiant externe unique du comic.
     * @return true si le comic existe, false sinon.
     */
    boolean existsByExternalId(Long externalId);

    // Ajoutez d'autres méthodes personnalisées si nécessaire
}
