package org.example.proj.service;

import org.example.proj.model.Robot;
import org.example.proj.model.RobotComponent;
import org.example.proj.model.Subsystem;
import org.example.proj.repository.RobotComponentRepository;
import org.example.proj.repository.RobotRepository;
import org.example.proj.repository.SubsystemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// <view> - citeste arborele (sau o parte din el)
@Service
@Transactional(readOnly = true)
public class RobotViewService {

    private final RobotRepository robotRepository;
    private final SubsystemRepository subsystemRepository;
    private final RobotComponentRepository componentRepository;

    public RobotViewService(RobotRepository robotRepository,
                            SubsystemRepository subsystemRepository,
                            RobotComponentRepository componentRepository) {
        this.robotRepository = robotRepository;
        this.subsystemRepository = subsystemRepository;
        this.componentRepository = componentRepository;
    }

    public List<Robot> getAllRobots() {
        // ordonat dupa id, ca lista sa fie mereu in ordinea adaugarii (H2 sau PostgreSQL)
        return robotRepository.findAll(Sort.by("id"));
    }

    public Robot getRobot(Long id) {
        return robotRepository.findById(id)
                .orElseThrow(() -> notFound("Robot", id));
    }

    public Subsystem getSubsystem(Long id) {
        return subsystemRepository.findById(id)
                .orElseThrow(() -> notFound("Subsystem", id));
    }

    public RobotComponent getComponent(Long id) {
        return componentRepository.findById(id)
                .orElseThrow(() -> notFound("Component", id));
    }

    private ResponseStatusException notFound(String what, Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " " + id + " not found");
    }
}
