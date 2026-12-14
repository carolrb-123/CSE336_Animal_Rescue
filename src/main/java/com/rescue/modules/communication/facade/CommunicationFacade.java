package com.rescue.modules.communication.facade;

import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.AppConfig;
import com.rescue.modules.communication.CommunicationController;
import com.rescue.modules.communication.SentMessageRepository;
import com.rescue.modules.communication.model.ActivityFeed;
import com.rescue.modules.communication.model.SentMessage;
import com.rescue.modules.communication.observer.AnimalStatusChanged;
import com.rescue.modules.communication.observer.AnimalStatusObserver;
import com.rescue.modules.communication.observer.CoordinatorAlertObserver;
import com.rescue.modules.communication.observer.DonationLogObserver;
import com.rescue.modules.communication.observer.EventUpdateObserver;
import com.rescue.modules.communication.observer.EventUpdated;
import com.rescue.modules.communication.observer.PersonRegistered;
import com.rescue.modules.communication.observer.Subject;
import com.rescue.modules.communication.observer.ThankYouMailerObserver;
import com.rescue.modules.communication.observer.WelcomeObserver;
import com.rescue.modules.communication.strategy.EmailStrategy;
import com.rescue.modules.communication.strategy.Notifier;
import com.rescue.modules.communication.strategy.SmsStrategy;
import com.rescue.modules.communication.strategy.SocialPostStrategy;
import com.rescue.modules.communication.view.CommunicationView;
import com.rescue.modules.donation.model.Donation;
import com.rescue.modules.shared.Contact;
import com.rescue.modules.shared.Recipient;
import com.rescue.modules.shared.RecipientType;

import java.util.List;

// FACADE pattern - the one door into the Communication part.
//
// Behind this class there are many objects: the Notifier with 3 strategies,
// 4 subjects, 6 observers, the message log and the activity feed.
// Other screens do NOT need to know any of them. They only call simple methods like:
//     CommunicationFacade.getInstance().donationReceived(donation);
//
// It is also a Singleton (getInstance), so the whole app shares one Communication part.
public class CommunicationFacade {

    private static CommunicationFacade instance;

    // ---------- the hidden parts (the "subsystem") ----------
    private final Notifier notifier;
    private final ActivityFeed feed = new ActivityFeed();
    private final Subject<Donation> donationSubject = new Subject<>();
    private final Subject<AnimalStatusChanged> animalSubject = new Subject<>();
    private final Subject<EventUpdated> eventSubject = new Subject<>();
    private final Subject<PersonRegistered> personSubject = new Subject<>();

    // The one shared facade for the whole app.
    public static CommunicationFacade getInstance() {
        if (instance == null) {
            instance = new CommunicationFacade();
        }
        return instance;
    }

    // Default setup: settings from AppConfig, messages stored in the DataStore.
    public CommunicationFacade() {
        this(new SentMessageRepository(),
                AppConfig.getInstance().getOrgName(),
                new Contact("Coordinator", AppConfig.getInstance().getContactEmail(), "+20100000000"));
    }

    // Custom setup (used by the tests).
    public CommunicationFacade(Repository<SentMessage> messageLog, String organisationName, Recipient coordinator) {
        // Strategy: the Notifier and its 3 ways of sending.
        notifier = new Notifier(messageLog);
        notifier.addStrategy(new EmailStrategy(organisationName));
        notifier.addStrategy(new SmsStrategy(organisationName));
        notifier.addStrategy(new SocialPostStrategy(organisationName));

        // Observer: subscribe the observers to each subject.
        donationSubject.attach(new ThankYouMailerObserver(notifier));
        donationSubject.attach(new CoordinatorAlertObserver(notifier, coordinator));
        donationSubject.attach(new DonationLogObserver(feed));

        animalSubject.attach(new AnimalStatusObserver(notifier, feed));

        eventSubject.attach(new EventUpdateObserver(notifier, feed));

        personSubject.attach(new WelcomeObserver(notifier, feed));
    }

    // ---------- the simple methods the other screens call ----------

    // Donations screen: a donation was saved.
    public void donationReceived(Donation donation) {
        donationSubject.publish(donation);
    }

    // Animals screen / AdoptionFacade: an animal's status changed.
    // interested = people following the animal (can be null).
    public void animalStatusChanged(int animalId, String animalName, String oldStatus, String newStatus,
                                    List<Recipient> interested) {
        animalSubject.publish(new AnimalStatusChanged(animalId, animalName, oldStatus, newStatus, interested));
    }

    // Events screen: an event or a registration changed.
    // participants = volunteers who should get the message (can be null).
    public void eventUpdated(int eventId, String title, String change, List<Recipient> participants) {
        eventSubject.publish(new EventUpdated(eventId, title, change, participants));
    }

    // Volunteers / Adopters screens: a new person joined.
    public void personRegistered(Recipient person, RecipientType type) {
        personSubject.publish(new PersonRegistered(person, type));
    }

    // Send one message now (the Notifier chooses email, SMS or post).
    public SentMessage sendMessage(Recipient recipient, RecipientType type, String message) {
        return notifier.send(recipient, type, message);
    }

    public List<SentMessage> getHistory() {
        return notifier.getHistory();
    }

    public ActivityFeed getFeed() {
        return feed;
    }

    // Opens the Communication Center screen.
    public CommunicationController openScreen() {
        CommunicationController controller = new CommunicationController(new CommunicationView(), notifier, feed);
        controller.getView().setVisible(true);
        return controller;
    }

    // ---------- for anyone who wants to add a new observer later ----------

    public Notifier getNotifier() {
        return notifier;
    }

    public Subject<Donation> getDonationSubject() {
        return donationSubject;
    }

    public Subject<AnimalStatusChanged> getAnimalSubject() {
        return animalSubject;
    }

    public Subject<EventUpdated> getEventSubject() {
        return eventSubject;
    }

    public Subject<PersonRegistered> getPersonSubject() {
        return personSubject;
    }
}
