
package com.rescue.modules.payment.repository;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentMethod;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentRepositoryTest {

    private PaymentRepository repository;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().getPayments().clear();
        repository = new PaymentRepository();
    }

    @Test
    void saveAssignsAnIdToNewPayment() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);

        repository.save(payment);

        assertTrue(payment.getId() > 0);
        assertTrue(repository.findById(payment.getId()).isPresent());
    }

    @Test
    void saveStoresPayment() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);

        repository.save(payment);

        assertEquals(payment, repository.findById(payment.getId()).orElse(null));
    }

    @Test
    void savingTwoPaymentsAssignsDifferentIds() {
        Payment first = new Payment(1, 100, PaymentMethod.CARD);
        Payment second = new Payment(2, 200, PaymentMethod.WALLET);

        repository.save(first);
        repository.save(second);

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void savingPaymentWithExistingIdUpdatesIt() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        payment.setId(50);

        repository.save(payment);

        Payment replacement = new Payment(2, 200, PaymentMethod.WALLET);
        replacement.setId(50);

        repository.save(replacement);

        assertEquals(
                replacement,
                repository.findById(50).orElse(null)
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findByIdReturnsEmptyForMissingPayment() {
        assertTrue(repository.findById(99999).isEmpty());
    }

    @Test
    void findAllReturnsAllPayments() {
        Payment first = new Payment(1, 100, PaymentMethod.CARD);
        Payment second = new Payment(2, 200, PaymentMethod.WALLET);

        repository.save(first);
        repository.save(second);

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void deleteRemovesPayment() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        repository.save(payment);

        repository.delete(payment.getId());

        assertTrue(repository.findById(payment.getId()).isEmpty());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deletingMissingPaymentDoesNotThrowException() {
        assertDoesNotThrow(() -> repository.delete(99999));
    }

    @Test
    void savingNullPaymentIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void manuallyAssignedIdIsReserved() {
        Payment first = new Payment(1, 100, PaymentMethod.CARD);
        first.setId(500);
        repository.save(first);

        Payment second = new Payment(2, 200, PaymentMethod.WALLET);
        repository.save(second);

        assertTrue(second.getId() > 500);
    }
}
