// backend/dto/Image.java
package backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * DTO représentant les différentes URLs des images associées à un comic.
 */
@JsonInclude(JsonInclude.Include.NON_NULL) // Exclure les champs null lors de la sérialisation
public class Image {

    @JsonProperty("icon_url")
    private String iconUrl;

    @JsonProperty("medium_url")
    private String mediumUrl;

    @JsonProperty("screen_url")
    private String screenUrl;

    @JsonProperty("screen_large_url")
    private String screenLargeUrl;

    @JsonProperty("small_url")
    private String smallUrl;

    @JsonProperty("super_url")
    private String superUrl;

    @JsonProperty("thumb_url")
    private String thumbUrl;

    @JsonProperty("tiny_url")
    private String tinyUrl;

    @JsonProperty("original_url")
    private String originalUrl;

    @JsonProperty("image_tags")
    private String imageTags;

    /**
     * Constructeur sans paramètres requis pour la désérialisation JSON.
     */
    public Image() {
        // Constructeur par défaut
    }

    /**
     * Constructeur avec tous les paramètres.
     *
     * @param iconUrl         URL de l'icône.
     * @param mediumUrl       URL de l'image moyenne.
     * @param screenUrl       URL de l'image écran.
     * @param screenLargeUrl  URL de l'image écran large.
     * @param smallUrl        URL de l'image petite.
     * @param superUrl        URL de l'image super.
     * @param thumbUrl        URL de la miniature.
     * @param tinyUrl         URL de l'image minuscule.
     * @param originalUrl     URL de l'image originale.
     * @param imageTags       Tags associés à l'image.
     */
    public Image(String iconUrl, String mediumUrl, String screenUrl, String screenLargeUrl,
                 String smallUrl, String superUrl, String thumbUrl, String tinyUrl,
                 String originalUrl, String imageTags) {
        this.iconUrl = iconUrl;
        this.mediumUrl = mediumUrl;
        this.screenUrl = screenUrl;
        this.screenLargeUrl = screenLargeUrl;
        this.smallUrl = smallUrl;
        this.superUrl = superUrl;
        this.thumbUrl = thumbUrl;
        this.tinyUrl = tinyUrl;
        this.originalUrl = originalUrl;
        this.imageTags = imageTags;
    }

    // Getters et Setters

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getMediumUrl() {
        return mediumUrl;
    }

    public void setMediumUrl(String mediumUrl) {
        this.mediumUrl = mediumUrl;
    }

    public String getScreenUrl() {
        return screenUrl;
    }

    public void setScreenUrl(String screenUrl) {
        this.screenUrl = screenUrl;
    }

    public String getScreenLargeUrl() {
        return screenLargeUrl;
    }

    public void setScreenLargeUrl(String screenLargeUrl) {
        this.screenLargeUrl = screenLargeUrl;
    }

    public String getSmallUrl() {
        return smallUrl;
    }

    public void setSmallUrl(String smallUrl) {
        this.smallUrl = smallUrl;
    }

    public String getSuperUrl() {
        return superUrl;
    }

    public void setSuperUrl(String superUrl) {
        this.superUrl = superUrl;
    }

    public String getThumbUrl() {
        return thumbUrl;
    }

    public void setThumbUrl(String thumbUrl) {
        this.thumbUrl = thumbUrl;
    }

    public String getTinyUrl() {
        return tinyUrl;
    }

    public void setTinyUrl(String tinyUrl) {
        this.tinyUrl = tinyUrl;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getImageTags() {
        return imageTags;
    }

    public void setImageTags(String imageTags) {
        this.imageTags = imageTags;
    }

    // Optionnel : toString, equals, hashCode

    @Override
    public String toString() {
        return "Image{" +
                "iconUrl='" + iconUrl + '\'' +
                ", mediumUrl='" + mediumUrl + '\'' +
                ", screenUrl='" + screenUrl + '\'' +
                ", screenLargeUrl='" + screenLargeUrl + '\'' +
                ", smallUrl='" + smallUrl + '\'' +
                ", superUrl='" + superUrl + '\'' +
                ", thumbUrl='" + thumbUrl + '\'' +
                ", tinyUrl='" + tinyUrl + '\'' +
                ", originalUrl='" + originalUrl + '\'' +
                ", imageTags='" + imageTags + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Image image = (Image) o;

        return Objects.equals(iconUrl, image.iconUrl) &&
                Objects.equals(mediumUrl, image.mediumUrl) &&
                Objects.equals(screenUrl, image.screenUrl) &&
                Objects.equals(screenLargeUrl, image.screenLargeUrl) &&
                Objects.equals(smallUrl, image.smallUrl) &&
                Objects.equals(superUrl, image.superUrl) &&
                Objects.equals(thumbUrl, image.thumbUrl) &&
                Objects.equals(tinyUrl, image.tinyUrl) &&
                Objects.equals(originalUrl, image.originalUrl) &&
                Objects.equals(imageTags, image.imageTags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(iconUrl, mediumUrl, screenUrl, screenLargeUrl, smallUrl,
                superUrl, thumbUrl, tinyUrl, originalUrl, imageTags);
    }
}
