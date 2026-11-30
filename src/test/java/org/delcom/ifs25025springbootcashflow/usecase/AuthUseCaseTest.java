package org.delcom.ifs25025springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25025springbootcashflow.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25025springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {

    private InMemoryUserRepository repository;
    private PasswordHasher hasher;
    private AuthUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        hasher = new PasswordHasher();
        useCase = new AuthUseCase(repository, hasher);
    }

    @Test
    void registerBerhasilMemangkasDataDanMemberRoleUser() {
        User hasil = useCase.register("  budi  ", "  Budi Santoso  ", "rahasia");

        assertTrue(hasil.getId() > 0);
        assertEquals("budi", hasil.getUsername());
        assertEquals("Budi Santoso", hasil.getName());
        assertEquals(hasher.hash("rahasia"), hasil.getPasswordHash());
        assertNull(hasil.getProfilePhotoPath());
        assertEquals(Role.USER, hasil.getRole());
        assertTrue(repository.findByUsername("budi").isPresent());
    }

    @Test
    void registerUsernameNullDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.register(null, "Budi", "rahasia"));

        assertEquals("Username tidak boleh kosong", error.getMessage());
    }

    @Test
    void registerUsernameKosongDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.register("   ", "Budi", "rahasia"));

        assertEquals("Username tidak boleh kosong", error.getMessage());
    }

    @Test
    void registerNamaNullDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.register("budi", null, "rahasia"));

        assertEquals("Nama tidak boleh kosong", error.getMessage());
    }

    @Test
    void registerNamaKosongDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.register("budi", "  ", "rahasia"));

        assertEquals("Nama tidak boleh kosong", error.getMessage());
    }

    @Test
    void registerUsernameSudahDigunakanDitolak() {
        useCase.register("budi", "Budi", "rahasia");

        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.register(" budi ", "Budi Lain", "rahasia2"));

        assertEquals("Username sudah digunakan", error.getMessage());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void registerPasswordNullDitolakDanTidakMenyimpan() {
        assertThrows(
                ValidationException.class,
                () -> useCase.register("budi", "Budi", null));

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void loginBerhasilMengembalikanPengguna() {
        useCase.register("budi", "Budi", "rahasia");

        User hasil = useCase.login("  budi  ", "rahasia");

        assertEquals("budi", hasil.getUsername());
    }

    @Test
    void loginUsernameNullDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.login(null, "rahasia"));

        assertEquals("Username dan password wajib diisi", error.getMessage());
    }

    @Test
    void loginUsernameKosongDitolak() {
        assertThrows(ValidationException.class, () -> useCase.login("  ", "rahasia"));
    }

    @Test
    void loginPasswordNullDitolak() {
        assertThrows(ValidationException.class, () -> useCase.login("budi", null));
    }

    @Test
    void loginPasswordKosongDitolak() {
        assertThrows(ValidationException.class, () -> useCase.login("budi", "   "));
    }

    @Test
    void loginUsernameTidakTerdaftarDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.login("hantu", "rahasia"));

        assertEquals("Username atau password salah", error.getMessage());
    }

    @Test
    void loginPasswordSalahDitolak() {
        useCase.register("budi", "Budi", "rahasia");

        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.login("budi", "salah"));

        assertEquals("Username atau password salah", error.getMessage());
    }
}