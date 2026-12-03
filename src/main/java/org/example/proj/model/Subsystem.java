package org.example.proj.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Composite - nod intermediar (ex: Locomotie, Alimentare, Control)
@Entity
public class Subsystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
}