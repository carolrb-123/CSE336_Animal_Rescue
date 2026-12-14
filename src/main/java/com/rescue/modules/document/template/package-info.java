/**
 * Pattern: Template Method.
 * Roles:
 * - {@link com.rescue.modules.document.template.DocumentGenerator}: AbstractClass. Its final method
 *   {@code generate()} is the template method: load data, header, body, footer, render, always in that order.
 *   {@code buildHeader()} and {@code render()} are shared steps; {@code buildFooter()} is a hook.
 * - {@link com.rescue.modules.document.template.DonationReceiptGenerator},
 *   {@link com.rescue.modules.document.template.TaxDocumentGenerator},
 *   {@link com.rescue.modules.document.template.VolunteerCertificateGenerator}: ConcreteClasses that
 *   fill in {@code loadData()}, {@code getTitle()}, {@code buildBody()} and may override the footer.
 */
package com.rescue.modules.document.template;
