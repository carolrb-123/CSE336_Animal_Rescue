package com.rescue.core.proxy;

import com.rescue.core.repository.LookupTable;
import com.rescue.core.repository.Repository;
import com.rescue.core.singleton.UserSession;
import com.rescue.modules.shared.PasswordHasher;
import com.rescue.modules.user.model.LookupItem;
import com.rescue.modules.user.model.Role;
import com.rescue.modules.user.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProxyAndAuthTest {

    private User admin;
    private User volunteer;
    private User donor;
    private List<AuditLogEntry> auditLog;
    private Repository<LookupItem> proxiedLookupRepo;

    @BeforeEach
    void setUp() {
        admin = new User(1, "admin", "admin123", Role.ADMIN);
        volunteer = new User(2, "volunteer1", "pass123", Role.VOLUNTEER);
        donor = new User(3, "donor1", "pass123", Role.DONOR);

        auditLog = new ArrayList<>();
        Repository<LookupItem> rawRepo = new LookupTable<>(new LinkedHashMap<>());
        rawRepo.save(new LookupItem(1, "Species", "Dog"));

        Repository<LookupItem> secured = new SecuredRepository<>(
                rawRepo, "lookups", AccessPolicy.defaultPolicy(), UserSession.getInstance());
        proxiedLookupRepo = new AuditLoggingRepository<>(
                secured, "lookups", auditLog, UserSession.getInstance());
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().logout();
    }

    @Test
    void passwordHasherHashesWithSaltAndVerifiesCorrectly() {
        String hash1 = PasswordHasher.hash("secret123");
        String hash2 = PasswordHasher.hash("secret123");

        assertNotEquals("secret123", hash1);
        assertNotEquals(hash1, hash2, "Salted hashes of the same password should differ");
        assertTrue(PasswordHasher.verify("secret123", hash1));
        assertFalse(PasswordHasher.verify("wrongPass", hash1));
    }

    @Test
    void inactiveUserCannotStartSession() {
        User disabled = new User(9, "old_user", "pass", Role.VOLUNTEER);
        disabled.setActive(false);

        assertThrows(IllegalArgumentException.class, () -> UserSession.getInstance().login(disabled));
        assertFalse(UserSession.getInstance().isLoggedIn());
    }

    @Test
    void adminHasFullAccessAndOperationsAreAudited() {
        UserSession.getInstance().login(admin);

        proxiedLookupRepo.save(new LookupItem(2, "Species", "Cat"));
        assertEquals(2, proxiedLookupRepo.findAll().size());
        proxiedLookupRepo.delete(2);
        assertEquals(1, proxiedLookupRepo.findAll().size());

        assertEquals(4, auditLog.size());
        assertTrue(auditLog.stream().allMatch(e -> "ALLOWED".equals(e.outcome())));
        assertEquals("admin", auditLog.get(0).username());
    }

    @Test
    void volunteerCanReadLookupsButWriteAndDeleteAreDeniedAndLogged() {
        UserSession.getInstance().login(volunteer);

        assertEquals(1, proxiedLookupRepo.findAll().size());
        assertThrows(SecurityException.class,
                () -> proxiedLookupRepo.save(new LookupItem(2, "Skill", "Driving")));
        assertThrows(SecurityException.class,
                () -> proxiedLookupRepo.delete(1));

        assertEquals(3, auditLog.size());
        assertEquals("ALLOWED", auditLog.get(0).outcome());
        assertEquals("DENIED", auditLog.get(1).outcome());
        assertEquals(Operation.WRITE, auditLog.get(1).operation());
        assertEquals("DENIED", auditLog.get(2).outcome());
        assertEquals(Operation.DELETE, auditLog.get(2).operation());
    }

    @Test
    void guestAndDonorAreBlockedFromLookups() {
        // Guest (logged out)
        assertThrows(SecurityException.class, () -> proxiedLookupRepo.findAll());

        // Donor
        UserSession.getInstance().login(donor);
        assertThrows(SecurityException.class, () -> proxiedLookupRepo.findAll());

        assertEquals(2, auditLog.size());
        assertTrue(auditLog.stream().allMatch(e -> "DENIED".equals(e.outcome())));
    }
}