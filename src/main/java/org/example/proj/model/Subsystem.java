package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;
import org.example.proj.visitor.Visitable;

import jakarta.validation.constraints.NotBlank;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Composite - nod intermediar (ex: Locomotie, Alimentare, Control)
@Entity
public class Subsystem implements Visitable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "numele subsistemului este obligatoriu")
    private String name;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "subsystem_id")
    @OrderBy("id")
    private List<RobotComponent> components = new ArrayList<>();

    public Subsystem() {
    }

    public Subsystem(String name) {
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

    public List<RobotComponent> getComponents() {
        return components;
    }

    public void addComponent(RobotComponent component) {
        components.add(component);
    }

    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitSubsystem(this);
        for (RobotComponent component : components) {
            component.accept(visitor);
        }
    }
}
