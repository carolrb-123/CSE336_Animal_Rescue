/**
 * Pattern: Observer.
 * Roles:
 * - {@link com.rescue.modules.communication.observer.Subject}: Subject maintaining observers and publishing events.
 * - {@link com.rescue.modules.communication.observer.Observer}: Observer interface receiving repository/domain events.
 * - {@link com.rescue.modules.communication.observer.AnimalStatusObserver}, {@link com.rescue.modules.communication.observer.CoordinatorAlertObserver},
 *   {@link com.rescue.modules.communication.observer.DonationLogObserver}, {@link com.rescue.modules.communication.observer.EventUpdateObserver},
 *   {@link com.rescue.modules.communication.observer.ThankYouMailerObserver},
 *   {@link com.rescue.modules.communication.observer.WelcomeObserver}: ConcreteObservers.
 * - {@link com.rescue.modules.communication.observer.AnimalStatusChanged}, {@link com.rescue.modules.communication.observer.EventUpdated},
 *   {@link com.rescue.modules.communication.observer.PersonRegistered}: Event payloads.
 * - Subjects are created and observers attached in
 *   {@link com.rescue.modules.communication.facade.CommunicationFacade}; controllers publish through its methods.
 */
package com.rescue.modules.communication.observer;
