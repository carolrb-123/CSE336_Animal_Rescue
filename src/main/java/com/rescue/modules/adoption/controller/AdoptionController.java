package com.rescue.modules.adoption.controller;

import java.util.List;

import com.rescue.modules.adoption.command.AdoptAnimalCommand;
import com.rescue.modules.adoption.model.AdoptionRecord;
import com.rescue.modules.adoption.repository.AdoptionRepository;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.core.command.Command;

public class AdoptionController {

    private final AnimalRepository animalRepository;
    private final AdopterRepository adopterRepository;
    private final AdoptionRepository adoptionRepository;

    private Command lastCommand;

    public AdoptionController(
            AnimalRepository animalRepository,
            AdopterRepository adopterRepository,
            AdoptionRepository adoptionRepository) {

        this.animalRepository = animalRepository;
        this.adopterRepository = adopterRepository;
        this.adoptionRepository = adoptionRepository;
    }

    public void adoptAnimal(int animalId, int adopterId) {

        AdoptAnimalCommand command = new AdoptAnimalCommand(
                animalId,
                adopterId,
                animalRepository,
                adopterRepository,
                adoptionRepository
        );

        command.execute();
        lastCommand = command;
    }

    public void undoLastAdoption() {

        if (lastCommand == null) {
            throw new IllegalStateException(
                    "There is no adoption to undo.");
        }

        lastCommand.undo();
        lastCommand = null;
    }

    public List<AdoptionRecord> getAllAdoptions() {
        return adoptionRepository.findAll();
    }

    public int getTotalAdoptions() {
        return adoptionRepository.findAll().size();
    }

    public long getAdoptionsByAdopter(int adopterId) {
        return adoptionRepository.findAll().stream()
                .filter(record -> record.getAdopterId() == adopterId)
                .count();
    }

    public long getAdoptionsByAnimal(int animalId) {
        return adoptionRepository.findAll().stream()
                .filter(record -> record.getAnimalId() == animalId)
                .count();
    }
}
