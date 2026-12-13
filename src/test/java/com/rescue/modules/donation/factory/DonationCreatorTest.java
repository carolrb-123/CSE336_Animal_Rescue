
package com.rescue.modules.donation.factory;

import com.rescue.modules.donation.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DonationCreatorTest {

    private Donor donor;

    @BeforeEach
    void setUp() {
        donor = new Donor(
                1,
                "Sarah",
                "sarah@example.com",
                "01012345678"
        );
    }

    @Test
    void onlineTypeReturnsOnlineCreator() {
        DonationCreator creator =
                DonationCreator.getCreator(DonationType.ONLINE);

        assertInstanceOf(OnlineDonationCreator.class, creator);
    }

    @Test
    void chequeTypeReturnsChequeCreator() {
        DonationCreator creator =
                DonationCreator.getCreator(DonationType.CHEQUE);

        assertInstanceOf(ChequeDonationCreator.class, creator);
    }

    @Test
    void inKindTypeReturnsInKindCreator() {
        DonationCreator creator =
                DonationCreator.getCreator(DonationType.IN_KIND);

        assertInstanceOf(InKindDonationCreator.class, creator);
    }

    @Test
    void nullDonationTypeIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DonationCreator.getCreator(null)
        );
    }

    @Test
    void onlineCreatorCreatesOnlineDonation() {
        DonationCreator creator = new OnlineDonationCreator();

        Donation donation =
                creator.createDonation(donor, 100, "Online receipt");

        assertInstanceOf(OnlineDonation.class, donation);
        assertEquals(donor, donation.getDonor());
        assertEquals(100, donation.getAmount());
        assertEquals("Online receipt", donation.getReceiptText());
    }

    @Test
    void chequeCreatorCreatesChequeDonation() {
        DonationCreator creator = new ChequeDonationCreator();

        Donation donation =
                creator.createDonation(donor, 200, "Cheque receipt");

        assertInstanceOf(ChequeDonation.class, donation);
        assertEquals(donor, donation.getDonor());
        assertEquals(200, donation.getAmount());
        assertEquals("Cheque receipt", donation.getReceiptText());
    }

    @Test
    void inKindCreatorCreatesInKindDonation() {
        DonationCreator creator = new InKindDonationCreator();

        Donation donation =
                creator.createDonation(donor, 300, "In-kind receipt");

        assertInstanceOf(InKindDonation.class, donation);
        assertEquals(donor, donation.getDonor());
        assertEquals(300, donation.getAmount());
        assertEquals("In-kind receipt", donation.getReceiptText());
    }

    @Test
    void donationTypesHaveCorrectDisplayNames() {
        assertEquals("Online", DonationType.ONLINE.toString());
        assertEquals("Cheque", DonationType.CHEQUE.toString());
        assertEquals("In-kind", DonationType.IN_KIND.toString());
    }
}
