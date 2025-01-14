package backend.dao;

import backend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByIdentifiant(String identifiant);
    User findByIdentifiant(String identifiant);
}
