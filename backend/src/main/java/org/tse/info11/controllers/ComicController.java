package org.tse.info11.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.tse.info11.domain.Comic;
import org.tse.info11.service.comic.ComicService;

import java.util.List;

@RestController
public class ComicController {

    @Autowired
    private ComicService comicService;

    @GetMapping("/comics")
    public List<Comic> getComics(){
        return comicService.findAllComics();
    }

    @PostMapping("/comics")
    public Comic createComic(@RequestBody Comic comic){
        return comicService.createComic(comic);
    }

}
