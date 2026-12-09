package org.example.proj.visitor;

import org.example.proj.model.*;

// Parcurge arborele si aduna costul, greutatea si cate elemente de fiecare tip sunt
public class SummaryVisitor implements BuildVisitor {

    private double totalCostLei = 0;
    private int totalWeightGrams = 0;
    private int subsystems = 0;
    private int components = 0;
    private int notes = 0;
    private int photos = 0;

    @Override
    public void visitRobot(Robot robot) {
        // radacina - nu aduna nimic, copiii sunt vizitati de Robot.accept()
    }

    @Override
    public void visitSubsystem(Subsystem subsystem) {
        subsystems++;
    }

    @Override
    public void visitComponent(RobotComponent component) {
        components++;
    }

    @Override
    public void visitNote(NoteElement note) {
        notes++;
    }

    @Override
    public void visitPhoto(PhotoElement photo) {
        photos++;
    }

    @Override
    public void visitCost(CostElement cost) {
        if (cost.getAmountLei() != null) {
            totalCostLei += cost.getAmountLei();
        }
    }

    @Override
    public void visitWeight(WeightElement weight) {
        if (weight.getGrams() != null) {
            totalWeightGrams += weight.getGrams();
        }
    }

    public double getTotalCostLei() {
        return totalCostLei;
    }

    public int getTotalWeightGrams() {
        return totalWeightGrams;
    }

    public int getSubsystems() {
        return subsystems;
    }

    public int getComponents() {
        return components;
    }

    public int getNotes() {
        return notes;
    }

    public int getPhotos() {
        return photos;
    }
}
