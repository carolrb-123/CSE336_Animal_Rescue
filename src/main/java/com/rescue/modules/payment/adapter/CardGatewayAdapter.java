package com.rescue.modules.payment.adapter;

import com.rescue.modules.payment.model.Payment;

public class CardGatewayAdapter implements PaymentGateway {

    private final CardProcessorAPI cardProcessor;

    public CardGatewayAdapter(CardProcessorAPI cardProcessor) {
        this.cardProcessor = cardProcessor;
    }

    @Override
    public PaymentResult processPayment(Payment payment) {

        long amountInCents = Math.round(
                payment.getAmount() * 100
        );

        String response =
                cardProcessor.chargeCard(amountInCents);

        if (response.startsWith("APPROVED:")) {
            String transactionId =
                    response.substring("APPROVED:".length());

            return new PaymentResult(
                    true,
                    transactionId,
                    "Card payment successful."
            );
        }

        return new PaymentResult(
                false,
                null,
                "Card payment declined."
        );
    }

    @Override
    public boolean refundPayment(Payment payment) {
        return cardProcessor.refundCard(
                payment.getTransactionId(),
                Math.round(payment.getAmount() * 100)
        );
    }
}