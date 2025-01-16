// backend/dto/AddComicRequest.java
package backend.dto;

import backend.domain.ComicStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AddComicRequest {
    private ComicStatus status;
    private Long id;
    private String title;
    private String description;
    private Image image;
    private Origin origin;
    private Publisher publisher;
    private String releaseDate;
    private String author;

    // Getters et Setters

    public ComicStatus getStatus() {
        return status;
    }

    public void setStatus(ComicStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    @JsonProperty("name") // Si le champ JSON est "name" au lieu de "title"
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public Origin getOrigin() {
        return origin;
    }

    public void setOrigin(Origin origin) {
        this.origin = origin;
    }

    public Publisher getPublisher() {
        return publisher;
    }

    public void setPublisher(Publisher publisher) {
        this.publisher = publisher;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    @JsonProperty("releaseDate") // Assure que le nom correspond
    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getAuthor() {
        return author;
    }

    @JsonProperty("author")
    public void setAuthor(String author) {
        this.author = author;
    }
}
