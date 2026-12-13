package com.rescue.modules.donation.model;

public class OnlineDonation extends BaseDonation {

    public OnlineDonation(
            Donor donor,
            double amount,
            String receiptText) {

        super(donor, amount, receiptText);
    }
}