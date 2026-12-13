
package com.rescue.modules.donation.factory;

import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.donation.model.OnlineDonation;

public class OnlineDonationCreator extends DonationCreator {

    @Override
    public Donation createDonation(
            Donor donor,
            double amount,
            String receiptText) {

        return new OnlineDonation(donor, amount, receiptText);
    }
}
