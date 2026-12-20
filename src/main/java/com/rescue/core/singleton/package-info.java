/**
 * Singleton Pattern (GoF Creational).
 * <ul>
 *   <li><b>Eager Singleton:</b> {@link com.rescue.core.singleton.DataStore} — single shared in-memory data store for all repositories and audit logs</li>
 *   <li><b>Lazy Singleton:</b> {@link com.rescue.core.singleton.AppConfig} — shared organization configuration (name, contact email)</li>
 *   <li><b>Eager Singleton:</b> {@link com.rescue.core.singleton.UserSession} — tracks the currently authenticated user and role</li>
 * </ul>
 */
package com.rescue.core.singleton;