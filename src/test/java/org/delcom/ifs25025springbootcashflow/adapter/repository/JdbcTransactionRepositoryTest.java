package org.delcom.ifs25025springbootcashflow.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.delcom.ifs25025springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.delcom.ifs25025springbootcashflow.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.support.KeyHolder;

class JdbcTransactionRepositoryTest {

    private static final LocalDateTime DASAR = LocalDateTime.of(2026, 1, 1, 10, 0, 0);

    private JdbcTemplate jdbcTemplate;
    private JdbcTransactionRepository repository;
    private int userSatu;
    private int userDua;

    @BeforeEach
    void setUp() {
               String namaDb = UUID.randomUUID().toString().replace("-", "");
        SingleConnectionDataSource dataSource = new SingleConnectionDataSource(
                "jdbc:h2:mem:" + namaDb + ";DB_CLOSE_DELAY=-1", "sa", "", true);
        jdbcTemplate = new JdbcTemplate(dataSource);
        JdbcUserRepository userRepository = new JdbcUserRepository(jdbcTemplate);
        new SchemaInitializer(jdbcTemplate, userRepository, new PasswordHasher(), null, null)
                .initialize();
        userSatu = userRepository
                .save(new User(0, "satu", "Satu", "hash-satu", null, Role.USER)).getId();
        userDua = userRepository
                .save(new User(0, "dua", "Dua", "hash-dua", null, Role.USER)).getId();
        repository = new JdbcTransactionRepository(jdbcTemplate);
    }

    private Transaction transaksi(int userId, LocalDateTime waktu) {
        return new Transaction(0, userId, "Belanja", 1500L, TransactionType.EXPENSE, null, waktu);
    }

    private JdbcTransactionRepository repositoryDenganKunci(List<Map<String, Object>> kunci) {
        JdbcTemplate palsu = mock(JdbcTemplate.class);
        when(palsu.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .thenAnswer(panggilan -> {
                    KeyHolder holder = panggilan.getArgument(1);
                    holder.getKeyList().addAll(kunci);
                    return 1;
                });
        return new JdbcTransactionRepository(palsu);
    }

    @Test
    void simpanTransaksiBaruMengembalikanIdDariDatabase() {
        Transaction tersimpan = repository.save(transaksi(userSatu, DASAR));

        assertTrue(tersimpan.getId() > 0);
        assertEquals(userSatu, tersimpan.getUserId());
        assertEquals("Belanja", tersimpan.getDescription());
        assertEquals(1500L, tersimpan.getAmount());
        assertEquals(TransactionType.EXPENSE, tersimpan.getType());
        assertNull(tersimpan.getProofPath());
        assertEquals(DASAR, tersimpan.getCreatedAt());
    }

    @Test
    void findByIdMengembalikanSemuaKolom() {
        Transaction asli = new Transaction(
                0, userSatu, "Gaji", 9000L, TransactionType.INCOME, "uploads/bukti.png", DASAR);
        int id = repository.save(asli).getId();

        Transaction dibaca = repository.findById(id).orElseThrow();

        assertEquals(id, dibaca.getId());
        assertEquals(userSatu, dibaca.getUserId());
        assertEquals("Gaji", dibaca.getDescription());
        assertEquals(9000L, dibaca.getAmount());
        assertEquals(TransactionType.INCOME, dibaca.getType());
        assertEquals("uploads/bukti.png", dibaca.getProofPath());
        assertEquals(DASAR, dibaca.getCreatedAt());
    }

    @Test
    void findByIdTidakAdaMengembalikanKosong() {
        assertFalse(repository.findById(12345).isPresent());
    }

    @Test
    void findAllTerurutDariYangTerbaruLaluIdTerbesar() {
        int lama = repository.save(transaksi(userSatu, DASAR)).getId();
        int baruA = repository.save(transaksi(userDua, DASAR.plusHours(1))).getId();
        int baruB = repository.save(transaksi(userSatu, DASAR.plusHours(1))).getId();

        List<Transaction> semua = repository.findAll();

        assertEquals(3, semua.size());
        assertEquals(baruB, semua.get(0).getId());
        assertEquals(baruA, semua.get(1).getId());
        assertEquals(lama, semua.get(2).getId());
    }

    @Test
    void simpanDenganIdMemperbaruiData() {
        int id = repository.save(transaksi(userSatu, DASAR)).getId();
        Transaction ubahan = new Transaction(
                id, userSatu, "Diubah", 7000L, TransactionType.INCOME, "uploads/x.png",
                DASAR.plusDays(1));

        Transaction hasil = repository.save(ubahan);

        assertEquals(id, hasil.getId());
        Transaction dibaca = repository.findById(id).orElseThrow();
        assertEquals("Diubah", dibaca.getDescription());
        assertEquals(7000L, dibaca.getAmount());
        assertEquals(TransactionType.INCOME, dibaca.getType());
        assertEquals("uploads/x.png", dibaca.getProofPath());
        assertEquals(DASAR.plusDays(1), dibaca.getCreatedAt());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void simpanDenganIdTidakAdaMelemparEntityNotFound() {
        Transaction hantu = new Transaction(
                999, userSatu, "Hantu", 100L, TransactionType.INCOME, null, DASAR);

        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class, () -> repository.save(hantu));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
    }

    @Test
    void deleteByIdMenghapusTransaksi() {
        int id = repository.save(transaksi(userSatu, DASAR)).getId();

        repository.deleteById(id);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdTidakAdaMelemparEntityNotFound() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class, () -> repository.deleteById(999));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
    }

    @Test
    void findByUserIdHanyaMengembalikanMilikUserTerurut() {
        int pertama = repository.save(transaksi(userSatu, DASAR)).getId();
        repository.save(transaksi(userDua, DASAR.plusHours(1)));
        int ketiga = repository.save(transaksi(userSatu, DASAR.plusHours(2))).getId();

        List<Transaction> milikSatu = repository.findByUserId(userSatu);

        assertEquals(2, milikSatu.size());
        assertEquals(ketiga, milikSatu.get(0).getId());
        assertEquals(pertama, milikSatu.get(1).getId());
        assertTrue(repository.findByUserId(99999).isEmpty());
    }

    @Test
    void findByIdAndUserIdMencocokkanIdDanPemilik() {
        int id = repository.save(transaksi(userSatu, DASAR)).getId();

        assertTrue(repository.findByIdAndUserId(id, userSatu).isPresent());
        assertFalse(repository.findByIdAndUserId(id, userDua).isPresent());
        assertFalse(repository.findByIdAndUserId(99999, userSatu).isPresent());
    }

    @Test
    void deleteByIdAndUserIdMenghapusMilikSendiri() {
        int id = repository.save(transaksi(userSatu, DASAR)).getId();

        repository.deleteByIdAndUserId(id, userSatu);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdAndUserIdMilikOrangLainDitolak() {
        int id = repository.save(transaksi(userSatu, DASAR)).getId();

        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> repository.deleteByIdAndUserId(id, userDua));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void kunciIdHurufKecilDariDatabaseDiterima() {
        JdbcTransactionRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("id", 5L)));

        Transaction hasil = repoPalsu.save(transaksi(userSatu, DASAR));

        assertEquals(5, hasil.getId());
    }

    @Test
    void kunciIdHurufBesarDariDatabaseDiterima() {
        JdbcTransactionRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("ID", 8)));

        assertEquals(8, repoPalsu.save(transaksi(userSatu, DASAR)).getId());
    }

    @Test
    void tanpaKunciDariDatabaseMelemparIllegalState() {
        JdbcTransactionRepository repoPalsu = repositoryDenganKunci(List.of());

        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> repoPalsu.save(transaksi(userSatu, DASAR)));

        assertEquals("Database tidak mengembalikan ID transaksi", error.getMessage());
    }

    @Test
    void kunciBukanAngkaMelemparIllegalState() {
        JdbcTransactionRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("ID", "abc")));

        assertThrows(
                IllegalStateException.class,
                () -> repoPalsu.save(transaksi(userSatu, DASAR)));
    }

    @Test
    void kunciTanpaKolomIdMelemparIllegalState() {
        JdbcTransactionRepository repoPalsu =
                repositoryDenganKunci(List.of(Map.<String, Object>of("lain", 1)));

        assertThrows(
                IllegalStateException.class,
                () -> repoPalsu.save(transaksi(userSatu, DASAR)));
    }
}