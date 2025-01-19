// backend/domain/Comic.java
package backend.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Entity
public class Comic {

    @Id
    @Column(name = "external_id", nullable = false, unique = true)
    private Long externalId; // Utilisation de l'ID externe comme clé primaire

    @Column(nullable = false)
    private String title;

    @Column(length = 2000) // Ajustez la longueur selon vos besoins
    private String description;

    private String coverImage;

    private String author;

    private LocalDate releaseDate; // Utilisation de LocalDate pour la date de publication

    private String publisher;
    
    private String series;
    private int episodeNumber;

    // Formatteur pour la date de publication
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Getters et Setters

    public Long getExternalId() {
        return externalId;
    }

    public void setExternalId(Long externalId) {
        if (externalId == null) {
            throw new IllegalArgumentException("externalId ne peut pas être null");
        }
        this.externalId = externalId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide");
        }
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Retourne la date de publication formatée en String.
     * @return Date de publication au format "yyyy-MM-dd" ou null si non définie.
     */
    public String getReleaseDate() {
        return releaseDate != null ? releaseDate.format(DATE_FORMATTER) : null;
    }

    /**
     * Définit la date de publication à partir d'une chaîne formatée en "yyyy-MM-dd".
     * @param releaseDate Chaîne représentant la date de publication.
     */
    public void setReleaseDate(String releaseDate) {
        if (releaseDate != null && !releaseDate.trim().isEmpty()) {
            try {
                this.releaseDate = LocalDate.parse(releaseDate, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format de date invalide. Utilisez 'yyyy-MM-dd'.", e);
            }
        } else {
            this.releaseDate = null;
        }
    }

    public LocalDate getReleaseDateAsLocalDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
    
    public String getSeries() {
    	return series;
    }
    
    public void setSeries(String series) {
    	this.series = series;
    }
    
    public int getEpisode() {
    	return episodeNumber;
    }
    
    public void setEpisode(int episode) {
    	this.episodeNumber = episode;
    }

    // Optionnel : toString, equals, hashCode

    @Override
    public String toString() {
        return "Comic{" +
                "externalId=" + externalId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", coverImage='" + coverImage + '\'' +
                ", author='" + author + '\'' +
                ", releaseDate=" + releaseDate +
                ", publisher='" + publisher + '\'' +
                ", series='" + series + '\'' +
                ", episodeNumber='" + episodeNumber + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Comic comic = (Comic) o;

        return externalId.equals(comic.externalId);
    }

    @Override
    public int hashCode() {
        return externalId.hashCode();
    }
}
