package backend.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import backend.domain.Comic;

@Repository
public interface ComicRepository extends JpaRepository<Comic, Long> {
}
