
package com.rescue.modules.payment.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void paymentIsCreatedWithPendingStatus() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        assertEquals(1, payment.getDonationId());
        assertEquals(100.0, payment.getAmount());
        assertEquals(PaymentMethod.CARD, payment.getMethod());
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertNull(payment.getTransactionId());
        assertNotNull(payment.getCreatedAt());
    }

    @Test
    void paymentIdCanBeSet() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        payment.setId(10);

        assertEquals(10, payment.getId());
    }

    @Test
    void invalidDonationIdIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(0, 100.0, PaymentMethod.CARD)
        );
    }

    @Test
    void negativeDonationIdIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(-1, 100.0, PaymentMethod.CARD)
        );
    }

    @Test
    void zeroAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(1, 0, PaymentMethod.CARD)
        );
    }

    @Test
    void negativeAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(1, -10, PaymentMethod.CARD)
        );
    }

    @Test
    void nonFiniteAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(1, Double.NaN, PaymentMethod.CARD)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(1, Double.POSITIVE_INFINITY, PaymentMethod.CARD)
        );
    }

    @Test
    void nullPaymentMethodIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Payment(1, 100.0, null)
        );
    }

    @Test
    void validCardLastFourDigitsAreAccepted() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        payment.setCardLastFour("1234");

        assertEquals("1234", payment.getCardLastFour());
    }

    @Test
    void invalidCardDigitsAreRejected() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.setCardLastFour("123")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.setCardLastFour("12345")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.setCardLastFour("abcd")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.setCardLastFour(null)
        );
    }

    @Test
    void pendingPaymentCanBecomeSuccessful() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        payment.markSuccessful("TXN-123");

        assertEquals(PaymentStatus.SUCCESSFUL, payment.getStatus());
        assertEquals("TXN-123", payment.getTransactionId());
    }

    @Test
    void successfulPaymentRequiresTransactionId() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.markSuccessful(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.markSuccessful(" ")
        );
    }

    @Test
    void pendingPaymentCanBecomeFailed() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        payment.markFailed();

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
    }

    @Test
    void successfulPaymentCanBecomeRefunded() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        payment.markSuccessful("TXN-123");

        payment.markRefunded();

        assertEquals(PaymentStatus.REFUNDED, payment.getStatus());
    }

    @Test
    void failedPaymentCannotBecomeSuccessful() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        payment.markFailed();

        assertThrows(
                IllegalStateException.class,
                () -> payment.markSuccessful("TXN-123")
        );
    }

    @Test
    void successfulPaymentCannotBeMarkedSuccessfulAgain() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        payment.markSuccessful("TXN-123");

        assertThrows(
                IllegalStateException.class,
                () -> payment.markSuccessful("TXN-456")
        );
    }

    @Test
    void pendingPaymentCannotBeRefunded() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);

        assertThrows(
                IllegalStateException.class,
                payment::markRefunded
        );
    }

    @Test
    void failedPaymentCannotBeRefunded() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        payment.markFailed();

        assertThrows(
                IllegalStateException.class,
                payment::markRefunded
        );
    }

    @Test
    void refundedPaymentCannotBeRefundedAgain() {
        Payment payment = new Payment(1, 100.0, PaymentMethod.CARD);
        payment.markSuccessful("TXN-123");
        payment.markRefunded();

        assertThrows(
                IllegalStateException.class,
                payment::markRefunded
        );
    }
}
