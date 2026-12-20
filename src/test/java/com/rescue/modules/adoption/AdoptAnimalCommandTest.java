package com.rescue.modules.adoption;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rescue.modules.adoption.command.AdoptAnimalCommand;
import com.rescue.modules.adoption.repository.AdoptionRepository;
import com.rescue.modules.adopter.model.Adopter;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.core.singleton.DataStore;

class AdoptAnimalCommandTest {

    private AnimalRepository animalRepository;
    private AdopterRepository adopterRepository;
    private AdoptionRepository adoptionRepository;

    @BeforeEach
    void setUp() {
        DataStore store = DataStore.getInstance();
        store.getAnimals().clear();
        store.getAdopters().clear();
        store.getAdoptionRecords().clear();

        animalRepository = new AnimalRepository();
        adopterRepository = new AdopterRepository();
        adoptionRepository = new AdoptionRepository();

        animalRepository.save(new Animal(
                1, "Buddy", "Dog", 2, 0, "Healthy", true, "Friendly dog"
        ));

        adopterRepository.save(new Adopter(
                1, "Maryam", "maryam@example.com", "01000000000"
        ));
    }

    @Test
    void executeShouldAdoptAnimalAndCreateRecord() {
        AdoptAnimalCommand command = new AdoptAnimalCommand(
                1, 1, animalRepository, adopterRepository, adoptionRepository
        );

        command.execute();

        Animal animal = animalRepository.findById(1).orElseThrow();

        assertEquals("ADOPTED", animal.getStatus());
        assertEquals(1, adoptionRepository.findAll().size());
        assertEquals(1, adoptionRepository.findAll().get(0).getAnimalId());
        assertEquals(1, adoptionRepository.findAll().get(0).getAdopterId());
    }

    @Test
    void executeShouldRejectAnimalThatIsNotAvailable() {
        Animal animal = animalRepository.findById(1).orElseThrow();
        animal.markAsUnderTreatment();

        AdoptAnimalCommand command = new AdoptAnimalCommand(
                1, 1, animalRepository, adopterRepository, adoptionRepository
        );

        assertThrows(IllegalStateException.class, command::execute);
        assertEquals(0, adoptionRepository.findAll().size());
    }

    @Test
    void executeShouldRejectUnknownAnimal() {
        AdoptAnimalCommand command = new AdoptAnimalCommand(
                99, 1, animalRepository, adopterRepository, adoptionRepository
        );

        assertThrows(IllegalArgumentException.class, command::execute);
        assertEquals(0, adoptionRepository.findAll().size());
    }

    @Test
    void executeShouldRejectUnknownAdopter() {
        AdoptAnimalCommand command = new AdoptAnimalCommand(
                1, 99, animalRepository, adopterRepository, adoptionRepository
        );

        assertThrows(IllegalArgumentException.class, command::execute);
        assertEquals("AVAILABLE",
                animalRepository.findById(1).orElseThrow().getStatus());
        assertEquals(0, adoptionRepository.findAll().size());
    }

    @Test
    void undoShouldRestoreAnimalAndRemoveAdoptionRecord() {
        AdoptAnimalCommand command = new AdoptAnimalCommand(
                1, 1, animalRepository, adopterRepository, adoptionRepository
        );

        command.execute();
        command.undo();

        Animal animal = animalRepository.findById(1).orElseThrow();

        assertEquals("AVAILABLE", animal.getStatus());
        assertEquals(0, adoptionRepository.findAll().size());
    }

    @Test
    void executeShouldRejectSecondExecutionWithoutUndo() {
        AdoptAnimalCommand command = new AdoptAnimalCommand(
                1, 1, animalRepository, adopterRepository, adoptionRepository
        );

        command.execute();

        assertThrows(IllegalStateException.class, command::execute);
        assertEquals(1, adoptionRepository.findAll().size());
    }
}
