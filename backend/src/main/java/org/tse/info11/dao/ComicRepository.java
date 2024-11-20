package org.tse.info11.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.tse.info11.domain.Comic;

@Repository
public interface ComicRepository extends JpaRepository<Comic, Long> {
}
