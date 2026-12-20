/**
 * Proxy Pattern (GoF Structural).
 * <ul>
 *   <li><b>Subject:</b> {@link com.rescue.core.repository.Repository}</li>
 *   <li><b>RealSubject:</b> Module repositories (e.g., {@code UserRepository}, {@code AnimalRepository})</li>
 *   <li><b>Protection Proxy:</b> {@link com.rescue.core.proxy.SecuredRepository} — enforces role-based permissions via {@link com.rescue.core.proxy.AccessPolicy} and {@link com.rescue.core.singleton.UserSession}</li>
 *   <li><b>Logging Proxy:</b> {@link com.rescue.core.proxy.AuditLoggingRepository} — records allowed and denied repository operations to the audit log</li>
 * </ul>
 */
package com.rescue.core.proxy;

