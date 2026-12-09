package org.example.proj.visitor;

import org.example.proj.model.*;

// Visitor - cate o metoda pentru fiecare tip de nod din arbore
public interface BuildVisitor {

    void visitRobot(Robot robot);

    void visitSubsystem(Subsystem subsystem);

    void visitComponent(RobotComponent component);

    void visitNote(NoteElement note);

    void visitPhoto(PhotoElement photo);

    void visitCost(CostElement cost);

    void visitWeight(WeightElement weight);
}
