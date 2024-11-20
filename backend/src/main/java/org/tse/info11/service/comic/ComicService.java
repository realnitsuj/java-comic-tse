package org.tse.info11.service.comic;

import org.springframework.stereotype.Service;
import org.tse.info11.domain.Comic;
import java.util.List;

public interface ComicService {

    public List<Comic> findAllComics();

    public Comic createComic(Comic comic);
}
