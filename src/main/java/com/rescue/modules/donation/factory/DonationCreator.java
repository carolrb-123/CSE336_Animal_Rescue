
package com.rescue.modules.donation.factory;

import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;

public abstract class DonationCreator {

    // Factory Method
    public abstract Donation createDonation(
            Donor donor,
            double amount,
            String receiptText
    );

    // Selects the appropriate concrete creator.
    public static DonationCreator getCreator(DonationType type) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Donation type cannot be null."
            );
        }

        switch (type) {
            case ONLINE:
                return new OnlineDonationCreator();

            case CHEQUE:
                return new ChequeDonationCreator();

            case IN_KIND:
                return new InKindDonationCreator();

            default:
                throw new IllegalArgumentException(
                        "Unsupported donation type: " + type
                );
        }
    }
}
