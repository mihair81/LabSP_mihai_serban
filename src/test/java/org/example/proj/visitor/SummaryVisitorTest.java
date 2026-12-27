package org.example.proj.visitor;

import org.example.proj.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Teste unitare pentru SummaryVisitor.
 * Nu folosesc Spring sau baza de date - arborele e construit direct in cod.
 */
class SummaryVisitorTest {

    private static final double DELTA = 0.001;

    /** Creeaza o componenta cu un cost si o greutate. */
    private RobotComponent component(String name, Double costLei, Integer grams) {
        RobotComponent component = new RobotComponent(name);
        component.addElement(new CostElement(costLei));
        component.addElement(new WeightElement(grams));
        return component;
    }

    @Test
    @DisplayName("Robot fara subsisteme - toate totalurile sunt 0")
    void emptyRobot_allZero() {
        Robot robot = new Robot("Gol", "");
        SummaryVisitor visitor = new SummaryVisitor();

        robot.accept(visitor);

        assertEquals(0.0, visitor.getTotalCostLei(), DELTA);
        assertEquals(0, visitor.getTotalWeightGrams());
        assertEquals(0, visitor.getSubsystems());
        assertEquals(0, visitor.getComponents());
    }

    @Test
    @DisplayName("O singura componenta - costul si greutatea ei")
    void singleComponent_countsCostAndWeight() {
        RobotComponent servo = component("Servo", 35.0, 55);
        SummaryVisitor visitor = new SummaryVisitor();

        servo.accept(visitor);

        assertEquals(35.0, visitor.getTotalCostLei(), DELTA);
        assertEquals(55, visitor.getTotalWeightGrams());
        assertEquals(1, visitor.getComponents());
    }

    @Test
    @DisplayName("Tot arborele - aduna toate costurile si greutatile")
    void wholeTree_sumsEverything() {
        Subsystem locomotie = new Subsystem("Locomotie");
        locomotie.addComponent(component("Servo stanga", 35.0, 55));
        locomotie.addComponent(component("Servo dreapta", 35.0, 55));

        Subsystem control = new Subsystem("Control");
        control.addComponent(component("Arduino Nano", 40.0, 7));

        Robot robot = new Robot("PETER", "robot patruped");
        robot.addSubsystem(locomotie);
        robot.addSubsystem(control);

        SummaryVisitor visitor = new SummaryVisitor();
        robot.accept(visitor);

        assertEquals(110.0, visitor.getTotalCostLei(), DELTA);
        assertEquals(117, visitor.getTotalWeightGrams());
        assertEquals(2, visitor.getSubsystems());
        assertEquals(3, visitor.getComponents());
    }

    @Test
    @DisplayName("Vizitarea unui singur subsistem numara doar acel subsistem")
    void subsystemOnly_countsOnlyItsComponents() {
        Subsystem locomotie = new Subsystem("Locomotie");
        locomotie.addComponent(component("Servo stanga", 35.0, 55));
        locomotie.addComponent(component("Servo dreapta", 35.0, 55));

        SummaryVisitor visitor = new SummaryVisitor();
        locomotie.accept(visitor);

        assertEquals(70.0, visitor.getTotalCostLei(), DELTA);
        assertEquals(110, visitor.getTotalWeightGrams());
        assertEquals(1, visitor.getSubsystems());
        assertEquals(2, visitor.getComponents());
    }

    @Test
    @DisplayName("Notele si pozele sunt numarate, dar nu schimba costul/greutatea")
    void notesAndPhotos_areCounted() {
        RobotComponent servo = component("Servo", 35.0, 55);
        servo.addElement(new NoteElement("picior stang fata"));
        servo.addElement(new NoteElement("verificat"));
        servo.addElement(new PhotoElement("https://example.com/servo.jpg"));

        SummaryVisitor visitor = new SummaryVisitor();
        servo.accept(visitor);

        assertEquals(2, visitor.getNotes());
        assertEquals(1, visitor.getPhotos());
        assertEquals(35.0, visitor.getTotalCostLei(), DELTA);
        assertEquals(55, visitor.getTotalWeightGrams());
    }

    @Test
    @DisplayName("Valorile lipsa (null) sunt ignorate, nu dau eroare")
    void nullValues_areIgnored() {
        RobotComponent servo = new RobotComponent("Servo");
        servo.addElement(new CostElement(null));
        servo.addElement(new WeightElement(null));
        servo.addElement(new CostElement(10.0));

        SummaryVisitor visitor = new SummaryVisitor();
        servo.accept(visitor);

        assertEquals(10.0, visitor.getTotalCostLei(), DELTA);
        assertEquals(0, visitor.getTotalWeightGrams());
    }
}