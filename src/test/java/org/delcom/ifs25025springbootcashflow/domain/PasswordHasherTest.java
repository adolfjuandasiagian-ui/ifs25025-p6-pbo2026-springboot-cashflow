package org.delcom.ifs25025springbootcashflow.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashMenghasilkanSha256Heksadesimal() {
        assertEquals(
                "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                hasher.hash("password"));
    }

    @Test
    void hashSamaUntukInputSamaDanBedaUntukInputBeda() {
        assertEquals(hasher.hash("rahasia"), hasher.hash("rahasia"));
        assertNotEquals(hasher.hash("rahasia"), hasher.hash("Rahasia"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void hashMenolakPasswordKosong(String password) {
        ValidationException exception = assertThrows(
                ValidationException.class, () -> hasher.hash(password));

        assertEquals("Password tidak boleh kosong", exception.getMessage());
    }

    @Test
    void matchesBenarUntukPasswordYangCocok() {
        String stored = hasher.hash("rahasia");

        assertTrue(hasher.matches("rahasia", stored));
    }

    @Test
    void matchesSalahUntukPasswordYangTidakCocok() {
        String stored = hasher.hash("rahasia");

        assertFalse(hasher.matches("salah", stored));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void matchesMenolakHashKosong(String storedHash) {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> hasher.matches("rahasia", storedHash));

        assertEquals("Hash password tidak boleh kosong", exception.getMessage());
    }

    @Test
    void matchesMenolakPasswordKosong() {
        String stored = hasher.hash("rahasia");

        assertThrows(ValidationException.class, () -> hasher.matches("", stored));
    }

    @Test
    void hashGagalJikaSha256TidakTersedia() {
        try (MockedStatic<MessageDigest> mocked =
                Mockito.mockStatic(MessageDigest.class)) {
            mocked.when(() -> MessageDigest.getInstance("SHA-256"))
                    .thenThrow(new NoSuchAlgorithmException("tidak ada"));

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class, () -> hasher.hash("rahasia"));

            assertEquals("SHA-256 tidak tersedia", exception.getMessage());
            assertInstanceOf(NoSuchAlgorithmException.class, exception.getCause());
        }
    }
}