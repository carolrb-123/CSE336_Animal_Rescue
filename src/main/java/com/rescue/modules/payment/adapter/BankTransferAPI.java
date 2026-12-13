package com.rescue.modules.payment.adapter;

public class BankTransferAPI {

    public String initiateTransfer(
            double amount,
            int donationId) {

        if (amount <= 0 || donationId <= 0) {
            return "TRANSFER_REJECTED";
        }

        return "TRANSFER_ACCEPTED";
    }

    public boolean reverseTransfer(String transactionId) {
        return transactionId != null
                && !transactionId.isBlank();
    }
}