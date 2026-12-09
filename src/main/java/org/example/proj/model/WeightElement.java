package org.example.proj.model;

import org.example.proj.visitor.BuildVisitor;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("weight")
public class WeightElement extends ComponentElement {

    private Integer grams;

    public WeightElement() {
    }

    public WeightElement(Integer grams) {
        this.grams = grams;
    }

    public Integer getGrams() {
        return grams;
    }

    public void setGrams(Integer grams) {
        this.grams = grams;
    }

    @Override
    public void accept(BuildVisitor visitor) {
        visitor.visitWeight(this);
    }
}
