package com.rescue.modules.animal.model;

import com.rescue.modules.animal.state.AdoptedState;
import com.rescue.modules.animal.state.AnimalState;
import com.rescue.modules.animal.state.AvailableState;
import com.rescue.modules.animal.state.UnderTreatmentState;
import com.rescue.modules.shared.Entity;

public class Animal implements Entity {

    private final int id;
    private final String name;
    private final String species;
    private final int ageYears;
    private final int ageMonths;
    private final String healthStatus;
    private final String description;

    private AnimalState state;

    public Animal(int id, String name, String species,
                  int ageYears, int ageMonths, String healthStatus,
                  boolean availableForAdoption, String description) {

        this.id = id;
        this.name = name;
        this.species = species;
        this.ageYears = ageYears;
        this.ageMonths = ageMonths;
        this.healthStatus = healthStatus;
        this.description = description;

        this.state = availableForAdoption
                ? new AvailableState()
                : new UnderTreatmentState();
    }

    @Override
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public int getAgeYears() {
        return ageYears;
    }

    public int getAgeMonths() {
        return ageMonths;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public String getDescription() {
        return description;
    }

    public AnimalState getState() {
        return state;
    }

    public void setState(AnimalState state) {
        if (state == null) {
            throw new IllegalArgumentException("Animal state cannot be null.");
        }
        this.state = state;
    }

    public String getStatus() {
        return state.getStatus();
    }

    public boolean canBeAdopted() {
        return state.canBeAdopted();
    }

    // Kept for compatibility with the existing AnimalController.
    public boolean isAvailableForAdoption() {
        return state.canBeAdopted();
    }

    // Kept for compatibility with the existing AnimalController.
    public void setAvailableForAdoption(boolean availableForAdoption) {
        if (availableForAdoption) {
            this.state = new AvailableState();
        } else {
            this.state = new UnderTreatmentState();
        }
    }

    public void markAsAdopted() {
        this.state = new AdoptedState();
    }

    public void markAsUnderTreatment() {
        this.state = new UnderTreatmentState();
    }

    public void markAsAvailable() {
        this.state = new AvailableState();
    }
}