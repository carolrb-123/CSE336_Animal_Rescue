package com.rescue.modules.communication.observer;

import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.shared.Recipient;
import com.rescue.modules.shared.RecipientType;
import com.rescue.modules.communication.strategy.Notifier;

// OBSERVER pattern - observer 2 on donations: tell the volunteer coordinator.
public class CoordinatorAlertObserver implements Observer<Donation> {

    private final Notifier notifier;
    private final Recipient coordinator;

    public CoordinatorAlertObserver(Notifier notifier, Recipient coordinator) {
        this.notifier = notifier;
        this.coordinator = coordinator;
    }

    @Override
    public void update(Donation donation) {
        String amount = String.format("%.2f", donation.getAmount());
        String message = "New donation of EGP " + amount + " from " + donation.getDonor().getName() + ".";
        notifier.send(coordinator, RecipientType.COORDINATOR, message);
    }
}
