package com.rescue.modules.adoption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.adopter.model.Adopter;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.adoption.controller.AdoptionController;
import com.rescue.modules.adoption.repository.AdoptionRepository;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;

class AdoptionControllerTest {

    private AnimalRepository animalRepository;
    private AdopterRepository adopterRepository;
    private AdoptionRepository adoptionRepository;
    private AdoptionController adoptionController;

    @BeforeEach
    void setUp() {
        DataStore store = DataStore.getInstance();
        store.getAnimals().clear();
        store.getAdopters().clear();
        store.getAdoptionRecords().clear();

        animalRepository = new AnimalRepository();
        adopterRepository = new AdopterRepository();
        adoptionRepository = new AdoptionRepository();

        adoptionController = new AdoptionController(
                animalRepository,
                adopterRepository,
                adoptionRepository
        );

        animalRepository.save(new Animal(
                1, "Buddy", "Dog", 2, 0,
                "Healthy", true, "Friendly dog"
        ));

        animalRepository.save(new Animal(
                2, "Luna", "Cat", 1, 0,
                "Healthy", true, "Friendly cat"
        ));

        adopterRepository.save(new Adopter(
                1, "Maryam", "maryam@example.com", "01000000000"
        ));

        adopterRepository.save(new Adopter(
                2, "Sara", "sara@example.com", "01000000001"
        ));
    }

    @Test
    void adoptAnimalShouldCreateAdoptionRecord() {
        adoptionController.adoptAnimal(1, 1);

        assertEquals("ADOPTED",
                animalRepository.findById(1).get().getStatus());

        assertEquals(1, adoptionController.getTotalAdoptions());
    }

    @Test
    void undoLastAdoptionShouldRestoreAnimal() {
        adoptionController.adoptAnimal(1, 1);

        adoptionController.undoLastAdoption();

        assertEquals("AVAILABLE",
                animalRepository.findById(1).get().getStatus());

        assertEquals(0, adoptionController.getTotalAdoptions());
    }

    @Test
    void undoWithoutAdoptionShouldThrowException() {
        assertThrows(IllegalStateException.class,
                () -> adoptionController.undoLastAdoption());
    }

    @Test
    void getAllAdoptionsShouldReturnAllRecords() {
        adoptionController.adoptAnimal(1, 1);
        adoptionController.adoptAnimal(2, 2);

        assertEquals(2, adoptionController.getAllAdoptions().size());
    }

    @Test
    void getTotalAdoptionsShouldReturnCorrectCount() {
        adoptionController.adoptAnimal(1, 1);
        adoptionController.adoptAnimal(2, 2);

        assertEquals(2, adoptionController.getTotalAdoptions());
    }

    @Test
    void getAdoptionsByAdopterShouldReturnCorrectCount() {
        adoptionController.adoptAnimal(1, 1);
        adoptionController.adoptAnimal(2, 1);

        assertEquals(2, adoptionController.getAdoptionsByAdopter(1));
        assertEquals(0, adoptionController.getAdoptionsByAdopter(2));
    }

    @Test
    void getAdoptionsByAnimalShouldReturnCorrectCount() {
        adoptionController.adoptAnimal(1, 1);
        adoptionController.adoptAnimal(2, 2);

        assertEquals(1, adoptionController.getAdoptionsByAnimal(1));
        assertEquals(1, adoptionController.getAdoptionsByAnimal(2));
    }
}