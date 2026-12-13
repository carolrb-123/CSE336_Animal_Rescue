
package com.rescue.modules.payment.adapter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardProcessorAPITest {

    private final CardProcessorAPI api = new CardProcessorAPI();

    @Test
    void validChargeIsApproved() {
        assertTrue(api.chargeCard(10000).startsWith("APPROVED:CARD-"));
    }

    @Test
    void zeroAmountIsDeclined() {
        assertEquals("DECLINED", api.chargeCard(0));
    }

    @Test
    void negativeAmountIsDeclined() {
        assertEquals("DECLINED", api.chargeCard(-100));
    }

    @Test
    void approvedChargesHaveDifferentTransactionIds() {
        assertNotEquals(
                api.chargeCard(10000),
                api.chargeCard(10000)
        );
    }

    @Test
    void validRefundSucceeds() {
        assertTrue(api.refundCard("CARD-123", 10000));
    }

    @Test
    void nullTransactionRefundFails() {
        assertFalse(api.refundCard(null, 10000));
    }

    @Test
    void blankTransactionRefundFails() {
        assertFalse(api.refundCard(" ", 10000));
    }

    @Test
    void zeroAmountRefundFails() {
        assertFalse(api.refundCard("CARD-123", 0));
    }
}
