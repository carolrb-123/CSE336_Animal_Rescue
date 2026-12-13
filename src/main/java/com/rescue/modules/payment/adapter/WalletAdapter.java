package com.rescue.modules.payment.adapter;

import com.rescue.modules.payment.model.Payment;

public class WalletAdapter implements PaymentGateway {

    private final WalletAPI walletAPI;

    public WalletAdapter(WalletAPI walletAPI) {
        this.walletAPI = walletAPI;
    }

    @Override
    public PaymentResult processPayment(Payment payment) {

        String response = walletAPI.makePayment(
                payment.getAmount(),
                payment.getDonationId()
        );

        if ("SUCCESS".equals(response)) {
            return new PaymentResult(
                    true,
                    "WALLET-" + payment.getDonationId(),
                    "Wallet payment successful."
            );
        }

        return new PaymentResult(
                false,
                null,
                "Wallet payment failed."
        );
    }

    @Override
    public boolean refundPayment(Payment payment) {
        return walletAPI.refund(
                payment.getTransactionId()
        );
    }
}