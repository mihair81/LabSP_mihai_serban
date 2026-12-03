package org.example.proj.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// Poza este salvata ca link (URL), nu ca fisier
@Entity
@DiscriminatorValue("photo")
public class PhotoElement extends ComponentElement {

    private String url;

    public PhotoElement() {
    }

    public PhotoElement(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}