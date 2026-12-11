/**
 * Pattern: Observer.
 * Roles:
 * - {@link com.rescue.modules.communication.observer.Subject}: Subject maintaining observers and publishing events.
 * - {@link com.rescue.modules.communication.observer.Observer}: Observer interface receiving repository/domain events.
 * - {@link com.rescue.modules.communication.observer.AnimalStatusObserver}, {@link com.rescue.modules.communication.observer.CoordinatorAlertObserver},
 *   {@link com.rescue.modules.communication.observer.DonationLogObserver}, {@link com.rescue.modules.communication.observer.EventUpdateObserver},
 *   {@link com.rescue.modules.communication.observer.ThankYouMailerObserver}: ConcreteObservers.
 * - {@link com.rescue.modules.communication.observer.AnimalStatusChanged}, {@link com.rescue.modules.communication.observer.EventUpdated}: Event payloads.
 */
package com.rescue.modules.communication.observer;
