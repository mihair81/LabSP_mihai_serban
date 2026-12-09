package org.example.proj.controller;

import org.example.proj.dto.RobotSummary;
import org.example.proj.service.RobotSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RobotSummaryController {

    private final RobotSummaryService summaryService;

    public RobotSummaryController(RobotSummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/robots/{id}/summary")
    public RobotSummary getSummary(@PathVariable Long id) {
        return summaryService.getSummary(id);
    }
}
