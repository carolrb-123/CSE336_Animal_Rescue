package com.rescue.modules.donation.facade;

import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.payment.model.Payment;

// What DonationCheckoutFacade gives back to the screen after a checkout.
public class CheckoutResult {

    private final boolean success;
    private final String message;
    private final Donation donation;   // null if it failed
    private final Payment payment;     // null if there was no online payment
    private final String receipt;      // null if it failed

    public CheckoutResult(boolean success, String message, Donation donation, Payment payment, String receipt) {
        this.success = success;
        this.message = message;
        this.donation = donation;
        this.payment = payment;
        this.receipt = receipt;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Donation getDonation() {
        return donation;
    }

    public Payment getPayment() {
        return payment;
    }

    public String getReceipt() {
        return receipt;
    }
}
