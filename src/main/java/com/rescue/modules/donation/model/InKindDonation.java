package com.rescue.modules.donation.model;

public class InKindDonation extends BaseDonation {

    public InKindDonation(
            Donor donor,
            double amount,
            String receiptText) {

        super(donor, amount, receiptText);
    }
}