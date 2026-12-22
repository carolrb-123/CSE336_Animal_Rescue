package com.rescue.modules.donation;

import com.rescue.modules.donation.facade.CheckoutResult;
import com.rescue.modules.donation.facade.DonationCheckoutFacade;
import com.rescue.modules.payment.repository.PaymentRepository;

public class DonationController {

    private final DonationView view;
    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final DonationCheckoutFacade checkoutFacade;

    public DonationController(
            DonationView view,
            DonationRepository donationRepository,
            DonorRepository donorRepository) {

        this.view = view;
        this.donationRepository = donationRepository;
        this.donorRepository = donorRepository;
        this.checkoutFacade = new DonationCheckoutFacade(
                donorRepository, donationRepository, new PaymentRepository());

        refreshDonors();

        view.addSaveListener(e -> saveDonation());
        this.view.getBackBtn().addActionListener(e -> this.view.dispose());
    }

    private void refreshDonors() {
        view.setDonors(donorRepository.findAll());
    }

    private void saveDonation() {
        try {
            String name = view.getDonorName();
            String email = view.getDonorEmail();
            String phone = view.getDonorPhone();
            String receipt = view.getReceiptText();

            if (view.isInMemoryOfSelected()
                    && view.getMemoryName().isEmpty()) {
                view.showMessage(
                        "Please enter the person's name for an in-memory donation.");
                return;
            }

            if (name.isEmpty() || email.isEmpty()
                    || phone.isEmpty() || receipt.isEmpty()
                    || view.getAmountText().isEmpty()) {
                view.showMessage("Please fill in all fields.");
                return;
            }

            if (!email.contains("@")) {
                view.showMessage("Please enter a valid email.");
                return;
            }

            double amount = Double.parseDouble(view.getAmountText());

            if (!Double.isFinite(amount) || amount <= 0) {
                view.showMessage("Amount must be a positive number.");
                return;
            }

            String inMemoryOf = "";
            if (view.isInMemoryOfSelected()) {
                inMemoryOf = view.getMemoryName();
            }

            // FACADE: one call does the whole donation
            // (factory, decorators, save, payment, receipt, and tells the Communication part).
            CheckoutResult result = checkoutFacade.checkout(
                    name, email, phone,
                    view.getDonationType(), amount, receipt,
                    view.isRecurringSelected(), inMemoryOf,
                    view.getPaymentMethod(), view.getCardLastFour());

            if (!result.isSuccess()) {
                view.showMessage(result.getMessage());
                return;
            }

            view.displayDonation(result.getReceipt());
            refreshDonors();
            view.showMessage(result.getMessage());
            view.clearFields();

        } catch (NumberFormatException ex) {
            view.showMessage("Please enter a valid numeric amount.");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }
}