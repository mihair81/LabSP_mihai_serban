package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("cost")
public class CostElement extends ComponentElement {

    @NotNull(message = "costul este obligatoriu")
    @PositiveOrZero(message = "costul nu poate fi negativ")
    private Double amountLei;

    public CostElement() {
    }

    public CostElement(Double amountLei) {
        this.amountLei = amountLei;
    }

    public Double getAmountLei() {
        return amountLei;
    }

    public void setAmountLei(Double amountLei) {
        this.amountLei = amountLei;
    }

    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitCost(this);
    }
}
