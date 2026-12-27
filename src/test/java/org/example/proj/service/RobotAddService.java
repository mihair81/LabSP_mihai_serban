package org.example.proj.service;

import org.example.proj.model.*;
import org.example.proj.repository.ComponentElementRepository;
import org.example.proj.repository.RobotComponentRepository;
import org.example.proj.repository.RobotRepository;
import org.example.proj.repository.SubsystemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Teste unitare pentru RobotAddService.
 * Repository-urile sunt mock-uri (Mockito) - nu se foloseste baza de date.
 */
@ExtendWith(MockitoExtension.class)
class RobotAddServiceTest {

    @Mock
    private RobotRepository robotRepository;

    @Mock
    private SubsystemRepository subsystemRepository;

    @Mock
    private RobotComponentRepository componentRepository;

    @Mock
    private ComponentElementRepository elementRepository;

    @InjectMocks
    private RobotAddService addService;

    @Test
    @DisplayName("addRobot salveaza robotul prin repository")
    void addRobot_savesRobot() {
        Robot robot = new Robot("PETER", "robot patruped");
        when(robotRepository.save(robot)).thenReturn(robot);

        Robot result = addService.addRobot(robot);

        assertSame(robot, result);
        verify(robotRepository).save(robot);
    }

    @Test
    @DisplayName("addSubsystem pe un robot existent il salveaza si il leaga de robot")
    void addSubsystem_existingRobot_attachesSubsystem() {
        Robot robot = new Robot("PETER", "");
        when(robotRepository.findById(1L)).thenReturn(Optional.of(robot));
        when(subsystemRepository.save(any(Subsystem.class))).thenAnswer(call -> call.getArgument(0));

        Subsystem result = addService.addSubsystem(1L, new Subsystem("Locomotie"));

        assertEquals("Locomotie", result.getName());
        assertEquals(1, robot.getSubsystems().size());
        assertSame(result, robot.getSubsystems().get(0));
    }

    @Test
    @DisplayName("addSubsystem pe un robot inexistent da 404 si nu salveaza nimic")
    void addSubsystem_unknownRobot_throws404() {
        when(robotRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> addService.addSubsystem(99L, new Subsystem("X")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(subsystemRepository, never()).save(any());
    }

    @Test
    @DisplayName("addComponent pe un subsistem existent o leaga de subsistem")
    void addComponent_existingSubsystem_attachesComponent() {
        Subsystem subsystem = new Subsystem("Locomotie");
        when(subsystemRepository.findById(5L)).thenReturn(Optional.of(subsystem));
        when(componentRepository.save(any(RobotComponent.class))).thenAnswer(call -> call.getArgument(0));

        RobotComponent result = addService.addComponent(5L, new RobotComponent("Servo"));

        assertEquals(1, subsystem.getComponents().size());
        assertSame(result, subsystem.getComponents().get(0));
    }

    @Test
    @DisplayName("addElement pe o componenta existenta il leaga de componenta")
    void addElement_existingComponent_attachesElement() {
        RobotComponent component = new RobotComponent("Servo");
        when(componentRepository.findById(7L)).thenReturn(Optional.of(component));
        when(elementRepository.save(any(ComponentElement.class))).thenAnswer(call -> call.getArgument(0));

        ComponentElement result = addService.addElement(7L, new CostElement(35.0));

        assertInstanceOf(CostElement.class, result);
        assertEquals(1, component.getElements().size());
    }

    @Test
    @DisplayName("addElement pe o componenta inexistenta da 404 si nu salveaza nimic")
    void addElement_unknownComponent_throws404() {
        when(componentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> addService.addElement(99L, new NoteElement("x")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(elementRepository, never()).save(any());
    }
}