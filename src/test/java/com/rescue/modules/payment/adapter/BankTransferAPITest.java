
package com.rescue.modules.payment.adapter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankTransferAPITest {

    private final BankTransferAPI api = new BankTransferAPI();

    @Test
    void validTransferIsAccepted() {
        assertEquals(
                "TRANSFER_ACCEPTED",
                api.initiateTransfer(100, 1)
        );
    }

    @Test
    void zeroAmountIsRejected() {
        assertEquals(
                "TRANSFER_REJECTED",
                api.initiateTransfer(0, 1)
        );
    }

    @Test
    void negativeAmountIsRejected() {
        assertEquals(
                "TRANSFER_REJECTED",
                api.initiateTransfer(-50, 1)
        );
    }

    @Test
    void invalidDonationIdIsRejected() {
        assertEquals(
                "TRANSFER_REJECTED",
                api.initiateTransfer(100, 0)
        );
    }

    @Test
    void validTransactionCanBeReversed() {
        assertTrue(api.reverseTransfer("BANK-1"));
    }

    @Test
    void nullTransactionCannotBeReversed() {
        assertFalse(api.reverseTransfer(null));
    }

    @Test
    void blankTransactionCannotBeReversed() {
        assertFalse(api.reverseTransfer(" "));
    }
}
