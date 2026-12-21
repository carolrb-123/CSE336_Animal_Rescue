/**
 * Pattern: Facade.
 * Roles:
 * - {@link com.rescue.modules.adoption.facade.AdoptionFacade}: Facade. One call, {@code adopt(...)},
 *   runs the whole adoption: check the animal's state, pay the fee, run the adoption command, notify.
 *   {@code undoLastAdoption()} reverses it and refunds the fee.
 * - Subsystem classes it hides: {@link com.rescue.modules.animal.state.AnimalState} (State),
 *   {@link com.rescue.modules.adoption.command.AdoptAnimalCommand} and
 *   {@link com.rescue.modules.payment.command.RefundCommand} (Command),
 *   {@link com.rescue.modules.payment.adapter.PaymentGateway} adapters (Adapter),
 *   the repositories, and {@link com.rescue.modules.communication.facade.CommunicationFacade} (Observer).
 * - {@link com.rescue.modules.adoption.facade.AdoptionResult}: the simple answer returned to the screen.
 */
package com.rescue.modules.adoption.facade;
