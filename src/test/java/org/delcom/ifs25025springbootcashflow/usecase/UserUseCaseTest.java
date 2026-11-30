package org.delcom.ifs25025springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.delcom.ifs25025springbootcashflow.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25025springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.delcom.ifs25025springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25025springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserUseCaseTest {

    private InMemoryUserRepository repository;
    private PasswordHasher hasher;
    private UserUseCase useCase;
    private int idBudi;
    private int idAdmin;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        hasher = new PasswordHasher();
        useCase = new UserUseCase(repository, hasher);
        idBudi = repository.save(new User(
                0, "budi", "Budi", hasher.hash("lama"), "uploads/budi.png", Role.USER)).getId();
        idAdmin = repository.save(new User(
                0, "admin", "Administrator", hasher.hash("admin123"), null, Role.ADMIN)).getId();
    }

    // ---------- getProfile ----------

    @Test
    void profilMengembalikanPengguna() {
        User hasil = useCase.getProfile(idBudi);

        assertEquals("budi", hasil.getUsername());
        assertEquals("Budi", hasil.getName());
    }

    @Test
    void profilIdTidakValidDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.getProfile(0));

        assertEquals("ID pengguna tidak valid", error.getMessage());
    }

    @Test
    void profilTidakDitemukanDitolak() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class, () -> useCase.getProfile(999));

        assertEquals("Pengguna tidak ditemukan", error.getMessage());
    }

    // ---------- updateProfile ----------

    @Test
    void ubahProfilMenggantiNamaPasswordDanFoto() {
        User hasil = useCase.updateProfile(idBudi, "  Budi Baru  ", "sandiBaru", "  uploads/baru.png  ");

        assertEquals(idBudi, hasil.getId());
        assertEquals("budi", hasil.getUsername());
        assertEquals("Budi Baru", hasil.getName());
        assertEquals(hasher.hash("sandiBaru"), hasil.getPasswordHash());
        assertEquals("uploads/baru.png", hasil.getProfilePhotoPath());
        assertEquals(Role.USER, hasil.getRole());
    }

    @Test
    void ubahProfilTanpaPasswordMempertahankanHashLama() {
        User denganNull = useCase.updateProfile(idBudi, "Budi", null, null);
        User denganKosong = useCase.updateProfile(idBudi, "Budi", "   ", "   ");

        assertEquals(hasher.hash("lama"), denganNull.getPasswordHash());
        assertEquals(hasher.hash("lama"), denganKosong.getPasswordHash());
    }

    @Test
    void ubahProfilTanpaFotoMempertahankanFotoLama() {
        User denganNull = useCase.updateProfile(idBudi, "Budi", null, null);
        User denganKosong = useCase.updateProfile(idBudi, "Budi", null, "  ");

        assertEquals("uploads/budi.png", denganNull.getProfilePhotoPath());
        assertEquals("uploads/budi.png", denganKosong.getProfilePhotoPath());
    }

    @Test
    void ubahProfilTersimpanDiRepository() {
        useCase.updateProfile(idBudi, "Nama Tersimpan", null, null);

        assertEquals("Nama Tersimpan", repository.findById(idBudi).orElseThrow().getName());
    }

    @Test
    void ubahProfilNamaNullDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.updateProfile(idBudi, null, null, null));

        assertEquals("Nama tidak boleh kosong", error.getMessage());
    }

    @Test
    void ubahProfilNamaKosongDitolak() {
        assertThrows(
                ValidationException.class,
                () -> useCase.updateProfile(idBudi, "   ", null, null));
    }

    @Test
    void ubahProfilPenggunaTidakAdaDitolak() {
        assertThrows(
                EntityNotFoundException.class,
                () -> useCase.updateProfile(999, "Nama", null, null));
    }

    // ---------- listUsers ----------

    @Test
    void adminBisaMelihatDaftarPengguna() {
        List<User> hasil = useCase.listUsers(idAdmin);

        assertEquals(2, hasil.size());
    }

    @Test
    void penggunaBiasaTidakBisaMelihatDaftarPengguna() {
        DomainException error = assertThrows(
                DomainException.class, () -> useCase.listUsers(idBudi));

        assertEquals("Hanya admin yang dapat melihat daftar pengguna", error.getMessage());
    }

    @Test
    void daftarPenggunaDenganPemintaTidakAdaDitolak() {
        assertThrows(EntityNotFoundException.class, () -> useCase.listUsers(999));
    }
}