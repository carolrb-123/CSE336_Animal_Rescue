package com.rescue.modules.document.template;

import com.rescue.modules.TestData;
import com.rescue.modules.donation.DonationRepository;
import com.rescue.modules.donation.decorator.InMemoryOfDonation;
import com.rescue.modules.donation.factory.OnlineDonationCreator;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.event.model.EventRegistration;
import com.rescue.modules.event.model.RescueEvent;
import com.rescue.modules.event.repository.EventRegistrationRepository;
import com.rescue.modules.event.repository.RescueEventRepository;
import com.rescue.modules.payment.model.Payment;
import com.rescue.modules.payment.model.PaymentMethod;
import com.rescue.modules.payment.repository.PaymentRepository;
import com.rescue.modules.volunteer.model.Volunteer;
import com.rescue.modules.volunteer.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the TEMPLATE METHOD pattern.
class DocumentGeneratorTest {

    @BeforeEach
    void setUp() {
        TestData.clearAll();
    }

    // A tiny document that records the order the steps were called in.
    static class StepRecorder extends DocumentGenerator {
        List<String> steps = new ArrayList<>();

        protected void loadData() { steps.add("load"); }
        protected String getTitle() { steps.add("title"); return "TEST"; }
        protected String buildBody() { steps.add("body"); return "body\n"; }
        protected String buildFooter() { steps.add("footer"); return "footer\n"; }
    }

    @Test
    void theTemplateMethodAlwaysRunsTheStepsInTheSameOrder() {
        StepRecorder doc = new StepRecorder();
        doc.generate();
        assertEquals(List.of("load", "title", "body", "footer"), doc.steps);
    }

    @Test
    void everyDocumentHasTheSameHeaderAndBorder() {
        String text = new StepRecorder().generate();
        assertTrue(text.startsWith("====="));
        assertTrue(text.contains("TEST"));
        assertTrue(text.contains("Date: " + LocalDate.now()));
        assertTrue(text.trim().endsWith("====="));
    }

    @Test
    void receiptShowsTheDecoratorLineOnlyOnce() {
        Donor sara = new Donor(0, "Sara", "sara@test.com", "01000000001");
        Donation donation = new InMemoryOfDonation(
                new OnlineDonationCreator().createDonation(sara, 500, "For the shelter"), "Bondok");
        new DonationRepository().save(donation);

        String receipt = new DonationReceiptGenerator(donation.getId()).generate();

        assertTrue(receipt.contains("DONATION RECEIPT #" + donation.getId()));
        assertTrue(receipt.contains("EGP 500.00"));
        assertEquals(1, count(receipt, "in memory of: Bondok"));   // Phase 1 issue 2: not twice
        assertTrue(receipt.contains("not paid online"));
    }

    @Test
    void receiptShowsTheCardPayment() {
        Donor sara = new Donor(0, "Sara", "sara@test.com", "01000000001");
        Donation donation = new OnlineDonationCreator().createDonation(sara, 200, "Thanks");
        new DonationRepository().save(donation);
        Payment payment = new Payment(donation.getId(), 200, PaymentMethod.CARD);
        payment.setCardLastFour("4242");
        payment.markSuccessful("CARD-1");
        new PaymentRepository().save(payment);

        String receipt = new DonationReceiptGenerator(donation.getId()).generate();

        assertTrue(receipt.contains("CARD ending in 4242"));
        assertTrue(receipt.contains("CARD-1"));
    }

    @Test
    void receiptForAMissingDonationFails() {
        assertThrows(IllegalArgumentException.class, () -> new DonationReceiptGenerator(99).generate());
    }

    @Test
    void taxDocumentAddsAllDonationsOfOneEmailButNotRefundedOnes() {
        DonationRepository donations = new DonationRepository();
        Donation first = new OnlineDonationCreator().createDonation(new Donor(0, "Sara", "sara@test.com", "1"), 100, "a");
        Donation second = new OnlineDonationCreator().createDonation(new Donor(0, "Sara", "SARA@test.com", "1"), 250, "b");
        Donation refunded = new OnlineDonationCreator().createDonation(new Donor(0, "Sara", "sara@test.com", "1"), 999, "c");
        Donation other = new OnlineDonationCreator().createDonation(new Donor(0, "Ali", "ali@test.com", "1"), 70, "d");
        donations.save(first);
        donations.save(second);
        donations.save(refunded);
        donations.save(other);
        Payment payment = new Payment(refunded.getId(), 999, PaymentMethod.WALLET);
        payment.markSuccessful("W-1");
        payment.markRefunded();
        new PaymentRepository().save(payment);

        String doc = new TaxDocumentGenerator("sara@test.com").generate();

        assertTrue(doc.contains("Total donated: EGP 350.00"));
        assertTrue(doc.contains("Number of donations: 2"));
        assertFalse(doc.contains("999"));
        assertTrue(doc.contains("for tax purposes"));   // its own footer (hook)
    }

    @Test
    void taxDocumentWithNoDonationsFails() {
        assertThrows(IllegalArgumentException.class, () -> new TaxDocumentGenerator("nobody@test.com").generate());
    }

    @Test
    void certificateCountsOnlyCompletedEvents() {
        Volunteer youssef = new Volunteer(0, "Youssef", "y@test.com", "01112223334",
                List.of("First Aid"), List.of("Morning"), List.of());
        new VolunteerRepository().save(youssef);
        RescueEventRepository events = new RescueEventRepository();
        RescueEvent done = new RescueEvent(0, "Adoption Day", "Adoption", LocalDate.of(2026, 12, 1),
                "Park", List.of(), "desc", 4);
        RescueEvent later = new RescueEvent(0, "Vaccination Drive", "Medical", LocalDate.of(2026, 12, 20),
                "Clinic", List.of(), "desc", 6);
        events.save(done);
        events.save(later);
        EventRegistrationRepository registrations = new EventRegistrationRepository();
        registrations.save(new EventRegistration(0, done.getId(), youssef.getId(), "Completed", LocalDateTime.now()));
        registrations.save(new EventRegistration(0, later.getId(), youssef.getId(), "Registered", LocalDateTime.now()));

        String certificate = new VolunteerCertificateGenerator(youssef.getId()).generate();

        assertTrue(certificate.contains("completed 4.0 hours"));
        assertTrue(certificate.contains("Adoption Day"));
        assertFalse(certificate.contains("Vaccination Drive"));
        assertTrue(certificate.contains("Signed:"));   // the hook turned the signature step on
    }

    @Test
    void theSignatureStepIsOffByDefault() {
        String text = new StepRecorder().generate();
        assertFalse(text.contains("Signed:"));
    }

    @Test
    void certificateWithNoCompletedHoursFails() {
        Volunteer youssef = new Volunteer(0, "Youssef", "y@test.com", "01112223334",
                List.of(), List.of(), List.of());
        new VolunteerRepository().save(youssef);
        assertThrows(IllegalArgumentException.class,
                () -> new VolunteerCertificateGenerator(youssef.getId()).generate());
    }

    private int count(String text, String part) {
        int count = 0;
        int index = text.indexOf(part);
        while (index >= 0) {
            count++;
            index = text.indexOf(part, index + 1);
        }
        return count;
    }
}
