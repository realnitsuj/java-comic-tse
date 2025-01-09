package backend.service.comic;

import backend.domain.Comic;

import java.util.List;

public interface ComicService {

    public List<Comic> findAllComics();

    public Comic findComicById(Long id);

    public Comic createComic(Comic comic);
}
