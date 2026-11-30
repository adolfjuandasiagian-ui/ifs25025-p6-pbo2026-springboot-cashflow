package org.delcom.ifs25025springbootcashflow.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.delcom.ifs25025springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryUserRepositoryTest {

    private InMemoryUserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
    }

    private User pengguna(int id, String username) {
        return new User(id, username, "Nama " + username, "hash-" + username, null, Role.USER);
    }

    @Test
    void simpanPenggunaBaruMemberiIdBerurutan() {
        User pertama = repository.save(pengguna(0, "budi"));
        User kedua = repository.save(pengguna(0, "siti"));

        assertEquals(1, pertama.getId());
        assertEquals(2, kedua.getId());
    }

    @Test
    void simpanMenyalinSemuaDataPengguna() {
        User asli = new User(0, "andi", "Andi", "hash-andi", "uploads/andi.png", Role.ADMIN);

        User tersimpan = repository.save(asli);

        assertEquals("andi", tersimpan.getUsername());
        assertEquals("Andi", tersimpan.getName());
        assertEquals("hash-andi", tersimpan.getPasswordHash());
        assertEquals("uploads/andi.png", tersimpan.getProfilePhotoPath());
        assertEquals(Role.ADMIN, tersimpan.getRole());
    }

    @Test
    void simpanDenganIdYangAdaMemperbaruiData() {
        repository.save(pengguna(0, "budi"));

        User diperbarui = repository.save(
                new User(1, "budi", "Budi Baru", "hash-baru", null, Role.USER));

        assertEquals(1, diperbarui.getId());
        assertEquals("Budi Baru", repository.findById(1).orElseThrow().getName());
        assertEquals(1, repository.findAll().size());
        assertEquals(2, repository.save(pengguna(0, "siti")).getId());
    }

    @Test
    void simpanDenganIdTidakAdaMelemparEntityNotFound() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> repository.save(pengguna(99, "hantu")));

        assertEquals("Pengguna tidak ditemukan", error.getMessage());
    }

    @Test
    void simpanUsernameSudahDigunakanMelemparValidationException() {
        repository.save(pengguna(0, "budi"));

        ValidationException error = assertThrows(
                ValidationException.class,
                () -> repository.save(pengguna(0, "budi")));

        assertEquals("Username sudah digunakan", error.getMessage());
    }

    @Test
    void pembaruanDenganUsernamePenggunaLainDitolak() {
        repository.save(pengguna(0, "budi"));
        repository.save(pengguna(0, "siti"));

        assertThrows(
                ValidationException.class,
                () -> repository.save(pengguna(2, "budi")));
    }

    @Test
    void findByIdMengembalikanPenggunaAtauKosong() {
        repository.save(pengguna(0, "budi"));

        assertTrue(repository.findById(1).isPresent());
        assertFalse(repository.findById(5).isPresent());
    }

    @Test
    void findAllTerurutBerdasarkanId() {
        repository.save(pengguna(0, "budi"));
        repository.save(pengguna(0, "siti"));
        repository.save(pengguna(0, "andi"));

        List<User> semua = repository.findAll();

        assertEquals(3, semua.size());
        assertEquals(1, semua.get(0).getId());
        assertEquals(2, semua.get(1).getId());
        assertEquals(3, semua.get(2).getId());
    }

    @Test
    void deleteByIdMenghapusPengguna() {
        repository.save(pengguna(0, "budi"));

        repository.deleteById(1);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdTidakAdaMelemparEntityNotFound() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> repository.deleteById(42));

        assertEquals("Pengguna tidak ditemukan", error.getMessage());
    }

    @Test
    void findByUsernameMengembalikanPenggunaAtauKosong() {
        repository.save(pengguna(0, "budi"));
        repository.save(pengguna(0, "siti"));

        Optional<User> ditemukan = repository.findByUsername("siti");

        assertTrue(ditemukan.isPresent());
        assertEquals(2, ditemukan.get().getId());
        assertFalse(repository.findByUsername("tidak-ada").isPresent());
    }
}