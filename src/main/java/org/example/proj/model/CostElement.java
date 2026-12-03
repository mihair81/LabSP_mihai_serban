package org.example.proj.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("cost")
public class CostElement extends ComponentElement {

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
}