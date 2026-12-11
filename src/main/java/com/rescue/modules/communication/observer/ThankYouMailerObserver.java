package com.rescue.modules.communication.observer;

import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.shared.RecipientType;
import com.rescue.modules.communication.strategy.Notifier;

// OBSERVER pattern - observer 1 on donations: thank the donor.
public class ThankYouMailerObserver implements Observer<Donation> {

    private final Notifier notifier;

    public ThankYouMailerObserver(Notifier notifier) {
        this.notifier = notifier;
    }

    @Override
    public void update(Donation donation) {
        String amount = String.format("%.2f", donation.getAmount());
        String message = "Thank you for your donation of EGP " + amount + ". "
                + "It goes straight to food, vet care and shelter for animals waiting for a home. "
                + "Your donation number is " + donation.getId() + ".";
        notifier.send(donation.getDonor(), RecipientType.DONOR, message);
    }
}
