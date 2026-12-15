package com.rescue.modules.adoption.command;

import java.time.LocalDate;

import com.rescue.core.command.Command;
import com.rescue.modules.adoption.model.AdoptionRecord;
import com.rescue.modules.adoption.repository.AdoptionRepository;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.modules.animal.state.AnimalState;

public class AdoptAnimalCommand implements Command {

    private final int animalId;
    private final int adopterId;

    private final AnimalRepository animalRepository;
    private final AdopterRepository adopterRepository;
    private final AdoptionRepository adoptionRepository;

    private Animal animal;
    private AnimalState previousState;
    private AdoptionRecord adoptionRecord;
    private boolean executed = false;

    public AdoptAnimalCommand(
            int animalId,
            int adopterId,
            AnimalRepository animalRepository,
            AdopterRepository adopterRepository,
            AdoptionRepository adoptionRepository) {

        this.animalId = animalId;
        this.adopterId = adopterId;
        this.animalRepository = animalRepository;
        this.adopterRepository = adopterRepository;
        this.adoptionRepository = adoptionRepository;
    }

    @Override
    public void execute() {

        if (executed) {
            throw new IllegalStateException(
                    "This adoption command has already been executed.");
        }

        animal = animalRepository.findById(animalId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Animal not found."));

        adopterRepository.findById(adopterId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Adopter not found."));

        if (!animal.canBeAdopted()) {
            throw new IllegalStateException(
                    "This animal is not available for adoption.");
        }

        previousState = animal.getState();

        adoptionRecord = new AdoptionRecord(
                adoptionRepository.nextId(),
                animalId,
                adopterId,
                LocalDate.now()
        );

        animal.markAsAdopted();
        adoptionRepository.save(adoptionRecord);

        executed = true;
    }

    @Override
    public void undo() {

        if (!executed) {
            throw new IllegalStateException(
                    "Cannot undo an adoption that was not executed.");
        }

        adoptionRepository.delete(adoptionRecord.getId());
        animal.setState(previousState);

        executed = false;
    }
}
