package org.example.proj.dto;

import java.util.List;

// Raspunsul pentru <summary>: totaluri pe robot + defalcare pe subsisteme
public record RobotSummary(
        Long robotId,
        String robotName,
        double totalCostLei,
        int totalWeightGrams,
        int subsystems,
        int components,
        int notes,
        int photos,
        List<SubsystemSummary> bySubsystem
) {
}
