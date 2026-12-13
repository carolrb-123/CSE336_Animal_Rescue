
package com.rescue.modules.payment.adapter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WalletAPITest {

    private final WalletAPI api = new WalletAPI();

    @Test
    void validPaymentSucceeds() {
        assertEquals("SUCCESS", api.makePayment(100, 1));
    }

    @Test
    void zeroAmountFails() {
        assertEquals("FAILED", api.makePayment(0, 1));
    }

    @Test
    void negativeAmountFails() {
        assertEquals("FAILED", api.makePayment(-10, 1));
    }

    @Test
    void invalidDonationIdFails() {
        assertEquals("FAILED", api.makePayment(100, 0));
    }

    @Test
    void validRefundSucceeds() {
        assertTrue(api.refund("WALLET-1"));
    }

    @Test
    void nullTransactionRefundFails() {
        assertFalse(api.refund(null));
    }

    @Test
    void blankTransactionRefundFails() {
        assertFalse(api.refund(" "));
    }
}
