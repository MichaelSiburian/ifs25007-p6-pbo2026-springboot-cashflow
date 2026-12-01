package org.delcom.ifs25007springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25007springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserUseCaseTest {

    private UserUseCase useCase;
    private User budi;

    @BeforeEach
    void setUp() throws DomainException {
        UserRepository users = new UserRepository();
        budi = new AuthUseCase(users).register("budi", "secret1", "Budi");
        useCase = new UserUseCase(users);
    }

    @Test
    void listAndGetUsers() throws DomainException {
        assertEquals(1, useCase.listUsers().size());
        assertEquals("budi", useCase.getUser(budi.id()).username());
        assertThrows(EntityNotFoundException.class, () -> useCase.getUser(99));
    }

    @Test
    void updateProfileKeepsPasswordWhenBlank() throws DomainException {
        User updated = useCase.updateProfile(budi.id(), " Budi Baru ", null);
        assertEquals("Budi Baru", updated.fullName());
        assertEquals(budi.passwordHash(), updated.passwordHash());
        assertEquals(budi.passwordHash(), useCase.updateProfile(budi.id(), "Budi", "  ").passwordHash());
    }

    @Test
    void updateProfileChangesPassword() throws DomainException {
        User updated = useCase.updateProfile(budi.id(), "Budi", "passbaru1");
        assertTrue(PasswordHasher.verify("passbaru1", updated.passwordHash()));
    }

    @Test
    void updateProfileValidates() {
        assertThrows(ValidationException.class, () -> useCase.updateProfile(budi.id(), "  ", null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(budi.id(), null, null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(budi.id(), "Budi", "abc"));
        assertThrows(EntityNotFoundException.class, () -> useCase.updateProfile(99, "Budi", null));
    }

    @Test
    void updatePhotoStoresPath() throws DomainException {
        assertEquals("foto.png", useCase.updatePhoto(budi.id(), "foto.png").photoPath());
        assertEquals("foto.png", useCase.getUser(budi.id()).photoPath());
        assertThrows(EntityNotFoundException.class, () -> useCase.updatePhoto(99, "x.png"));
    }
}
