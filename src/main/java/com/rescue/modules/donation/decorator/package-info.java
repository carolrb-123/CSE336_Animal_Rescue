/**
 * Pattern: Decorator.
 * Roles:
 * - {@link com.rescue.modules.donation.decorator.DonationDecorator}: Abstract Decorator wrapping a {@link com.rescue.modules.donation.model.Donation}.
 * - {@link com.rescue.modules.donation.decorator.RecurringDonation}: ConcreteDecorator adding recurring schedule details.
 * - {@link com.rescue.modules.donation.decorator.InMemoryOfDonation}: ConcreteDecorator adding in-memory-of dedication details.
 */
package com.rescue.modules.donation.decorator;
