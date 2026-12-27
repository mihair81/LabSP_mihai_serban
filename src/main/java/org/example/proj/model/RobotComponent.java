package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;
import org.example.proj.visitor.Visitable;

import jakarta.validation.constraints.NotBlank;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Composite - componenta (ex: Servomotor MG996R), contine elementele frunza
// Se numeste RobotComponent ca sa nu se confunde cu @Component din Spring
@Entity
public class RobotComponent implements Visitable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "numele componentei este obligatoriu")
    private String name;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "component_id")
    @OrderBy("id")
    private List<ComponentElement> elements = new ArrayList<>();

    public RobotComponent() {
    }

    public RobotComponent(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ComponentElement> getElements() {
        return elements;
    }

    public void addElement(ComponentElement element) {
        elements.add(element);
    }

    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitComponent(this);
        for (ComponentElement element : elements) {
            element.accept(visitor);
        }
    }
}
