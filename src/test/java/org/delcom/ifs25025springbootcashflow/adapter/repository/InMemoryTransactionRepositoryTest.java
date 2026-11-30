package org.delcom.ifs25025springbootcashflow.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.delcom.ifs25025springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25025springbootcashflow.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryTransactionRepositoryTest {

    private static final LocalDateTime DASAR = LocalDateTime.of(2026, 1, 1, 10, 0);

    private InMemoryTransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
    }

    private Transaction transaksi(int id, int userId, LocalDateTime waktu) {
        return new Transaction(
                id, userId, "Transaksi " + id, 1000L, TransactionType.INCOME, null, waktu);
    }

    @Test
    void simpanTransaksiBaruMemberiIdBerurutan() {
        Transaction pertama = repository.save(transaksi(0, 1, DASAR));
        Transaction kedua = repository.save(transaksi(0, 1, DASAR));

        assertEquals(1, pertama.getId());
        assertEquals(2, kedua.getId());
    }

    @Test
    void simpanMenyalinSemuaDataTransaksi() {
        Transaction asli = new Transaction(
                0, 7, "Gaji", 5000L, TransactionType.EXPENSE, "uploads/bukti.png", DASAR);

        Transaction tersimpan = repository.save(asli);

        assertEquals(7, tersimpan.getUserId());
        assertEquals("Gaji", tersimpan.getDescription());
        assertEquals(5000L, tersimpan.getAmount());
        assertEquals(TransactionType.EXPENSE, tersimpan.getType());
        assertEquals("uploads/bukti.png", tersimpan.getProofPath());
        assertEquals(DASAR, tersimpan.getCreatedAt());
    }

    @Test
    void simpanDenganIdYangAdaMemperbaruiData() {
        repository.save(transaksi(0, 1, DASAR));

        Transaction diperbarui = repository.save(new Transaction(
                1, 1, "Diubah", 9000L, TransactionType.EXPENSE, null, DASAR));

        assertEquals(1, diperbarui.getId());
        assertEquals("Diubah", repository.findById(1).orElseThrow().getDescription());
        assertEquals(1, repository.findAll().size());
        assertEquals(2, repository.save(transaksi(0, 1, DASAR)).getId());
    }

    @Test
    void simpanDenganIdTidakAdaMelemparEntityNotFound() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> repository.save(transaksi(99, 1, DASAR)));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
    }

    @Test
    void findByIdMengembalikanTransaksiAtauKosong() {
        repository.save(transaksi(0, 1, DASAR));

        assertTrue(repository.findById(1).isPresent());
        assertFalse(repository.findById(8).isPresent());
    }

    @Test
    void findAllTerurutDariYangTerbaruLaluIdTerbesar() {
        repository.save(transaksi(0, 1, DASAR));
        repository.save(transaksi(0, 2, DASAR.plusHours(1)));
        repository.save(transaksi(0, 1, DASAR.plusHours(1)));

        List<Transaction> semua = repository.findAll();

        assertEquals(3, semua.get(0).getId());
        assertEquals(2, semua.get(1).getId());
        assertEquals(1, semua.get(2).getId());
    }

    @Test
    void deleteByIdMenghapusTransaksi() {
        repository.save(transaksi(0, 1, DASAR));

        repository.deleteById(1);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdTidakAdaMelemparEntityNotFound() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> repository.deleteById(5));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
    }

    @Test
    void findByUserIdHanyaMengembalikanMilikUserTerurut() {
        repository.save(transaksi(0, 1, DASAR));
        repository.save(transaksi(0, 2, DASAR.plusHours(1)));
        repository.save(transaksi(0, 1, DASAR.plusHours(2)));

        List<Transaction> milikSatu = repository.findByUserId(1);

        assertEquals(2, milikSatu.size());
        assertEquals(3, milikSatu.get(0).getId());
        assertEquals(1, milikSatu.get(1).getId());
        assertTrue(repository.findByUserId(99).isEmpty());
    }

    @Test
    void findByIdAndUserIdMencocokkanIdDanPemilik() {
        repository.save(transaksi(0, 1, DASAR));

        assertTrue(repository.findByIdAndUserId(1, 1).isPresent());
        assertFalse(repository.findByIdAndUserId(1, 2).isPresent());
        assertFalse(repository.findByIdAndUserId(50, 1).isPresent());
    }

    @Test
    void deleteByIdAndUserIdMenghapusMilikSendiri() {
        repository.save(transaksi(0, 1, DASAR));

        repository.deleteByIdAndUserId(1, 1);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdAndUserIdMilikOrangLainDitolak() {
        repository.save(transaksi(0, 1, DASAR));

        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> repository.deleteByIdAndUserId(1, 2));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void deleteByIdAndUserIdTidakAdaMelemparEntityNotFound() {
        assertThrows(
                EntityNotFoundException.class,
                () -> repository.deleteByIdAndUserId(77, 1));
    }
}