/**
 * Pattern: Facade.
 * Roles:
 * - {@link com.rescue.modules.communication.facade.CommunicationFacade}: Facade. The one simple entry point
 *   into the Communication subsystem (Notifier, strategies, subjects, observers, message log, activity feed).
 *   Controllers call methods such as {@code donationReceived(...)} or {@code eventUpdated(...)}
 *   and never touch the Notifier or a Subject directly.
 * - Subsystem classes: {@link com.rescue.modules.communication.strategy.Notifier},
 *   {@link com.rescue.modules.communication.observer.Subject}, the observers, and
 *   {@link com.rescue.modules.communication.model.ActivityFeed}.
 * Also a Singleton ({@code getInstance()}) so every screen shares one Communication part.
 */
package com.rescue.modules.communication.facade;
