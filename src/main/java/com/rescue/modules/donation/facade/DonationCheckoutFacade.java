package com.rescue.modules.donation.facade;

import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.document.template.DonationReceiptGenerator;
import com.rescue.modules.donation.DonationRepository;
import com.rescue.modules.donation.DonorRepository;
import com.rescue.modules.donation.decorator.InMemoryOfDonation;
import com.rescue.modules.donation.decorator.RecurringDonation;
import com.rescue.modules.donation.factory.DonationCreator;
import com.rescue.modules.donation.factory.DonationType;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.payment.adapter.BankTransferAPI;
import com.rescue.modules.payment.adapter.BankTransferAdapter;
import com.rescue.modules.payment.adapter.CardGatewayAdapter;
import com.rescue.modules.payment.adapter.CardProcessorAPI;
import com.rescue.modules.payment.adapter.PaymentGateway;
import com.rescue.modules.payment.adapter.PaymentResult;
import com.rescue.modules.payment.adapter.WalletAPI;
import com.rescue.modules.payment.adapter.WalletAdapter;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.payment.repository.PaymentRepository;

// FACADE pattern - one simple call to give a donation.
//
// Before, the Donations screen had to talk to many parts itself.
// Now it calls checkout(...) once, and this class does all the steps in the right order:
//   1) save the donor
//   2) Factory Method: make the right kind of donation (online / cheque / in-kind)
//   3) Decorator: add "recurring" and "in memory of" if chosen
//   4) save the donation
//   5) Adapter: pay through the chosen gateway (online donations only)
//   6) Template Method: make the receipt
//   7) Observer: tell the Communication part (thank-you email, coordinator alert, dashboard)
public class DonationCheckoutFacade {

    private final DonorRepository donorRepository;
    private final DonationRepository donationRepository;
    private final PaymentRepository paymentRepository;

    public DonationCheckoutFacade() {
        this(new DonorRepository(), new DonationRepository(), new PaymentRepository());
    }

    public DonationCheckoutFacade(DonorRepository donorRepository, DonationRepository donationRepository,
                                  PaymentRepository paymentRepository) {
        this.donorRepository = donorRepository;
        this.donationRepository = donationRepository;
        this.paymentRepository = paymentRepository;
    }

    // inMemoryOf: the person's name, or empty if the donation is not in memory of anyone.
    // method and cardLastFour are only used for ONLINE donations.
    public CheckoutResult checkout(String donorName, String email, String phone,
                                   DonationType type, double amount, String receiptMessage,
                                   boolean recurring, String inMemoryOf,
                                   PaymentMethod method, String cardLastFour) {
        if (amount <= 0) {
            return new CheckoutResult(false, "Amount must be a positive number.", null, null, null);
        }
        if (type == DonationType.ONLINE && method == null) {
            return new CheckoutResult(false, "Please choose a payment method.", null, null, null);
        }
        if (type == DonationType.ONLINE && method == PaymentMethod.CARD && !isFourDigits(cardLastFour)) {
            return new CheckoutResult(false, "Please enter the last 4 digits of the card.", null, null, null);
        }

        // 1) the donor
        Donor donor = new Donor(0, donorName, email, phone);
        donorRepository.save(donor);

        // 2) Factory Method: the right kind of donation
        DonationCreator creator = DonationCreator.getCreator(type);
        Donation donation = creator.createDonation(donor, amount, receiptMessage);

        // 3) Decorator: the extras
        if (recurring) {
            donation = new RecurringDonation(donation);
        }
        if (inMemoryOf != null && !inMemoryOf.trim().isEmpty()) {
            donation = new InMemoryOfDonation(donation, inMemoryOf.trim());
        }

        // 4) save it (this gives the donation its number)
        donationRepository.save(donation);

        // 5) Adapter: pay online
        Payment payment = null;
        if (type == DonationType.ONLINE) {
            payment = new Payment(donation.getId(), amount, method);
            if (method == PaymentMethod.CARD) {
                payment.setCardLastFour(cardLastFour.trim());   // we keep the last 4 digits only
            }
            PaymentResult result = gatewayFor(method).processPayment(payment);
            if (!result.isSuccessful()) {
                // The money did not go through, so the donation is cancelled.
                donationRepository.delete(donation.getId());
                return new CheckoutResult(false, "Payment failed: " + result.getMessage(), null, null, null);
            }
            payment.markSuccessful(result.getTransactionId());
            paymentRepository.save(payment);
        }

        // 6) Template Method: the receipt
        String receipt = new DonationReceiptGenerator(donation.getId()).generate();

        // 7) Observer: thank-you email, coordinator alert, dashboard line
        CommunicationFacade.getInstance().donationReceived(donation);

        return new CheckoutResult(true, "Donation #" + donation.getId() + " saved successfully!",
                donation, payment, receipt);
    }

    // Adapter: each payment method has its own gateway, but all of them look the same to us.
    private PaymentGateway gatewayFor(PaymentMethod method) {
        if (method == PaymentMethod.CARD) {
            return new CardGatewayAdapter(new CardProcessorAPI());
        }
        if (method == PaymentMethod.BANK_TRANSFER) {
            return new BankTransferAdapter(new BankTransferAPI());
        }
        return new WalletAdapter(new WalletAPI());
    }

    private boolean isFourDigits(String text) {
        if (text == null || text.trim().length() != 4) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            if (!Character.isDigit(text.trim().charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
