package com.rescue.modules.payment.adapter;

import java.util.UUID;

public class CardProcessorAPI {

    public String chargeCard(long amountInCents) {

        if (amountInCents <= 0) {
            return "DECLINED";
        }

        return "APPROVED:CARD-" + UUID.randomUUID();
    }

    public boolean refundCard(
            String transactionId,
            long amountInCents) {

        return transactionId != null
                && !transactionId.isBlank()
                && amountInCents > 0;
    }
}