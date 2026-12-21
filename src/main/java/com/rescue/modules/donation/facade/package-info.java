/**
 * Pattern: Facade.
 * Roles:
 * - {@link com.rescue.modules.donation.facade.DonationCheckoutFacade}: Facade. One call, {@code checkout(...)},
 *   runs the whole donation flow so the controller does not coordinate the parts itself.
 * - Subsystem classes it hides: DonorRepository and DonationRepository,
 *   {@link com.rescue.modules.donation.factory.DonationCreator} (Factory Method),
 *   {@link com.rescue.modules.donation.decorator.RecurringDonation} and
 *   {@link com.rescue.modules.donation.decorator.InMemoryOfDonation} (Decorator),
 *   {@link com.rescue.modules.payment.adapter.PaymentGateway} adapters (Adapter),
 *   {@link com.rescue.modules.document.template.DonationReceiptGenerator} (Template Method) and
 *   {@link com.rescue.modules.communication.facade.CommunicationFacade} (Observer).
 * - {@link com.rescue.modules.donation.facade.CheckoutResult}: the simple answer returned to the controller.
 */
package com.rescue.modules.donation.facade;
