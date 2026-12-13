
package com.rescue.modules.payment.adapter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaymentResultTest {

    @Test
    void successfulResultStoresCorrectValues() {
        PaymentResult result = new PaymentResult(
                true, "CARD-123", "Payment successful."
        );

        assertTrue(result.isSuccessful());
        assertEquals("CARD-123", result.getTransactionId());
        assertEquals("Payment successful.", result.getMessage());
    }

    @Test
    void failedResultStoresCorrectValues() {
        PaymentResult result = new PaymentResult(
                false, null, "Payment declined."
        );

        assertFalse(result.isSuccessful());
        assertNull(result.getTransactionId());
        assertEquals("Payment declined.", result.getMessage());
    }
}
