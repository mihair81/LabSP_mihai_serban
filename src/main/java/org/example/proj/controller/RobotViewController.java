package org.example.proj.controller;

import org.example.proj.model.Robot;
import org.example.proj.model.RobotComponent;
import org.example.proj.model.Subsystem;
import org.example.proj.service.RobotViewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RobotViewController {

    private final RobotViewService viewService;

    public RobotViewController(RobotViewService viewService) {
        this.viewService = viewService;
    }

    @GetMapping("/robots")
    public List<Robot> getAllRobots() {
        return viewService.getAllRobots();
    }

    @GetMapping("/robots/{id}")
    public Robot getRobot(@PathVariable Long id) {
        return viewService.getRobot(id);
    }

    @GetMapping("/subsystems/{id}")
    public Subsystem getSubsystem(@PathVariable Long id) {
        return viewService.getSubsystem(id);
    }

    @GetMapping("/components/{id}")
    public RobotComponent getComponent(@PathVariable Long id) {
        return viewService.getComponent(id);
    }
}
