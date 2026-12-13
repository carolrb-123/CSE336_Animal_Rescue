package com.rescue.modules.donation.model;

public class ChequeDonation extends BaseDonation {

    public ChequeDonation(
            Donor donor,
            double amount,
            String receiptText) {

        super(donor, amount, receiptText);
    }
}