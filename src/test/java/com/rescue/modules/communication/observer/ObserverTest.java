package com.rescue.modules.communication.observer;

import com.rescue.modules.donation.factory.DonationCreator;
import com.rescue.modules.communication.model.ChannelType;
import com.rescue.modules.donation.factory.OnlineDonationCreator;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.shared.Recipient;
import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.communication.MemoryMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the OBSERVER pattern: does publishing an event make the observers react?
class ObserverTest {

    private MemoryMessageRepository log;
    private CommunicationFacade comms;

    private final Donor donor = new Donor(1, "Sara", "sara@example.com", "01000000001");
    private final Contact coordinator = new Contact("Mona", null, "+201000000009");

    @BeforeEach
    void setUp() {
        log = new MemoryMessageRepository();
        comms = new CommunicationFacade(log, "Animal Rescue", coordinator);
    }

    @Test
    void aDonationThanksTheDonorAlertsTheCoordinatorAndUpdatesTheDashboard() {
        DonationCreator creator = new OnlineDonationCreator();
        Donation donation = creator.createDonation(donor, 500, "Thanks");
        donation.setId(4);
        comms.donationReceived(donation);

        assertEquals(1, log.countSent(ChannelType.EMAIL));   // thank-you to Sara
        assertEquals(1, log.countSent(ChannelType.SMS));     // alert to the coordinator
        assertTrue(log.findAll().get(0).getText().contains("EGP 500.00"));
        assertEquals(1, comms.getFeed().getEntries().size()); // dashboard line
    }

    @Test
    void anAvailableAnimalTellsFollowersAndPostsPublicly() {
        List<Recipient> followers = new ArrayList<>();
        followers.add(new Contact("Nour", "nour@example.com", null));
        comms.animalStatusChanged(1, "Bondok", "IN_TREATMENT", "AVAILABLE", followers);

        assertEquals(1, log.countSent(ChannelType.EMAIL));
        assertEquals(1, log.countSent(ChannelType.SOCIAL_POST));
        assertEquals(1, comms.getFeed().getEntries().size());
    }

    @Test
    void otherAnimalChangesDoNotPostPublicly() {
        comms.animalStatusChanged(1, "Bondok", "INTAKE", "IN_TREATMENT", null);
        assertEquals(0, log.countSent(ChannelType.SOCIAL_POST));
    }

    @Test
    void anEventUpdateReachesEveryParticipant() {
        List<Recipient> participants = new ArrayList<>();
        participants.add(new Contact("Youssef", null, "+201000000002"));
        participants.add(new Contact("Nour", "nour@example.com", null));
        comms.eventUpdated(1, "Adoption Day", "Moved to Saturday", participants);

        assertEquals(1, log.countSent(ChannelType.SMS));     // Youssef only has a phone
        assertEquals(1, log.countSent(ChannelType.EMAIL));   // Nour only has an email
    }

    @Test
    void aDetachedObserverStopsReceiving() {
        com.rescue.modules.communication.observer.Subject<Donation> donations = new com.rescue.modules.communication.observer.Subject<>();
        ThankYouMailerObserver mailer = new ThankYouMailerObserver(
                new com.rescue.modules.communication.strategy.Notifier(log));
        donations.attach(mailer);
        donations.detach(mailer);
        DonationCreator creator = new OnlineDonationCreator();
        Donation donation = creator.createDonation(donor, 100, "x");
        donations.publish(donation);
        assertTrue(log.findAll().isEmpty());   // nobody is listening any more
    }
}
