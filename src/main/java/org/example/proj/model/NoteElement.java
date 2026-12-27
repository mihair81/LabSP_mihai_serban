package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;

import jakarta.validation.constraints.NotBlank;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("note")
public class NoteElement extends ComponentElement {

    @NotBlank(message = "textul notei este obligatoriu")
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

    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitNote(this);
    }
}
