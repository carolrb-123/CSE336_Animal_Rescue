
package com.rescue.modules.payment.command;

import com.rescue.modules.payment.adapter.PaymentGateway;
import com.rescue.modules.payment.adapter.PaymentResult;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.payment.model.PaymentStatus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefundCommandTest {

    private static class FakeGateway implements PaymentGateway {

        private boolean refundResult;
        private int refundCalls;

        FakeGateway(boolean refundResult) {
            this.refundResult = refundResult;
        }

        @Override
        public PaymentResult processPayment(Payment payment) {
            return null;
        }

        @Override
        public boolean refundPayment(Payment payment) {
            refundCalls++;
            return refundResult;
        }
    }

    @Test
    void successfulRefundChangesPaymentStatus() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        payment.markSuccessful("TXN-1");

        FakeGateway gateway = new FakeGateway(true);
        RefundCommand command = new RefundCommand(payment, gateway);

        command.execute();

        assertEquals(PaymentStatus.REFUNDED, payment.getStatus());
        assertEquals(1, gateway.refundCalls);
    }

    @Test
    void refundOfPendingPaymentIsRejected() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        FakeGateway gateway = new FakeGateway(true);

        RefundCommand command = new RefundCommand(payment, gateway);

        assertThrows(IllegalStateException.class, command::execute);
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(0, gateway.refundCalls);
    }

    @Test
    void refundOfFailedPaymentIsRejected() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        payment.markFailed();

        FakeGateway gateway = new FakeGateway(true);
        RefundCommand command = new RefundCommand(payment, gateway);

        assertThrows(IllegalStateException.class, command::execute);
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertEquals(0, gateway.refundCalls);
    }

    @Test
    void unsuccessfulGatewayRefundDoesNotChangeStatus() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        payment.markSuccessful("TXN-1");

        FakeGateway gateway = new FakeGateway(false);
        RefundCommand command = new RefundCommand(payment, gateway);

        assertThrows(IllegalStateException.class, command::execute);

        assertEquals(PaymentStatus.SUCCESSFUL, payment.getStatus());
        assertEquals(1, gateway.refundCalls);
    }

    @Test
    void sameCommandCannotBeExecutedTwice() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        payment.markSuccessful("TXN-1");

        FakeGateway gateway = new FakeGateway(true);
        RefundCommand command = new RefundCommand(payment, gateway);

        command.execute();

        assertThrows(IllegalStateException.class, command::execute);
        assertEquals(1, gateway.refundCalls);
    }

    @Test
    void nullPaymentIsRejected() {
        FakeGateway gateway = new FakeGateway(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> new RefundCommand(null, gateway)
        );
    }

    @Test
    void nullGatewayIsRejected() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);

        assertThrows(
                IllegalArgumentException.class,
                () -> new RefundCommand(payment, null)
        );
    }

    @Test
    void undoThrowsUnsupportedOperationException() {
        Payment payment = new Payment(1, 100, PaymentMethod.CARD);
        payment.markSuccessful("TXN-1");

        RefundCommand command =
                new RefundCommand(payment, new FakeGateway(true));

        assertThrows(
                UnsupportedOperationException.class,
                command::undo
        );
    }
}
