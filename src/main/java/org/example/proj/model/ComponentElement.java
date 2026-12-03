package org.example.proj.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;

// Leaf - clasa de baza pentru elementele unei componente: Nota, Poza, Cost, Greutate
// "type" din JSON spune ce fel de element este
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "element_type")
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NoteElement.class, name = "note"),
        @JsonSubTypes.Type(value = PhotoElement.class, name = "photo"),
        @JsonSubTypes.Type(value = CostElement.class, name = "cost"),
        @JsonSubTypes.Type(value = WeightElement.class, name = "weight")
})
public abstract class ComponentElement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }
}