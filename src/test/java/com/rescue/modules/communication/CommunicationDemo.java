package com.rescue.modules.communication;

import com.rescue.modules.donation.factory.OnlineDonationCreator;
import com.rescue.modules.donation.factory.DonationCreator;
import com.rescue.modules.donation.model.OnlineDonation;
import com.rescue.modules.communication.facade.CommunicationFacade;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.donation.model.Donor;
import com.rescue.modules.shared.Recipient;

import java.util.ArrayList;
import java.util.List;

// Runs the Communication part on its own with sample data, then opens the screen.
public class CommunicationDemo {

    public static void main(String[] args) {
        CommunicationFacade comms = CommunicationFacade.getInstance();

        // 1) A donation is saved -> 3 observers react.
        Donor sara = new Donor(1, "Sara Adel", "sara.adel@example.com", "01001112223");
        DonationCreator creator = new OnlineDonationCreator();
        Donation donation = creator.createDonation(sara, 1500, "Thanks");
        donation.setId(1);
        comms.donationReceived(donation);

        // 2) An animal becomes available -> its follower is told + public post.
        List<Recipient> followers = new ArrayList<>();
        followers.add(new Contact("Nour Hany", "nour.hany@example.com", null));
        comms.animalStatusChanged(7, "Bondok", "IN_TREATMENT", "AVAILABLE", followers);

        // 3) An event is moved -> its volunteers are told.
        List<Recipient> volunteers = new ArrayList<>();
        volunteers.add(new Contact("Youssef Samir", null, "+201234567890"));
        comms.eventUpdated(3, "Adoption Day", "Moved to Sat 7 Nov, 10:00", volunteers);

        comms.openScreen();
    }
}
