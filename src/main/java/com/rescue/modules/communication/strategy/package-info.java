/**
 * Pattern: Strategy.
 * Roles:
 * - {@link com.rescue.modules.communication.strategy.NotificationStrategy}: Strategy interface for sending notifications.
 * - {@link com.rescue.modules.communication.strategy.ChannelStrategy}: Abstract Strategy base for communication channels.
 * - {@link com.rescue.modules.communication.strategy.EmailStrategy}, {@link com.rescue.modules.communication.strategy.SmsStrategy},
 *   {@link com.rescue.modules.communication.strategy.SocialPostStrategy}, {@link com.rescue.modules.communication.strategy.EmailNotificationStrategy},
 *   {@link com.rescue.modules.communication.strategy.SmsNotificationStrategy}: ConcreteStrategies.
 * - {@link com.rescue.modules.communication.strategy.Notifier}: Context selecting and invoking a channel strategy.
 */
package com.rescue.modules.communication.strategy;
