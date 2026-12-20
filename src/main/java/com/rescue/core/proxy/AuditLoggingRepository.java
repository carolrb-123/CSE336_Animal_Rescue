package com.rescue.core.proxy;

import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.DataStore;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.shared.Entity;
import com.rescue.modules.user.model.Role;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Logging Proxy for {@link Repository} that records all allowed and denied
 * repository operations to the audit log.
 */
public class AuditLoggingRepository<T extends Entity> implements Repository<T> {
    private final Repository<T> delegate;
    private final String resourceName;
    private final List<AuditLogEntry> auditLog;
    private final UserSession session;

    public AuditLoggingRepository(Repository<T> delegate, String resourceName) {
        this(delegate, resourceName, DataStore.getInstance().getAuditLogs(), UserSession.getInstance());
    }

    public AuditLoggingRepository(Repository<T> delegate, String resourceName,
                                  List<AuditLogEntry> auditLog, UserSession session) {
        this.delegate = delegate;
        this.resourceName = resourceName;
        this.auditLog = auditLog;
        this.session = session;
    }

    /**
     * Convenience helper that wraps a real repository with both Protection and Logging proxies.
     */
    public static <T extends Entity> Repository<T> wrapSecured(Repository<T> rawRepo, String resourceName) {
        Repository<T> secured = new SecuredRepository<>(rawRepo, resourceName);
        return new AuditLoggingRepository<>(secured, resourceName);
    }

    @Override
    public void save(T item) {
        try {
            delegate.save(item);
            record(Operation.WRITE, "ALLOWED", "Saved record id=" + item.getId());
        } catch (SecurityException ex) {
            record(Operation.WRITE, "DENIED", ex.getMessage());
            throw ex;
        }
    }

    @Override
    public Optional<T> findById(int id) {
        try {
            Optional<T> result = delegate.findById(id);
            record(Operation.READ, "ALLOWED", "Lookup id=" + id + " (found=" + result.isPresent() + ")");
            return result;
        } catch (SecurityException ex) {
            record(Operation.READ, "DENIED", ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<T> findAll() {
        try {
            List<T> items = delegate.findAll();
            record(Operation.READ, "ALLOWED", "Listed " + items.size() + " record(s)");
            return items;
        } catch (SecurityException ex) {
            record(Operation.READ, "DENIED", ex.getMessage());
            throw ex;
        }
    }

    @Override
    public void delete(int id) {
        try {
            delegate.delete(id);
            record(Operation.DELETE, "ALLOWED", "Deleted record id=" + id);
        } catch (SecurityException ex) {
            record(Operation.DELETE, "DENIED", ex.getMessage());
            throw ex;
        }
    }

    private void record(Operation operation, String outcome, String details) {
        Role role = session.getCurrentRole();
        String roleName = (role != null) ? role.getDisplayName() : "Guest";
        auditLog.add(new AuditLogEntry(
                LocalDateTime.now(),
                session.getCurrentUsername(),
                roleName,
                resourceName,
                operation,
                outcome,
                details
        ));
    }
}