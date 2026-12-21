package com.rescue.modules.communication.facade;

import com.rescue.modules.communication.MemoryMessageRepository;
import com.rescue.modules.communication.model.ChannelType;
import com.rescue.modules.donation.factory.OnlineDonationCreator;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.shared.Recipient;
import com.rescue.modules.shared.RecipientType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the FACADE pattern: each simple method reaches the right part behind the facade.
class CommunicationFacadeTest {

    private MemoryMessageRepository log;
    private CommunicationFacade facade;

    @BeforeEach
    void setUp() {
        log = new MemoryMessageRepository();
        facade = new CommunicationFacade(log, "Animal Rescue", new Contact("Mona", null, "+201000000009"));
    }

    @Test
    void donationReceivedThanksTheDonorAndAlertsTheCoordinator() {
        Donation donation = new OnlineDonationCreator().createDonation(
                new Donor(1, "Sara", "sara@test.com", "01000000001"), 100, "x");
        donation.setId(1);
        facade.donationReceived(donation);
        assertEquals(1, log.countSent(ChannelType.EMAIL));
        assertEquals(1, log.countSent(ChannelType.SMS));
        assertEquals(1, facade.getFeed().getEntries().size());
    }

    @Test
    void personRegisteredSendsAWelcome() {
        facade.personRegistered(new Contact("Youssef", null, "01112223334"), RecipientType.VOLUNTEER);
        facade.personRegistered(new Contact("Nour", "nour@test.com", null), RecipientType.ADOPTER);
        assertEquals(1, log.countSent(ChannelType.SMS));
        assertEquals(1, log.countSent(ChannelType.EMAIL));
        assertEquals(2, facade.getFeed().getEntries().size());
        assertTrue(log.findAll().get(0).getText().contains("Welcome"));
    }

    @Test
    void eventUpdatedMessagesEveryParticipant() {
        List<Recipient> people = new ArrayList<>();
        people.add(new Contact("A", null, "01112223334"));
        people.add(new Contact("B", "b@test.com", null));
        facade.eventUpdated(1, "Adoption Day", "moved to Saturday.", people);
        assertEquals(2, facade.getHistory().size());
    }

    @Test
    void anEventWithNobodyRegisteredOnlyGoesOnTheDashboard() {
        facade.eventUpdated(1, "Adoption Day", "New event.", null);
        assertEquals(0, facade.getHistory().size());
        assertEquals(1, facade.getFeed().getEntries().size());
    }

    @Test
    void animalAdoptedPostsHappyTails() {
        facade.animalStatusChanged(1, "Bondok", "AVAILABLE", "ADOPTED", null);
        assertEquals(1, log.countSent(ChannelType.SOCIAL_POST));
        assertTrue(log.findAll().get(0).getText().contains("Happy tails"));
    }

    @Test
    void sendMessageGoesThroughTheNotifier() {
        assertTrue(facade.sendMessage(new Contact("Sara", "sara@test.com", null), RecipientType.DONOR, "Hi").isSent());
    }

    @Test
    void getInstanceAlwaysGivesTheSameFacade() {
        assertSame(CommunicationFacade.getInstance(), CommunicationFacade.getInstance());
    }
}
