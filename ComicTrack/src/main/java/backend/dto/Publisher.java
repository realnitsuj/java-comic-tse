// backend/dto/Publisher.java
package backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Publisher {
    private String apiDetailUrl;
    private Double id;
    private String name;

    // Getters et Setters

    public String getApiDetailUrl() {
        return apiDetailUrl;
    }

    @JsonProperty("api_detail_url")
    public void setApiDetailUrl(String apiDetailUrl) {
        this.apiDetailUrl = apiDetailUrl;
    }

    public Double getId() {
        return id;
    }

    @JsonProperty("id")
    public void setId(Double id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    @JsonProperty("name")
    public void setName(String name) {
        this.name = name;
    }
}
