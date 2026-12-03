package org.example.proj.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("note")
public class NoteElement extends ComponentElement {

    private String text;

    public NoteElement() {
    }

    public NoteElement(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}