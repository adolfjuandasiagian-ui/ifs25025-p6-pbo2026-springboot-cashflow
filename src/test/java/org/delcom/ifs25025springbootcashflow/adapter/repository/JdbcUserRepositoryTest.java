package org.delcom.ifs25025springbootcashflow.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.delcom.ifs25025springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.delcom.ifs25025springbootcashflow.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.support.KeyHolder;

class JdbcUserRepositoryTest {

    private JdbcTemplate jdbcTemplate;
    private JdbcUserRepository repository;

    @BeforeEach
    void setUp() {
        String namaDb = UUID.randomUUID().toString().replace("-", "");
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:" + namaDb + ";DB_CLOSE_DELAY=-1", "sa", "");
        jdbcTemplate = new JdbcTemplate(dataSource);
        repository = new JdbcUserRepository(jdbcTemplate);
        new SchemaInitializer(jdbcTemplate, repository, new PasswordHasher(), null, null)
                .initialize();
    }

    private User pengguna(String username) {
        return new User(0, username, "Nama " + username, "hash-" + username, null, Role.USER);
    }

    private JdbcUserRepository repositoryDenganKunci(List<Map<String, Object>> kunci) {
        JdbcTemplate palsu = mock(JdbcTemplate.class);
        when(palsu.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .thenAnswer(panggilan -> {
                    KeyHolder holder = panggilan.getArgument(1);
                    holder.getKeyList().addAll(kunci);
                    return 1;
                });
        return new JdbcUserRepository(palsu);
    }

    @Test
    void simpanPenggunaBaruMengembalikanIdDariDatabase() {
        User tersimpan = repository.save(pengguna("budi"));

        assertTrue(tersimpan.getId() > 0);
        assertEquals("budi", tersimpan.getUsername());
        assertEquals("Nama budi", tersimpan.getName());
        assertEquals("hash-budi", tersimpan.getPasswordHash());
        assertNull(tersimpan.getProfilePhotoPath());
        assertEquals(Role.USER, tersimpan.getRole());
    }

    @Test
    void findByIdMengembalikanSemuaKolom() {
        User asli = new User(0, "andi", "Andi", "hash-andi", "uploads/andi.png", Role.ADMIN);
        int id = repository.save(asli).getId();

        User dibaca = repository.findById(id).orElseThrow();

        assertEquals(id, dibaca.getId());
        assertEquals("andi", dibaca.getUsername());
        assertEquals("Andi", dibaca.getName());
        assertEquals("hash-andi", dibaca.getPasswordHash());
        assertEquals("uploads/andi.png", dibaca.getProfilePhotoPath());
        assertEquals(Role.ADMIN, dibaca.getRole());
    }

    @Test
    void findByIdTidakAdaMengembalikanKosong() {
        assertFalse(repository.findById(12345).isPresent());
    }

    @Test
    void findAllTerurutBerdasarkanId() {
        int pertama = repository.save(pengguna("budi")).getId();
        int kedua = repository.save(pengguna("siti")).getId();

        List<User> semua = repository.findAll();

        assertEquals(2, semua.size());
        assertEquals(pertama, semua.get(0).getId());
        assertEquals(kedua, semua.get(1).getId());
    }

    @Test
    void simpanDenganIdMemperbaruiData() {
        int id = repository.save(pengguna("budi")).getId();
        User ubahan = new User(id, "budi", "Budi Baru", "hash-baru", "uploads/b.png", Role.ADMIN);

        User hasil = repository.save(ubahan);

        assertEquals(id, hasil.getId());
        User dibaca = repository.findById(id).orElseThrow();
        assertEquals("Budi Baru", dibaca.getName());
        assertEquals("hash-baru", dibaca.getPasswordHash());
        assertEquals("uploads/b.png", dibaca.getProfilePhotoPath());
        assertEquals(Role.ADMIN, dibaca.getRole());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void simpanDenganIdTidakAdaMelemparEntityNotFound() {
        User hantu = new User(999, "hantu", "Hantu", "hash", null, Role.USER);

        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class, () -> repository.save(hantu));

        assertEquals("Pengguna tidak ditemukan", error.getMessage());
    }

    @Test
    void deleteByIdMenghapusPengguna() {
        int id = repository.save(pengguna("budi")).getId();

        repository.deleteById(id);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdTidakAdaMelemparEntityNotFound() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class, () -> repository.deleteById(999));

        assertEquals("Pengguna tidak ditemukan", error.getMessage());
    }

    @Test
    void findByUsernameMengembalikanPenggunaAtauKosong() {
        repository.save(pengguna("budi"));
        int idSiti = repository.save(pengguna("siti")).getId();

        assertEquals(idSiti, repository.findByUsername("siti").orElseThrow().getId());
        assertFalse(repository.findByUsername("tidak-ada").isPresent());
    }

    @Test
    void kunciIdHurufKecilDariDatabaseDiterima() {
        JdbcUserRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("id", 5L)));

        User hasil = repoPalsu.save(pengguna("budi"));

        assertEquals(5, hasil.getId());
    }

    @Test
    void kunciIdHurufBesarDariDatabaseDiterima() {
        JdbcUserRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("ID", 8)));

        assertEquals(8, repoPalsu.save(pengguna("budi")).getId());
    }

    @Test
    void tanpaKunciDariDatabaseMelemparIllegalState() {
        JdbcUserRepository repoPalsu = repositoryDenganKunci(List.of());

        IllegalStateException error = assertThrows(
                IllegalStateException.class, () -> repoPalsu.save(pengguna("budi")));

        assertEquals("Database tidak mengembalikan ID pengguna", error.getMessage());
    }

    @Test
    void kunciBukanAngkaMelemparIllegalState() {
        JdbcUserRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("ID", "abc")));

        assertThrows(IllegalStateException.class, () -> repoPalsu.save(pengguna("budi")));
    }

    @Test
    void kunciTanpaKolomIdMelemparIllegalState() {
        JdbcUserRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("lain", 1)));

        assertThrows(IllegalStateException.class, () -> repoPalsu.save(pengguna("budi")));
    }
}