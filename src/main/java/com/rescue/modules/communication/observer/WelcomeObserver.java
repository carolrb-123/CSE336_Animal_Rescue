package com.rescue.modules.communication.observer;

import com.rescue.modules.communication.model.ActivityFeed;
import com.rescue.modules.communication.strategy.Notifier;
import com.rescue.modules.shared.RecipientType;

// OBSERVER pattern - observer on new people: send a welcome message
// to every new volunteer or adopter, and write a line on the dashboard.
public class WelcomeObserver implements Observer<PersonRegistered> {

    private final Notifier notifier;
    private final ActivityFeed feed;

    public WelcomeObserver(Notifier notifier, ActivityFeed feed) {
        this.notifier = notifier;
        this.feed = feed;
    }

    @Override
    public void update(PersonRegistered news) {
        String message;
        if (news.getType() == RecipientType.VOLUNTEER) {
            message = "Welcome to the team, " + news.getPerson().getName()
                    + "! We will message you when an event needs your skills.";
        } else {
            message = "Thank you for registering, " + news.getPerson().getName()
                    + ". We will contact you when an animal that suits you is ready for adoption.";
        }
        notifier.send(news.getPerson(), news.getType(), message);
        feed.add(news.getSummary());
    }
}
