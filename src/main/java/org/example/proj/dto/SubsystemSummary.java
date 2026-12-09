package org.example.proj.dto;

// Totalurile pentru un singur subsistem
public record SubsystemSummary(
        Long id,
        String name,
        double costLei,
        int weightGrams,
        int components
) {
}
