package com.rescue.core.proxy;

import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.shared.Entity;

import java.util.List;
import java.util.Optional;

/**
 * Protection Proxy for {@link Repository} that enforces role-based access control
 * using {@link AccessPolicy} and {@link UserSession}.
 */
public class SecuredRepository<T extends Entity> implements Repository<T> {
    private final Repository<T> delegate;
    private final String resourceName;
    private final AccessPolicy policy;
    private final UserSession session;

    public SecuredRepository(Repository<T> delegate, String resourceName) {
        this(delegate, resourceName, AccessPolicy.defaultPolicy(), UserSession.getInstance());
    }

    public SecuredRepository(Repository<T> delegate, String resourceName,
                             AccessPolicy policy, UserSession session) {
        this.delegate = delegate;
        this.resourceName = resourceName;
        this.policy = policy;
        this.session = session;
    }

    @Override
    public void save(T item) {
        policy.checkAccess(session.getCurrentRole(), resourceName, Operation.WRITE);
        delegate.save(item);
    }

    @Override
    public Optional<T> findById(int id) {
        policy.checkAccess(session.getCurrentRole(), resourceName, Operation.READ);
        return delegate.findById(id);
    }

    @Override
    public List<T> findAll() {
        policy.checkAccess(session.getCurrentRole(), resourceName, Operation.READ);
        return delegate.findAll();
    }

    @Override
    public void delete(int id) {
        policy.checkAccess(session.getCurrentRole(), resourceName, Operation.DELETE);
        delegate.delete(id);
    }
}