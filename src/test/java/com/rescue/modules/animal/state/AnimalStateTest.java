package com.rescue.modules.animal.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.rescue.modules.animal.model.Animal;

class AnimalStateTest {

    private Animal createAnimal(boolean available) {
        return new Animal(
                1, "Bondok", "Dog", 2, 0,
                "Healthy", available, "Friendly dog"
        );
    }

    @Test
    void newAnimalShouldBeAvailableWhenFlagIsTrue() {
        Animal animal = createAnimal(true);

        assertInstanceOf(AvailableState.class, animal.getState());
        assertEquals("AVAILABLE", animal.getStatus());
        assertTrue(animal.canBeAdopted());
    }

    @Test
    void animalCanBeMarkedAsAdopted() {
        Animal animal = createAnimal(true);
        animal.markAsAdopted();

        assertInstanceOf(AdoptedState.class, animal.getState());
        assertEquals("ADOPTED", animal.getStatus());
        assertFalse(animal.canBeAdopted());
    }

    @Test
    void animalCanBeMarkedAsUnderTreatment() {
        Animal animal = createAnimal(true);
        animal.markAsUnderTreatment();

        assertInstanceOf(UnderTreatmentState.class, animal.getState());
        assertEquals("UNDER_TREATMENT", animal.getStatus());
        assertFalse(animal.canBeAdopted());
    }

    @Test
    void animalCanReturnToAvailableState() {
        Animal animal = createAnimal(true);
        animal.markAsAdopted();
        animal.markAsAvailable();

        assertInstanceOf(AvailableState.class, animal.getState());
        assertTrue(animal.canBeAdopted());
    }

    @Test
    void settingNullStateShouldThrowException() {
        Animal animal = createAnimal(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> animal.setState(null)
        );
    }
}
