package org.tse.info11.domain;

import jakarta.persistence.*;

import java.util.Date;

@Entity
public class Comic {

    @Id
    @GeneratedValue
    private Long id;

    private String title;

    private String description;

    @Temporal(TemporalType.DATE)
    private Date publishDate;

    private String isbn;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String coverImage;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }
}
