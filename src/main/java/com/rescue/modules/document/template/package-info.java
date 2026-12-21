/**
 * Pattern: Template Method.
 * Roles:
 * - {@link com.rescue.modules.document.template.DocumentGenerator}: AbstractClass. Its final method
 *   {@code generate()} is the template method: load data, header, body, footer, render, always in that order.
 *   {@code buildHeader()}, {@code buildSignature()} and {@code render()} are shared final steps;
 *   {@code buildFooter()} and {@code wantsSignature()} (step selection) are hooks.
 *   Hollywood Principle: the parent calls the children's steps, never the other way round.
 * - {@link com.rescue.modules.document.template.DonationReceiptGenerator},
 *   {@link com.rescue.modules.document.template.TaxDocumentGenerator},
 *   {@link com.rescue.modules.document.template.VolunteerCertificateGenerator}: ConcreteClasses that
 *   fill in {@code loadData()}, {@code getTitle()}, {@code buildBody()} and may override the hooks
 *   (the certificate turns the signature on).
 */
package com.rescue.modules.document.template;
