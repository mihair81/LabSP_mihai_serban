package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;
import org.example.proj.visitor.Visitable;

import jakarta.validation.constraints.NotBlank;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Composite - radacina arborelui: Robot -> Subsystem -> RobotComponent -> elemente
@Entity
public class Robot implements Visitable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "numele robotului este obligatoriu")
    private String name;
    private String description;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "robot_id")
    @OrderBy("id")
    private List<Subsystem> subsystems = new ArrayList<>();

    public Robot() {
    }

    public Robot(String name, String description) {
        this.name = name;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Subsystem> getSubsystems() {
        return subsystems;
    }

    public void addSubsystem(Subsystem subsystem) {
        subsystems.add(subsystem);
    }

    // Composite: se viziteaza pe sine, apoi pe fiecare copil
    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitRobot(this);
        for (Subsystem subsystem : subsystems) {
            subsystem.accept(visitor);
        }
    }
}
