package org.delcom.ifs25025springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.delcom.ifs25025springbootcashflow.adapter.repository.InMemoryTransactionRepository;
import org.delcom.ifs25025springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25025springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25025springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FinanceUseCaseTest {

    private static final LocalDateTime DASAR = LocalDateTime.of(2026, 1, 1, 10, 0);

    private InMemoryTransactionRepository repository;
    private FinanceUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        useCase = new FinanceUseCase(repository);
    }

    private Transaction simpan(
            int userId, String deskripsi, long jumlah, TransactionType tipe, LocalDateTime waktu) {
        return repository.save(new Transaction(0, userId, deskripsi, jumlah, tipe, null, waktu));
    }

    private void isiDataContoh() {
        simpan(1, "Gaji bulanan", 3000L, TransactionType.INCOME, DASAR);
        simpan(1, "Makan siang", 1500L, TransactionType.EXPENSE, DASAR.plusHours(1));
        simpan(1, "Bonus", 2000L, TransactionType.INCOME, DASAR.plusHours(2));
        simpan(2, "Milik orang lain", 9999L, TransactionType.INCOME, DASAR.plusHours(3));
    }

    // ---------- listTransactions ----------

    @Test
    void listDefaultHanyaMilikUserDanTerbaruDulu() {
        isiDataContoh();

        List<Transaction> hasil = useCase.listTransactions(1);

        assertEquals(3, hasil.size());
        assertEquals("Bonus", hasil.get(0).getDescription());
        assertEquals("Gaji bulanan", hasil.get(2).getDescription());
    }

    @Test
    void listDenganFilterPemasukanSaja() {
        isiDataContoh();

        List<Transaction> hasil = useCase.listTransactions(
                1, "", TransactionTypeFilter.INCOME, SortOption.NEWEST_FIRST);

        assertEquals(2, hasil.size());
        assertTrue(hasil.stream().allMatch(t -> t.getType() == TransactionType.INCOME));
    }

    @Test
    void listPencarianTidakPeduliHurufBesarDanSpasi() {
        isiDataContoh();

        List<Transaction> hasil = useCase.listTransactions(
                1, "  MAKAN ", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);

        assertEquals(1, hasil.size());
        assertEquals("Makan siang", hasil.get(0).getDescription());
    }

    @Test
    void listPencarianNullDiperlakukanSepertiKosong() {
        isiDataContoh();

        List<Transaction> hasil = useCase.listTransactions(
                1, null, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);

        assertEquals(3, hasil.size());
    }

    @Test
    void listPencarianTanpaHasilMengembalikanDaftarKosong() {
        isiDataContoh();

        List<Transaction> hasil = useCase.listTransactions(
                1, "tidak-ada", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);

        assertTrue(hasil.isEmpty());
    }

    @Test
    void listUrutanJumlahNaikDanTurun() {
        isiDataContoh();

        List<Transaction> naik = useCase.listTransactions(
                1, "", TransactionTypeFilter.ALL, SortOption.AMOUNT_ASCENDING);
        List<Transaction> turun = useCase.listTransactions(
                1, "", TransactionTypeFilter.ALL, SortOption.AMOUNT_DESCENDING);

        assertEquals(1500L, naik.get(0).getAmount());
        assertEquals(3000L, naik.get(2).getAmount());
        assertEquals(3000L, turun.get(0).getAmount());
        assertEquals(1500L, turun.get(2).getAmount());
    }

    @Test
    void listUserIdTidakValidDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.listTransactions(0));

        assertEquals("ID pengguna tidak valid", error.getMessage());
    }

    @Test
    void listFilterNullDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.listTransactions(1, "", null, SortOption.NEWEST_FIRST));

        assertEquals("Filter dan urutan transaksi wajib dipilih", error.getMessage());
    }

    @Test
    void listUrutanNullDitolak() {
        assertThrows(
                ValidationException.class,
                () -> useCase.listTransactions(1, "", TransactionTypeFilter.ALL, null));
    }

    // ---------- createTransaction ----------

    @Test
    void buatTransaksiMenyimpanDataBaru() {
        Transaction hasil = useCase.createTransaction(
                1, "Beli buku", 4500L, TransactionType.EXPENSE, "uploads/buku.png");

        assertTrue(hasil.getId() > 0);
        assertEquals(1, hasil.getUserId());
        assertEquals("Beli buku", hasil.getDescription());
        assertEquals(4500L, hasil.getAmount());
        assertEquals(TransactionType.EXPENSE, hasil.getType());
        assertEquals("uploads/buku.png", hasil.getProofPath());
        assertNotNull(hasil.getCreatedAt());
        assertEquals(1, repository.findByUserId(1).size());
    }

    @Test
    void buatTransaksiUserIdTidakValidDitolak() {
        assertThrows(
                ValidationException.class,
                () -> useCase.createTransaction(0, "Beli buku", 4500L, TransactionType.EXPENSE, null));
    }

    // ---------- updateTransaction ----------

    @Test
    void ubahTransaksiMenggantiDataDanMempertahankanWaktuBuat() {
        int id = simpan(1, "Lama", 1000L, TransactionType.INCOME, DASAR).getId();

        Transaction hasil = useCase.updateTransaction(
                id, 1, "Baru", 2500L, TransactionType.EXPENSE, "uploads/baru.png");

        assertEquals(id, hasil.getId());
        assertEquals("Baru", hasil.getDescription());
        assertEquals(2500L, hasil.getAmount());
        assertEquals(TransactionType.EXPENSE, hasil.getType());
        assertEquals("uploads/baru.png", hasil.getProofPath());
        assertEquals(DASAR, hasil.getCreatedAt());
    }

    @Test
    void ubahTransaksiTanpaBuktiBaruMempertahankanBuktiLama() {
        int id = repository.save(new Transaction(
                0, 1, "Lama", 1000L, TransactionType.INCOME, "uploads/lama.png", DASAR)).getId();

        Transaction denganNull = useCase.updateTransaction(
                id, 1, "A", 1000L, TransactionType.INCOME, null);
        Transaction denganKosong = useCase.updateTransaction(
                id, 1, "B", 1000L, TransactionType.INCOME, "   ");

        assertEquals("uploads/lama.png", denganNull.getProofPath());
        assertEquals("uploads/lama.png", denganKosong.getProofPath());
    }

    @Test
    void ubahTransaksiUserIdTidakValidDitolak() {
        assertThrows(
                ValidationException.class,
                () -> useCase.updateTransaction(1, 0, "X", 100L, TransactionType.INCOME, null));
    }

    @Test
    void ubahTransaksiIdTidakValidDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> useCase.updateTransaction(0, 1, "X", 100L, TransactionType.INCOME, null));

        assertEquals("ID transaksi tidak valid", error.getMessage());
    }

    @Test
    void ubahTransaksiTidakAdaDitolak() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.updateTransaction(99, 1, "X", 100L, TransactionType.INCOME, null));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
    }

    @Test
    void ubahTransaksiMilikOrangLainDitolak() {
        int id = simpan(2, "Milik user dua", 1000L, TransactionType.INCOME, DASAR).getId();

        assertThrows(
                EntityNotFoundException.class,
                () -> useCase.updateTransaction(id, 1, "X", 100L, TransactionType.INCOME, null));
        assertEquals("Milik user dua", repository.findById(id).orElseThrow().getDescription());
    }

    // ---------- deleteTransaction ----------

    @Test
    void hapusTransaksiMilikSendiriBerhasil() {
        int id = simpan(1, "Hapus aku", 1000L, TransactionType.INCOME, DASAR).getId();

        useCase.deleteTransaction(id, 1);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void hapusTransaksiUserIdTidakValidDitolak() {
        assertThrows(ValidationException.class, () -> useCase.deleteTransaction(1, 0));
    }

    @Test
    void hapusTransaksiIdTidakValidDitolak() {
        ValidationException error = assertThrows(
                ValidationException.class, () -> useCase.deleteTransaction(0, 1));

        assertEquals("ID transaksi tidak valid", error.getMessage());
    }

    @Test
    void hapusTransaksiTidakAdaDitolak() {
        EntityNotFoundException error = assertThrows(
                EntityNotFoundException.class, () -> useCase.deleteTransaction(99, 1));

        assertEquals("Transaksi tidak ditemukan", error.getMessage());
    }

    @Test
    void hapusTransaksiMilikOrangLainDitolak() {
        int id = simpan(2, "Milik user dua", 1000L, TransactionType.INCOME, DASAR).getId();

        assertThrows(EntityNotFoundException.class, () -> useCase.deleteTransaction(id, 1));
        assertEquals(1, repository.findAll().size());
    }

    // ---------- total, saldo, jumlah ----------

    @Test
    void totalSaldoDanJumlahHanyaMenghitungMilikUser() {
        isiDataContoh();

        assertEquals(5000L, useCase.getTotalIncome(1));
        assertEquals(1500L, useCase.getTotalExpense(1));
        assertEquals(3500L, useCase.getBalance(1));
        assertEquals(3L, useCase.getTransactionCount(1));
    }

    @Test
    void saldoBisaNegatifBilaPengeluaranLebihBesar() {
        simpan(1, "Belanja", 1500L, TransactionType.EXPENSE, DASAR);

        assertEquals(-1500L, useCase.getBalance(1));
    }

    @Test
    void penggunaTanpaTransaksiBernilaiNol() {
        assertEquals(0L, useCase.getTotalIncome(5));
        assertEquals(0L, useCase.getTotalExpense(5));
        assertEquals(0L, useCase.getBalance(5));
        assertEquals(0L, useCase.getTransactionCount(5));
    }

    @Test
    void totalDanJumlahDenganUserIdTidakValidDitolak() {
        assertThrows(ValidationException.class, () -> useCase.getTotalIncome(0));
        assertThrows(ValidationException.class, () -> useCase.getTotalExpense(-1));
        assertThrows(ValidationException.class, () -> useCase.getBalance(0));
        assertThrows(ValidationException.class, () -> useCase.getTransactionCount(0));
    }
}