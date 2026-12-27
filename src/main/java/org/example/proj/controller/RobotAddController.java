package org.example.proj.controller;

import org.example.proj.model.ComponentElement;
import org.example.proj.model.Robot;
import org.example.proj.model.RobotComponent;
import org.example.proj.model.Subsystem;
import org.example.proj.service.RobotAddService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RobotAddController {

    private final RobotAddService addService;

    public RobotAddController(RobotAddService addService) {
        this.addService = addService;
    }

    @PostMapping("/robots")
    @ResponseStatus(HttpStatus.CREATED)
    public Robot addRobot(@Valid @RequestBody Robot robot) {
        return addService.addRobot(robot);
    }

    @PostMapping("/robots/{robotId}/subsystems")
    @ResponseStatus(HttpStatus.CREATED)
    public Subsystem addSubsystem(@PathVariable Long robotId, @Valid @RequestBody Subsystem subsystem) {
        return addService.addSubsystem(robotId, subsystem);
    }

    @PostMapping("/subsystems/{subsystemId}/components")
    @ResponseStatus(HttpStatus.CREATED)
    public RobotComponent addComponent(@PathVariable Long subsystemId, @Valid @RequestBody RobotComponent component) {
        return addService.addComponent(subsystemId, component);
    }

    @PostMapping("/components/{componentId}/elements")
    @ResponseStatus(HttpStatus.CREATED)
    public ComponentElement addElement(@PathVariable Long componentId, @Valid @RequestBody ComponentElement element) {
        return addService.addElement(componentId, element);
    }
}
