package org.delcom.ifs25007springbootcashflow.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25007springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void hashIsSha256Hex() {
        assertEquals("5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                PasswordHasher.hash("password"));
    }

    @Test
    void verifyMatchesOnlyCorrectPassword() {
        String hash = PasswordHasher.hash("rahasia");
        assertTrue(PasswordHasher.verify("rahasia", hash));
        assertFalse(PasswordHasher.verify("salah", hash));
    }

    @Test
    void unknownAlgorithmFails() {
        assertThrows(IllegalStateException.class, () -> PasswordHasher.digest("NOPE-256", "x"));
    }

    @Test
    void exceptionsCarryMessages() {
        assertEquals("boom", new DomainException("boom").getMessage());
        Throwable cause = new RuntimeException("c");
        assertEquals(cause, new DomainException("boom", cause).getCause());
        assertEquals("Transaksi dengan ID 9 tidak ditemukan", new EntityNotFoundException("Transaksi", 9).getMessage());
        assertEquals("invalid", new ValidationException("invalid").getMessage());
    }
}
