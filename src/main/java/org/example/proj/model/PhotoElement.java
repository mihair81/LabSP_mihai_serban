package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// Poza este salvata ca link (URL), nu ca fisier
@Entity
@DiscriminatorValue("photo")
public class PhotoElement extends ComponentElement {

    @NotBlank(message = "link-ul pozei este obligatoriu")
    @Pattern(regexp = "https?://.+", message = "link-ul trebuie sa inceapa cu http:// sau https://")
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

    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitPhoto(this);
    }
}
