// backend/dto/AddComicRequest.java
package backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import backend.domain.ComicStatus;

public class AddComicRequest {
    private ComicStatus status;

    @JsonProperty("externalId") // Mappe le champ JSON "externalId" à la propriété Java
    private Long externalId;

    @JsonProperty("name") // Si le champ JSON est "name" au lieu de "title"
    private String title;

    private String description;
    private Image image;
    private Origin origin;
    private Publisher publisher;
    private String releaseDate;
    private String author;

    // Constructeurs (optionnel)
    public AddComicRequest() {
    }

    public AddComicRequest(ComicStatus status, Long externalId, String title, String description,
                           Image image, Origin origin, Publisher publisher, String releaseDate, String author) {
        this.status = status;
        this.externalId = externalId;
        this.title = title;
        this.description = description;
        this.image = image;
        this.origin = origin;
        this.publisher = publisher;
        this.releaseDate = releaseDate;
        this.author = author;
    }

    // Getters et Setters

    /**
     * Obtient le statut du comic.
     *
     * @return Le statut du comic.
     */
    public ComicStatus getStatus() {
        return status;
    }

    /**
     * Définit le statut du comic.
     *
     * @param status Le statut à définir.
     */
    public void setStatus(ComicStatus status) {
        this.status = status;
    }

    /**
     * Obtient l'ID externe du comic.
     *
     * @return L'ID externe du comic.
     */
    public Long getExternalId() {
        return externalId;
    }

    /**
     * Définit l'ID externe du comic.
     *
     * @param externalId L'ID externe à définir.
     */
    public void setExternalId(Long externalId) {
        this.externalId = externalId;
    }

    /**
     * Obtient le titre du comic.
     *
     * @return Le titre du comic.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Définit le titre du comic.
     * Utilisé uniquement si le champ JSON est "name".
     *
     * @param title Le titre à définir.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Obtient la description du comic.
     *
     * @return La description du comic.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Définit la description du comic.
     *
     * @param description La description à définir.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Obtient les informations sur l'image du comic.
     *
     * @return L'objet Image contenant les URLs des images.
     */
    public Image getImage() {
        return image;
    }

    /**
     * Définit les informations sur l'image du comic.
     *
     * @param image L'objet Image à définir.
     */
    public void setImage(Image image) {
        this.image = image;
    }

    /**
     * Obtient l'origine du comic.
     *
     * @return L'objet Origin contenant les détails de l'origine.
     */
    public Origin getOrigin() {
        return origin;
    }

    /**
     * Définit l'origine du comic.
     *
     * @param origin L'objet Origin à définir.
     */
    public void setOrigin(Origin origin) {
        this.origin = origin;
    }

    /**
     * Obtient le publisher du comic.
     *
     * @return L'objet Publisher contenant les détails du publisher.
     */
    public Publisher getPublisher() {
        return publisher;
    }

    /**
     * Définit le publisher du comic.
     *
     * @param publisher L'objet Publisher à définir.
     */
    public void setPublisher(Publisher publisher) {
        this.publisher = publisher;
    }

    /**
     * Obtient la date de sortie du comic.
     *
     * @return La date de sortie au format "yyyy-MM-dd" ou null si non définie.
     */
    public String getReleaseDate() {
        return releaseDate;
    }

    /**
     * Définit la date de sortie du comic.
     *
     * @param releaseDate La date de sortie au format "yyyy-MM-dd".
     */
    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    /**
     * Obtient l'auteur du comic.
     *
     * @return L'auteur du comic.
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Définit l'auteur du comic.
     *
     * @param author L'auteur à définir.
     */
    public void setAuthor(String author) {
        this.author = author;
    }

    // Optionnel : toString, equals, hashCode

    @Override
    public String toString() {
        return "AddComicRequest{" +
                "status=" + status +
                ", externalId=" + externalId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", image=" + image +
                ", origin=" + origin +
                ", publisher=" + publisher +
                ", releaseDate='" + releaseDate + '\'' +
                ", author='" + author + '\'' +
                '}';
    }
}
