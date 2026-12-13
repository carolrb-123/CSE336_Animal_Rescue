package com.rescue.modules.payment.adapter;

import com.rescue.modules.payment.model.Payment;

public class BankTransferAdapter implements PaymentGateway {

    private final BankTransferAPI bankAPI;

    public BankTransferAdapter(BankTransferAPI bankAPI) {
        this.bankAPI = bankAPI;
    }

    @Override
    public PaymentResult processPayment(Payment payment) {

        String response = bankAPI.initiateTransfer(
                payment.getAmount(),
                payment.getDonationId()
        );

        if ("TRANSFER_ACCEPTED".equals(response)) {
            return new PaymentResult(
                    true,
                    "BANK-" + payment.getDonationId(),
                    "Bank transfer initiated successfully."
            );
        }

        return new PaymentResult(
                false,
                null,
                "Bank transfer was rejected."
        );
    }

    @Override
    public boolean refundPayment(Payment payment) {
        return bankAPI.reverseTransfer(
                payment.getTransactionId()
        );
    }
}