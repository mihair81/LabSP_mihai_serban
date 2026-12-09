package org.example.proj.service;

import org.example.proj.dto.RobotSummary;
import org.example.proj.dto.SubsystemSummary;
import org.example.proj.model.Robot;
import org.example.proj.model.Subsystem;
import org.example.proj.repository.RobotRepository;
import org.example.proj.visitor.SummaryVisitor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

// <summary> - calculeaza totalurile cu SummaryVisitor
@Service
@Transactional(readOnly = true)
public class RobotSummaryService {

    private final RobotRepository robotRepository;

    public RobotSummaryService(RobotRepository robotRepository) {
        this.robotRepository = robotRepository;
    }

    public RobotSummary getSummary(Long robotId) {
        Robot robot = robotRepository.findById(robotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Robot " + robotId + " not found"));

        // totalul pe tot robotul
        SummaryVisitor total = new SummaryVisitor();
        robot.accept(total);

        // cate un visitor nou pentru fiecare subsistem
        List<SubsystemSummary> bySubsystem = new ArrayList<>();
        for (Subsystem subsystem : robot.getSubsystems()) {
            SummaryVisitor part = new SummaryVisitor();
            subsystem.accept(part);
            bySubsystem.add(new SubsystemSummary(
                    subsystem.getId(),
                    subsystem.getName(),
                    part.getTotalCostLei(),
                    part.getTotalWeightGrams(),
                    part.getComponents()));
        }

        return new RobotSummary(
                robot.getId(),
                robot.getName(),
                total.getTotalCostLei(),
                total.getTotalWeightGrams(),
                total.getSubsystems(),
                total.getComponents(),
                total.getNotes(),
                total.getPhotos(),
                bySubsystem);
    }
}
