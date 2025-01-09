package backend.service.comic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import backend.dao.ComicRepository;
import backend.domain.Comic;

import java.util.List;

@Service
public class ComicServiceImpl implements ComicService {

    private final ComicRepository comicRepository;

    // Injection par constructeur
    public ComicServiceImpl(ComicRepository comicRepository) {
        this.comicRepository = comicRepository;
    }

    @Override
    public List<Comic> findAllComics() {
        return comicRepository.findAll();
    }

    @Override
    public Comic findComicById(Long id) {
        return comicRepository.getReferenceById(id);
    }

    @Override
    public Comic createComic(Comic comic) {
        return this.comicRepository.save(comic);
    }
}

