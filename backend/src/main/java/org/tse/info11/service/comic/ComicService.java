package org.tse.info11.service.comic;

import org.tse.info11.domain.Comic;

import java.util.List;

public interface ComicService {

    public List<Comic> findAllComics();

    public Comic findComicById(Long id);

    public Comic createComic(Comic comic);
}
