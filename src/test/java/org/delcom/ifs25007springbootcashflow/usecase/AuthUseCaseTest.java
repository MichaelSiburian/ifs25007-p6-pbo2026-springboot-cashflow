package org.delcom.ifs25007springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25007springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25007springbootcashflow.domain.entity.Role;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {

    private UserRepository users;
    private AuthUseCase auth;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        auth = new AuthUseCase(users);
    }

    @Test
    void registerCreatesUserWithHashedPassword() throws DomainException {
        User user = auth.register("  budi ", "secret1", "Budi Santoso");
        assertEquals(1, user.id());
        assertEquals("budi", user.username());
        assertEquals("Budi Santoso", user.fullName());
        assertEquals(Role.USER, user.role());
        assertNull(user.photoPath());
        assertTrue(PasswordHasher.verify("secret1", user.passwordHash()));
    }

    @Test
    void registerFallsBackToUsernameWhenNameBlank() throws DomainException {
        assertEquals("ani", auth.register("ani", "secret1", "  ").fullName());
        assertEquals("ina", auth.register("ina", "secret1", null).fullName());
    }

    @Test
    void registerRejectsInvalidInput() throws DomainException {
        assertThrows(ValidationException.class, () -> auth.register("ab", "secret1", "x"));
        assertThrows(ValidationException.class, () -> auth.register("a b c", "secret1", "x"));
        assertThrows(ValidationException.class, () -> auth.register(null, "secret1", "x"));
        assertThrows(ValidationException.class, () -> auth.register("budi", "12345", "x"));
        assertThrows(ValidationException.class, () -> auth.register("budi", null, "x"));
        auth.register("budi", "secret1", "x");
        assertThrows(ValidationException.class, () -> auth.register("budi", "secret1", "x"));
    }

    @Test
    void loginSucceedsWithCorrectCredentials() throws DomainException {
        auth.register("budi", "secret1", "Budi");
        assertEquals("budi", auth.login(" budi ", "secret1").username());
    }

    @Test
    void loginFailsWithWrongCredentials() throws DomainException {
        auth.register("budi", "secret1", "Budi");
        assertThrows(ValidationException.class, () -> auth.login("tidakada", "secret1"));
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah-salah"));
        assertThrows(ValidationException.class, () -> auth.login("budi", null));
        assertEquals("Username atau password salah",
                assertThrows(ValidationException.class, () -> auth.login(null, null)).getMessage());
    }

    @Test
    void ensureRootAdminCreatesOnceOnly() throws DomainException {
        User admin = auth.ensureRootAdmin("admin", "admin");
        assertEquals(Role.ADMIN, admin.role());
        assertEquals("Administrator", admin.fullName());
        assertTrue(admin.isAdmin());
        assertEquals(admin.id(), auth.ensureRootAdmin("admin", "admin").id());
        assertEquals(1, users.findAll().size());
        assertFalse(users.findByUsername("admin").isEmpty());
    }

    @Test
    void ensureRootAdminRequiresCredentials() {
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin("", "admin"));
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin("admin", " "));
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin(null, null));
    }
}
