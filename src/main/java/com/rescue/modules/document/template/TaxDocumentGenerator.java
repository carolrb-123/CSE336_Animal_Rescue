package com.rescue.modules.document.template;

import com.rescue.modules.donation.DonationRepository;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentStatus;
import com.rescue.modules.payment.repository.PaymentRepository;

import java.util.ArrayList;
import java.util.List;

// TEMPLATE METHOD pattern - concrete document 2: the yearly tax document for one donor.
// It lists every donation the donor made (found by email) and the total.
// Refunded donations are left out, because that money was given back.
public class TaxDocumentGenerator extends DocumentGenerator {

    private final String donorEmail;
    private final List<Donation> donations = new ArrayList<>();
    private String donorName;
    private double total;

    public TaxDocumentGenerator(String donorEmail) {
        this.donorEmail = donorEmail;
    }

    @Override
    protected void loadData() {
        if (donorEmail == null || donorEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the donor's email.");
        }
        donations.clear();
        total = 0;

        List<Payment> payments = new PaymentRepository().findAll();
        for (Donation donation : new DonationRepository().findAll()) {
            boolean sameDonor = donation.getDonor().getEmail() != null
                    && donation.getDonor().getEmail().equalsIgnoreCase(donorEmail.trim());
            if (sameDonor && !isRefunded(donation, payments)) {
                donations.add(donation);
                total = total + donation.getAmount();
                donorName = donation.getDonor().getName();
            }
        }

        if (donations.isEmpty()) {
            throw new IllegalArgumentException("No donations found for " + donorEmail.trim() + ".");
        }
    }

    private boolean isRefunded(Donation donation, List<Payment> payments) {
        for (Payment payment : payments) {
            if (payment.getPurpose().equals("DONATION")
                    && payment.getDonationId() == donation.getId()
                    && payment.getStatus() == PaymentStatus.REFUNDED) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected String getTitle() {
        return "DONATION TAX DOCUMENT";
    }

    @Override
    protected String buildBody() {
        String body = "Donor: " + donorName + "\n"
                + "Email: " + donorEmail.trim() + "\n"
                + "\n"
                + "Donations:\n";
        for (Donation donation : donations) {
            body = body + "  - Donation #" + donation.getId() + ":  " + money(donation.getAmount()) + "\n";
        }
        body = body + "\n"
                + "Total donated: " + money(total) + "\n"
                + "Number of donations: " + donations.size() + "\n";
        return body;
    }

    // Hook: the tax document has its own footer.
    @Override
    protected String buildFooter() {
        return LINE + "\n"
                + "This document confirms the donations above for tax purposes.\n"
                + "Refunded donations are not included.\n";
    }
}
