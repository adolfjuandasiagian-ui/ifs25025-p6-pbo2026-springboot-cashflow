package org.delcom.ifs25025springbootcashflow.domain.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UserTest {

    private static String pesan(Runnable aksi) {
        return assertThrows(ValidationException.class, aksi::run).getMessage();
    }

    @Test
    void membuatUserValidDanMemangkasTeks() {
        User user = new User(
                3, "  budi  ", "  Budi Santoso  ", "hash123",
                "  foto.png  ", Role.USER);

        assertEquals(3, user.getId());
        assertEquals("budi", user.getUsername());
        assertEquals("Budi Santoso", user.getName());
        assertEquals("hash123", user.getPasswordHash());
        assertEquals("foto.png", user.getProfilePhotoPath());
        assertEquals(Role.USER, user.getRole());
    }

    @Test
    void idNolDiperbolehkanUntukUserBaru() {
        User user = new User(0, "budi", "Budi", "hash", null, Role.ADMIN);

        assertEquals(0, user.getId());
        assertEquals(Role.ADMIN, user.getRole());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void fotoProfilKosongMenjadiNull(String photo) {
        User user = new User(1, "budi", "Budi", "hash", photo, Role.USER);

        assertNull(user.getProfilePhotoPath());
    }

    @Test
    void menolakIdNegatif() {
        assertEquals("ID pengguna tidak valid", pesan(() ->
                new User(-1, "budi", "Budi", "hash", null, Role.USER)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void menolakUsernameKosong(String username) {
        assertEquals("Username tidak boleh kosong", pesan(() ->
                new User(1, username, "Budi", "hash", null, Role.USER)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void menolakNamaKosong(String name) {
        assertEquals("Nama tidak boleh kosong", pesan(() ->
                new User(1, "budi", name, "hash", null, Role.USER)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void menolakPasswordHashKosong(String passwordHash) {
        assertEquals("Password tidak boleh kosong", pesan(() ->
                new User(1, "budi", "Budi", passwordHash, null, Role.USER)));
    }

    @Test
    void menolakRoleNull() {
        assertEquals("Role pengguna tidak boleh kosong", pesan(() ->
                new User(1, "budi", "Budi", "hash", null, null)));
    }
}