package com.rescue.modules.adoption.facade;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.TestData;
import com.rescue.modules.adopter.model.Adopter;
import com.rescue.modules.adopter.repository.AdopterRepository;
import com.rescue.modules.animal.model.Animal;
import com.rescue.modules.animal.repository.AnimalRepository;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.payment.model.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the FACADE pattern: one adopt call does the whole adoption
// (State check, fee payment, Maryam's adoption Command, notification).
class AdoptionFacadeTest {

    private AdoptionFacade facade;
    private Animal bondok;

    @BeforeEach
    void setUp() {
        TestData.clearAll();
        bondok = new Animal(1, "Bondok", "Dog", 2, 0, "Healthy", true, "Friendly");
        new AnimalRepository().save(bondok);
        new AdopterRepository().save(new Adopter(1, "Nour", "nour@test.com", "01000000002"));
        facade = new AdoptionFacade();
    }

    @Test
    void adoptionWithAFeeDoesEveryStep() {
        int messagesBefore = TestData.messageCount();

        AdoptionResult result = facade.adopt(1, 1, 300, PaymentMethod.CARD, "1234");

        assertTrue(result.isSuccess());
        assertEquals("ADOPTED", bondok.getStatus());                                 // State changed
        assertEquals(1, DataStore.getInstance().getAdoptionRecords().size());        // Command saved the record
        assertEquals(PaymentStatus.SUCCESSFUL, result.getPayment().getStatus());     // fee paid (Adapter)
        assertEquals("ADOPTION", result.getPayment().getPurpose());
        assertEquals(result.getRecord().getId(), result.getPayment().getDonationId()); // payment points to the record
        assertEquals(messagesBefore + 2, TestData.messageCount());                   // Observer: email + post
    }

    @Test
    void adoptionWithoutAFee() {
        AdoptionResult result = facade.adopt(1, 1, 0, null, "");
        assertTrue(result.isSuccess());
        assertNull(result.getPayment());
        assertEquals("ADOPTED", bondok.getStatus());
    }

    @Test
    void theSameAnimalCannotBeAdoptedTwice() {
        assertTrue(facade.adopt(1, 1, 0, null, "").isSuccess());
        AdoptionResult second = facade.adopt(1, 1, 0, null, "");
        assertFalse(second.isSuccess());
        assertTrue(second.getMessage().contains("ADOPTED"));
    }

    @Test
    void anAnimalUnderTreatmentCannotBeAdopted() {
        bondok.markAsUnderTreatment();
        AdoptionResult result = facade.adopt(1, 1, 0, null, "");
        assertFalse(result.isSuccess());
        assertTrue(DataStore.getInstance().getAdoptionRecords().isEmpty());
    }

    @Test
    void cardWithoutDigitsIsRefusedAndNothingChanges() {
        AdoptionResult result = facade.adopt(1, 1, 300, PaymentMethod.CARD, "");
        assertFalse(result.isSuccess());
        assertEquals("AVAILABLE", bondok.getStatus());
        assertTrue(DataStore.getInstance().getAdoptionRecords().isEmpty());
        assertTrue(DataStore.getInstance().getPayments().isEmpty());
    }

    @Test
    void unknownAnimalOrAdopterIsRefused() {
        assertFalse(facade.adopt(99, 1, 0, null, "").isSuccess());
        assertFalse(facade.adopt(1, 99, 0, null, "").isSuccess());
    }

    @Test
    void negativeFeeIsRefused() {
        assertFalse(facade.adopt(1, 1, -5, PaymentMethod.WALLET, "").isSuccess());
        assertEquals("AVAILABLE", bondok.getStatus());
    }

    @Test
    void undoGivesTheAnimalBackAndRefundsTheFee() {
        AdoptionResult result = facade.adopt(1, 1, 300, PaymentMethod.WALLET, "");

        String message = facade.undoLastAdoption();

        assertTrue(message.contains("refunded"));
        assertEquals("AVAILABLE", bondok.getStatus());
        assertTrue(DataStore.getInstance().getAdoptionRecords().isEmpty());
        assertEquals(PaymentStatus.REFUNDED, result.getPayment().getStatus());
        assertFalse(facade.canUndo());
    }

    @Test
    void undoWithNothingToUndo() {
        assertEquals("There is no adoption to undo.", facade.undoLastAdoption());
    }
}
