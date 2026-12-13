
package com.rescue.modules.donation.factory;

import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.donation.model.ChequeDonation;

public class ChequeDonationCreator extends DonationCreator {

    @Override
    public Donation createDonation(
            Donor donor,
            double amount,
            String receiptText) {

        return new ChequeDonation(donor, amount, receiptText);
    }
}
