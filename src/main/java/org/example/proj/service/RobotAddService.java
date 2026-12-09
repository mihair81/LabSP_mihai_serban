package org.example.proj.service;

import org.example.proj.model.ComponentElement;
import org.example.proj.model.Robot;
import org.example.proj.model.RobotComponent;
import org.example.proj.model.Subsystem;
import org.example.proj.repository.ComponentElementRepository;
import org.example.proj.repository.RobotComponentRepository;
import org.example.proj.repository.RobotRepository;
import org.example.proj.repository.SubsystemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// <add> - adauga noduri in arbore: Robot -> Subsystem -> RobotComponent -> element
@Service
@Transactional
public class RobotAddService {

    private final RobotRepository robotRepository;
    private final SubsystemRepository subsystemRepository;
    private final RobotComponentRepository componentRepository;
    private final ComponentElementRepository elementRepository;

    public RobotAddService(RobotRepository robotRepository,
                           SubsystemRepository subsystemRepository,
                           RobotComponentRepository componentRepository,
                           ComponentElementRepository elementRepository) {
        this.robotRepository = robotRepository;
        this.subsystemRepository = subsystemRepository;
        this.componentRepository = componentRepository;
        this.elementRepository = elementRepository;
    }

    public Robot addRobot(Robot robot) {
        return robotRepository.save(robot);
    }

    public Subsystem addSubsystem(Long robotId, Subsystem subsystem) {
        Robot robot = robotRepository.findById(robotId)
                .orElseThrow(() -> notFound("Robot", robotId));
        Subsystem saved = subsystemRepository.save(subsystem);
        robot.addSubsystem(saved);
        return saved;
    }

    public RobotComponent addComponent(Long subsystemId, RobotComponent component) {
        Subsystem subsystem = subsystemRepository.findById(subsystemId)
                .orElseThrow(() -> notFound("Subsystem", subsystemId));
        RobotComponent saved = componentRepository.save(component);
        subsystem.addComponent(saved);
        return saved;
    }

    public ComponentElement addElement(Long componentId, ComponentElement element) {
        RobotComponent component = componentRepository.findById(componentId)
                .orElseThrow(() -> notFound("Component", componentId));
        ComponentElement saved = elementRepository.save(element);
        component.addElement(saved);
        return saved;
    }

    private ResponseStatusException notFound(String what, Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " " + id + " not found");
    }
}
