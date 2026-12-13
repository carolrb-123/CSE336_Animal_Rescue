package com.rescue.modules.payment.command;

import com.rescue.core.command.Command;
import com.rescue.modules.payment.adapter.PaymentGateway;
import com.rescue.modules.payment.model.Payment;

public class RefundCommand implements Command {

    private final Payment payment;
    private final PaymentGateway gateway;

    private boolean executed;

    public RefundCommand(
            Payment payment,
            PaymentGateway gateway) {

        if (payment == null || gateway == null) {
            throw new IllegalArgumentException(
                    "Payment and gateway are required."
            );
        }

        this.payment = payment;
        this.gateway = gateway;
    }

    @Override
    public void execute() {

        if (executed) {
            throw new IllegalStateException(
                    "This refund command has already been executed."
            );
        }

        if (payment.getStatus() !=
                com.rescue.modules.payment.model.PaymentStatus.SUCCESSFUL) {

            throw new IllegalStateException(
                    "Only successful payments can be refunded."
            );
        }

        boolean refunded = gateway.refundPayment(payment);

        if (!refunded) {
            throw new IllegalStateException(
                    "Refund failed."
            );
        }

        payment.markRefunded();
        executed = true;
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException(
                "A completed financial refund cannot be undone. "
                        + "A separate compensating transaction is required."
        );
    }
}
