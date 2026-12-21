package com.rescue.modules.document.template;

import com.rescue.modules.donation.DonationRepository;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.repository.PaymentRepository;

import java.util.Optional;

// TEMPLATE METHOD pattern - concrete document 1: the receipt for one donation.
//
// The receipt text that the donor typed and the decorator lines
// ("This is a recurring donation", "in memory of ...") come from the donation itself,
// so they are written ONE time only (this fixes Phase 1 issue 2: receipt text appended twice).
public class DonationReceiptGenerator extends DocumentGenerator {

    private final int donationId;
    private Donation donation;
    private Payment payment;   // null when the donation was not paid online (cheque / in-kind)

    public DonationReceiptGenerator(int donationId) {
        this.donationId = donationId;
    }

    @Override
    protected void loadData() {
        Optional<Donation> found = new DonationRepository().findById(donationId);
        if (!found.isPresent()) {
            throw new IllegalArgumentException("Donation #" + donationId + " was not found.");
        }
        donation = found.get();

        payment = null;
        for (Payment p : new PaymentRepository().findAll()) {
            if (p.getPurpose().equals("DONATION") && p.getDonationId() == donationId) {
                payment = p;
            }
        }
    }

    @Override
    protected String getTitle() {
        return "DONATION RECEIPT #" + donation.getId();
    }

    @Override
    protected String buildBody() {
        String body = "Donor:   " + donation.getDonor().getName() + "\n"
                + "Email:   " + donation.getDonor().getEmail() + "\n"
                + "Amount:  " + money(donation.getAmount()) + "\n"
                + "\n"
                + donation.getReceiptText() + "\n"
                + "\n";

        if (payment == null) {
            body = body + "Payment: not paid online (cheque or in-kind)\n";
        } else {
            body = body + "Payment: " + payment.getMethod();
            if (payment.getCardLastFour() != null) {
                body = body + " ending in " + payment.getCardLastFour();
            }
            body = body + "\n"
                    + "Status:  " + payment.getStatus() + "\n"
                    + "Transaction: " + payment.getTransactionId() + "\n";
        }
        return body;
    }
}
