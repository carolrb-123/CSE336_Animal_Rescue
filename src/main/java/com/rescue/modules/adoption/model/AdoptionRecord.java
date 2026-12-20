package com.rescue.modules.adoption.model;

import java.time.LocalDate;

import com.rescue.modules.shared.Entity;

public class AdoptionRecord implements Entity {

    private final int id;
    private final int animalId;
    private final int adopterId;
    private final LocalDate adoptionDate;

    public AdoptionRecord(int id, int animalId, int adopterId,
                          LocalDate adoptionDate) {
        this.id = id;
        this.animalId = animalId;
        this.adopterId = adopterId;
        this.adoptionDate = adoptionDate;
    }

    @Override
    public int getId() {
        return id;
    }

    public int getAnimalId() {
        return animalId;
    }

    public int getAdopterId() {
        return adopterId;
    }

    public LocalDate getAdoptionDate() {
        return adoptionDate;
    }
}