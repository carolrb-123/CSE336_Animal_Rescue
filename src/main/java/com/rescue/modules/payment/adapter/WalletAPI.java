package com.rescue.modules.payment.adapter;

public class WalletAPI {

    public String makePayment(
            double amount,
            int donationId) {

        if (amount <= 0 || donationId <= 0) {
            return "FAILED";
        }

        return "SUCCESS";
    }

    public boolean refund(String transactionId) {
        return transactionId != null
                && !transactionId.isBlank();
    }
}