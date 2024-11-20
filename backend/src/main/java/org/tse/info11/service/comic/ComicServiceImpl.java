package org.tse.info11.service.comic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.tse.info11.dao.ComicRepository;
import org.tse.info11.domain.Comic;

import java.util.List;

@Service
public class ComicServiceImpl implements ComicService {

    @Autowired
    private ComicRepository comicRepository;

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
