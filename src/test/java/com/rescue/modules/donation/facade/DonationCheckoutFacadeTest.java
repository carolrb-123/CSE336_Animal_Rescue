package com.rescue.modules.donation.facade;

import com.rescue.core.singleton.DataStore;
import com.rescue.modules.TestData;
import com.rescue.modules.donation.factory.DonationType;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.payment.model.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the FACADE pattern: one checkout call does the whole donation.
class DonationCheckoutFacadeTest {

    private DonationCheckoutFacade facade;

    @BeforeEach
    void setUp() {
        TestData.clearAll();
        facade = new DonationCheckoutFacade();
    }

    @Test
    void onlineCardDonationDoesEveryStep() {
        int messagesBefore = TestData.messageCount();

        CheckoutResult result = facade.checkout("Sara", "sara@test.com", "01000000001",
                DonationType.ONLINE, 500, "For the shelter", true, "Bondok", PaymentMethod.CARD, "4242");

        assertTrue(result.isSuccess());
        assertEquals(1, DataStore.getInstance().getDonations().size());        // saved
        assertEquals(1, DataStore.getInstance().getDonors().size());
        assertEquals(PaymentStatus.SUCCESSFUL, result.getPayment().getStatus()); // paid (Adapter)
        assertEquals("4242", result.getPayment().getCardLastFour());
        assertTrue(result.getReceipt().contains("This is a recurring donation"));    // Decorator
        assertTrue(result.getReceipt().contains("in memory of: Bondok"));
        assertTrue(result.getReceipt().contains("CARD ending in 4242"));         // Template Method
        assertEquals(messagesBefore + 2, TestData.messageCount());              // Observer: thank-you + coordinator
    }

    @Test
    void walletAndBankTransferAlsoWork() {
        assertTrue(facade.checkout("A", "a@test.com", "1", DonationType.ONLINE, 50, "x",
                false, "", PaymentMethod.WALLET, "").isSuccess());
        assertTrue(facade.checkout("B", "b@test.com", "1", DonationType.ONLINE, 60, "y",
                false, "", PaymentMethod.BANK_TRANSFER, "").isSuccess());
        assertEquals(2, DataStore.getInstance().getPayments().size());
    }

    @Test
    void inKindDonationHasNoPayment() {
        CheckoutResult result = facade.checkout("Ali", "ali@test.com", "1",
                DonationType.IN_KIND, 300, "20 kg dog food", false, "", PaymentMethod.CARD, "");

        assertTrue(result.isSuccess());
        assertNull(result.getPayment());
        assertTrue(DataStore.getInstance().getPayments().isEmpty());
        assertTrue(result.getReceipt().contains("not paid online"));
    }

    @Test
    void cardWithoutLastFourDigitsIsRefusedAndNothingIsSaved() {
        CheckoutResult result = facade.checkout("Sara", "sara@test.com", "1",
                DonationType.ONLINE, 500, "x", false, "", PaymentMethod.CARD, "12");

        assertFalse(result.isSuccess());
        assertTrue(DataStore.getInstance().getDonations().isEmpty());
    }

    @Test
    void zeroAmountIsRefused() {
        assertFalse(facade.checkout("Sara", "sara@test.com", "1",
                DonationType.CHEQUE, 0, "x", false, "", null, "").isSuccess());
    }

    @Test
    void twoDonationsGetDifferentNumbers() {
        CheckoutResult first = facade.checkout("A", "a@test.com", "1", DonationType.CHEQUE, 10, "x",
                false, "", null, "");
        CheckoutResult second = new DonationCheckoutFacade().checkout("B", "b@test.com", "1",
                DonationType.CHEQUE, 20, "y", false, "", null, "");

        assertNotEquals(first.getDonation().getId(), second.getDonation().getId());
        assertEquals(2, DataStore.getInstance().getDonations().size());   // the first was not overwritten
    }
}
